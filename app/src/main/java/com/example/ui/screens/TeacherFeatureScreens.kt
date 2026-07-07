package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entities.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.TeacherAdminViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    viewModel: TeacherAdminViewModel,
    modifier: Modifier = Modifier
) {
    val selectedClass by viewModel.selectedAttendanceClass.collectAsState()
    val selectedDate by viewModel.selectedAttendanceDate.collectAsState()
    val allClasses by viewModel.allClasses.collectAsState()
    val attendanceMap by viewModel.attendanceMap.collectAsState()
    val allStudents by viewModel.allStudents.collectAsState()

    // Dropdown state
    var classExpanded by remember { mutableStateOf(false) }
    var snackbarVisible by remember { mutableStateOf(false) }

    // Filter students for selected class
    val classStudents = allStudents.filter { it.className == selectedClass }

    // Trigger loading attendance state when class or date changes
    LaunchedEffect(selectedClass, selectedDate) {
        if (selectedClass.isEmpty() && allClasses.isNotEmpty()) {
            viewModel.setAttendanceClass(allClasses.first())
        } else {
            viewModel.loadAttendanceForSelection()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Absensi Siswa", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            // Filters Section (Class and Date)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Class Select
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = if (selectedClass.isEmpty()) "Pilih Kelas" else "Kelas $selectedClass",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Pilih Kelas") },
                                trailingIcon = {
                                    IconButton(onClick = { classExpanded = !classExpanded }) {
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            DropdownMenu(
                                expanded = classExpanded,
                                onDismissRequest = { classExpanded = false }
                            ) {
                                allClasses.forEach { cls ->
                                    DropdownMenuItem(
                                        text = { Text("Kelas $cls") },
                                        onClick = {
                                            viewModel.setAttendanceClass(cls)
                                            classExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // Date display/picker
                        OutlinedTextField(
                            value = selectedDate,
                            onValueChange = { viewModel.setAttendanceDate(it) },
                            label = { Text("Tanggal (yyyy-MM-dd)") },
                            modifier = Modifier.weight(1.2f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            // Student Attendance Sheet
            if (selectedClass.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Silakan pilih kelas terlebih dahulu.", style = MaterialTheme.typography.bodyMedium)
                }
            } else if (classStudents.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Belum ada siswa terdaftar di Kelas $selectedClass.\nTambahkan siswa melalui Dashboard Admin.", textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                Text(
                    text = "Daftar Absensi Kelas $selectedClass (${classStudents.size} Siswa)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(classStudents) { student ->
                        val details = attendanceMap[student.id] ?: ("Hadir" to "")
                        val selectedStatus = details.first
                        val studentNote = details.second

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(student.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("NISN: ${student.nisn}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }

                                    // Quick Attendance select status indicators
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = when (selectedStatus) {
                                                    "Hadir" -> Color(0xFFE8F5E9)
                                                    "Sakit" -> Color(0xFFFFF3E0)
                                                    "Izin" -> Color(0xFFFFFDE7)
                                                    else -> Color(0xFFFFEBEE)
                                                },
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = selectedStatus,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = when (selectedStatus) {
                                                "Hadir" -> Color(0xFF2E7D32)
                                                "Sakit" -> Color(0xFFE65100)
                                                "Izin" -> Color(0xFFFBC02D)
                                                else -> Color(0xFFC62828)
                                            }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Status Selector Buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val statuses = listOf("Hadir", "Sakit", "Izin", "Alpa")
                                    statuses.forEach { status ->
                                        val isSelected = selectedStatus == status
                                        val activeColor = when (status) {
                                            "Hadir" -> Color(0xFF2E7D32)
                                            "Sakit" -> Color(0xFFE65100)
                                            "Izin" -> Color(0xFFFBC02D)
                                            else -> Color(0xFFC62828)
                                        }

                                        ElevatedFilterChip(
                                            selected = isSelected,
                                            onClick = { viewModel.updateStudentAttendance(student.id, status, studentNote) },
                                            label = { Text(status, fontSize = 11.sp) },
                                            colors = FilterChipDefaults.elevatedFilterChipColors(
                                                selectedContainerColor = activeColor,
                                                selectedLabelColor = Color.White
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // Notes text field per student
                                OutlinedTextField(
                                    value = studentNote,
                                    onValueChange = { viewModel.updateStudentAttendance(student.id, selectedStatus, it) },
                                    placeholder = { Text("Keterangan/Catatan...", fontSize = 11.sp) },
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp),
                                    shape = RoundedCornerShape(12.dp),
                                    singleLine = true
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        viewModel.saveAttendance()
                        snackbarVisible = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Simpan Absensi Hari Ini", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }

        // Notification Snackbar
        if (snackbarVisible) {
            AlertDialog(
                onDismissRequest = { snackbarVisible = false },
                title = { Text("Berhasil Disimpan") },
                text = { Text("Data absensi Kelas $selectedClass tanggal $selectedDate telah disinkronisasikan secara real-time ke database.") },
                confirmButton = {
                    TextButton(onClick = { snackbarVisible = false }) {
                        Text("OK")
                    }
                }
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GradesScreen(
    viewModel: TeacherAdminViewModel,
    modifier: Modifier = Modifier
) {
    val allClasses by viewModel.allClasses.collectAsState()
    val allStudents by viewModel.allStudents.collectAsState()
    val allGrades by viewModel.allGrades.collectAsState()

    var activeClass by remember { mutableStateOf("") }
    var activeSubject by remember { mutableStateOf("Bahasa Indonesia") }

    // Dialog form states
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedStudentId by remember { mutableStateOf(0) }
    var selectedStudentName by remember { mutableStateOf("") }
    var assessmentType by remember { mutableStateOf("Tugas") }
    var scoreStr by remember { mutableStateOf("") }
    var gradeNotes by remember { mutableStateOf("") }

    // Dropdown states
    var classFilterExpanded by remember { mutableStateOf(false) }
    var studentSelectExpanded by remember { mutableStateOf(false) }
    var assessmentExpanded by remember { mutableStateOf(false) }

    val subjectsList = listOf("Bahasa Indonesia", "Matematika", "Fisika", "Kimia", "Biologi")
    var subjectFilterExpanded by remember { mutableStateOf(false) }

    // Initialize filter
    LaunchedEffect(allClasses) {
        if (activeClass.isEmpty() && allClasses.isNotEmpty()) {
            activeClass = allClasses.first()
        }
    }

    // Filter students for dropdown
    val classStudents = allStudents.filter { it.className == activeClass }

    // Filter grades for table view
    val filteredGrades = allGrades.filter { it.className == activeClass && it.subjectName == activeSubject }

    // Statistical calculations
    val averageScore = if (filteredGrades.isEmpty()) 0.0 else filteredGrades.map { it.score }.average()
    val highestScore = if (filteredGrades.isEmpty()) 0.0 else filteredGrades.maxOf { it.score }
    val lowestScore = if (filteredGrades.isEmpty()) 0.0 else filteredGrades.minOf { it.score }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pengolahan Nilai", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            if (activeClass.isNotEmpty()) {
                FloatingActionButton(
                    onClick = {
                        if (classStudents.isNotEmpty()) {
                            selectedStudentId = classStudents.first().id
                            selectedStudentName = classStudents.first().name
                        }
                        showAddDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Nilai")
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            // Dropdown filters card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Class select
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = if (activeClass.isEmpty()) "Pilih Kelas" else "Kelas $activeClass",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Kelas") },
                            trailingIcon = {
                                IconButton(onClick = { classFilterExpanded = !classFilterExpanded }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        DropdownMenu(
                            expanded = classFilterExpanded,
                            onDismissRequest = { classFilterExpanded = false }
                        ) {
                            allClasses.forEach { cls ->
                                DropdownMenuItem(
                                    text = { Text("Kelas $cls") },
                                    onClick = {
                                        activeClass = cls
                                        classFilterExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Subject select
                    Box(modifier = Modifier.weight(1.3f)) {
                        OutlinedTextField(
                            value = activeSubject,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Mata Pelajaran") },
                            trailingIcon = {
                                IconButton(onClick = { subjectFilterExpanded = !subjectFilterExpanded }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        DropdownMenu(
                            expanded = subjectFilterExpanded,
                            onDismissRequest = { subjectFilterExpanded = false }
                        ) {
                            subjectsList.forEach { sbj ->
                                DropdownMenuItem(
                                    text = { Text(sbj) },
                                    onClick = {
                                        activeSubject = sbj
                                        subjectFilterExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Stats row
            if (filteredGrades.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniScoreCard(title = "Rata-rata", value = String.format("%.1f", averageScore), color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                    MiniScoreCard(title = "Tertinggi", value = highestScore.toString(), color = Color(0xFF2E7D32), modifier = Modifier.weight(1f))
                    MiniScoreCard(title = "Terendah", value = lowestScore.toString(), color = Color(0xFFC62828), modifier = Modifier.weight(1f))
                }
            }

            // Grades List Title
            Text(
                text = "Nilai Kelas $activeClass - $activeSubject",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            // Table of grades list
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredGrades.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Belum ada input nilai untuk kelas dan mapel ini.", textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    items(filteredGrades) { grade ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = when (grade.assessmentType) {
                                                        "Tugas" -> Color(0xFFE3F2FD)
                                                        "UH" -> Color(0xFFFFF3E0)
                                                        "UTS" -> Color(0xFFF3E5F5)
                                                        else -> Color(0xFFFFEBEE)
                                                    },
                                                    shape = RoundedCornerShape(6.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = grade.assessmentType,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp,
                                                color = when (grade.assessmentType) {
                                                    "Tugas" -> Color(0xFF1565C0)
                                                    "UH" -> Color(0xFFE65100)
                                                    "UTS" -> Color(0xFF6A1B9A)
                                                    else -> Color(0xFFC62828)
                                                }
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(grade.studentName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    }
                                    if (grade.notes.isNotEmpty()) {
                                        Text("Keterangan: ${grade.notes}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = grade.score.toInt().toString(),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 20.sp,
                                        color = if (grade.score >= 75) Color(0xFF2E7D32) else Color(0xFFC62828)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(onClick = { viewModel.deleteGrade(grade.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus Nilai", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Input Nilai Siswa") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Student selection dropdown
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedStudentName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Pilih Siswa") },
                            trailingIcon = {
                                IconButton(onClick = { studentSelectExpanded = !studentSelectExpanded }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        DropdownMenu(
                            expanded = studentSelectExpanded,
                            onDismissRequest = { studentSelectExpanded = false }
                        ) {
                            classStudents.forEach { student ->
                                DropdownMenuItem(
                                    text = { Text(student.name) },
                                    onClick = {
                                        selectedStudentId = student.id
                                        selectedStudentName = student.name
                                        studentSelectExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Assessment Type Select
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = assessmentType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Jenis Penilaian") },
                            trailingIcon = {
                                IconButton(onClick = { assessmentExpanded = !assessmentExpanded }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        DropdownMenu(
                            expanded = assessmentExpanded,
                            onDismissRequest = { assessmentExpanded = false }
                        ) {
                            listOf("Tugas", "UH", "UTS", "UAS").forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type) },
                                    onClick = {
                                        assessmentType = type
                                        assessmentExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Score Input
                    OutlinedTextField(
                        value = scoreStr,
                        onValueChange = { scoreStr = it },
                        label = { Text("Nilai Angka (0-100)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Grade notes
                    OutlinedTextField(
                        value = gradeNotes,
                        onValueChange = { gradeNotes = it },
                        label = { Text("Keterangan Tambahan") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsedScore = scoreStr.toDoubleOrNull()
                        if (parsedScore != null && parsedScore in 0.0..100.0 && selectedStudentId != 0) {
                            viewModel.addGrade(
                                studentId = selectedStudentId,
                                studentName = selectedStudentName,
                                className = activeClass,
                                subjectName = activeSubject,
                                assessmentType = assessmentType,
                                score = parsedScore,
                                notes = gradeNotes
                            )
                            scoreStr = ""
                            gradeNotes = ""
                            showAddDialog = false
                        }
                    }
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun MiniScoreCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = color)
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(
    viewModel: TeacherAdminViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allJournals by viewModel.allJournals.collectAsState()
    val allClasses by viewModel.allClasses.collectAsState()

    var showFormDialog by remember { mutableStateOf(false) }

    // Form inputs
    var dateStr by remember { mutableStateOf(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))) }
    var selectedClass by remember { mutableStateOf("") }
    var subjectName by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var activitySummary by remember { mutableStateOf("") }
    var classSituation by remember { mutableStateOf("") }

    var classDropdownExpanded by remember { mutableStateOf(false) }

    val teacherName = currentUser?.name ?: "Guru"

    // Filter journals for this teacher
    val myJournals = allJournals.filter { it.teacherName == teacherName }

    // Initialize class
    LaunchedEffect(allClasses) {
        if (selectedClass.isEmpty() && allClasses.isNotEmpty()) {
            selectedClass = allClasses.first()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Jurnal Mengajar", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showFormDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Jurnal")
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            Text(
                text = "Riwayat Jurnal Mengajar Saya",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (myJournals.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Belum ada jurnal mengajar yang ditulis.", textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    items(myJournals) { journal ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "${journal.subjectName} (${journal.className})",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = journal.dateStr,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { viewModel.deleteJournal(journal.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                                    }
                                }

                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                                JournalField(label = "Topik Bahasan", value = journal.topic)
                                Spacer(modifier = Modifier.height(4.dp))
                                JournalField(label = "Kegiatan Pembelajaran", value = journal.activitySummary)
                                Spacer(modifier = Modifier.height(4.dp))
                                JournalField(label = "Kondisi Kelas", value = journal.classSituation)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        AlertDialog(
            onDismissRequest = { showFormDialog = false },
            title = { Text("Tulis Jurnal Mengajar") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = dateStr,
                        onValueChange = { dateStr = it },
                        label = { Text("Tanggal (yyyy-MM-dd)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Class Select dropdown
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = if (selectedClass.isEmpty()) "Pilih Kelas" else "Kelas $selectedClass",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Pilih Kelas") },
                            trailingIcon = {
                                IconButton(onClick = { classDropdownExpanded = !classDropdownExpanded }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        DropdownMenu(
                            expanded = classDropdownExpanded,
                            onDismissRequest = { classDropdownExpanded = false }
                        ) {
                            allClasses.forEach { cls ->
                                DropdownMenuItem(
                                    text = { Text("Kelas $cls") },
                                    onClick = {
                                        selectedClass = cls
                                        classDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = subjectName,
                        onValueChange = { subjectName = it },
                        label = { Text("Mata Pelajaran") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = topic,
                        onValueChange = { topic = it },
                        label = { Text("Pembahasan / Materi") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = activitySummary,
                        onValueChange = { activitySummary = it },
                        label = { Text("Ringkasan Kegiatan") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )

                    OutlinedTextField(
                        value = classSituation,
                        onValueChange = { classSituation = it },
                        label = { Text("Kondisi Kelas") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (selectedClass.isNotEmpty() && subjectName.isNotEmpty() && topic.isNotEmpty() && activitySummary.isNotEmpty()) {
                            viewModel.addJournal(
                                dateStr = dateStr,
                                className = selectedClass,
                                subjectName = subjectName,
                                topic = topic,
                                activitySummary = activitySummary,
                                classSituation = classSituation
                            )
                            subjectName = ""
                            topic = ""
                            activitySummary = ""
                            classSituation = ""
                            showFormDialog = false
                        }
                    }
                ) {
                    Text("Kirim Jurnal")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFormDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun JournalField(label: String, value: String) {
    Column {
        Text(text = label, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
        Text(text = value, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    viewModel: TeacherAdminViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allSchedules by viewModel.allSchedules.collectAsState()

    val teacherName = currentUser?.name ?: ""

    // Filter schedules for this teacher
    val mySchedules = allSchedules.filter { it.teacherName == teacherName }

    // Group schedules by Day Of Week
    val groupedSchedules = mySchedules.groupBy { it.dayOfWeek }
    val daysOrder = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Jadwal Mengajar Saya", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (mySchedules.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Anda belum memiliki jadwal mengajar terdaftar.\nHubungi admin untuk mengalokasikan jadwal.", textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    daysOrder.forEach { day ->
                        val daySchedules = groupedSchedules[day]
                        if (daySchedules != null) {
                            item {
                                Text(
                                    text = day,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    daySchedules.forEach { schedule ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(24.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(16.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(40.dp)
                                                            .background(MaterialTheme.colorScheme.secondaryContainer, shape = CircleShape),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(Icons.Default.Book, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(20.dp))
                                                    }
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                    Column {
                                                        Text(schedule.subjectName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                                        Text("Kelas: ${schedule.className}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .background(MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp))
                                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                                ) {
                                                    Text(
                                                        text = "${schedule.timeStart} - ${schedule.timeEnd}",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
