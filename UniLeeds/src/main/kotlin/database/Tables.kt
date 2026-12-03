package database

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.ReferenceOption

object Users : Table("users") {
    val id = integer("id").autoIncrement()
    val username = varchar("username", 50).uniqueIndex()
    val email = varchar("email", 100).uniqueIndex()
    val passwordHash = varchar("password_hash", 255)
    val role = varchar("role", 10)

    override val primaryKey = PrimaryKey(id)
}

object Courses : Table("courses") {
    val id = integer("id").autoIncrement()
    val course_code = varchar("course_code", 20).uniqueIndex()
    val course_name = varchar("course_name", 100)

    override val primaryKey = PrimaryKey(id)
}

object Staff : Table("staff") {
    val id = integer("id").autoIncrement()
    val user_id = integer("user_id")
        .references(Users.id, onDelete = ReferenceOption.CASCADE)
        .uniqueIndex()
    val staff_number = varchar("staff_number", 20).uniqueIndex()
    val department = varchar("department", 100)

    override val primaryKey = PrimaryKey(id)
}

object Students : Table("students") {
    val id = integer("id").autoIncrement()
    val user_id = integer("user_id")
        .references(Users.id, onDelete = ReferenceOption.CASCADE)
        .uniqueIndex()
    val group_id = integer("group_id")
        .references(Tutor_Groups.id, onDelete = ReferenceOption.SET_NULL)
        .nullable()
    val course_id = integer("course_id")
        .references(Courses.id)
    val academicYear = integer("academic_year")

    override val primaryKey = PrimaryKey(id)
}

object Tutor_Groups : Table("tutor_groups") {
    val id = integer("id").autoIncrement()
    val group_name = varchar("group_name", 50).uniqueIndex()
    val tutor_id = integer("tutor_id")
        .references(Staff.id, onDelete = ReferenceOption.SET_NULL)
        .nullable()

    override val primaryKey = PrimaryKey(id)
}

object Modules : Table("modules") {
    val id = integer("id").autoIncrement()
    val course_id = integer("course_id")
        .references(Courses.id)
    val module_code = varchar("module_code", 20).uniqueIndex()
    val module_name = varchar("module_name", 100)
    val staff_id = integer("staff_id")
        .references(Staff.id)

    override val primaryKey = PrimaryKey(id)
}

object Timetable_Entries : Table("timetable_entries") {
    val id = integer("id").autoIncrement()
    val module_id = integer("module_id")
        .references(Modules.id)
    val day_of_week = varchar("day_of_week", 10)
    val date = varchar("date", 10)
    val start_time = varchar("start_time", 5)
    val end_time = varchar("end_time", 5)
    val room = varchar("room", 20)

    override val primaryKey = PrimaryKey(id)
}