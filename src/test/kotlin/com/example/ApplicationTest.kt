package com.example

import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.*

class ApplicationTest {

    @Test
    fun testRoot() = testApplication {
        application { module() }
        val response = client.get("/")
        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("Hello, Ktor!", response.bodyAsText())
    }

    @Test
    fun testHealth() = testApplication {
        application { module() }
        val response = client.get("/health")
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("UP"))
    }

    @Test
    fun testMessagesCrud() = testApplication {
        application { module() }

        val listResponse = client.get("/api/messages")
        assertEquals(HttpStatusCode.OK, listResponse.status)
        assertTrue(listResponse.bodyAsText().contains("Hello, World!"))

        val singleResponse = client.get("/api/messages/1")
        assertEquals(HttpStatusCode.OK, singleResponse.status)
        assertTrue(singleResponse.bodyAsText().contains("System"))

        val createResponse = client.post("/api/messages") {
            contentType(ContentType.Application.Json)
            setBody("""{"text":"New message","author":"Alice"}""")
        }
        assertEquals(HttpStatusCode.Created, createResponse.status)
        assertTrue(createResponse.bodyAsText().contains("Alice"))

        val invalidId = client.get("/api/messages/abc")
        assertEquals(HttpStatusCode.BadRequest, invalidId.status)

        val missing = client.get("/api/messages/999")
        assertEquals(HttpStatusCode.NotFound, missing.status)
    }
}
