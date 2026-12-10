package com.example

import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.forms.submitForm
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.Parameters
import io.ktor.server.testing.testApplication
import kotlin.test.*

class ServerTest {

    @Test
    fun `test root endpoint`() = testApplication {
        // loads default configuration
        configure()
        // verify server root returns 200
        assertEquals(HttpStatusCode.OK, client.get("/").status)
    }

    @Test
    fun `valid login redirects and sets an HTTP-only session cookie`() = testApplication {
        configure()

        val response = client.submitForm(
            url = "/login",
            formParameters = Parameters.build {
                append("username", "admin")
                append("password", "password123")
            }
        )

        assertEquals(HttpStatusCode.Found, response.status)
        assertEquals("/", response.headers[HttpHeaders.Location])
        val cookie = assertNotNull(response.headers[HttpHeaders.SetCookie])
        assertTrue(cookie.contains("session="))
        assertTrue(cookie.contains("HttpOnly"))
        assertTrue(cookie.contains("SameSite=Lax"))
    }

    @Test
    fun `invalid login is rejected without a session cookie`() = testApplication {
        configure()

        val response = client.submitForm(
            url = "/login",
            formParameters = Parameters.build {
                append("username", "admin")
                append("password", "wrong-password")
            }
        )

        assertEquals(HttpStatusCode.Unauthorized, response.status)
        assertNull(response.headers[HttpHeaders.SetCookie])
    }

    @Test
    fun `invalid session cookie is rejected and cleared`() = testApplication {
        configure()

        val response = client.get("/api/session") {
            header(HttpHeaders.Cookie, "session=fabricated-token")
        }

        assertEquals(HttpStatusCode.Unauthorized, response.status)
        assertTrue(assertNotNull(response.headers[HttpHeaders.SetCookie]).contains("Max-Age=0"))
    }

    @Test
    fun `logout invalidates the server session and clears the cookie`() = testApplication {
        configure()

        val loginResponse = client.submitForm(
            url = "/login",
            formParameters = Parameters.build {
                append("username", "admin")
                append("password", "password123")
            }
        )
        val sessionId = assertNotNull(loginResponse.headers[HttpHeaders.SetCookie])
            .substringAfter("session=")
            .substringBefore(';')

        val validSessionResponse = client.get("/api/session") {
            header(HttpHeaders.Cookie, "session=$sessionId")
        }
        val logoutResponse = client.post("/logout") {
            header(HttpHeaders.Cookie, "session=$sessionId")
        }
        val validationResponse = client.get("/api/session") {
            header(HttpHeaders.Cookie, "session=$sessionId")
        }

        assertEquals(HttpStatusCode.OK, validSessionResponse.status)
        assertTrue(validSessionResponse.bodyAsText().contains("\"username\":\"admin\""))
        assertEquals(HttpStatusCode.NoContent, logoutResponse.status)
        assertTrue(assertNotNull(logoutResponse.headers[HttpHeaders.SetCookie]).contains("Max-Age=0"))
        assertEquals(HttpStatusCode.Unauthorized, validationResponse.status)
    }

}
