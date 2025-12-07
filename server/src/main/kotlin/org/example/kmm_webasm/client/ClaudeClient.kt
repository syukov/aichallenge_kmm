package org.example.kmm_webasm.client

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.example.kmm_webasm.models.ChatMessage
import org.example.kmm_webasm.models.MessageRole

class ClaudeClient(private val apiKey: String) {
    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = true
            })
        }
        install(Logging) {
            level = LogLevel.BODY
        }
    }

    suspend fun messages(chatHistory: List<ChatMessage>): String {
        // Преобразуем ChatMessage в формат Claude API
        val claudeMessages = chatHistory.map { chatMessage ->
            ClaudeRequest.Message(
                role = when (chatMessage.role) {
                    MessageRole.USER -> "user"
                    MessageRole.ASSISTANT -> "assistant"
                },
                content = chatMessage.content
            )
        }

        val request = ClaudeRequest(
            model = "claude-3-haiku-20240307",
            messages = claudeMessages,
            maxTokens = 1024
        )

        try {
            val httpResponse = client.post("https://api.anthropic.com/v1/messages") {
                header("x-api-key", apiKey)
                header("anthropic-version", "2023-06-01")
                contentType(ContentType.Application.Json)
                setBody(request)
            }

            if (!httpResponse.status.isSuccess()) {
                val errorBody = httpResponse.body<String>()
                throw Exception("Claude API error (${httpResponse.status.value}): $errorBody")
            }

            val response: ClaudeResponse = httpResponse.body()
            return response.content.firstOrNull()?.text ?: "No response from Claude"
        } catch (e: Exception) {
            throw Exception("Failed to communicate with Claude API: ${e.message}", e)
        }
    }

    fun close() {
        client.close()
    }
}