package com.huynhleducphu.vnsentiment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SentimentUiState(
    val sentence: String = "",
    val huggingFaceToken: String = "",
    val result: SentimentResult? = null,
    val isLoading: Boolean = false,
    val status: String = "Enter a Vietnamese sentence to analyze sentiment.",
)

class SentimentViewModel(
    private val repository: SentimentRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SentimentUiState())
    val uiState: StateFlow<SentimentUiState> = _uiState.asStateFlow()

    fun onSentenceChanged(value: String) {
        _uiState.update { it.copy(sentence = value) }
    }

    fun onTokenChanged(value: String) {
        _uiState.update { it.copy(huggingFaceToken = value) }
    }

    fun clear() {
        _uiState.value = SentimentUiState()
    }

    fun analyze() {
        val sentence = _uiState.value.sentence.trim()
        if (sentence.isBlank()) {
            _uiState.update { it.copy(status = "Please enter a sentence before analyzing.") }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    status = "Running Vietnamese sentiment analysis...",
                )
            }

            runCatching {
                repository.analyze(
                    sentence = sentence,
                    token = _uiState.value.huggingFaceToken.trim(),
                )
            }.onSuccess { result ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        result = result,
                        status = "Analysis finished via ${result.provider}.",
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        status = error.message ?: "Analysis failed unexpectedly.",
                    )
                }
            }
        }
    }

    companion object {
        fun factory(
            repository: SentimentRepository = SentimentRepository.create(),
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SentimentViewModel(repository)
            }
        }
    }
}
