package org.example.kmm_webasm.server_api.messages

import kotlinx.serialization.Serializable

@Serializable
data class ChatRequest(
    val message: String
)

@Serializable
data class ChatResponse(
    val response: String
)