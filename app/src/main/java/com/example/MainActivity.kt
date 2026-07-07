package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.database.AppDatabase
import com.example.data.repository.TeacherAdminRepository
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.TeacherAdminViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Room Database and Repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = TeacherAdminRepository(database.teacherAdminDao())
        
        // Instantiate two ViewModels sharing the same Repository for concurrent multi-user sessions
        val primaryViewModel = TeacherAdminViewModel(repository)
        val secondaryViewModel = TeacherAdminViewModel(repository)

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MultiUserAppWrapper(
                    primaryViewModel = primaryViewModel,
                    secondaryViewModel = secondaryViewModel
                )
            }
        }
    }
}

@Composable
fun MultiUserAppWrapper(
    primaryViewModel: TeacherAdminViewModel,
    secondaryViewModel: TeacherAdminViewModel
) {
    var isSplitMode by remember { mutableStateOf(false) }
    var showControlPanel by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Responsive Layout: Automatically split horizontally in landscape, vertically in portrait
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isLandscape = maxWidth > maxHeight
            if (isSplitMode) {
                if (isLandscape) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.weight(1f)) {
                            PaneWrapper(
                                title = "Sesi 1 (Kiri)",
                                badgeColor = MaterialTheme.colorScheme.primary,
                                viewModel = primaryViewModel
                            )
                        }
                        VerticalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            thickness = 3.dp,
                            modifier = Modifier.fillMaxHeight()
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            PaneWrapper(
                                title = "Sesi 2 (Kanan)",
                                badgeColor = MaterialTheme.colorScheme.tertiary,
                                viewModel = secondaryViewModel
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.weight(1f)) {
                            PaneWrapper(
                                title = "Sesi 1 (Atas)",
                                badgeColor = MaterialTheme.colorScheme.primary,
                                viewModel = primaryViewModel
                            )
                        }
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            thickness = 3.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            PaneWrapper(
                                title = "Sesi 2 (Bawah)",
                                badgeColor = MaterialTheme.colorScheme.tertiary,
                                viewModel = secondaryViewModel
                            )
                        }
                    }
                }
            } else {
                // Full screen single user mode
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TeacherAdminApp(
                        viewModel = primaryViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }

        // Floating Control Pill
        MultiUserControlPill(
            primaryViewModel = primaryViewModel,
            secondaryViewModel = secondaryViewModel,
            isSplitMode = isSplitMode,
            onClick = { showControlPanel = true },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
        )

        // Multi-User Control Center Panel Dialog
        if (showControlPanel) {
            MultiUserControlDialog(
                isSplitMode = isSplitMode,
                onToggleSplitMode = { isSplitMode = !isSplitMode },
                primaryViewModel = primaryViewModel,
                secondaryViewModel = secondaryViewModel,
                onDismiss = { showControlPanel = false }
            )
        }
    }
}

@Composable
fun PaneWrapper(
    title: String,
    badgeColor: Color,
    viewModel: TeacherAdminViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    
    Column(modifier = modifier.fillMaxSize()) {
        // Custom session indicator bar
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
            modifier = Modifier.fillMaxWidth(),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(badgeColor, shape = CircleShape)
                    )
                    Text(
                        text = title,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = currentUser?.let { "${it.name} [${it.role}]" } ?: "Belum Login (Tap untuk Masuk)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = if (currentUser != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }
        }
        
        // App Content inside Scaffold to handle content margins
        Scaffold(modifier = Modifier.weight(1f)) { innerPadding ->
            TeacherAdminApp(
                viewModel = viewModel,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
fun MultiUserControlPill(
    primaryViewModel: TeacherAdminViewModel,
    secondaryViewModel: TeacherAdminViewModel,
    isSplitMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val u1 by primaryViewModel.currentUser.collectAsState()
    val u2 by secondaryViewModel.currentUser.collectAsState()
    
    val activeCount = (if (u1 != null) 1 else 0) + (if (u2 != null) 1 else 0)
    
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(50.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp),
        modifier = modifier
            .testTag("multi_user_control_pill")
            .height(50.dp)
            .wrapContentWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Group,
                contentDescription = "Multi-User Control Center",
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = if (isSplitMode) "Layar Belah Aktif" else "Multi-User Sesi",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            // Active session count badge
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary, shape = CircleShape)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "$activeCount Akun",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun MultiUserControlDialog(
    isSplitMode: Boolean,
    onToggleSplitMode: () -> Unit,
    primaryViewModel: TeacherAdminViewModel,
    secondaryViewModel: TeacherAdminViewModel,
    onDismiss: () -> Unit
) {
    val u1 by primaryViewModel.currentUser.collectAsState()
    val u2 by secondaryViewModel.currentUser.collectAsState()
    
    val s1 by primaryViewModel.currentScreen.collectAsState()
    val s2 by secondaryViewModel.currentScreen.collectAsState()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(vertical = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.People,
                        contentDescription = "Multi-User",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Text(
                    text = "Pusat Kendali Multi-User",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Aplikasi ini mendukung multi-user aktif secara bersamaan dengan sinkronisasi database Room real-time. Bagus digunakan untuk kolaborasi guru & admin.",
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                HorizontalDivider()

                // Active Sessions Info
                Text(
                    text = "Status Sesi Aktif saat Ini:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.Start)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Session 1
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(MaterialTheme.colorScheme.primary, shape = CircleShape)
                            )
                            Column {
                                Text(
                                    text = "Sesi Utama (Sesi 1)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = u1?.let { "${it.name} (${it.role})" } ?: "Belum Ada Pengguna (Silakan Login)",
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Session 2
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(MaterialTheme.colorScheme.tertiary, shape = CircleShape)
                            )
                            Column {
                                Text(
                                    text = "Sesi Kedua (Sesi 2)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                Text(
                                    text = u2?.let { "${it.name} (${it.role})" } ?: "Belum Ada Pengguna",
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                HorizontalDivider()

                // Actions Grid/List
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Toggle Split-Screen Button
                    Button(
                        onClick = {
                            onToggleSplitMode()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSplitMode) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = if (isSplitMode) Icons.Default.CloseFullscreen else Icons.Default.VerticalSplit,
                            contentDescription = "Toggle Split Screen"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isSplitMode) "Nonaktifkan Layar Belah" else "Aktifkan Mode Layar Belah",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Swap Sessions Button
                    FilledTonalButton(
                        onClick = {
                            val tempU = u1
                            val tempS = s1
                            primaryViewModel.importSession(u2, s2)
                            secondaryViewModel.importSession(tempU, tempS)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CompareArrows,
                            contentDescription = "Swap Sessions"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Tukar Posisi Sesi (1 ⇄ 2)", fontWeight = FontWeight.Bold)
                    }

                    // Copy Session (Sesi 1 to Sesi 2)
                    FilledTonalButton(
                        onClick = {
                            secondaryViewModel.importSession(u1, s1)
                        },
                        enabled = u1 != null,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy Sessions"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Salin Sesi 1 ke Sesi 2", fontWeight = FontWeight.Bold)
                    }
                }

                // Info card about Room sync
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = "Real-time sync info",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Setiap perubahan data (Absen/Nilai/Jurnal) disinkronisasikan secara instan ke Room SQLite sehingga kedua pengguna melihat data terbaru tanpa bentrok.",
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                // Close Button
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Tutup", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun TeacherAdminApp(
    viewModel: TeacherAdminViewModel,
    modifier: Modifier = Modifier
) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
            fadeIn() togetherWith fadeOut()
        },
        label = "ScreenTransition",
        modifier = modifier
    ) { screen ->
        when (screen) {
            AppScreen.LOGIN -> {
                LoginScreen(viewModel = viewModel)
            }
            AppScreen.DASHBOARD -> {
                if (currentUser?.role == "Admin") {
                    AdminDashboardScreen(viewModel = viewModel)
                } else {
                    TeacherDashboardScreen(viewModel = viewModel)
                }
            }
            AppScreen.ABSENSI -> {
                AttendanceScreen(viewModel = viewModel)
            }
            AppScreen.NILAI -> {
                GradesScreen(viewModel = viewModel)
            }
            AppScreen.JURNAL -> {
                JournalScreen(viewModel = viewModel)
            }
            AppScreen.JADWAL -> {
                ScheduleScreen(viewModel = viewModel)
            }
            AppScreen.REKAP_ABSEN_BULANAN -> {
                RekapAbsenBulananScreen(viewModel = viewModel)
            }
            AppScreen.REKAP_ABSEN_SEMESTER -> {
                RekapAbsenSemesterScreen(viewModel = viewModel)
            }
            AppScreen.REKAP_NILAI_MURID -> {
                RekapNilaiMuridScreen(viewModel = viewModel)
            }
            AppScreen.REKAP_NILAI_KELAS -> {
                RekapNilaiKelasScreen(viewModel = viewModel)
            }
            AppScreen.LEGER_NILAI -> {
                LegerNilaiScreen(viewModel = viewModel)
            }
            AppScreen.MATA_PELAJARAN -> {
                MataPelajaranScreen(viewModel = viewModel)
            }
            else -> {
                LoginScreen(viewModel = viewModel)
            }
        }
    }
}
