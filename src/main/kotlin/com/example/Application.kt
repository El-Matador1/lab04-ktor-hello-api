package com.example

import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

@Serializable
data class Message(val id: Int, val text: String, val author: String)

@Serializable
data class CreateMessageRequest(val text: String, val author: String)

@Serializable
data class HealthResponse(val status: String)

@Serializable
data class ErrorResponse(val error: String)

class MessageStore {
    private val messages = mutableListOf(
        Message(1, "Hello, World!", "System"),
        Message(2, "Welcome to Ktor", "System")
    )
    private var nextId = 3

    fun findAll(): List<Message> = messages.toList()
    fun findById(id: Int): Message? = messages.find { it.id == id }
    fun create(request: CreateMessageRequest): Message {
        val message = Message(nextId++, request.text, request.author)
        messages.add(message)
        return message
    }
}

fun Application.module(store: MessageStore = MessageStore()) {
    install(ContentNegotiation) {
        json()
    }
    routing {
        get("/") {
            call.respondText("Hello, Ktor!")
        }
        get("/health") {
            call.respond(HealthResponse("UP"))
        }
        route("/api/messages") {
            get {
                call.respond(store.findAll())
            }
            get("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid ID"))
                    return@get
                }
                val message = store.findById(id)
                if (message == null) {
                    call.respond(HttpStatusCode.NotFound, ErrorResponse("Message not found"))
                } else {
                    call.respond(message)
                }
            }
            post {
                val request = call.receive<CreateMessageRequest>()
                val message = store.create(request)
                call.respond(HttpStatusCode.Created, message)
            }
        }
    }
}

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        module()
    }.start(wait = true)
}
