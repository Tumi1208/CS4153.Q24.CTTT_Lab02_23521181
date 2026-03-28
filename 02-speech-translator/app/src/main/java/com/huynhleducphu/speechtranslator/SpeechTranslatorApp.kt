package com.huynhleducphu.speechtranslator

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage

private const val ROUTE_TRANSLATOR = "translator"
private const val ROUTE_GUIDE = "guide"

@Composable
fun SpeechTranslatorApp() {
    val navController = rememberNavController()
    val viewModel: TranslatorViewModel = viewModel(factory = TranslatorViewModel.factory())

    SpeechTranslatorTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            NavHost(
                navController = navController,
                startDestination = ROUTE_TRANSLATOR,
            ) {
                composable(ROUTE_TRANSLATOR) {
                    TranslatorScreen(
                        viewModel = viewModel,
                        onOpenGuide = { navController.navigate(ROUTE_GUIDE) },
                    )
                }
                composable(ROUTE_GUIDE) {
                    GuideScreen(
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TranslatorScreen(
    viewModel: TranslatorViewModel,
    onOpenGuide: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var speechRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }
    var listenerAttached by remember { mutableStateOf(false) }
    val currentState by rememberUpdatedState(uiState)

    fun buildIntent(locale: String): Intent =
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }

    fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            viewModel.onRecognitionError("Speech recognition is unavailable on this device.")
            return
        }

        if (speechRecognizer == null) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
        }

        if (!listenerAttached) {
            speechRecognizer?.setRecognitionListener(
                translatorRecognitionListener(
                    onListeningStarted = { viewModel.onListeningStarted() },
                    onTranscript = { text, isFinal ->
                        viewModel.onTranscriptChanged(text, isFinal)
                    },
                    onListeningStopped = { viewModel.onListeningStopped() },
                    onError = { viewModel.onRecognitionError(it) },
                ),
            )
            listenerAttached = true
        }

        speechRecognizer?.cancel()
        speechRecognizer?.startListening(buildIntent(currentState.sourceLanguage.speechLocale))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            startListening()
        } else {
            viewModel.onRecognitionError("Microphone permission was denied.")
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            speechRecognizer?.destroy()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Speech Translator") },
                actions = {
                    IconButton(onClick = onOpenGuide) {
                        Icon(imageVector = Icons.Rounded.Info, contentDescription = "Guide")
                    }
                },
            )
        },
        containerColor = Color.Transparent,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFF8FBFF), Color(0xFFE9F1F8)),
                    ),
                )
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F8C8D)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        AsyncImage(
                            model = R.drawable.ducphu_profile,
                            contentDescription = "Huỳnh Lê Đức Phú",
                            modifier = Modifier
                                .height(88.dp)
                                .width(88.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Live speech to text",
                                color = Color.White,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "Microphone permission, realtime transcript, translation API and language selector are all wired into this native Android app.",
                                color = Color(0xFFE8FFFF),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = uiState.status,
                            fontWeight = FontWeight.Bold,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = {
                                    if (ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO,
                                        ) == PackageManager.PERMISSION_GRANTED
                                    ) {
                                        startListening()
                                    } else {
                                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F8C8D)),
                            ) {
                                Icon(imageVector = Icons.Rounded.Mic, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Start")
                            }
                            OutlinedButton(
                                onClick = {
                                    speechRecognizer?.stopListening()
                                    viewModel.onListeningStopped()
                                },
                            ) {
                                Icon(imageVector = Icons.Rounded.StopCircle, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Stop")
                            }
                            OutlinedButton(onClick = { viewModel.clearAll() }) {
                                Text("Clear")
                            }
                        }

                        LanguagePicker(
                            title = "Speech language",
                            options = uiState.languages,
                            selected = uiState.sourceLanguage,
                            onSelected = viewModel::onSourceSelected,
                        )
                        LanguagePicker(
                            title = "Translate to",
                            options = uiState.languages,
                            selected = uiState.targetLanguage,
                            onSelected = viewModel::onTargetSelected,
                        )
                    }
                }
            }

            item {
                OutputCard(
                    title = "Original text",
                    body = uiState.transcript.ifBlank { "Start recording to see live transcription here." },
                    accent = Color(0xFF0F8C8D),
                )
            }

            item {
                OutputCard(
                    title = "Translated text",
                    body = if (uiState.isTranslating) {
                        "Translating..."
                    } else {
                        uiState.translatedText.ifBlank { "Translation output will appear here after speech is captured." }
                    },
                    caption = if (uiState.providerLabel.isBlank()) null else "Provider: ${uiState.providerLabel}",
                    accent = Color(0xFFF59C67),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LanguagePicker(
    title: String,
    options: List<LanguageOption>,
    selected: LanguageOption,
    onSelected: (LanguageOption) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
    ) {
        OutlinedTextField(
            value = selected.label,
            onValueChange = { },
            readOnly = true,
            label = { Text(title) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label) },
                    onClick = {
                        expanded = false
                        onSelected(option)
                    },
                )
            }
        }
    }
}

@Composable
private fun OutputCard(
    title: String,
    body: String,
    accent: Color,
    caption: String? = null,
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f))
                        .padding(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = accent,
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Text(text = body, style = MaterialTheme.typography.bodyLarge)
            if (caption != null) {
                Text(text = caption, color = Color(0xFF667789), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GuideScreen(
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Guide") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        containerColor = Color(0xFFF3F7FB),
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                GuideCard(
                    title = "Permissions",
                    body = "This app requests RECORD_AUDIO at runtime before starting the speech recognizer.",
                )
            }
            item {
                GuideCard(
                    title = "Speech recognition",
                    body = "It uses Android's native SpeechRecognizer with partial results enabled for a realtime feel during recording.",
                )
            }
            item {
                GuideCard(
                    title = "Translation API",
                    body = "Retrofit first calls LibreTranslate, then falls back to MyMemory if the default provider does not respond.",
                )
            }
        }
    }
}

@Composable
private fun GuideCard(
    title: String,
    body: String,
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun translatorRecognitionListener(
    onListeningStarted: () -> Unit,
    onTranscript: (String, Boolean) -> Unit,
    onListeningStopped: () -> Unit,
    onError: (String) -> Unit,
): RecognitionListener = object : RecognitionListener {
    override fun onReadyForSpeech(params: Bundle?) {
        onListeningStarted()
    }

    override fun onBeginningOfSpeech() = Unit

    override fun onRmsChanged(rmsdB: Float) = Unit

    override fun onBufferReceived(buffer: ByteArray?) = Unit

    override fun onEndOfSpeech() = Unit

    override fun onError(error: Int) {
        onListeningStopped()
        onError(errorMessageForCode(error))
    }

    override fun onResults(results: Bundle?) {
        val text = results
            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            ?.firstOrNull()
            .orEmpty()

        if (text.isNotBlank()) {
            onTranscript(text, true)
        }
        onListeningStopped()
    }

    override fun onPartialResults(partialResults: Bundle?) {
        val text = partialResults
            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            ?.firstOrNull()
            .orEmpty()

        if (text.isNotBlank()) {
            onTranscript(text, false)
        }
    }

    override fun onEvent(eventType: Int, params: Bundle?) = Unit
}

private fun errorMessageForCode(error: Int): String =
    when (error) {
        SpeechRecognizer.ERROR_AUDIO -> "Audio recording issue detected."
        SpeechRecognizer.ERROR_CLIENT -> "Speech recognizer client failed."
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is missing."
        SpeechRecognizer.ERROR_NETWORK,
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
        -> "Network problem while recognizing speech."
        SpeechRecognizer.ERROR_NO_MATCH -> "No speech could be recognized from the audio."
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech recognizer is busy. Try again in a moment."
        SpeechRecognizer.ERROR_SERVER -> "Speech server failed."
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech was detected before timeout."
        else -> "Speech recognition failed with code $error."
    }

@Composable
private fun SpeechTranslatorTheme(
    content: @Composable () -> Unit,
) {
    val colors = androidx.compose.material3.lightColorScheme(
        primary = Color(0xFF0F8C8D),
        secondary = Color(0xFFF59C67),
        tertiary = Color(0xFF234D6E),
        background = Color(0xFFF3F7FB),
        surface = Color.White,
        onPrimary = Color.White,
        onSurface = Color(0xFF12263B),
    )

    MaterialTheme(
        colorScheme = colors,
        typography = MaterialTheme.typography,
        content = content,
    )
}
