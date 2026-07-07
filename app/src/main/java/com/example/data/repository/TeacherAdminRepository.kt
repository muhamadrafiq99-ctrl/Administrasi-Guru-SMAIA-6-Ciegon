package com.example.data.repository

import com.example.data.dao.TeacherAdminDao
import com.example.data.entities.*
import kotlinx.coroutines.flow.Flow

class TeacherAdminRepository(private val dao: TeacherAdminDao) {

    // Users
    suspend fun getUserByUsername(username: String): User? = dao.getUserByUsername(username)
    val allUsers: Flow<List<User>> = dao.getAllUsersFlow()
    suspend fun insertUser(user: User) = dao.insertUser(user)
    suspend fun deleteUserByUsername(username: String) = dao.deleteUserByUsername(username)

    // Students
    val allStudents: Flow<List<Student>> = dao.getAllStudentsFlow()
    val allClasses: Flow<List<String>> = dao.getAllClassesFlow()
    suspend fun getStudentsByClass(className: String): List<Student> = dao.getStudentsByClass(className)
    fun getStudentsByClassFlow(className: String): Flow<List<Student>> = dao.getStudentsByClassFlow(className)
    suspend fun insertStudent(student: Student) = dao.insertStudent(student)
    suspend fun deleteStudentById(id: Int) = dao.deleteStudentById(id)

    // Schedules
    val allSchedules: Flow<List<Schedule>> = dao.getAllSchedulesFlow()
    fun getSchedulesByTeacher(teacherName: String): Flow<List<Schedule>> = dao.getSchedulesByTeacherFlow(teacherName)
    suspend fun insertSchedule(schedule: Schedule) = dao.insertSchedule(schedule)
    suspend fun deleteScheduleById(id: Int) = dao.deleteScheduleById(id)

    // Attendance
    fun getAttendanceByDateAndClassFlow(dateStr: String, className: String): Flow<List<Attendance>> =
        dao.getAttendanceByDateAndClassFlow(dateStr, className)
    suspend fun getAttendanceByDateAndClass(dateStr: String, className: String): List<Attendance> =
        dao.getAttendanceByDateAndClass(dateStr, className)
    val allAttendance: Flow<List<Attendance>> = dao.getAllAttendanceFlow()
    suspend fun insertAttendance(attendance: Attendance) = dao.insertAttendance(attendance)
    suspend fun insertAttendances(attendances: List<Attendance>) = dao.insertAttendances(attendances)

    // Grades
    val allGrades: Flow<List<Grade>> = dao.getAllGradesFlow()
    fun getGradesByClassAndSubjectFlow(className: String, subjectName: String): Flow<List<Grade>> =
        dao.getGradesByClassAndSubjectFlow(className, subjectName)
    suspend fun insertGrade(grade: Grade) = dao.insertGrade(grade)
    suspend fun deleteGradeById(id: Int) = dao.deleteGradeById(id)

    // Journals
    val allJournals: Flow<List<TeacherJournal>> = dao.getAllJournalsFlow()
    fun getJournalsByTeacher(teacherName: String): Flow<List<TeacherJournal>> =
        dao.getJournalsByTeacherFlow(teacherName)
    suspend fun insertJournal(journal: TeacherJournal) = dao.insertJournal(journal)
    suspend fun deleteJournalById(id: Int) = dao.deleteJournalById(id)
}
