package Routing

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
    get("/api/timetable") {

        // Retrieve sessionId from cookie
        val sessionId = call.request.cookies["session"]

        // Retrieve user identity
        val identity = LoginSessions.identityFor(sessionId)

        // Check if user is logged in
        if (identity == null) {
            call.respond(HttpStatusCode.Unauthorized)
            return@get
        }

        // Checks whether the user is staff or student then executes SQL query
        val lessons = when (identity.role) {

            "Student" -> {
                val studentId = identity.studentId

                if (studentId == null) {
                    call.respond(
                        HttpStatusCode.Forbidden,
                        "Student record not found"
                    )
                    return@get
                }

                getStudentTimetable(studentId)
            }

            "Staff" -> {
                getStaffTimetable(identity.userId)
            }

            else -> {
                call.respond(
                    HttpStatusCode.Forbidden,
                    "Unsupported account role"
                )
                return@get
            }
        }

        // Check if record exists in database
        if (lessons == null) {
            call.respond(HttpStatusCode.NotFound)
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

// Define function getStudentTimetable
fun getStaffTimetable(userId: Int): List<TimetableLesson>? {

    // Make database request
    return transaction {

        // Check if staff record exists for this user
        val staffExists = Staff
            .selectAll()
            .where { Staff.user_id eq userId }
            .count() > 0

        // If staff record does not exist, return null
        if (!staffExists) {
            return@transaction null
        }

        val query = Staff
            // Inner join to Modules
            .join(
                otherTable = Modules,
                joinType = JoinType.INNER,
                additionalConstraint = {
                    Staff.id eq Modules.staff_id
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
            // Select all where userId eq staff.user_id
            .selectAll()
            .where { Staff.user_id eq userId }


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