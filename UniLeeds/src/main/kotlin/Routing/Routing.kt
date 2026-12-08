package Routing

import Routing.timetableRoutes
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.http.content.*

fun Application.configureRouting() {
    routing {
        //Runs respective routes for each page
        get("/") {
            call.respondRedirect("/login.html")
        }

        loginRoutes()
        timetableRoutes()
        profileRoutes()

        get("/json/kotlinx-serialization") {
            call.respond(mapOf("hello" to "world"))
        }

        // Serves the frontend through ktor
        staticResources("/", "static")
    }
}
