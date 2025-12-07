package org.example.kmm_webasm.api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.js.Js
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.example.kmm_webasm.SERVER_PORT
import org.example.kmm_webasm.server_api.messages.ServerApi

class ApiClient {
    private val client = HttpClient(Js) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = true
            })
        }
    }

    private val baseUrl = "http://localhost:$SERVER_PORT"

    suspend fun sendMessage(
        request: ServerApi.Send.Request,
    ): Result<ServerApi.Send.Response> {
        return try {
            val httpResponse = client.post("$baseUrl/api/send") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }

            if (!httpResponse.status.isSuccess()) {
                val errorBody = httpResponse.body<String>()
                Result.failure(
                    Exception("Server error (${httpResponse.status.value}): $errorBody")
                )
            } else {
                val response: ServerApi.Send.Response = httpResponse.body()
                Result.success(response)
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Failed to send message: ${e.message}", e)
            )
        }
    }

    fun close() {
        client.close()
    }
}