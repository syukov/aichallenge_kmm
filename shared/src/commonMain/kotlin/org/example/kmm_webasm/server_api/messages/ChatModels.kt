package org.example.kmm_webasm.server_api.messages

import kotlinx.serialization.Serializable
import org.example.kmm_webasm.models.ChatMessage

@Serializable
data class ChatRequest(
    val messages: List<ChatMessage>
)

@Serializable
data class ChatResponse(
    val response: String
)