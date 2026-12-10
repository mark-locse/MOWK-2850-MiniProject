package Routing

import database.*
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

fun Route.loginRoutes() {
    get("/api/session") {
        val sessionId = call.request.cookies["session"]
        val identity = LoginSessions.identityFor(sessionId)
        if (identity == null) {
            call.response.cookies.append(
                name = "session",
                value = "",
                maxAge = 0,
                path = "/",
                httpOnly = true,
                secure = call.request.local.scheme == "https",
                extensions = mapOf("SameSite" to "Lax")
            )
            call.respond(HttpStatusCode.Unauthorized)
            return@get
        }

        call.respond(mapOf("username" to identity.username))
    }

    post("/logout") {
        LoginSessions.invalidate(call.request.cookies["session"])
        call.response.cookies.append(
            name = "session",
            value = "",
            maxAge = 0,
            path = "/",
            httpOnly = true,
            secure = call.request.local.scheme == "https",
            extensions = mapOf("SameSite" to "Lax")
        )
        call.respond(HttpStatusCode.NoContent)
    }

    // Serve the login page
    get("/login") {
        call.respondRedirect("/login.html")
    }

    // Handle login form submission
    post("/login") {
        val parameters = call.receiveParameters()
        val username = parameters["username"]
        val password = parameters["password"]

        if (username == null || password == null) {
            call.respond(
                HttpStatusCode.BadRequest,
                "Missing username or password"
            )
            return@post
        }

        val user = transaction {
            Users
                .selectAll()
                .where { Users.username eq username }
                .singleOrNull()
        }

        // Check if the user exists and if the password is correct
        if (user == null || !PasswordHasher.verify(password, user[Users.passwordHash])) {
            call.respond(
                HttpStatusCode.Unauthorized,
                "Invalid username or password"
            )
            return@post
        }

        // Retrieves role if the user is a student
        val role = user[Users.role]
        if (role != "Student" && role != "Staff") {
            call.respond(HttpStatusCode.Forbidden, "Unsupported account role")
            return@post
        }

        // Retrieves studentId if the user is a student
        val studentId = if (role == "Student") {
            transaction {
                Students
                    .selectAll()
                    .where { Students.user_id eq user[Users.id] }
                    .singleOrNull()
                    ?.get(Students.id)
            }
        } else {
            null
        }

        if (role == "Student" && studentId == null) {
            call.respond(HttpStatusCode.Forbidden, "Student record not found")
            return@post
        }

        // Creates session and sets an HTTP-only cookie with the session ID
        val identity = LoginSessions.LoginIdentity(
            userId = user[Users.id],
            username = user[Users.username],
            role = role,
            studentId = studentId
        )

        val sessionId = LoginSessions.create(identity)

        call.response.cookies.append(
            name = "session",
            value = sessionId,
            maxAge = LoginSessions.maxAgeSeconds.toLong(),
            path = "/",
            httpOnly = true,
            secure = call.request.local.scheme == "https",
            extensions = mapOf("SameSite" to "Lax")
        )
        call.respondRedirect("/")
    }
}