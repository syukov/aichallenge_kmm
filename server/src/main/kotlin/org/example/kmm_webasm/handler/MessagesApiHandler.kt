package org.example.kmm_webasm.handler

import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.RoutingHandler
import org.example.kmm_webasm.client.ClaudeClient
import org.example.kmm_webasm.models.ChatMessage
import org.example.kmm_webasm.models.MessageRole
import org.example.kmm_webasm.server_api.messages.ChatRequest
import org.example.kmm_webasm.server_api.messages.ChatResponse

class MessagesApiHandler(
    val claudeClient: ClaudeClient,
) {

    fun handleTest(): RoutingHandler = {
        try {
            val testMessage = ChatMessage(
                id = "test-1",
                role = MessageRole.USER,
                content = "Привет, что ты умеешь?",
                timestamp = System.currentTimeMillis()
            )
            val request = ChatRequest(messages = listOf(testMessage))

            // Отправляем сообщение в Claude API
            val claudeResponse = claudeClient.messages(request.messages)

            val response = ChatResponse(
                response = claudeResponse
            )

            call.respond(response)
        } catch (e: Exception) {
            call.respond(
                status = HttpStatusCode.Companion.InternalServerError,
                message = ChatResponse(response = "Error: ${e.message}")
            )
        }
    }

    fun handle(): RoutingHandler = {
        try {
            val request = call.receive<ChatRequest>()

            // Отправляем всю историю сообщений в Claude API
            val claudeResponse = claudeClient.messages(request.messages)

            val response = ChatResponse(
                response = claudeResponse
            )

            call.respond(response)
        } catch (e: Exception) {
            call.respond(
                status = HttpStatusCode.Companion.InternalServerError,
                message = ChatResponse(response = "Error: ${e.message}")
            )
        }
    }
}