package com.example.routes

import database.Users
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.v1.core.*
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.selectAll

fun Route.profileRoutes() {

    get("/profile") {

        val currentUsername = "student1"

        val user = transaction {
    Users
        .selectAll()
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