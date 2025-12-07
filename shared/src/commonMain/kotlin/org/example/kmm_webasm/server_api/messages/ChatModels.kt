package org.example.kmm_webasm.server_api.messages

import kotlinx.serialization.Serializable
import org.example.kmm_webasm.models.ChatMessage
import org.example.kmm_webasm.models.SystemPrompt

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
}


