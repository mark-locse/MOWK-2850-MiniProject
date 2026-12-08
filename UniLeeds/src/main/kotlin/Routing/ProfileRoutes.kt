package com.example.routes

// Oliver Cruise
// StudentID: 201823825

// imports

import database.Users
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.v1.core.*
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.selectAll

fun Route.profileRoutes() {

    // deals with get requests to /profile

    get("/profile") {

        // sets currentStudent to a particular user, in this case student1

        val currentUsername = "student1"

        // retrieves the data from the database

        val user = transaction {
    Users
        .selectAll()
        .where { Users.username eq currentUsername }
        .singleOrNull()
}

        // sends row fetched from database back to browser

        if (user != null) {
            call.respond(
                mapOf(
                    "username" to user[Users.username],
                    "email" to user[Users.email],
                    "role" to user[Users.role]
                )
            )

        // deals with if no entry is found

        } else {
            call.respond(
                mapOf("error" to "User not found")
            )
        }
    }
}