package com.huynhleducphu.flappyducphu

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SpaceDashboard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import kotlin.math.roundToInt

private const val ROUTE_HOME = "home"
private const val ROUTE_GAME = "game"
private const val ROUTE_PROFILE = "profile"

@Composable
fun FlappyDucPhuApp(
    viewModel: FlappyViewModel = viewModel(),
) {
    val navController = rememberNavController()

    FlappyTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            NavHost(
                navController = navController,
                startDestination = ROUTE_HOME,
            ) {
                composable(ROUTE_HOME) {
                    HomeScreen(
                        onLaunchGame = {
                            viewModel.startRun()
                            navController.navigate(ROUTE_GAME)
                        },
                        onOpenProfile = {
                            navController.navigate(ROUTE_PROFILE)
                        },
                    )
                }
                composable(ROUTE_GAME) {
                    GameScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(ROUTE_PROFILE) {
                    ProfileSiteScreen(
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    onLaunchGame: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    Scaffold(
        containerColor = Color.Transparent,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF07162A), Color(0xFF0E2848), Color(0xFF09121E)),
                    ),
                )
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF102A4A)),
                    shape = RoundedCornerShape(30.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        FilterChip(
                            selected = true,
                            onClick = { },
                            label = { Text("Exercise 01") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                )
                            },
                        )
                        Text(
                            text = "Flappy Đức Phú AI",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "Build your own Flappy app, use your profile picture as the bird icon, add AI autoplay, and finally create a site with your CV information.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFFD6E7FF),
                        )
                        AsyncImage(
                            model = R.drawable.ducphu_profile,
                            contentDescription = "Huỳnh Lê Đức Phú",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(24.dp)),
                            contentScale = ContentScale.Crop,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Button(
                                onClick = onLaunchGame,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8EF2D0)),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = Color(0xFF082033),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Launch AI Run", color = Color(0xFF082033), fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(onClick = onOpenProfile) {
                                Icon(imageVector = Icons.Rounded.Info, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Open Site")
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatCard(
                        title = "Bird icon",
                        value = "CV photo",
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        title = "Mode",
                        value = "AI autoplay",
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        title = "Site",
                        value = "Included",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F8FC)),
        shape = RoundedCornerShape(22.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(text = title, color = Color(0xFF5B6C83), style = MaterialTheme.typography.labelMedium)
            Text(text = value, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GameScreen(
    viewModel: FlappyViewModel,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sprite = ImageBitmap.imageResource(id = R.drawable.ducphu_profile)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Flappy Đức Phú AI") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.resetRun(autoStart = true) }) {
                        Icon(imageVector = Icons.Rounded.Refresh, contentDescription = "Reset")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF0F6FF))
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricPill("Score", uiState.score.toString(), Modifier.weight(1f))
                MetricPill("Best", uiState.bestScore.toString(), Modifier.weight(1f))
                MetricPill("Mode", if (uiState.aiEnabled) "AI" else "Manual", Modifier.weight(1f))
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(9f / 16f)
                        .padding(12.dp),
                ) {
                    val modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFF9DE4FF))
                        .pointerInput(uiState.aiEnabled) {
                            detectTapGestures {
                                viewModel.manualBoost()
                            }
                        }

                    Canvas(modifier = modifier) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF7DD6FF), Color(0xFFDFF8FF)),
                            ),
                        )

                        drawCircle(
                            color = Color(0x30FFFFFF),
                            radius = size.minDimension * 0.18f,
                            center = Offset(size.width * 0.18f, size.height * 0.12f),
                        )

                        val worldScaleX = size.width / uiState.worldWidth
                        val worldScaleY = size.height / uiState.worldHeight
                        val groundTop = uiState.worldHeight - uiState.groundHeight

                        val hillPath = Path().apply {
                            moveTo(0f, groundTop * worldScaleY)
                            lineTo(size.width * 0.15f, size.height * 0.58f)
                            lineTo(size.width * 0.4f, size.height * 0.66f)
                            lineTo(size.width * 0.7f, size.height * 0.54f)
                            lineTo(size.width, groundTop * worldScaleY)
                            close()
                        }

                        drawPath(path = hillPath, color = Color(0xFF79C67B))
                        drawRect(
                            color = Color(0xFF6B4F31),
                            topLeft = Offset(0f, groundTop * worldScaleY),
                            size = Size(size.width, size.height - groundTop * worldScaleY),
                        )

                        uiState.pipes.forEach { pipe ->
                            val left = pipe.x * worldScaleX
                            val pipeWidth = PIPE_WIDTH * worldScaleX
                            val topHeight = pipe.gapTop * worldScaleY
                            val bottomTop = (pipe.gapTop + PIPE_GAP) * worldScaleY
                            val pipeColor = Brush.verticalGradient(
                                colors = listOf(Color(0xFF1B9F5F), Color(0xFF3DD38C)),
                            )

                            drawRoundRect(
                                brush = pipeColor,
                                topLeft = Offset(left, 0f),
                                size = Size(pipeWidth, topHeight),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f),
                            )
                            drawRoundRect(
                                brush = pipeColor,
                                topLeft = Offset(left, bottomTop),
                                size = Size(pipeWidth, size.height - bottomTop - (uiState.groundHeight * worldScaleY)),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f),
                            )
                        }

                        val birdSize = (BIRD_RADIUS * 2f * worldScaleX).roundToInt()
                        val birdLeft = ((BIRD_X - BIRD_RADIUS) * worldScaleX).roundToInt()
                        val birdTop = ((uiState.birdY - BIRD_RADIUS) * worldScaleY).roundToInt()

                        rotate(
                            degrees = uiState.birdRotation * 50f,
                            pivot = Offset(BIRD_X * worldScaleX, uiState.birdY * worldScaleY),
                        ) {
                            drawCircle(
                                color = Color.White,
                                radius = BIRD_RADIUS * worldScaleX + 8f,
                                center = Offset(BIRD_X * worldScaleX, uiState.birdY * worldScaleY),
                            )
                            drawImage(
                                image = sprite,
                                srcOffset = androidx.compose.ui.unit.IntOffset.Zero,
                                srcSize = androidx.compose.ui.unit.IntSize(sprite.width, sprite.height),
                                dstOffset = androidx.compose.ui.unit.IntOffset(birdLeft, birdTop),
                                dstSize = androidx.compose.ui.unit.IntSize(birdSize, birdSize),
                            )
                            drawOval(
                                color = Color(0xFFFFB347),
                                topLeft = Offset(
                                    x = (BIRD_X + BIRD_RADIUS - 8f) * worldScaleX,
                                    y = (uiState.birdY - 8f) * worldScaleY,
                                ),
                                size = Size(34f * worldScaleX, 24f * worldScaleY),
                            )
                        }

                        if (uiState.isCrashed) {
                            drawRect(color = Color(0x660B1220))
                        }
                    }

                    if (uiState.isCrashed) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color(0xCC08111E))
                                .padding(horizontal = 24.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "Run Interrupted",
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = uiState.status,
                                color = Color(0xFFD9E7FF),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0E2848)),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = uiState.status,
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "AI auto-play is enabled by default. You can switch to manual mode to compare behavior, but the main submission flow is the self-playing Đức Phú bird.",
                        color = Color(0xFFD4E6FF),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { viewModel.toggleAi() }) {
                            Icon(
                                imageVector = Icons.Rounded.SpaceDashboard,
                                contentDescription = null,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (uiState.aiEnabled) "Switch to manual" else "Enable AI")
                        }
                        Button(onClick = { viewModel.resetRun(autoStart = true) }) {
                            Text("Restart")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileSiteScreen(
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Profile Site") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        containerColor = Color(0xFFF6EFE6),
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(30.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1C3A32)),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        Text(
                            text = "Huỳnh Lê Đức Phú",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "MSSV 23521181",
                            color = Color(0xFF9AE5C4),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "I'm currently a UIT student",
                            color = Color(0xFFE7FFF4),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SiteFactCard(
                        title = "Identity",
                        value = "Huỳnh Lê Đức Phú",
                        modifier = Modifier.weight(1f),
                    )
                    SiteFactCard(
                        title = "School",
                        value = "UIT",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "About this screen",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "The slide asks to finally create a site and include the information from the CV exercise. This app keeps that requirement inside the Flappy project as a polished in-app site screen.",
                            color = Color(0xFF58646F),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SiteFactCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F1EA)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(text = title, color = Color(0xFF6A6A67), style = MaterialTheme.typography.labelMedium)
            Text(text = value, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun MetricPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(text = label, color = Color(0xFF70839C), style = MaterialTheme.typography.labelMedium)
            Text(text = value, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun FlappyTheme(
    content: @Composable () -> Unit,
) {
    val colors = androidx.compose.material3.lightColorScheme(
        primary = Color(0xFF0F6D6C),
        secondary = Color(0xFF7B5DFB),
        tertiary = Color(0xFFE39A55),
        background = Color(0xFFF0F6FF),
        surface = Color.White,
        onPrimary = Color.White,
        onSurface = Color(0xFF101A23),
    )

    MaterialTheme(
        colorScheme = colors,
        typography = MaterialTheme.typography,
        content = content,
    )
}
