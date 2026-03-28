package com.huynhleducphu.speechtranslator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LanguageOption(
    val label: String,
    val speechLocale: String,
    val translateCode: String,
)

data class TranslatorUiState(
    val languages: List<LanguageOption>,
    val sourceLanguage: LanguageOption,
    val targetLanguage: LanguageOption,
    val transcript: String = "",
    val translatedText: String = "",
    val isListening: Boolean = false,
    val isTranslating: Boolean = false,
    val status: String = "Ready. Grant microphone access when prompted.",
    val providerLabel: String = "",
)

class TranslatorViewModel(
    private val repository: TranslationRepository,
) : ViewModel() {
    private val supportedLanguages = listOf(
        LanguageOption("English (US)", "en-US", "en"),
        LanguageOption("Vietnamese", "vi-VN", "vi"),
        LanguageOption("French", "fr-FR", "fr"),
        LanguageOption("Japanese", "ja-JP", "ja"),
        LanguageOption("Korean", "ko-KR", "ko"),
    )

    private val _uiState = MutableStateFlow(
        TranslatorUiState(
            languages = supportedLanguages,
            sourceLanguage = supportedLanguages.first(),
            targetLanguage = supportedLanguages[1],
        ),
    )
    val uiState: StateFlow<TranslatorUiState> = _uiState.asStateFlow()

    private var translationJob: Job? = null

    fun onSourceSelected(option: LanguageOption) {
        _uiState.update { it.copy(sourceLanguage = option, status = "Source language switched to ${option.label}.") }
        retranslateIfNeeded()
    }

    fun onTargetSelected(option: LanguageOption) {
        _uiState.update { it.copy(targetLanguage = option, status = "Target language switched to ${option.label}.") }
        retranslateIfNeeded()
    }

    fun onListeningStarted() {
        _uiState.update {
            it.copy(
                isListening = true,
                status = "Listening live in ${it.sourceLanguage.label}...",
            )
        }
    }

    fun onListeningStopped() {
        _uiState.update {
            it.copy(
                isListening = false,
                status = if (it.transcript.isBlank()) {
                    "Listening stopped."
                } else {
                    "Listening stopped. You can translate again or start a new recording."
                },
            )
        }
    }

    fun onRecognitionError(message: String) {
        _uiState.update {
            it.copy(
                isListening = false,
                status = message,
            )
        }
    }

    fun onTranscriptChanged(
        text: String,
        isFinal: Boolean,
    ) {
        _uiState.update {
            it.copy(
                transcript = text,
                status = if (isFinal) {
                    "Captured transcript. Translating now..."
                } else {
                    "Receiving speech in real time..."
                },
            )
        }

        queueTranslation(
            text = text,
            immediate = isFinal,
        )
    }

    fun clearAll() {
        translationJob?.cancel()
        _uiState.update {
            it.copy(
                transcript = "",
                translatedText = "",
                isListening = false,
                isTranslating = false,
                providerLabel = "",
                status = "Cleared. Ready for the next recording.",
            )
        }
    }

    private fun retranslateIfNeeded() {
        val transcript = _uiState.value.transcript
        if (transcript.isNotBlank()) {
            queueTranslation(transcript, immediate = true)
        }
    }

    private fun queueTranslation(
        text: String,
        immediate: Boolean,
    ) {
        translationJob?.cancel()

        if (text.isBlank()) {
            _uiState.update {
                it.copy(
                    translatedText = "",
                    providerLabel = "",
                    isTranslating = false,
                )
            }
            return
        }

        translationJob = viewModelScope.launch {
            if (!immediate) {
                delay(350L)
            }

            translate(text)
        }
    }

    private suspend fun translate(text: String) {
        val snapshot = _uiState.value
        _uiState.update {
            it.copy(
                isTranslating = true,
                status = "Translating from ${snapshot.sourceLanguage.label} to ${snapshot.targetLanguage.label}...",
            )
        }

        runCatching {
            repository.translate(
                text = text,
                source = snapshot.sourceLanguage.translateCode,
                target = snapshot.targetLanguage.translateCode,
            )
        }.onSuccess { result ->
            _uiState.update {
                it.copy(
                    translatedText = result.translatedText,
                    providerLabel = result.provider,
                    isTranslating = false,
                    status = "Translation completed via ${result.provider}.",
                )
            }
        }.onFailure { error ->
            _uiState.update {
                it.copy(
                    isTranslating = false,
                    status = error.message ?: "Translation failed unexpectedly.",
                )
            }
        }
    }

    companion object {
        fun factory(
            repository: TranslationRepository = TranslationRepository.create(),
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                TranslatorViewModel(repository)
            }
        }
    }
}
