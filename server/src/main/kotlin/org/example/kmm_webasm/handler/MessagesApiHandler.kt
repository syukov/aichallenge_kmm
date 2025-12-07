package org.example.kmm_webasm.handler

import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.RoutingHandler
import org.example.kmm_webasm.client.ClaudeClient
import org.example.kmm_webasm.client.ClaudeRequest
import org.example.kmm_webasm.client.ClaudeRequest.SystemMessage
import org.example.kmm_webasm.models.MessageRole
import org.example.kmm_webasm.server_api.messages.ServerApi

class MessagesApiHandler(
    val claudeClient: ClaudeClient,
) {

    fun handle(): RoutingHandler = {
        try {
            val serverApiRequest = call.receive<ServerApi.Send.Request>()

            val systemMessages = listOf(
                SystemMessage(
                    type = "text",
                    text = serverApiRequest.systemPrompt.text
                )
            ).filter { it.text.isNotBlank() }

            val messages = serverApiRequest.messages.map { chatMessage ->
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
                system = systemMessages,
                messages = messages,
                maxTokens = 1024
            )

            // Отправляем всю историю сообщений в Claude API
            val claudeResponse = claudeClient.messages(request)

            val response = ServerApi.Send.Response(
                response = claudeResponse,
            )

            call.respond(response)
        } catch (e: Exception) {
            call.respond(
                status = HttpStatusCode.InternalServerError,
                message = ServerApi.Send.Response(
                    response = "Error: ${e.message}",
                )
            )
        }
    }
}