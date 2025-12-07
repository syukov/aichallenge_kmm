package org.example.kmm_webasm.handler

import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.RoutingHandler
import org.example.kmm_webasm.client.ClaudeClient
import org.example.kmm_webasm.server_api.messages.ChatRequest
import org.example.kmm_webasm.server_api.messages.ChatResponse

class MessagesApiHandler(
    val claudeClient: ClaudeClient,
) {

    fun handleTest(): RoutingHandler = {
        try {
            val request = ChatRequest("Привет, что ты умеешь?")

            // Отправляем сообщение в Claude API
            val claudeResponse = claudeClient.messages(request.message)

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

            // Отправляем сообщение в Claude API
            val claudeResponse = claudeClient.messages(request.message)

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