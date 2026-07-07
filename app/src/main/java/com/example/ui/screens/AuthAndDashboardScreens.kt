package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.entities.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.TeacherAdminViewModel

@Composable
fun LoginScreen(
    viewModel: TeacherAdminViewModel,
    modifier: Modifier = Modifier
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val loginError by viewModel.loginError.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // App Hero Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(bottom = 20.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.teacher_hero),
                    contentDescription = "Academic Hero Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Overlay for better legibility
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)),
                                startY = 100f
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "ADMINISTRASI GURU",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Sistem Integrasi Sekolah Real-Time",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                }
            }
        }

        Text(
            text = "Selamat Datang",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        
        Text(
            text = "Masuk ke portal administrasi sekolah Anda",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Error message card
        if (loginError != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Error icon",
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = loginError ?: "",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Username Field
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "User icon") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("username_input")
                .padding(bottom = 12.dp),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        // Password Field
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password icon") },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password"
                    )
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("password_input")
                .padding(bottom = 24.dp),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        // Login Button
        Button(
            onClick = { viewModel.login(username, password) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("login_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Icon(Icons.Default.Login, contentDescription = "Login Action")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Masuk Portal", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Demo login credentials assistant
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "Demo credentials",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Petunjuk Login Demo:",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• Admin: admin / admin123\n• Guru Bahasa: guru / guru123\n• Guru Matematika: guru2 / guru123",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: TeacherAdminViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val allStudents by viewModel.allStudents.collectAsState()
    val allSchedules by viewModel.allSchedules.collectAsState()
    val allJournals by viewModel.allJournals.collectAsState()
    val allGrades by viewModel.allGrades.collectAsState()

    var activeTab by remember { mutableStateOf(0) } // 0: Overview, 1: Kelola Guru, 2: Kelola Siswa, 3: Kelola Jadwal
    val context = androidx.compose.ui.platform.LocalContext.current
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var changePasswordError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Dashboard Admin", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(currentUser?.name ?: "Administrator", fontSize = 12.sp, style = MaterialTheme.typography.bodySmall)
                    }
                },
                actions = {
                    IconButton(onClick = { showChangePasswordDialog = true }) {
                        Icon(Icons.Default.Lock, contentDescription = "Ubah Password")
                    }
                    IconButton(onClick = { viewModel.logout() }) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Ringkasan") },
                    label = { Text("Overview") }
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    icon = { Icon(Icons.Default.People, contentDescription = "Kelola Guru") },
                    label = { Text("Guru") }
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    icon = { Icon(Icons.Default.School, contentDescription = "Kelola Siswa") },
                    label = { Text("Siswa") }
                )
                NavigationBarItem(
                    selected = activeTab == 3,
                    onClick = { activeTab = 3 },
                    icon = { Icon(Icons.Default.CalendarToday, contentDescription = "Kelola Jadwal") },
                    label = { Text("Jadwal") }
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (activeTab) {
                0 -> AdminOverviewTab(
                    viewModel = viewModel,
                    teachersCount = allUsers.filter { it.role == "Guru" }.size,
                    studentsCount = allStudents.size,
                    schedulesCount = allSchedules.size,
                    journalsCount = allJournals.size,
                    averageGrade = if (allGrades.isEmpty()) 0.0 else allGrades.map { it.score }.average()
                )
                1 -> AdminManageTeachersTab(viewModel = viewModel, users = allUsers)
                2 -> AdminManageStudentsTab(viewModel = viewModel, students = allStudents)
                3 -> AdminManageSchedulesTab(viewModel = viewModel, schedules = allSchedules, teachers = allUsers)
            }
        }
    }

    if (showChangePasswordDialog) {
        ChangePasswordDialog(
            onDismiss = { showChangePasswordDialog = false },
            onSubmit = { newPass ->
                viewModel.updatePassword(
                    newPassword = newPass,
                    onSuccess = {
                        android.widget.Toast.makeText(context, "Password berhasil diubah!", android.widget.Toast.LENGTH_SHORT).show()
                        showChangePasswordDialog = false
                    },
                    onError = { err ->
                        changePasswordError = err
                    }
                )
            },
            error = changePasswordError,
            clearError = { changePasswordError = null }
        )
    }
}

@Composable
fun AdminOverviewTab(
    viewModel: TeacherAdminViewModel,
    teachersCount: Int,
    studentsCount: Int,
    schedulesCount: Int,
    journalsCount: Int,
    averageGrade: Double
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Statistik Sekolah",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Total Guru",
                    value = teachersCount.toString(),
                    icon = Icons.Default.People,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Total Siswa",
                    value = studentsCount.toString(),
                    icon = Icons.Default.School,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Jadwal Aktif",
                    value = schedulesCount.toString(),
                    icon = Icons.Default.CalendarMonth,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Rerata Nilai",
                    value = String.format("%.1f", averageGrade),
                    icon = Icons.Default.Grade,
                    color = Color(0xFFE65100), // Rich orange
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            StatCard(
                title = "Total Jurnal Mengajar Diserahkan",
                value = "$journalsCount Jurnal",
                icon = Icons.Default.MenuBook,
                color = Color(0xFF2E7D32), // Deep green
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Pusat Laporan & Rekap Akademik",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PolishFeatureCard(
                        title = "Rekap Bulanan",
                        subtitle = "Absensi bulanan kelas",
                        icon = "📅",
                        iconBg = Color(0xFFEFF6FF), // blue-50
                        onClick = { viewModel.navigateTo(AppScreen.REKAP_ABSEN_BULANAN) },
                        modifier = Modifier.weight(1f)
                    )
                    PolishFeatureCard(
                        title = "Rekap Semester",
                        subtitle = "Absensi per semester",
                        icon = "🗓️",
                        iconBg = Color(0xFFEEF2FF), // indigo-50
                        onClick = { viewModel.navigateTo(AppScreen.REKAP_ABSEN_SEMESTER) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PolishFeatureCard(
                        title = "Nilai per Murid",
                        subtitle = "Rapor capaian siswa",
                        icon = "👨‍🎓",
                        iconBg = Color(0xFFFFF1F2), // rose-50
                        onClick = { viewModel.navigateTo(AppScreen.REKAP_NILAI_MURID) },
                        modifier = Modifier.weight(1f)
                    )
                    PolishFeatureCard(
                        title = "Nilai per Kelas",
                        subtitle = "Rekap nilai per kelas",
                        icon = "🏫",
                        iconBg = Color(0xFFF5F3FF), // purple-50
                        onClick = { viewModel.navigateTo(AppScreen.REKAP_NILAI_KELAS) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PolishFeatureCard(
                        title = "Leger Nilai",
                        subtitle = "Format leger excel",
                        icon = "📑",
                        iconBg = Color(0xFFFFF7ED), // orange-50
                        onClick = { viewModel.navigateTo(AppScreen.LEGER_NILAI) },
                        modifier = Modifier.weight(1f)
                    )
                    PolishFeatureCard(
                        title = "Mata Pelajaran",
                        subtitle = "Kurikulum & mapel",
                        icon = "📚",
                        iconBg = Color(0xFFECFEFF), // cyan-50
                        onClick = { viewModel.navigateTo(AppScreen.MATA_PELAJARAN) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Selamat Datang di Portal Admin",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Gunakan tab navigasi di bawah untuk mengelola database Guru, Siswa, dan Jadwal Pelajaran secara real-time. Semua data terintegrasi langsung dengan akun Guru.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(color.copy(alpha = 0.15f), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(text = value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                Text(text = title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminManageTeachersTab(
    viewModel: TeacherAdminViewModel,
    users: List<User>
) {
    var showDialog by remember { mutableStateOf(false) }
    var newUsername by remember { mutableStateOf("") }
    var newName by remember { mutableStateOf("") }
    var isBulkMode by remember { mutableStateOf(false) }
    var bulkText by remember { mutableStateOf("") }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Guru")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Kelola Guru & Staf",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                val teachersOnly = users.filter { it.role == "Guru" }
                if (teachersOnly.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Belum ada data guru.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    items(teachersOnly) { teacher ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(
                                                MaterialTheme.colorScheme.primaryContainer,
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = teacher.name.take(1).uppercase(),
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(text = teacher.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text(text = "Username: ${teacher.username}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                IconButton(onClick = { viewModel.deleteUser(teacher.username) }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Hapus Guru",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { 
                showDialog = false 
                isBulkMode = false
                bulkText = ""
            },
            title = { Text("Tambah Guru Baru") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (!isBulkMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { isBulkMode = false }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Input Satu",
                                color = if (!isBulkMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (isBulkMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { isBulkMode = true }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Paste Banyak",
                                color = if (isBulkMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    if (!isBulkMode) {
                        OutlinedTextField(
                            value = newName,
                            onValueChange = { newName = it },
                            label = { Text("Nama Lengkap (Gelar)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = newUsername,
                            onValueChange = { newUsername = it },
                            label = { Text("Username Login") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Text("Password default guru baru adalah: 123", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Text(
                            text = "Satu baris per guru. Format: Nama, Username (opsional). Pisahkan dengan koma atau tab.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = bulkText,
                            onValueChange = { bulkText = it },
                            placeholder = { Text("Bpk. Ahmad Suherman, ahmad\nIbu Siti Aminah, siti\nBudi Utomo") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            maxLines = 10
                        )
                        Text("Password default semua guru baru adalah: 123", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isBulkMode) {
                            if (bulkText.isNotEmpty()) {
                                val lines = bulkText.split("\n")
                                lines.forEach { line ->
                                    val trimmedLine = line.trim()
                                    if (trimmedLine.isNotEmpty()) {
                                        val parts = trimmedLine.split(Regex("[,;\t]")).map { it.trim() }.filter { it.isNotEmpty() }
                                        if (parts.isNotEmpty()) {
                                            val name = parts[0]
                                            val username = if (parts.size >= 2) {
                                                parts[1]
                                            } else {
                                                name.lowercase()
                                                    .replace(Regex("[^a-z0-9]"), "")
                                                    .take(15)
                                            }
                                            if (name.isNotEmpty() && username.isNotEmpty()) {
                                                viewModel.addUser(username, name, "Guru")
                                            }
                                        }
                                    }
                                }
                                bulkText = ""
                                showDialog = false
                            }
                        } else {
                            if (newName.isNotEmpty() && newUsername.isNotEmpty()) {
                                viewModel.addUser(newUsername, newName, "Guru")
                                newName = ""
                                newUsername = ""
                                showDialog = false
                            }
                        }
                    }
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { 
                        showDialog = false 
                        isBulkMode = false
                        bulkText = ""
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminManageStudentsTab(
    viewModel: TeacherAdminViewModel,
    students: List<Student>
) {
    var showDialog by remember { mutableStateOf(false) }
    var nisn by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("") }
    var isBulkMode by remember { mutableStateOf(false) }
    var bulkText by remember { mutableStateOf("") }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Siswa")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Kelola Siswa",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (students.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Belum ada data siswa.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    items(students) { student ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(
                                                MaterialTheme.colorScheme.secondaryContainer,
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = student.className,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(text = student.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text(text = "NISN: ${student.nisn}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                IconButton(onClick = { viewModel.deleteStudent(student.id) }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Hapus Siswa",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { 
                showDialog = false 
                isBulkMode = false
                bulkText = ""
            },
            title = { Text("Tambah Siswa Baru") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (!isBulkMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { isBulkMode = false }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Input Satu",
                                color = if (!isBulkMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (isBulkMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { isBulkMode = true }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Paste Banyak",
                                color = if (isBulkMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    if (!isBulkMode) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Nama Siswa") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = nisn,
                            onValueChange = { nisn = it },
                            label = { Text("NISN") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = className,
                            onValueChange = { className = it },
                            label = { Text("Kelas (e.g. XII-A, XII-B)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    } else {
                        Text(
                            text = "Satu baris per siswa. Format: Nama, NISN, Kelas. Pisahkan dengan koma atau tab.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = bulkText,
                            onValueChange = { bulkText = it },
                            placeholder = { Text("Budi Susanto, 10293812, XI-IPA 2\nSiti Rahma, 10293813, XI-IPA 2") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            maxLines = 10
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isBulkMode) {
                            if (bulkText.isNotEmpty()) {
                                val lines = bulkText.split("\n")
                                lines.forEach { line ->
                                    val trimmedLine = line.trim()
                                    if (trimmedLine.isNotEmpty()) {
                                        val parts = trimmedLine.split(Regex("[,;\t]")).map { it.trim() }.filter { it.isNotEmpty() }
                                        if (parts.size >= 3) {
                                            var detectedNisn = ""
                                            var detectedName = ""
                                            var detectedClass = ""
                                            
                                            // 1. Identify NISN: part with mostly digits
                                            val nisnPart = parts.firstOrNull { it.all { char -> char.isDigit() } }
                                            if (nisnPart != null) {
                                                detectedNisn = nisnPart
                                            }
                                            
                                            // 2. Identify Class: part containing X, XI, XII, class, or short, and is not the NISN
                                            val remainingParts = parts.filter { it != nisnPart }
                                            val classPart = remainingParts.firstOrNull { 
                                                it.contains(Regex("^(X|XI|XII|Kelas|kelas|10|11|12|x|xi|xii)", RegexOption.IGNORE_CASE)) || it.length <= 8
                                            }
                                            if (classPart != null) {
                                                detectedClass = classPart
                                            }
                                            
                                            // 3. Name is the remaining part
                                            val namePart = remainingParts.firstOrNull { it != classPart }
                                            if (namePart != null) {
                                                detectedName = namePart
                                            }
                                            
                                            // Fallback if anything is empty
                                            if (detectedNisn.isEmpty()) detectedNisn = parts.getOrNull(0) ?: ""
                                            if (detectedName.isEmpty()) detectedName = parts.getOrNull(1) ?: ""
                                            if (detectedClass.isEmpty()) detectedClass = parts.getOrNull(2) ?: ""
                                            
                                            if (detectedName.isNotEmpty() && detectedNisn.isNotEmpty() && detectedClass.isNotEmpty()) {
                                                viewModel.addStudent(detectedNisn, detectedName, detectedClass)
                                            }
                                        }
                                    }
                                }
                                bulkText = ""
                                showDialog = false
                            }
                        } else {
                            if (name.isNotEmpty() && nisn.isNotEmpty() && className.isNotEmpty()) {
                                viewModel.addStudent(nisn, name, className)
                                name = ""
                                nisn = ""
                                className = ""
                                showDialog = false
                            }
                        }
                    }
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { 
                        showDialog = false 
                        isBulkMode = false
                        bulkText = ""
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminManageSchedulesTab(
    viewModel: TeacherAdminViewModel,
    schedules: List<Schedule>,
    teachers: List<User>
) {
    var showDialog by remember { mutableStateOf(false) }
    var selectedDay by remember { mutableStateOf("Senin") }
    var timeStart by remember { mutableStateOf("07:30") }
    var timeEnd by remember { mutableStateOf("09:00") }
    var className by remember { mutableStateOf("") }
    var subjectName by remember { mutableStateOf("") }
    var selectedTeacherName by remember { mutableStateOf("") }

    val daysList = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")
    val teachersOnly = teachers.filter { it.role == "Guru" }

    // Dropdowns state
    var dayDropdownExpanded by remember { mutableStateOf(false) }
    var teacherDropdownExpanded by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { 
                    if (teachersOnly.isNotEmpty()) {
                        selectedTeacherName = teachersOnly.first().name
                    }
                    showDialog = true 
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Jadwal")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Kelola Jadwal Mengajar",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (schedules.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Belum ada data jadwal.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    items(schedules) { schedule ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .background(
                                                MaterialTheme.colorScheme.tertiaryContainer,
                                                shape = RoundedCornerShape(8.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = schedule.dayOfWeek.take(3),
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                fontSize = 11.sp
                                            )
                                            Text(
                                                text = schedule.className,
                                                fontWeight = FontWeight.Normal,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                fontSize = 9.sp
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(text = schedule.subjectName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text(text = "Guru: ${schedule.teacherName}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(text = "Waktu: ${schedule.timeStart} - ${schedule.timeEnd}", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                                IconButton(onClick = { viewModel.deleteSchedule(schedule.id) }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Hapus Jadwal",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Tambah Jadwal Mengajar") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Day Dropdown
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedDay,
                            onValueChange = {},
                            label = { Text("Hari") },
                            readOnly = true,
                            trailingIcon = {
                                IconButton(onClick = { dayDropdownExpanded = !dayDropdownExpanded }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        DropdownMenu(
                            expanded = dayDropdownExpanded,
                            onDismissRequest = { dayDropdownExpanded = false }
                        ) {
                            daysList.forEach { day ->
                                DropdownMenuItem(
                                    text = { Text(day) },
                                    onClick = {
                                        selectedDay = day
                                        dayDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Times
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = timeStart,
                            onValueChange = { timeStart = it },
                            label = { Text("Jam Mulai") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = timeEnd,
                            onValueChange = { timeEnd = it },
                            label = { Text("Jam Selesai") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    // Class Name & Subject Name
                    OutlinedTextField(
                        value = className,
                        onValueChange = { className = it },
                        label = { Text("Kelas (e.g. XII-A)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = subjectName,
                        onValueChange = { subjectName = it },
                        label = { Text("Mata Pelajaran") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Teacher Dropdown
                    if (teachersOnly.isEmpty()) {
                        Text("Belum ada akun guru. Silakan tambah guru terlebih dahulu.", color = MaterialTheme.colorScheme.error)
                    } else {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = selectedTeacherName,
                                onValueChange = {},
                                label = { Text("Guru Pengajar") },
                                readOnly = true,
                                trailingIcon = {
                                    IconButton(onClick = { teacherDropdownExpanded = !teacherDropdownExpanded }) {
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            DropdownMenu(
                                expanded = teacherDropdownExpanded,
                                onDismissRequest = { teacherDropdownExpanded = false }
                            ) {
                                teachersOnly.forEach { t ->
                                    DropdownMenuItem(
                                        text = { Text(t.name) },
                                        onClick = {
                                            selectedTeacherName = t.name
                                            teacherDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (className.isNotEmpty() && subjectName.isNotEmpty() && selectedTeacherName.isNotEmpty()) {
                            viewModel.addSchedule(selectedDay, timeStart, timeEnd, className, subjectName, selectedTeacherName)
                            className = ""
                            subjectName = ""
                            showDialog = false
                        }
                    }
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherDashboardScreen(
    viewModel: TeacherAdminViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allSchedules by viewModel.allSchedules.collectAsState()
    val allGrades by viewModel.allGrades.collectAsState()
    val allJournals by viewModel.allJournals.collectAsState()

    // Filter schedules for this teacher
    val teacherName = currentUser?.name ?: ""
    val mySchedules = allSchedules.filter { it.teacherName == teacherName }
    val myGradesCount = allGrades.filter { it.subjectName in mySchedules.map { s -> s.subjectName } }.size
    val myJournalsCount = allJournals.filter { it.teacherName == teacherName }.size

    val context = androidx.compose.ui.platform.LocalContext.current
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var changePasswordError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 0.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .statusBarsPadding()
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val initials = currentUser?.name?.split(" ")
                                ?.filter { it.isNotEmpty() }
                                ?.take(2)
                                ?.map { it.first().uppercase() }
                                ?.joinToString("") ?: "G"
                            
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(MaterialTheme.colorScheme.primary, shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            Column {
                                Text(
                                    text = currentUser?.name ?: "Bpk. Ahmad Suherman",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (currentUser?.role == "Admin") "ADMINISTRATOR" else "GURU AKADEMIK",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant, shape = CircleShape)
                                    .clickable { showChangePasswordDialog = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Ubah Password",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant, shape = CircleShape)
                                    .clickable { viewModel.logout() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Logout,
                                    contentDescription = "Logout",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Highlight Schedule Card
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "Jadwal Mengajar",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Lihat Semua",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { viewModel.navigateTo(AppScreen.JADWAL) }
                        )
                    }
                    
                    val activeSchedule = mySchedules.firstOrNull()
                    if (activeSchedule != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "SEDANG BERLANGSUNG",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = activeSchedule.subjectName,
                                        color = Color.White,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    Color.White.copy(alpha = 0.2f),
                                                    shape = RoundedCornerShape(6.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "Kelas ${activeSchedule.className}",
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(
                                            text = "${activeSchedule.timeStart} — ${activeSchedule.timeEnd} WIB",
                                            color = Color.White.copy(alpha = 0.9f),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.People,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.8f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Sistem Kelas Terintegrasi Real-Time",
                                            color = Color.White.copy(alpha = 0.8f),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Empty schedule banner matching style
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "TIDAK ADA JADWAL AKTIF",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Mulai Jadwal Pelajaran",
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Hubungi Admin untuk mendaftarkan jadwal mengajar Anda di kelas.",
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Button(
                                        onClick = { viewModel.navigateTo(AppScreen.JADWAL) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = MaterialTheme.colorScheme.primary),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Text("Lihat Semua Jadwal", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick stats row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MiniStatCard(
                        title = "Jadwal",
                        value = "${mySchedules.size} Sesi",
                        icon = Icons.Default.CalendarToday,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatCard(
                        title = "Nilai",
                        value = "$myGradesCount Record",
                        icon = Icons.Default.Grade,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatCard(
                        title = "Jurnal",
                        value = "$myJournalsCount Catatan",
                        icon = Icons.Default.MenuBook,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Administration Panel Feature Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Panel Administrasi",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.5.sp
                    )
                    
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PolishFeatureCard(
                                title = "Absensi",
                                subtitle = "Input & Rekap Harian",
                                icon = "📝",
                                iconBg = Color(0xFFEFF6FF), // blue-50
                                onClick = { viewModel.navigateTo(AppScreen.ABSENSI) },
                                modifier = Modifier.weight(1f)
                            )
                            PolishFeatureCard(
                                title = "Input Nilai",
                                subtitle = "Format Rapor & UTS",
                                icon = "📊",
                                iconBg = Color(0xFFECFDF5), // emerald-50
                                onClick = { viewModel.navigateTo(AppScreen.NILAI) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PolishFeatureCard(
                                title = "Jurnal",
                                subtitle = "Catatan Pembelajaran",
                                icon = "📔",
                                iconBg = Color(0xFFFEF3C7), // amber-50
                                onClick = { viewModel.navigateTo(AppScreen.JURNAL) },
                                modifier = Modifier.weight(1f)
                            )
                            
                            // Live Status Sync matching HTML
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(130.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(Color.White.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("☁️", fontSize = 16.sp)
                                    }
                                    Column {
                                        Text(
                                            text = "Status Sync",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .background(Color(0xFF34D399), shape = CircleShape)
                                            )
                                            Text(
                                                text = "TERHUBUNG",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF94A3B8),
                                                letterSpacing = 0.5.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Reports & Academic Panel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Pusat Laporan & Rekap Akademik",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.5.sp
                    )
                    
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PolishFeatureCard(
                                title = "Rekap Bulanan",
                                subtitle = "Absensi bulanan kelas",
                                icon = "📅",
                                iconBg = Color(0xFFEFF6FF), // blue-50
                                onClick = { viewModel.navigateTo(AppScreen.REKAP_ABSEN_BULANAN) },
                                modifier = Modifier.weight(1f)
                            )
                            PolishFeatureCard(
                                title = "Rekap Semester",
                                subtitle = "Absensi per semester",
                                icon = "🗓️",
                                iconBg = Color(0xFFEEF2FF), // indigo-50
                                onClick = { viewModel.navigateTo(AppScreen.REKAP_ABSEN_SEMESTER) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PolishFeatureCard(
                                title = "Nilai per Murid",
                                subtitle = "Rapor capaian siswa",
                                icon = "👨‍🎓",
                                iconBg = Color(0xFFFFF1F2), // rose-50
                                onClick = { viewModel.navigateTo(AppScreen.REKAP_NILAI_MURID) },
                                modifier = Modifier.weight(1f)
                            )
                            PolishFeatureCard(
                                title = "Nilai per Kelas",
                                subtitle = "Rekap nilai per kelas",
                                icon = "🏫",
                                iconBg = Color(0xFFF5F3FF), // purple-50
                                onClick = { viewModel.navigateTo(AppScreen.REKAP_NILAI_KELAS) },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PolishFeatureCard(
                                title = "Leger Nilai",
                                subtitle = "Format leger excel",
                                icon = "📑",
                                iconBg = Color(0xFFFFF7ED), // orange-50
                                onClick = { viewModel.navigateTo(AppScreen.LEGER_NILAI) },
                                modifier = Modifier.weight(1f)
                            )
                            PolishFeatureCard(
                                title = "Mata Pelajaran",
                                subtitle = "Kurikulum & mapel",
                                icon = "📚",
                                iconBg = Color(0xFFECFEFF), // cyan-50
                                onClick = { viewModel.navigateTo(AppScreen.MATA_PELAJARAN) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showChangePasswordDialog) {
        ChangePasswordDialog(
            onDismiss = { showChangePasswordDialog = false },
            onSubmit = { newPass ->
                viewModel.updatePassword(
                    newPassword = newPass,
                    onSuccess = {
                        android.widget.Toast.makeText(context, "Password berhasil diubah!", android.widget.Toast.LENGTH_SHORT).show()
                        showChangePasswordDialog = false
                    },
                    onError = { err ->
                        changePasswordError = err
                    }
                )
            },
            error = changePasswordError,
            clearError = { changePasswordError = null }
        )
    }
}

@Composable
fun PolishFeatureCard(
    title: String,
    subtitle: String,
    icon: String,
    iconBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(130.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(iconBg, shape = RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 16.sp)
            }
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun MiniStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(text = title, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun ChangePasswordDialog(
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit,
    error: String?,
    clearError: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = {
            onDismiss()
            clearError()
        },
        title = {
            Text("Ubah Password Anda", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Silakan masukkan password baru Anda. Password minimal terdiri dari 3 karakter.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val displayError = error ?: localError
                if (displayError != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Error,
                                contentDescription = "Error",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = displayError,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = password,
                    onValueChange = { 
                        password = it
                        localError = null
                        clearError()
                    },
                    label = { Text("Password Baru") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password"
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { 
                        confirmPassword = it
                        localError = null
                        clearError()
                    },
                    label = { Text("Konfirmasi Password Baru") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                            Icon(
                                imageVector = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (confirmPasswordVisible) "Hide password" else "Show password"
                            )
                        }
                    },
                    visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (password.length < 3) {
                        localError = "Password minimal 3 karakter!"
                    } else if (password != confirmPassword) {
                        localError = "Password konfirmasi tidak cocok!"
                    } else {
                        onSubmit(password)
                    }
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Ubah Password")
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    clearError()
                }
            ) {
                Text("Batal")
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

