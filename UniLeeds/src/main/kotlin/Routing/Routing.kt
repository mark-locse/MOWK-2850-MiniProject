package com.example

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import com.example.routes.profileRoutes
import io.ktor.http.*
import io.ktor.server.http.content.*

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("Hello, World!")
        }

        get("/json/kotlinx-serialization") {
            call.respond(mapOf("hello" to "world"))
        }
        profileRoutes()

        // Runs timetableRoutes in TimetableRoutes.kt
        timetableRoutes()

        // Serves the frontend through ktor
        staticResources("/", "static")
    }
}
