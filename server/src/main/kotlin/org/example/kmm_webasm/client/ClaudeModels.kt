package org.example.kmm_webasm.client

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ClaudeRequest(
    val model: String,
    val system: List<SystemMessage>,
    val messages: List<Message>,
    val temperature: Float?,
    @SerialName("max_tokens")
    val maxTokens: Int
) {
    @Serializable
    data class SystemMessage(
        val type: String,
        val text: String
    )

    @Serializable
    data class Message(
        val role: String,
        val content: String
    )
}


@Serializable
data class ClaudeResponse(
    val id: String,
    val type: String,
    val role: String,
    val content: List<ContentBlock>,
    val model: String,
    @SerialName("stop_reason")
    val stopReason: String? = null
) {
    @Serializable
    data class ContentBlock(
        val type: String,
        val text: String
    )
}

