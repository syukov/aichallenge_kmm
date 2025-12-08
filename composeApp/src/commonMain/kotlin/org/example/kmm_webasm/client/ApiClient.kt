package org.example.kmm_webasm.client

import io.ktor.client.HttpClient
import org.example.kmm_webasm.SERVER_PORT
import org.example.kmm_webasm.client.ktor.ktorHttpClient
import org.example.kmm_webasm.client.ktor.ktorPostRequest
import org.example.kmm_webasm.server_api.messages.ServerApi

class ApiClient {
    private val ktorHttpClient: HttpClient = ktorHttpClient()
    private val baseUrl = "http://localhost:$SERVER_PORT"

    suspend fun sendMessage(
        request: ServerApi.Send.Request,
    ): Result<ServerApi.Send.Response> {
        return ktorPostRequest<ServerApi.Send.Request, ServerApi.Send.Response>(
            urlString = "$baseUrl/api/send",
            ktorHttpClient = ktorHttpClient,
            request = request,
        )
    }

    fun close() {
        ktorHttpClient.close()
    }
}