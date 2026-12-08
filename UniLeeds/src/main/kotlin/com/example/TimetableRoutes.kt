package com.example

import database.*
import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.jdbc.*
import org.jetbrains.exposed.v1.core.JoinType
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


// Creates a class TimetableLesson for the database request
@Serializable
data class TimetableLesson(
    val moduleCode: String,
    val moduleName: String,
    val day: String,
    val date: String,
    val startTime: String,
    val endTime: String,
    val room: String
)

// Define function timetableRoutes
fun Route.timetableRoutes() {

    // Runs a GET request
    get("/api/timetable/{studentId}") {

        // Obtain studentId from url
        val studentId = call.parameters["studentId"]?.toIntOrNull()

        // If studentId was not valid, return 400
        if (studentId == null) {
            call.respond(
                HttpStatusCode.BadRequest,
                "Invalid student ID"
            )
            return@get
        }

        // Retrieve the student's timetable
        val lessons = getStudentTimetable(studentId)

        // If studentId was not found in database, return 404
        if (lessons == null) {
            call.respond(
                HttpStatusCode.NotFound,
                "Student not found"
            )
            return@get
        }

        // Return the timetable as JSON
        call.respond(lessons)
    }
}

// Define function getStudentTimetable
fun getStudentTimetable(studentId: Int): List<TimetableLesson>? {

    // Make database request
    return transaction {

        // Check if there is a field for studentId
        val studentExists = Students
            .selectAll()
            .where { Students.id eq studentId }
            .count() > 0

        // If studentId does not exist, return null
        if (!studentExists) {
            return@transaction null
        }

        // Makes a query in Students
        val query = Students
            // Inner join to Modules
            .join(
                otherTable = Modules,
                joinType = JoinType.INNER,
                additionalConstraint = {
                    Students.course_id eq Modules.course_id
                }
            )
            // Inner join to Timetable_Entries
            .join(
                otherTable = Timetable_Entries,
                joinType = JoinType.INNER,
                additionalConstraint = {
                    Modules.id eq Timetable_Entries.module_id
                }
            )
            // Select all where studentId eq studentIq
            .selectAll()
            .where { Students.id eq studentId }

        // Make a map that records the data
        query.map { row ->

            TimetableLesson(
                moduleCode = row[Modules.module_code],
                moduleName = row[Modules.module_name],
                day = row[Timetable_Entries.day_of_week],
                date = row[Timetable_Entries.date],
                startTime = row[Timetable_Entries.start_time],
                endTime = row[Timetable_Entries.end_time],
                room = row[Timetable_Entries.room]
            )
        }
    }
}