package com.huynhleducphu.flappyducphu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

const val WORLD_WIDTH = 1000f
const val WORLD_HEIGHT = 1600f
const val GROUND_HEIGHT = 180f
const val BIRD_X = 250f
const val BIRD_RADIUS = 62f
const val PIPE_WIDTH = 156f
const val PIPE_GAP = 380f
const val PIPE_SPEED = 320f
const val GRAVITY = 1500f
const val FLAP_IMPULSE = -620f

data class PipeState(
    val x: Float,
    val gapTop: Float,
    val scored: Boolean = false,
)

data class FlappyUiState(
    val birdY: Float = WORLD_HEIGHT * 0.44f,
    val birdVelocity: Float = 0f,
    val birdRotation: Float = 0f,
    val pipes: List<PipeState> = emptyList(),
    val score: Int = 0,
    val bestScore: Int = 0,
    val aiEnabled: Boolean = true,
    val isRunning: Boolean = false,
    val isCrashed: Boolean = false,
    val status: String = "AI pilot is ready.",
    val sessionCount: Int = 1,
    val worldWidth: Float = WORLD_WIDTH,
    val worldHeight: Float = WORLD_HEIGHT,
    val groundHeight: Float = GROUND_HEIGHT,
)

class FlappyViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(FlappyUiState())
    val uiState: StateFlow<FlappyUiState> = _uiState.asStateFlow()

    private var spawnTimer = 0.6f
    private var aiCooldown = 0f
    private var loopJob: Job? = null
    private var restartJob: Job? = null

    fun startRun() {
        if (!_uiState.value.isRunning && !_uiState.value.isCrashed) {
            _uiState.update { it.copy(isRunning = true, status = aiStatusText(it.aiEnabled)) }
        } else if (_uiState.value.isCrashed) {
            resetRun(autoStart = true)
        }

        ensureLoop()
    }

    fun resetRun(autoStart: Boolean = false) {
        restartJob?.cancel()
        spawnTimer = 0.6f
        aiCooldown = 0f
        _uiState.update { state ->
            state.copy(
                birdY = WORLD_HEIGHT * 0.44f,
                birdVelocity = 0f,
                birdRotation = 0f,
                pipes = emptyList(),
                score = 0,
                aiEnabled = state.aiEnabled,
                isRunning = autoStart,
                isCrashed = false,
                status = if (autoStart) aiStatusText(state.aiEnabled) else "Ready for the next run.",
                sessionCount = if (autoStart) state.sessionCount + 1 else state.sessionCount,
            )
        }
        ensureLoop()
    }

    fun toggleAi() {
        _uiState.update { state ->
            state.copy(
                aiEnabled = !state.aiEnabled,
                status = if (!state.aiEnabled) {
                    "AI pilot turned on."
                } else {
                    "Manual mode enabled. Tap the game area to flap."
                },
            )
        }

        if (_uiState.value.aiEnabled && _uiState.value.isCrashed) {
            restartJob?.cancel()
            restartJob = viewModelScope.launch {
                delay(400)
                resetRun(autoStart = true)
            }
        }
    }

    fun manualBoost() {
        val state = _uiState.value
        if (!state.aiEnabled && state.isRunning && !state.isCrashed) {
            boostBird()
        }
    }

    private fun ensureLoop() {
        if (loopJob?.isActive == true) {
            return
        }

        loopJob = viewModelScope.launch {
            var lastTime = System.nanoTime()
            while (isActive) {
                val now = System.nanoTime()
                val deltaSeconds = min((now - lastTime) / 1_000_000_000f, 0.032f)
                lastTime = now
                tick(deltaSeconds)
                delay(16L)
            }
        }
    }

    private fun tick(deltaSeconds: Float) {
        val snapshot = _uiState.value
        if (!snapshot.isRunning || snapshot.isCrashed) {
            return
        }

        var birdY = snapshot.birdY
        var birdVelocity = snapshot.birdVelocity
        var score = snapshot.score
        var bestScore = snapshot.bestScore
        var birdRotation = snapshot.birdRotation
        var crashed = false
        val nextPipes = snapshot.pipes.toMutableList()

        spawnTimer -= deltaSeconds

        if (spawnTimer <= 0f) {
            nextPipes += PipeState(
                x = WORLD_WIDTH + PIPE_WIDTH,
                gapTop = Random.nextFloat() * 500f + 250f,
            )
            spawnTimer = 1.55f
        }

        if (snapshot.aiEnabled) {
            aiCooldown -= deltaSeconds
            if (aiCooldown <= 0f && shouldAiFlap(snapshot, nextPipes)) {
                birdVelocity = FLAP_IMPULSE
                aiCooldown = 0.13f
            }
        }

        birdVelocity += GRAVITY * deltaSeconds
        birdY += birdVelocity * deltaSeconds
        birdRotation = (birdVelocity / 700f).coerceIn(-0.42f, 1.08f)

        val updatedPipes = nextPipes.map { pipe ->
            val newX = pipe.x - PIPE_SPEED * deltaSeconds
            val passed = !pipe.scored && newX + PIPE_WIDTH < BIRD_X
            if (passed) {
                score += 1
                bestScore = max(bestScore, score)
            }
            pipe.copy(x = newX, scored = pipe.scored || passed)
        }.filter { it.x + PIPE_WIDTH > -80f }

        val groundTop = WORLD_HEIGHT - GROUND_HEIGHT
        if (birdY - BIRD_RADIUS <= 0f || birdY + BIRD_RADIUS >= groundTop) {
            crashed = true
        }

        if (!crashed) {
            crashed = updatedPipes.any { pipe ->
                val birdLeft = BIRD_X - BIRD_RADIUS
                val birdRight = BIRD_X + BIRD_RADIUS
                val birdTop = birdY - BIRD_RADIUS
                val birdBottom = birdY + BIRD_RADIUS
                val pipeLeft = pipe.x
                val pipeRight = pipe.x + PIPE_WIDTH
                val collidesHorizontally = birdRight > pipeLeft && birdLeft < pipeRight
                val hitsTopPipe = birdTop < pipe.gapTop
                val hitsBottomPipe = birdBottom > pipe.gapTop + PIPE_GAP
                collidesHorizontally && (hitsTopPipe || hitsBottomPipe)
            }
        }

        _uiState.update { state ->
            state.copy(
                birdY = birdY.coerceIn(BIRD_RADIUS, groundTop - BIRD_RADIUS),
                birdVelocity = birdVelocity,
                birdRotation = birdRotation,
                pipes = updatedPipes,
                score = score,
                bestScore = bestScore,
                isRunning = if (crashed) false else state.isRunning,
                isCrashed = crashed,
                status = when {
                    crashed && state.aiEnabled -> "AI clipped a pipe. Relaunching automatically..."
                    crashed -> "Manual run ended. Tap reset to try again."
                    state.aiEnabled -> "AI pilot is driving the run."
                    else -> "Manual mode active."
                },
            )
        }

        if (crashed && snapshot.aiEnabled) {
            scheduleAutoRestart()
        }
    }

    private fun shouldAiFlap(state: FlappyUiState, pipes: List<PipeState>): Boolean {
        val targetPipe = pipes.firstOrNull { it.x + PIPE_WIDTH > BIRD_X - BIRD_RADIUS } ?: return state.birdY > WORLD_HEIGHT * 0.52f
        val distance = targetPipe.x + PIPE_WIDTH - BIRD_X
        val lookAhead = (distance / PIPE_SPEED).coerceIn(0.08f, 0.42f)
        val predictedY = state.birdY + state.birdVelocity * lookAhead + 0.5f * GRAVITY * lookAhead * lookAhead
        val gapCenter = targetPipe.gapTop + PIPE_GAP * 0.5f
        val lowerGate = gapCenter + 12f + max(0f, state.birdVelocity * 0.05f)
        val emergencyFloor = targetPipe.gapTop + PIPE_GAP - 54f
        return predictedY > lowerGate || state.birdY > emergencyFloor
    }

    private fun scheduleAutoRestart() {
        if (restartJob?.isActive == true) {
            return
        }

        restartJob = viewModelScope.launch {
            delay(900L)
            if (_uiState.value.aiEnabled) {
                resetRun(autoStart = true)
            }
        }
    }

    private fun boostBird() {
        _uiState.update { it.copy(birdVelocity = FLAP_IMPULSE) }
    }

    private fun aiStatusText(aiEnabled: Boolean): String =
        if (aiEnabled) {
            "AI pilot is driving the run."
        } else {
            "Manual mode active. Tap the game area to flap."
        }
}
