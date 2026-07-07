package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.TeacherAdminDao
import com.example.data.entities.*

@Database(
    entities = [
        User::class,
        Student::class,
        Schedule::class,
        Attendance::class,
        Grade::class,
        TeacherJournal::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun teacherAdminDao(): TeacherAdminDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "teacher_admin_database"
                )
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Pre-populate data using raw SQL execution
                        db.execSQL("INSERT INTO users (username, name, password, role) VALUES ('admin', 'Budi Santoso, S.Pd. (Admin)', 'admin123', 'Admin');")
                        db.execSQL("INSERT INTO users (username, name, password, role) VALUES ('guru', 'Siti Rahma, S.Pd. (Guru Bahasa)', 'guru123', 'Guru');")
                        db.execSQL("INSERT INTO users (username, name, password, role) VALUES ('guru2', 'Andi Wijaya, S.Pd. (Guru Matematika)', 'guru123', 'Guru');")

                        // Prepopulate default students
                        db.execSQL("INSERT INTO students (id, nisn, name, className) VALUES (1, '12345001', 'Ahmad Fauzi', 'XII-A');")
                        db.execSQL("INSERT INTO students (id, nisn, name, className) VALUES (2, '12345002', 'Bunga Lestari', 'XII-A');")
                        db.execSQL("INSERT INTO students (id, nisn, name, className) VALUES (3, '12345003', 'Candra Wijaya', 'XII-A');")
                        db.execSQL("INSERT INTO students (id, nisn, name, className) VALUES (4, '12345004', 'Dewi Lestari', 'XII-A');")
                        db.execSQL("INSERT INTO students (id, nisn, name, className) VALUES (5, '12345005', 'Eko Prasetyo', 'XII-A');")
                        db.execSQL("INSERT INTO students (id, nisn, name, className) VALUES (6, '12345006', 'Farhan Maulana', 'XII-B');")
                        db.execSQL("INSERT INTO students (id, nisn, name, className) VALUES (7, '12345007', 'Gita Permata', 'XII-B');")

                        // Prepopulate schedules
                        db.execSQL("INSERT INTO schedules (id, dayOfWeek, timeStart, timeEnd, className, subjectName, teacherName) VALUES (1, 'Senin', '07:30', '09:00', 'XII-A', 'Bahasa Indonesia', 'Siti Rahma, S.Pd. (Guru Bahasa)');")
                        db.execSQL("INSERT INTO schedules (id, dayOfWeek, timeStart, timeEnd, className, subjectName, teacherName) VALUES (2, 'Senin', '09:15', '10:45', 'XII-A', 'Matematika', 'Andi Wijaya, S.Pd. (Guru Matematika)');")
                        db.execSQL("INSERT INTO schedules (id, dayOfWeek, timeStart, timeEnd, className, subjectName, teacherName) VALUES (3, 'Selasa', '07:30', '09:00', 'XII-A', 'Fisika', 'Andi Wijaya, S.Pd. (Guru Matematika)');")
                        db.execSQL("INSERT INTO schedules (id, dayOfWeek, timeStart, timeEnd, className, subjectName, teacherName) VALUES (4, 'Rabu', '09:15', '10:45', 'XII-B', 'Bahasa Indonesia', 'Siti Rahma, S.Pd. (Guru Bahasa)');")

                        // Prepopulate teacher journals
                        db.execSQL("INSERT INTO teacher_journals (id, dateStr, className, subjectName, topic, activitySummary, classSituation, teacherName) VALUES (1, '2026-07-01', 'XII-A', 'Bahasa Indonesia', 'Teks Laporan Hasil Observasi', 'Mengidentifikasi struktur teks LHO secara berkelompok', 'Kondusif, semua kelompok aktif berdiskusi.', 'Siti Rahma, S.Pd. (Guru Bahasa)');")
                        db.execSQL("INSERT INTO teacher_journals (id, dateStr, className, subjectName, topic, activitySummary, classSituation, teacherName) VALUES (2, '2026-07-02', 'XII-A', 'Matematika', 'Turunan Fungsi Aljabar', 'Penjelasan konsep limit fungsi dan latihan rumus dasar turunan', 'Beberapa siswa butuh bimbingan ekstra, suasana tertib.', 'Andi Wijaya, S.Pd. (Guru Matematika)');")

                        // Prepopulate grades
                        db.execSQL("INSERT INTO grades (id, studentId, studentName, className, subjectName, assessmentType, score, notes) VALUES (1, 1, 'Ahmad Fauzi', 'XII-A', 'Bahasa Indonesia', 'Tugas', 85.0, 'Analisis struktur LHO baik');")
                        db.execSQL("INSERT INTO grades (id, studentId, studentName, className, subjectName, assessmentType, score, notes) VALUES (2, 2, 'Bunga Lestari', 'XII-A', 'Bahasa Indonesia', 'Tugas', 92.0, 'Sangat detail');")
                        db.execSQL("INSERT INTO grades (id, studentId, studentName, className, subjectName, assessmentType, score, notes) VALUES (3, 3, 'Candra Wijaya', 'XII-A', 'Bahasa Indonesia', 'Tugas', 78.0, 'Perlu perbaikan ejaan');")
                        db.execSQL("INSERT INTO grades (id, studentId, studentName, className, subjectName, assessmentType, score, notes) VALUES (4, 1, 'Ahmad Fauzi', 'XII-A', 'Matematika', 'UH', 80.0, 'Mengerjakan dengan teliti');")
                        db.execSQL("INSERT INTO grades (id, studentId, studentName, className, subjectName, assessmentType, score, notes) VALUES (5, 2, 'Bunga Lestari', 'XII-A', 'Matematika', 'UH', 88.0, 'Nilai harian sangat bagus');")

                        // Prepopulate attendances
                        db.execSQL("INSERT INTO attendances (id, dateStr, studentId, studentName, className, status, notes) VALUES (1, '2026-07-01', 1, 'Ahmad Fauzi', 'XII-A', 'Hadir', '');")
                        db.execSQL("INSERT INTO attendances (id, dateStr, studentId, studentName, className, status, notes) VALUES (2, '2026-07-01', 2, 'Bunga Lestari', 'XII-A', 'Hadir', '');")
                        db.execSQL("INSERT INTO attendances (id, dateStr, studentId, studentName, className, status, notes) VALUES (3, '2026-07-01', 3, 'Candra Wijaya', 'XII-A', 'Sakit', 'Surat dokter terlampir');")
                        db.execSQL("INSERT INTO attendances (id, dateStr, studentId, studentName, className, status, notes) VALUES (4, '2026-07-01', 4, 'Dewi Lestari', 'XII-A', 'Hadir', '');")
                        db.execSQL("INSERT INTO attendances (id, dateStr, studentId, studentName, className, status, notes) VALUES (5, '2026-07-01', 5, 'Eko Prasetyo', 'XII-A', 'Izin', 'Ada keperluan keluarga');")
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
