package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.AiIslamicAssistantRepository
import com.example.data.repository.AiStreamChunk
import com.example.data.repository.SpeechSegment
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "AiAssistantViewModel"

data class AssistantMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val arabicDuaText: String? = null,
    val replyLanguage: String = "en",
    val sourceLabel: String = ""
)

sealed interface AssistantUiState {
    data object Idle : AssistantUiState
    data object Listening : AssistantUiState
    data object Loading : AssistantUiState
    data class Streaming(val partialText: String) : AssistantUiState
    data object Speaking : AssistantUiState
    data class Error(val message: String) : AssistantUiState
}

class AiAssistantViewModel(
    private val repository: AiIslamicAssistantRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AssistantUiState>(AssistantUiState.Idle)
    val uiState: StateFlow<AssistantUiState> = _uiState.asStateFlow()

    private val _messages = MutableStateFlow<List<AssistantMessage>>(emptyList())
    val messages: StateFlow<List<AssistantMessage>> = _messages.asStateFlow()

    private val _recognizedSpeechPreview = MutableStateFlow("")
    val recognizedSpeechPreview: StateFlow<String> = _recognizedSpeechPreview.asStateFlow()

    private val _speakRepliesAutomatically = MutableStateFlow(true)
    val speakRepliesAutomatically: StateFlow<Boolean> = _speakRepliesAutomatically.asStateFlow()

    private val conversationHistory = mutableListOf<Content>()

    fun toggleAutoSpeak() {
        _speakRepliesAutomatically.value = !_speakRepliesAutomatically.value
    }

    fun onListeningStarted() {
        _recognizedSpeechPreview.value = ""
        _uiState.value = AssistantUiState.Listening
    }

    fun onPartialSpeechResult(partial: String) {
        _recognizedSpeechPreview.value = partial
    }

    fun onSpeechError(message: String) {
        _uiState.value = AssistantUiState.Error(message)
    }

    fun onSpeechEndedWithoutResult() {
        if (_uiState.value is AssistantUiState.Listening) {
            _uiState.value = AssistantUiState.Idle
        }
    }

    fun onSpeakingStarted() {
        _uiState.value = AssistantUiState.Speaking
    }

    fun onSpeakingFinished() {
        if (_uiState.value is AssistantUiState.Speaking) {
            _uiState.value = AssistantUiState.Idle
        }
    }

    fun clearConversation() {
        conversationHistory.clear()
        _messages.value = emptyList()
        _recognizedSpeechPreview.value = ""
        _uiState.value = AssistantUiState.Idle
    }

    fun buildSpeechSegmentsForMessage(message: AssistantMessage): List<SpeechSegment> {
        return AiIslamicAssistantRepository.buildSpeechSegments(
            replyText = message.text,
            arabicDua = message.arabicDuaText,
            replyLanguage = message.replyLanguage
        )
    }

    fun askQuestion(
        question: String,
        onSpeakSegments: (List<SpeechSegment>) -> Unit
    ) {
        val trimmed = question.trim()
        if (trimmed.isEmpty()) return

        _recognizedSpeechPreview.value = trimmed
        val userLang = AiIslamicAssistantRepository.detectQueryLanguage(trimmed)
        val userMsg = AssistantMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = trimmed,
            replyLanguage = userLang
        )
        _messages.value = _messages.value + userMsg
        _uiState.value = AssistantUiState.Loading

        viewModelScope.launch {
            try {
                var finalAnswer = ""
                var sourceLabel = ""
                var arabicDua: String? = null
                var replyLang = userLang

                repository.askAssistantStream(trimmed, conversationHistory.toList()).collect { chunk ->
                    when (chunk) {
                        is AiStreamChunk.Delta -> {
                            sourceLabel = chunk.dataSourceLabel
                            _uiState.value = AssistantUiState.Streaming(chunk.accumulatedText)
                        }
                        is AiStreamChunk.Completed -> {
                            finalAnswer = chunk.finalText
                            sourceLabel = chunk.dataSourceLabel
                            arabicDua = chunk.arabicDuaText
                            replyLang = chunk.replyLanguage
                        }
                    }
                }

                if (finalAnswer.isNotBlank()) {
                    conversationHistory.add(content("user") { text(trimmed) })
                    conversationHistory.add(content("model") { text(finalAnswer) })
                    if (conversationHistory.size > 16) {
                        conversationHistory.removeAt(0)
                        conversationHistory.removeAt(0)
                    }

                    val aiMsg = AssistantMessage(
                        id = "a_${System.currentTimeMillis()}",
                        isUser = false,
                        text = finalAnswer,
                        arabicDuaText = arabicDua,
                        replyLanguage = replyLang,
                        sourceLabel = sourceLabel
                    )
                    _messages.value = _messages.value + aiMsg
                    _uiState.value = AssistantUiState.Idle

                    if (_speakRepliesAutomatically.value) {
                        val segments = buildSpeechSegmentsForMessage(aiMsg)
                        onSpeakSegments(segments)
                    }
                } else {
                    _uiState.value = AssistantUiState.Error("Assistant returned an empty response.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Assistant timed out", e)
                _uiState.value = AssistantUiState.Error("Request timed out. Please check your connection and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Assistant failed", e)
                _uiState.value = AssistantUiState.Error(e.localizedMessage ?: "Failed to reach AI Assistant.")
            }
        }
    }
}
