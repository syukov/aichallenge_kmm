package org.example.kmm_webasm.models

import kotlinx.serialization.Serializable

@Serializable
data class SystemPrompt(
    val text: String,
)

@Serializable
data class ChatMessage(
    val id: String,
    val role: MessageRole,
    val content: String,
    val timestamp: Long
)

@Serializable
enum class MessageRole {
    USER,
    ASSISTANT
}