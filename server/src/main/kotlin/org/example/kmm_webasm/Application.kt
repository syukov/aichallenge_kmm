package org.example.kmm_webasm

import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import org.example.kmm_webasm.client.ClaudeClient
import org.example.kmm_webasm.handler.MessagesApiHandler

fun main() {
    val apiKey = System.getenv("ANTHROPIC_API_KEY")
        ?: throw IllegalStateException("ANTHROPIC_API_KEY environment variable is not set")

    embeddedServer(
        factory = Netty,
        port = SERVER_PORT,
        host = "0.0.0.0",
        module = { configureServer(apiKey) },
    ).start(wait = true)
}

fun Application.configureServer(apiKey: String) {

    // Настройка CORS
    install(CORS) {
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Get)
        allowHeader(HttpHeaders.ContentType)
        anyHost()
    }

    // Настройка JSON сериализации
    install(ContentNegotiation) {
        json()
    }

    val claudeClient = ClaudeClient(apiKey)
    val messagesApiHandler = MessagesApiHandler(claudeClient)

    routing {
        get("/") { call.respondText("Ktor: ${Greeting().greet()}") }
        get("/testapi", messagesApiHandler.handleTest())

        post("/api/messages", messagesApiHandler.handle())
    }
}
