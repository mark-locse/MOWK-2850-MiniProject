package database

import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import org.jetbrains.exposed.v1.core.eq

fun seed() {
    transaction {
        if (Users.selectAll().where { Users.passwordHash eq "hashed_password" }.count() > 0) {
            val demoPasswordHash = PasswordHasher.hash("password123")
            Users.update({ Users.passwordHash eq "hashed_password" }) {
                it[passwordHash] = demoPasswordHash
            }
        }

        if (Users.selectAll().limit(1).firstOrNull() != null) return@transaction

        //Users
        Users.insert {
            it[username] = "admin"
            it[email] = "adminmail@gmail.com"
            it[passwordHash] = PasswordHasher.hash("password123")
            it[role] = "Staff"
        }
        Users.insert {
            it[username] = "student1"
            it[email] = "student1@leeds.ac.uk"
            it[passwordHash] = PasswordHasher.hash("password123")
            it[role] = "Student"
        }
        Users.insert {
            it[username] = "student2"
            it[email] = "student2@leeds.ac.uk"
            it[passwordHash] = PasswordHasher.hash("password123")
            it[role] = "Student"
        }
        Users.insert {
            it[username] = "staff1"
            it[email] = "staff1@leeds.ac.uk"
            it[passwordHash] = PasswordHasher.hash("password123")
            it[role] = "Staff"
        }
        Users.insert {
            it[username] = "staff2"
            it[email] = "staff2@leeds.ac.uk"
            it[passwordHash] = PasswordHasher.hash("password123")
            it[role] = "Staff"
        }

        //Courses
        Courses.insert {
            it[course_code] = "COMP"
            it[course_name] = "Computer Science"
        }
        Courses.insert {
            it[course_code] = "PHYS"
            it[course_name] = "Physical Sciences"
        }
        Courses.insert {
            it[course_code] = "MATH"
            it[course_name] = "Mathematics"
        }
        
        //Staff
        Staff.insert {
            it[user_id] = 1
            it[staff_number] = "S1234567"
            it[department] = "Computer Science"
        }
        Staff.insert {
            it[user_id] = 4
            it[staff_number] = "S2345678"
            it[department] = "Computer Science"
        }
        Staff.insert {
            it[user_id] = 5
            it[staff_number] = "S3456789"
            it[department] = "Computer Science"
        }
        
        //Tutor_Groups
        Tutor_Groups.insert {
            it[group_name] = "Group A"
            it[tutor_id] = 2
        }
        Tutor_Groups.insert {
            it[group_name] = "Group B"
            it[tutor_id] = 3
        }
        Tutor_Groups.insert {
            it[group_name] = "Group C"
            it[tutor_id] = null
        }

        //Students
        Students.insert {
            it[user_id] = 2
            it[group_id] = 1
            it[course_id] = 1
            it[academicYear] = 2023
        }
        Students.insert {
            it[user_id] = 3
            it[group_id] = 1
            it[course_id] = 2
            it[academicYear] = 2023
        }
        
        //Modules
        Modules.insert {
            it[course_id] = 1
            it[module_code] = "COMP2850"
            it[module_name] = "Software Engineering"
            it[staff_id] = 2
        }
        Modules.insert {
            it[course_id] = 1
            it[module_code] = "COMP2860"
            it[module_name] = "Operating Systems"
            it[staff_id] = 3
        }
        Modules.insert {
            it[course_id] = 2
            it[module_code] = "PHYS1010"
            it[module_name] = "Classical Mechanics"
            it[staff_id] = 2
        }
        
        //Timetable_Entries
        Timetable_Entries.insert {
            it[module_id] = 1
            it[day_of_week] = "Monday"
            it[date] = "2023-10-02"
            it[start_time] = "09:00"
            it[end_time] = "11:00"
            it[room] = "Room 101"
        }
        Timetable_Entries.insert {
            it[module_id] = 2
            it[day_of_week] = "Wednesday"
            it[date] = "2023-10-04"
            it[start_time] = "14:00"
            it[end_time] = "16:00"
            it[room] = "Room 202" 
        }
        Timetable_Entries.insert {
            it[module_id] = 3
            it[day_of_week] = "Friday"
            it[date] = "2023-10-06"
            it[start_time] = "10:00"
            it[end_time] = "12:00"
            it[room] = "Room 303"
        }
    }
}