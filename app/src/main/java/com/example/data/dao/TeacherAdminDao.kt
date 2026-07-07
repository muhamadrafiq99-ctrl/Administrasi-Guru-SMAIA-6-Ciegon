package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TeacherAdminDao {

    // --- USER QUERIES ---
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Query("SELECT * FROM users ORDER BY name ASC")
    fun getAllUsersFlow(): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Query("DELETE FROM users WHERE username = :username")
    suspend fun deleteUserByUsername(username: String)


    // --- STUDENT QUERIES ---
    @Query("SELECT * FROM students ORDER BY className ASC, name ASC")
    fun getAllStudentsFlow(): Flow<List<Student>>

    @Query("SELECT DISTINCT className FROM students ORDER BY className ASC")
    fun getAllClassesFlow(): Flow<List<String>>

    @Query("SELECT * FROM students WHERE className = :className ORDER BY name ASC")
    suspend fun getStudentsByClass(className: String): List<Student>

    @Query("SELECT * FROM students WHERE className = :className ORDER BY name ASC")
    fun getStudentsByClassFlow(className: String): Flow<List<Student>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student)

    @Query("DELETE FROM students WHERE id = :id")
    suspend fun deleteStudentById(id: Int)


    // --- SCHEDULE QUERIES ---
    @Query("SELECT * FROM schedules ORDER BY CASE dayOfWeek WHEN 'Senin' THEN 1 WHEN 'Selasa' THEN 2 WHEN 'Rabu' THEN 3 WHEN 'Kamis' THEN 4 WHEN 'Jumat' THEN 5 WHEN 'Sabtu' THEN 6 ELSE 7 END, timeStart ASC")
    fun getAllSchedulesFlow(): Flow<List<Schedule>>

    @Query("SELECT * FROM schedules WHERE teacherName = :teacherName ORDER BY CASE dayOfWeek WHEN 'Senin' THEN 1 WHEN 'Selasa' THEN 2 WHEN 'Rabu' THEN 3 WHEN 'Kamis' THEN 4 WHEN 'Jumat' THEN 5 WHEN 'Sabtu' THEN 6 ELSE 7 END, timeStart ASC")
    fun getSchedulesByTeacherFlow(teacherName: String): Flow<List<Schedule>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: Schedule)

    @Query("DELETE FROM schedules WHERE id = :id")
    suspend fun deleteScheduleById(id: Int)


    // --- ATTENDANCE QUERIES ---
    @Query("SELECT * FROM attendances WHERE dateStr = :dateStr AND className = :className")
    fun getAttendanceByDateAndClassFlow(dateStr: String, className: String): Flow<List<Attendance>>

    @Query("SELECT * FROM attendances WHERE dateStr = :dateStr AND className = :className")
    suspend fun getAttendanceByDateAndClass(dateStr: String, className: String): List<Attendance>

    @Query("SELECT * FROM attendances ORDER BY dateStr DESC")
    fun getAllAttendanceFlow(): Flow<List<Attendance>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: Attendance)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendances(attendances: List<Attendance>)


    // --- GRADE QUERIES ---
    @Query("SELECT * FROM grades ORDER BY className ASC, studentName ASC")
    fun getAllGradesFlow(): Flow<List<Grade>>

    @Query("SELECT * FROM grades WHERE className = :className AND subjectName = :subjectName ORDER BY studentName ASC")
    fun getGradesByClassAndSubjectFlow(className: String, subjectName: String): Flow<List<Grade>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrade(grade: Grade)

    @Query("DELETE FROM grades WHERE id = :id")
    suspend fun deleteGradeById(id: Int)


    // --- JOURNAL QUERIES ---
    @Query("SELECT * FROM teacher_journals ORDER BY dateStr DESC")
    fun getAllJournalsFlow(): Flow<List<TeacherJournal>>

    @Query("SELECT * FROM teacher_journals WHERE teacherName = :teacherName ORDER BY dateStr DESC")
    fun getJournalsByTeacherFlow(teacherName: String): Flow<List<TeacherJournal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournal(journal: TeacherJournal)

    @Query("DELETE FROM teacher_journals WHERE id = :id")
    suspend fun deleteJournalById(id: Int)
}
