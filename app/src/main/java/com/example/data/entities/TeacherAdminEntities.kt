package com.example.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val username: String,
    val name: String,
    val password: String,
    val role: String // "Admin" or "Guru"
)

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nisn: String,
    val name: String,
    val className: String
)

@Entity(tableName = "schedules")
data class Schedule(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayOfWeek: String, // "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"
    val timeStart: String, // e.g. "07:30"
    val timeEnd: String, // e.g. "09:00"
    val className: String, // e.g. "XII-A"
    val subjectName: String, // e.g. "Matematika"
    val teacherName: String // Name of the teacher assigned
)

@Entity(tableName = "attendances")
data class Attendance(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateStr: String, // yyyy-MM-dd
    val studentId: Int,
    val studentName: String,
    val className: String,
    val status: String, // "Hadir", "Sakit", "Izin", "Alpa"
    val notes: String = ""
)

@Entity(tableName = "grades")
data class Grade(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val studentName: String,
    val className: String,
    val subjectName: String,
    val assessmentType: String, // "Tugas", "UH" (Ulangan Harian), "UTS", "UAS"
    val score: Double,
    val notes: String = ""
)

@Entity(tableName = "teacher_journals")
data class TeacherJournal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateStr: String, // yyyy-MM-dd
    val className: String,
    val subjectName: String,
    val topic: String, // Pembahasan materi
    val activitySummary: String, // Ringkasan kegiatan pembelajaran
    val classSituation: String, // Kondisi kelas (kondusif, dll)
    val teacherName: String
)
