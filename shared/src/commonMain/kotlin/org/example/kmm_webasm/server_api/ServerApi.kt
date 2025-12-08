package org.example.kmm_webasm.server_api

import kotlinx.serialization.Serializable

interface ServerApi {
    interface Send {
        @Serializable
        data class Request(
            val systemPrompt: SystemPrompt,
            val messages: List<ChatMessage>
        )

        @Serializable
        data class Response(
            val response: String,
        )
    }

    // MODELS: =====================================================================================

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
}