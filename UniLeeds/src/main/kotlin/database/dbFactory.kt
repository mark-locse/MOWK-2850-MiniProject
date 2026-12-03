package database

import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.nio.file.Path

object DatabaseFactory {
    // Initialize the database connection and create tables if necessary
    fun init() {
        val dbPath = Path.of("data/database.db").toAbsolutePath().toString()
        val url = "jdbc:sqlite:$dbPath"
        val driver = "org.sqlite.JDBC"

        val db = Database.connect(url, driver)

        transaction(db) {
            SchemaUtils.create(
                Users,
                Courses,
                Staff,
                Students,
                Tutor_Groups,
                Modules,
                Timetable_Entries
            )
        }

    }
}