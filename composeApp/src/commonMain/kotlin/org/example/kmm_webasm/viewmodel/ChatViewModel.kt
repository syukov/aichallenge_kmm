package org.example.kmm_webasm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.example.kmm_webasm.client.ApiClient
import org.example.kmm_webasm.models.ChatMessage
import org.example.kmm_webasm.models.MessageRole
import org.example.kmm_webasm.models.SystemPrompt
import org.example.kmm_webasm.server_api.messages.ServerApi
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

data class ChatScreenState(
    val systemPrompt: SystemPrompt = SystemPrompt(""),
    val messages: List<ChatMessage> = emptyList(),
    val currentInput: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

class ChatViewModel : ViewModel() {

    private val apiClient = ApiClient()

    private val _state = MutableStateFlow(ChatScreenState())
    val state: StateFlow<ChatScreenState> = _state.asStateFlow()

    fun onSystemPromptChange(text: String) {
        _state.update { it.copy(systemPrompt = SystemPrompt(text)) }
    }

    fun onMessageChange(text: String) {
        _state.update { it.copy(currentInput = text) }
    }

    fun sendMessage() {
        val messageText = _state.value.currentInput.trim()
        if (messageText.isEmpty() || _state.value.isLoading) {
            return
        }

        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoading = true, error = null) }

                // Добавляем сообщение пользователя
                val userMessage = ChatMessage(
                    id = generateMessageId(),
                    role = MessageRole.USER,
                    content = messageText,
                    timestamp = getCurrentTimestamp()
                )
                _state.update {
                    it.copy(
                        messages = it.messages + userMessage,
                        currentInput = ""
                    )
                }

                val request = _state.value.let {
                    ServerApi.Send.Request(
                        systemPrompt = it.systemPrompt,
                        messages = it.messages,
                    )
                }

                // Отправляем запрос к API с полной историей сообщений
                val result = apiClient.sendMessage(request)

                result.fold(
                    onSuccess = { response ->
                        // Добавляем ответ ассистента
                        val assistantMessage = ChatMessage(
                            id = generateMessageId(),
                            role = MessageRole.ASSISTANT,
                            content = response.response,
                            timestamp = getCurrentTimestamp()
                        )
                        _state.update {
                            it.copy(messages = it.messages + assistantMessage)
                        }
                    },
                    onFailure = { exception ->
                        println("ERROR: Failed to send message to API: ${exception.message}")
                        exception.printStackTrace()
                        _state.update {
                            it.copy(
                                error = exception.message
                                    ?: "Произошла ошибка при отправке сообщения"
                            )
                        }
                    }
                )
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    private fun generateMessageId(): String {
        return "${getCurrentTimestamp()}-${(0..999).random()}"
    }

    @OptIn(ExperimentalTime::class)
    private fun getCurrentTimestamp(): Long {
        return Clock.System.now().toEpochMilliseconds()
    }

    override fun onCleared() {
        super.onCleared()
        apiClient.close()
    }
}