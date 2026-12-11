package Routing

// imports

import database.Users
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.v1.core.*
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.selectAll
import io.ktor.http.*
import Routing.LoginSessions

fun Route.profileRoutes() {

    // deals with get requests to /profile

    get("/profile") {

    // Retrieve sessionId from cookie

    val sessionId = call.request.cookies["session"]

    val identity = LoginSessions.identityFor(sessionId)

    if (identity == null) {
        call.respond(HttpStatusCode.Unauthorized)
        return@get
    }

    val currentUsername = identity.username
    //println("Logged in user: $currentUsername")

    val user = transaction {

        Users.selectAll()
            .where { Users.username eq currentUsername }
            .singleOrNull()
    }

    if (user != null) {

        call.respond(
            mapOf(
                "username" to user[Users.username],
                "email" to user[Users.email],
                "role" to user[Users.role]
            )
        )

    } else {

        call.respond(
            mapOf("error" to "User not found")
        )
    }
    }

}