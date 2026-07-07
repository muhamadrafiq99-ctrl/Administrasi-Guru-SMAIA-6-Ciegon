package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.entities.*
import com.example.data.repository.TeacherAdminRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

enum class AppScreen {
    LOGIN,
    DASHBOARD,
    ABSENSI,
    NILAI,
    JURNAL,
    JADWAL,
    ADMIN_USERS,
    ADMIN_STUDENTS,
    ADMIN_SCHEDULES,
    REKAP_ABSEN_BULANAN,
    REKAP_ABSEN_SEMESTER,
    REKAP_NILAI_MURID,
    REKAP_NILAI_KELAS,
    LEGER_NILAI,
    MATA_PELAJARAN
}

class TeacherAdminViewModel(private val repository: TeacherAdminRepository) : ViewModel() {

    // --- AUTHENTICATION STATE ---
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    // --- NAVIGATION STATE ---
    private val _currentScreen = MutableStateFlow(AppScreen.LOGIN)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    // --- REAL-TIME DATA FLOWS ---
    val allUsers: StateFlow<List<User>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allStudents: StateFlow<List<Student>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allClasses: StateFlow<List<String>> = repository.allClasses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSchedules: StateFlow<List<Schedule>> = repository.allSchedules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allJournals: StateFlow<List<TeacherJournal>> = repository.allJournals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGrades: StateFlow<List<Grade>> = repository.allGrades
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAttendance: StateFlow<List<Attendance>> = repository.allAttendance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // --- ATTENDANCE FEATURE STATE ---
    private val _selectedAttendanceClass = MutableStateFlow<String>("")
    val selectedAttendanceClass: StateFlow<String> = _selectedAttendanceClass.asStateFlow()

    private val _selectedAttendanceDate = MutableStateFlow<String>(
        LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
    )
    val selectedAttendanceDate: StateFlow<String> = _selectedAttendanceDate.asStateFlow()

    // Map of StudentId -> AttendanceStatus
    private val _attendanceMap = MutableStateFlow<Map<Int, Pair<String, String>>>(emptyMap()) // status, notes
    val attendanceMap: StateFlow<Map<Int, Pair<String, String>>> = _attendanceMap.asStateFlow()


    // --- METHODS ---

    fun login(usernameInput: String, passwordInput: String) {
        viewModelScope.launch {
            _loginError.value = null
            val user = repository.getUserByUsername(usernameInput.trim())
            if (user != null && user.password == passwordInput) {
                _currentUser.value = user
                _currentScreen.value = AppScreen.DASHBOARD
                
                // Set default attendance class if available
                repository.allClasses.firstOrNull()?.firstOrNull()?.let {
                    _selectedAttendanceClass.value = it
                }
            } else {
                _loginError.value = "Username atau password salah!"
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _loginError.value = null
        _currentScreen.value = AppScreen.LOGIN
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun importSession(user: User?, screen: AppScreen) {
        _currentUser.value = user
        _currentScreen.value = screen
        _loginError.value = null
        if (user != null) {
            viewModelScope.launch {
                // Set default attendance class if available
                repository.allClasses.firstOrNull()?.firstOrNull()?.let {
                    _selectedAttendanceClass.value = it
                }
            }
        }
    }

    fun updatePassword(newPassword: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val user = _currentUser.value
        if (user == null) {
            onError("User tidak terautentikasi!")
            return
        }
        if (newPassword.trim().length < 3) {
            onError("Password minimal 3 karakter!")
            return
        }
        viewModelScope.launch {
            val updatedUser = user.copy(password = newPassword.trim())
            repository.insertUser(updatedUser)
            _currentUser.value = updatedUser
            onSuccess()
        }
    }

    // --- USER MANAGEMENT (Admin) ---
    fun addUser(username: String, name: String, role: String) {
        viewModelScope.launch {
            val defaultPass = "123" // default password
            val newUser = User(username = username.trim().lowercase(), name = name.trim(), password = defaultPass, role = role)
            repository.insertUser(newUser)
        }
    }

    fun deleteUser(username: String) {
        viewModelScope.launch {
            if (username != _currentUser.value?.username) {
                repository.deleteUserByUsername(username)
            }
        }
    }

    // --- STUDENT MANAGEMENT (Admin) ---
    fun addStudent(nisn: String, name: String, className: String) {
        viewModelScope.launch {
            val newStudent = Student(nisn = nisn.trim(), name = name.trim(), className = className.trim().uppercase())
            repository.insertStudent(newStudent)
        }
    }

    fun deleteStudent(id: Int) {
        viewModelScope.launch {
            repository.deleteStudentById(id)
        }
    }

    // --- SCHEDULE MANAGEMENT (Admin) ---
    fun addSchedule(dayOfWeek: String, timeStart: String, timeEnd: String, className: String, subjectName: String, teacherName: String) {
        viewModelScope.launch {
            val newSchedule = Schedule(
                dayOfWeek = dayOfWeek,
                timeStart = timeStart,
                timeEnd = timeEnd,
                className = className.trim().uppercase(),
                subjectName = subjectName.trim(),
                teacherName = teacherName
            )
            repository.insertSchedule(newSchedule)
        }
    }

    fun deleteSchedule(id: Int) {
        viewModelScope.launch {
            repository.deleteScheduleById(id)
        }
    }

    // --- ATTENDANCE FEATURE METHODS (Guru) ---
    fun setAttendanceClass(className: String) {
        _selectedAttendanceClass.value = className
        loadAttendanceForSelection()
    }

    fun setAttendanceDate(dateStr: String) {
        _selectedAttendanceDate.value = dateStr
        loadAttendanceForSelection()
    }

    fun loadAttendanceForSelection() {
        val className = _selectedAttendanceClass.value
        val dateStr = _selectedAttendanceDate.value
        if (className.isEmpty()) return

        viewModelScope.launch {
            // Get students in this class
            val students = repository.getStudentsByClass(className)
            // Get existing attendance
            val existing = repository.getAttendanceByDateAndClass(dateStr, className)
            val existingMap = existing.associate { it.studentId to (it.status to it.notes) }

            val initialMap = students.associate { student ->
                val record = existingMap[student.id]
                student.id to ((record?.first ?: "Hadir") to (record?.second ?: ""))
            }
            _attendanceMap.value = initialMap
        }
    }

    fun updateStudentAttendance(studentId: Int, status: String, notes: String) {
        val current = _attendanceMap.value.toMutableMap()
        current[studentId] = status to notes
        _attendanceMap.value = current
    }

    fun saveAttendance() {
        val className = _selectedAttendanceClass.value
        val dateStr = _selectedAttendanceDate.value
        if (className.isEmpty()) return

        viewModelScope.launch {
            val students = repository.getStudentsByClass(className)
            val attendanceList = students.map { student ->
                val details = _attendanceMap.value[student.id] ?: ("Hadir" to "")
                // We overwrite if exists, because we insert matching unique fields if possible or replace
                // Wait! To replace correctly, we can check if they already have an ID or just delete existing for that day & class and insert new ones.
                val existing = repository.getAttendanceByDateAndClass(dateStr, className)
                val existingRecord = existing.find { it.studentId == student.id }
                Attendance(
                    id = existingRecord?.id ?: 0,
                    dateStr = dateStr,
                    studentId = student.id,
                    studentName = student.name,
                    className = className,
                    status = details.first,
                    notes = details.second
                )
            }
            repository.insertAttendances(attendanceList)
            // Reload
            loadAttendanceForSelection()
        }
    }

    // --- GRADE FEATURE METHODS (Guru) ---
    fun addGrade(studentId: Int, studentName: String, className: String, subjectName: String, assessmentType: String, score: Double, notes: String) {
        viewModelScope.launch {
            val newGrade = Grade(
                studentId = studentId,
                studentName = studentName,
                className = className,
                subjectName = subjectName,
                assessmentType = assessmentType,
                score = score,
                notes = notes
            )
            repository.insertGrade(newGrade)
        }
    }

    fun deleteGrade(id: Int) {
        viewModelScope.launch {
            repository.deleteGradeById(id)
        }
    }

    // --- JOURNAL FEATURE METHODS (Guru) ---
    fun addJournal(dateStr: String, className: String, subjectName: String, topic: String, activitySummary: String, classSituation: String) {
        viewModelScope.launch {
            val teacherName = _currentUser.value?.name ?: "Guru"
            val newJournal = TeacherJournal(
                dateStr = dateStr,
                className = className.trim().uppercase(),
                subjectName = subjectName.trim(),
                topic = topic.trim(),
                activitySummary = activitySummary.trim(),
                classSituation = classSituation.trim(),
                teacherName = teacherName
            )
            repository.insertJournal(newJournal)
        }
    }

    fun deleteJournal(id: Int) {
        viewModelScope.launch {
            repository.deleteJournalById(id)
        }
    }
}
