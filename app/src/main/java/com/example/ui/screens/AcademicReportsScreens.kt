package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.data.entities.Attendance
import com.example.data.entities.Grade
import com.example.data.entities.Student
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.TeacherAdminViewModel
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// --- EXPORT AND SHARING HELPER ---
object ReportExporter {

    fun shareFile(context: Context, file: File, mimeType: String) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "com.example.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Simpan/Bagikan Laporan"))
        } catch (e: Exception) {
            Toast.makeText(context, "Gagal membagikan file: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    fun exportToExcel(context: Context, fileName: String, headers: List<String>, rows: List<List<String>>) {
        try {
            val csvContent = java.lang.StringBuilder()
            // Add BOM for Excel UTF-8 compatibility
            csvContent.append('\ufeff')
            csvContent.append(headers.joinToString(",") { "\"$it\"" }).append("\n")
            rows.forEach { row ->
                csvContent.append(row.joinToString(",") { "\"$it\"" }).append("\n")
            }

            val file = File(context.cacheDir, fileName)
            file.writeText(csvContent.toString(), Charsets.UTF_8)
            Toast.makeText(context, "Excel (CSV) Berhasil Dibuat!", Toast.LENGTH_SHORT).show()
            shareFile(context, file, "text/csv")
        } catch (e: Exception) {
            Toast.makeText(context, "Gagal membuat Excel: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    fun exportToPdf(context: Context, fileName: String, title: String, subtitle: String, headers: List<String>, rows: List<List<String>>) {
        try {
            val pdfDocument = PdfDocument()
            val pageWidth = 595 // A4 width
            val pageHeight = 842 // A4 height
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas
            val paint = Paint()

            // Header Background Accent
            paint.color = AndroidColor.parseColor("#1E3A8A") // Primary Dark Blue
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), 110f, paint)

            // Header Text
            paint.color = AndroidColor.WHITE
            paint.textSize = 18f
            paint.isFakeBoldText = true
            canvas.drawText(title, 30f, 45f, paint)

            paint.textSize = 10f
            paint.isFakeBoldText = false
            paint.color = AndroidColor.parseColor("#93C5FD") // Light blue
            canvas.drawText(subtitle, 30f, 65f, paint)

            paint.color = AndroidColor.parseColor("#E0F2FE")
            paint.textSize = 8f
            canvas.drawText("Dicetak pada: ${LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))} WIB", 30f, 85f, paint)

            // Table Settings
            val startY = 140f
            val startX = 30f
            val tableWidth = pageWidth - 60f
            val numCols = headers.size
            val colWidth = tableWidth / numCols
            var currentY = startY

            // Draw Table Headers Background
            paint.color = AndroidColor.parseColor("#F1F5F9") // Slate light
            canvas.drawRect(startX, currentY - 15f, startX + tableWidth, currentY + 12f, paint)

            // Draw Table Headers Text
            paint.color = AndroidColor.parseColor("#0F172A") // Dark Slate
            paint.isFakeBoldText = true
            paint.textSize = 9f
            headers.forEachIndexed { idx, header ->
                canvas.drawText(header, startX + (idx * colWidth) + 5f, currentY, paint)
            }

            // Draw Table Headers Border line
            paint.color = AndroidColor.parseColor("#CBD5E1")
            paint.strokeWidth = 1f
            canvas.drawLine(startX, currentY + 12f, startX + tableWidth, currentY + 12f, paint)

            currentY += 25f

            // Draw Rows
            paint.isFakeBoldText = false
            paint.textSize = 8.5f
            rows.forEachIndexed { rowIdx, row ->
                // Alternating row backgrounds
                if (rowIdx % 2 == 1) {
                    paint.color = AndroidColor.parseColor("#F8FAFC")
                    canvas.drawRect(startX, currentY - 15f, startX + tableWidth, currentY + 10f, paint)
                }

                paint.color = AndroidColor.parseColor("#334155")
                row.forEachIndexed { colIdx, cell ->
                    // Truncate text if it's too long
                    val textToDraw = if (cell.length > 22) cell.take(19) + "..." else cell
                    canvas.drawText(textToDraw, startX + (colIdx * colWidth) + 5f, currentY, paint)
                }

                // Divider line between rows
                paint.color = AndroidColor.parseColor("#E2E8F0")
                canvas.drawLine(startX, currentY + 10f, startX + tableWidth, currentY + 10f, paint)

                currentY += 24f

                // Prevent overflow on single page (for prototype completeness)
                if (currentY > pageHeight - 50) {
                    return@forEachIndexed
                }
            }

            // Footer
            paint.color = AndroidColor.parseColor("#94A3B8")
            paint.textSize = 7.5f
            canvas.drawText("Halaman 1 dari 1 — GuruKita Academic Portal", startX, pageHeight - 25f, paint)

            pdfDocument.finishPage(page)

            val file = File(context.cacheDir, fileName)
            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream)
            pdfDocument.close()
            outputStream.close()

            Toast.makeText(context, "PDF Berhasil Dibuat!", Toast.LENGTH_SHORT).show()
            shareFile(context, file, "application/pdf")
        } catch (e: Exception) {
            Toast.makeText(context, "Gagal membuat PDF: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }
}

// --- COMMON HEADER FOR REPORT SCREENS ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreenHeader(
    title: String,
    onBack: () -> Unit,
    onExportPdf: () -> Unit,
    onExportExcel: () -> Unit
) {
    TopAppBar(
        title = {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
            }
        },
        actions = {
            IconButton(onClick = onExportPdf) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = "Export PDF", tint = MaterialTheme.colorScheme.error)
            }
            IconButton(onClick = onExportExcel) {
                Icon(Icons.Default.TableView, contentDescription = "Export Excel", tint = Color(0xFF10B981))
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    )
}

// --- SCREEN 1: REKAP ABSEN BULANAN ---
@Composable
fun RekapAbsenBulananScreen(viewModel: TeacherAdminViewModel) {
    val context = LocalContext.current
    val allStudents by viewModel.allStudents.collectAsState()
    val allAttendance by viewModel.allAttendance.collectAsState()
    val classes by viewModel.allClasses.collectAsState()

    var selectedClass by remember { mutableStateOf("") }
    var selectedMonth by remember { mutableStateOf("07") } // Default July (Month string format 'MM')
    
    val months = listOf(
        "01" to "Januari", "02" to "Februari", "03" to "Maret", "04" to "April",
        "05" to "Mei", "06" to "Juni", "07" to "Juli", "08" to "Agustus",
        "09" to "September", "10" to "Oktober", "11" to "November", "12" to "Desember"
    )

    LaunchedEffect(classes) {
        if (classes.isNotEmpty() && selectedClass.isEmpty()) {
            selectedClass = classes.first()
        }
    }

    val studentsInClass = allStudents.filter { it.className == selectedClass }
    
    // Calculate report statistics
    val reportData = remember(studentsInClass, allAttendance, selectedMonth) {
        studentsInClass.map { student ->
            val attendanceForStudent = allAttendance.filter {
                it.studentId == student.id &&
                it.dateStr.split("-").getOrNull(1) == selectedMonth
            }
            val hadir = attendanceForStudent.count { it.status == "Hadir" }
            val sakit = attendanceForStudent.count { it.status == "Sakit" }
            val izin = attendanceForStudent.count { it.status == "Izin" }
            val alpa = attendanceForStudent.count { it.status == "Alpa" }
            val totalDays = attendanceForStudent.size
            val rate = if (totalDays > 0) (hadir.toDouble() / totalDays * 100).toInt() else 100
            
            RowDataAbsen(
                student = student,
                hadir = hadir,
                sakit = sakit,
                izin = izin,
                alpa = alpa,
                rate = rate
            )
        }
    }

    val monthName = months.find { it.first == selectedMonth }?.second ?: "Pilihan"

    Scaffold(
        topBar = {
            ReportScreenHeader(
                title = "Rekap Absen Bulanan",
                onBack = { viewModel.navigateTo(AppScreen.DASHBOARD) },
                onExportPdf = {
                    val headers = listOf("No", "Nama Siswa", "NISN", "Hadir", "Sakit", "Izin", "Alpa", "Persen")
                    val rows = reportData.mapIndexed { idx, item ->
                        listOf(
                            (idx + 1).toString(),
                            item.student.name,
                            item.student.nisn,
                            item.hadir.toString(),
                            item.sakit.toString(),
                            item.izin.toString(),
                            item.alpa.toString(),
                            "${item.rate}%"
                        )
                    }
                    ReportExporter.exportToPdf(
                        context = context,
                        fileName = "Rekap_Absen_Bulanan_${selectedClass}_${monthName}.pdf",
                        title = "REKAPITULASI ABSENSI BULANAN SISWA",
                        subtitle = "Kelas: $selectedClass | Bulan: $monthName 2026",
                        headers = headers,
                        rows = rows
                    )
                },
                onExportExcel = {
                    val headers = listOf("No", "Nama Siswa", "NISN", "Hadir", "Sakit", "Izin", "Alpa", "Persentase Kehadiran")
                    val rows = reportData.mapIndexed { idx, item ->
                        listOf(
                            (idx + 1).toString(),
                            item.student.name,
                            item.student.nisn,
                            item.hadir.toString(),
                            item.sakit.toString(),
                            item.izin.toString(),
                            item.alpa.toString(),
                            "${item.rate}%"
                        )
                    }
                    ReportExporter.exportToExcel(
                        context = context,
                        fileName = "Rekap_Absen_Bulanan_${selectedClass}_${monthName}.csv",
                        headers = headers,
                        rows = rows
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Dropdowns Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    var classExpanded by remember { mutableStateOf(false) }
                    var monthExpanded by remember { mutableStateOf(false) }

                    // Class Select
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { classExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (selectedClass.isEmpty()) "Pilih Kelas" else "Kelas $selectedClass")
                        }
                        DropdownMenu(expanded = classExpanded, onDismissRequest = { classExpanded = false }) {
                            classes.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text("Kelas $c") },
                                    onClick = {
                                        selectedClass = c
                                        classExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Month Select
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { monthExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(monthName)
                        }
                        DropdownMenu(expanded = monthExpanded, onDismissRequest = { monthExpanded = false }) {
                            months.forEach { (code, name) ->
                                DropdownMenuItem(
                                    text = { Text(name) },
                                    onClick = {
                                        selectedMonth = code
                                        monthExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Report Table
            if (reportData.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Tidak ada data siswa atau absensi untuk filter ini.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                ) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        item {
                            // Header row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.secondaryContainer)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("No", modifier = Modifier.width(30.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("Nama Siswa", modifier = Modifier.weight(1.8f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Row(
                                    modifier = Modifier.weight(1.2f),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    Text("H", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF10B981))
                                    Text("S", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF3B82F6))
                                    Text("I", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFFF59E0B))
                                    Text("A", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFFEF4444))
                                }
                                Text("%", modifier = Modifier.width(45.dp), fontWeight = FontWeight.Bold, textAlign = TextAlign.End, fontSize = 12.sp)
                            }
                            HorizontalDivider()
                        }

                        itemsIndexed(reportData) { idx, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text((idx + 1).toString(), modifier = Modifier.width(30.dp), fontSize = 12.sp)
                                Column(modifier = Modifier.weight(1.8f)) {
                                    Text(item.student.name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("NISN: ${item.student.nisn}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(
                                    modifier = Modifier.weight(1.2f),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    Text(item.hadir.toString(), fontSize = 12.sp)
                                    Text(item.sakit.toString(), fontSize = 12.sp)
                                    Text(item.izin.toString(), fontSize = 12.sp)
                                    Text(item.alpa.toString(), fontSize = 12.sp)
                                }
                                Text("${item.rate}%", modifier = Modifier.width(45.dp), textAlign = TextAlign.End, fontWeight = FontWeight.Bold, color = if (item.rate > 80) Color(0xFF10B981) else Color(0xFFEF4444), fontSize = 12.sp)
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                        }
                    }
                }
            }
        }
    }
}

private data class RowDataAbsen(
    val student: Student,
    val hadir: Int,
    val sakit: Int,
    val izin: Int,
    val alpa: Int,
    val rate: Int
)

// List helper to support item with index
@Composable
fun <T> LazyColumnItemIndexedHelper(
    items: List<T>,
    header: @Composable () -> Unit,
    rowContent: @Composable (Int, T) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item { header() }
        items(items.size) { idx ->
            rowContent(idx, items[idx])
        }
    }
}


// --- SCREEN 2: REKAP ABSEN PER SEMESTER ---
@Composable
fun RekapAbsenSemesterScreen(viewModel: TeacherAdminViewModel) {
    val context = LocalContext.current
    val allStudents by viewModel.allStudents.collectAsState()
    val allAttendance by viewModel.allAttendance.collectAsState()
    val classes by viewModel.allClasses.collectAsState()

    var selectedClass by remember { mutableStateOf("") }
    var selectedSemester by remember { mutableStateOf("Ganjil") } // Ganjil (Jul-Des) or Genap (Jan-Jun)

    LaunchedEffect(classes) {
        if (classes.isNotEmpty() && selectedClass.isEmpty()) {
            selectedClass = classes.first()
        }
    }

    val studentsInClass = allStudents.filter { it.className == selectedClass }

    // Calculate semester statistics
    val reportData = remember(studentsInClass, allAttendance, selectedSemester) {
        studentsInClass.map { student ->
            val attendanceForStudent = allAttendance.filter {
                if (it.studentId != student.id) return@filter false
                val month = it.dateStr.split("-").getOrNull(1)?.toIntOrNull() ?: 0
                if (selectedSemester == "Ganjil") {
                    month in 7..12
                } else {
                    month in 1..6
                }
            }
            val hadir = attendanceForStudent.count { it.status == "Hadir" }
            val sakit = attendanceForStudent.count { it.status == "Sakit" }
            val izin = attendanceForStudent.count { it.status == "Izin" }
            val alpa = attendanceForStudent.count { it.status == "Alpa" }
            val totalDays = attendanceForStudent.size
            val rate = if (totalDays > 0) (hadir.toDouble() / totalDays * 100).toInt() else 100

            RowDataAbsen(
                student = student,
                hadir = hadir,
                sakit = sakit,
                izin = izin,
                alpa = alpa,
                rate = rate
            )
        }
    }

    Scaffold(
        topBar = {
            ReportScreenHeader(
                title = "Rekap Absen Semester",
                onBack = { viewModel.navigateTo(AppScreen.DASHBOARD) },
                onExportPdf = {
                    val headers = listOf("No", "Nama Siswa", "NISN", "Hadir", "Sakit", "Izin", "Alpa", "Persen")
                    val rows = reportData.mapIndexed { idx, item ->
                        listOf(
                            (idx + 1).toString(),
                            item.student.name,
                            item.student.nisn,
                            item.hadir.toString(),
                            item.sakit.toString(),
                            item.izin.toString(),
                            item.alpa.toString(),
                            "${item.rate}%"
                        )
                    }
                    ReportExporter.exportToPdf(
                        context = context,
                        fileName = "Rekap_Absen_Semester_${selectedClass}_${selectedSemester}.pdf",
                        title = "REKAPITULASI ABSENSI SEMESTER SISWA",
                        subtitle = "Kelas: $selectedClass | Semester: $selectedSemester (2026)",
                        headers = headers,
                        rows = rows
                    )
                },
                onExportExcel = {
                    val headers = listOf("No", "Nama Siswa", "NISN", "Hadir", "Sakit", "Izin", "Alpa", "Persentase Kehadiran")
                    val rows = reportData.mapIndexed { idx, item ->
                        listOf(
                            (idx + 1).toString(),
                            item.student.name,
                            item.student.nisn,
                            item.hadir.toString(),
                            item.sakit.toString(),
                            item.izin.toString(),
                            item.alpa.toString(),
                            "${item.rate}%"
                        )
                    }
                    ReportExporter.exportToExcel(
                        context = context,
                        fileName = "Rekap_Absen_Semester_${selectedClass}_${selectedSemester}.csv",
                        headers = headers,
                        rows = rows
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Dropdowns Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    var classExpanded by remember { mutableStateOf(false) }
                    var semExpanded by remember { mutableStateOf(false) }

                    // Class Select
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { classExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (selectedClass.isEmpty()) "Pilih Kelas" else "Kelas $selectedClass")
                        }
                        DropdownMenu(expanded = classExpanded, onDismissRequest = { classExpanded = false }) {
                            classes.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text("Kelas $c") },
                                    onClick = {
                                        selectedClass = c
                                        classExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Semester Select
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { semExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (selectedSemester == "Ganjil") "Ganjil (Jul-Des)" else "Genap (Jan-Jun)")
                        }
                        DropdownMenu(expanded = semExpanded, onDismissRequest = { semExpanded = false }) {
                            DropdownMenuItem(
                                text = { Text("Ganjil (Jul - Des)") },
                                onClick = {
                                    selectedSemester = "Ganjil"
                                    semExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Genap (Jan - Jun)") },
                                onClick = {
                                    selectedSemester = "Genap"
                                    semExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Report Table
            if (reportData.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Tidak ada data siswa atau absensi untuk semester ini.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                ) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        item {
                            // Header row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.secondaryContainer)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("No", modifier = Modifier.width(30.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("Nama Siswa", modifier = Modifier.weight(1.8f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Row(
                                    modifier = Modifier.weight(1.2f),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    Text("H", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF10B981))
                                    Text("S", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF3B82F6))
                                    Text("I", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFFF59E0B))
                                    Text("A", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFFEF4444))
                                }
                                Text("%", modifier = Modifier.width(45.dp), fontWeight = FontWeight.Bold, textAlign = TextAlign.End, fontSize = 12.sp)
                            }
                            HorizontalDivider()
                        }

                        items(reportData.size) { idx ->
                            val item = reportData[idx]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text((idx + 1).toString(), modifier = Modifier.width(30.dp), fontSize = 12.sp)
                                Column(modifier = Modifier.weight(1.8f)) {
                                    Text(item.student.name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("NISN: ${item.student.nisn}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(
                                    modifier = Modifier.weight(1.2f),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    Text(item.hadir.toString(), fontSize = 12.sp)
                                    Text(item.sakit.toString(), fontSize = 12.sp)
                                    Text(item.izin.toString(), fontSize = 12.sp)
                                    Text(item.alpa.toString(), fontSize = 12.sp)
                                }
                                Text("${item.rate}%", modifier = Modifier.width(45.dp), textAlign = TextAlign.End, fontWeight = FontWeight.Bold, color = if (item.rate > 80) Color(0xFF10B981) else Color(0xFFEF4444), fontSize = 12.sp)
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                        }
                    }
                }
            }
        }
    }
}


// --- SCREEN 3: REKAP NILAI PER MURID ---
@Composable
fun RekapNilaiMuridScreen(viewModel: TeacherAdminViewModel) {
    val context = LocalContext.current
    val allStudents by viewModel.allStudents.collectAsState()
    val allGrades by viewModel.allGrades.collectAsState()
    val classes by viewModel.allClasses.collectAsState()

    var selectedClass by remember { mutableStateOf("") }
    var selectedStudent by remember { mutableStateOf<Student?>(null) }
    
    LaunchedEffect(classes) {
        if (classes.isNotEmpty() && selectedClass.isEmpty()) {
            selectedClass = classes.first()
        }
    }

    val studentsInClass = allStudents.filter { it.className == selectedClass }

    LaunchedEffect(studentsInClass) {
        selectedStudent = studentsInClass.firstOrNull()
    }

    // Determine grades for student
    val studentGrades = remember(selectedStudent, allGrades) {
        val student = selectedStudent ?: return@remember emptyList<StudentSubjectGrade>()
        val grades = allGrades.filter { it.studentId == student.id }
        
        // Group by subject
        val subjects = grades.map { it.subjectName }.distinct()
        subjects.map { subj ->
            val subjGrades = grades.filter { it.subjectName == subj }
            val tugas = subjGrades.filter { it.assessmentType == "Tugas" }.map { it.score }.average().let { if (it.isNaN()) 0.0 else it }
            val uh = subjGrades.filter { it.assessmentType == "UH" }.map { it.score }.average().let { if (it.isNaN()) 0.0 else it }
            val uts = subjGrades.filter { it.assessmentType == "UTS" }.map { it.score }.firstOrNull() ?: 0.0
            val uas = subjGrades.filter { it.assessmentType == "UAS" }.map { it.score }.firstOrNull() ?: 0.0
            
            // Calculate typical Indonesian weight: 30% Tugas + 20% UH + 25% UTS + 25% UAS
            val finalScore = (tugas * 0.3) + (uh * 0.2) + (uts * 0.25) + (uas * 0.25)
            
            StudentSubjectGrade(
                subjectName = subj,
                tugas = tugas,
                uh = uh,
                uts = uts,
                uas = uas,
                finalScore = finalScore
            )
        }
    }

    Scaffold(
        topBar = {
            ReportScreenHeader(
                title = "Nilai per Murid",
                onBack = { viewModel.navigateTo(AppScreen.DASHBOARD) },
                onExportPdf = {
                    val name = selectedStudent?.name ?: "Siswa"
                    val headers = listOf("No", "Mata Pelajaran", "Tugas", "UH", "UTS", "UAS", "Akhir")
                    val rows = studentGrades.mapIndexed { idx, item ->
                        listOf(
                            (idx + 1).toString(),
                            item.subjectName,
                            String.format("%.1f", item.tugas),
                            String.format("%.1f", item.uh),
                            String.format("%.1f", item.uts),
                            String.format("%.1f", item.uas),
                            String.format("%.1f", item.finalScore)
                        )
                    }
                    ReportExporter.exportToPdf(
                        context = context,
                        fileName = "Laporan_Nilai_${name.replace(" ", "_")}.pdf",
                        title = "RAPOR CAPAIAN NILAI AKADEMIK SISWA",
                        subtitle = "Nama: $name | Kelas: $selectedClass | NISN: ${selectedStudent?.nisn ?: "-"}",
                        headers = headers,
                        rows = rows
                    )
                },
                onExportExcel = {
                    val name = selectedStudent?.name ?: "Siswa"
                    val headers = listOf("No", "Mata Pelajaran", "Nilai Tugas", "Nilai UH", "Nilai UTS", "Nilai UAS", "Nilai Akhir")
                    val rows = studentGrades.mapIndexed { idx, item ->
                        listOf(
                            (idx + 1).toString(),
                            item.subjectName,
                            String.format("%.1f", item.tugas),
                            String.format("%.1f", item.uh),
                            String.format("%.1f", item.uts),
                            String.format("%.1f", item.uas),
                            String.format("%.1f", item.finalScore)
                        )
                    }
                    ReportExporter.exportToExcel(
                        context = context,
                        fileName = "Laporan_Nilai_${name.replace(" ", "_")}.csv",
                        headers = headers,
                        rows = rows
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Selections Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    var classExpanded by remember { mutableStateOf(false) }
                    var studentExpanded by remember { mutableStateOf(false) }

                    // Class Select
                    Box {
                        OutlinedButton(
                            onClick = { classExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (selectedClass.isEmpty()) "Pilih Kelas" else "Kelas $selectedClass")
                        }
                        DropdownMenu(expanded = classExpanded, onDismissRequest = { classExpanded = false }) {
                            classes.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text("Kelas $c") },
                                    onClick = {
                                        selectedClass = c
                                        classExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Student Select
                    Box {
                        OutlinedButton(
                            onClick = { studentExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            enabled = studentsInClass.isNotEmpty()
                        ) {
                            Text(selectedStudent?.name ?: "Pilih Siswa")
                        }
                        DropdownMenu(expanded = studentExpanded, onDismissRequest = { studentExpanded = false }) {
                            studentsInClass.forEach { std ->
                                DropdownMenuItem(
                                    text = { Text(std.name) },
                                    onClick = {
                                        selectedStudent = std
                                        studentExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Student Detail Banner
            selectedStudent?.let { std ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.School, contentDescription = null, tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(std.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("NISN: ${std.nisn}  |  Kelas: ${std.className}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Grades Table
            if (studentGrades.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Siswa ini belum memiliki data nilai.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                ) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        item {
                            // Header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.secondaryContainer)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("No", modifier = Modifier.width(30.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Text("Mata Pelajaran", modifier = Modifier.weight(1.8f), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Row(
                                    modifier = Modifier.weight(1.8f),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    Text("Tgs", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text("UH", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text("UTS", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text("UAS", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                                Text("Akhir", modifier = Modifier.width(45.dp), fontWeight = FontWeight.Bold, textAlign = TextAlign.End, fontSize = 11.sp)
                            }
                            HorizontalDivider()
                        }

                        items(studentGrades.size) { idx ->
                            val item = studentGrades[idx]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text((idx + 1).toString(), modifier = Modifier.width(30.dp), fontSize = 12.sp)
                                Text(item.subjectName, modifier = Modifier.weight(1.8f), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                Row(
                                    modifier = Modifier.weight(1.8f),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    Text(String.format("%.0f", item.tugas), fontSize = 11.sp)
                                    Text(String.format("%.0f", item.uh), fontSize = 11.sp)
                                    Text(String.format("%.0f", item.uts), fontSize = 11.sp)
                                    Text(String.format("%.0f", item.uas), fontSize = 11.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .width(45.dp)
                                        .background(
                                            if (item.finalScore >= 75) Color(0xFFD1FAE5) else Color(0xFFFEE2E2),
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .padding(vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = String.format("%.0f", item.finalScore),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = if (item.finalScore >= 75) Color(0xFF065F46) else Color(0xFF991B1B)
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                        }
                    }
                }
            }
        }
    }
}

private data class StudentSubjectGrade(
    val subjectName: String,
    val tugas: Double,
    val uh: Double,
    val uts: Double,
    val uas: Double,
    val finalScore: Double
)


// --- SCREEN 4: REKAP NILAI PER KELAS ---
@Composable
fun RekapNilaiKelasScreen(viewModel: TeacherAdminViewModel) {
    val context = LocalContext.current
    val allStudents by viewModel.allStudents.collectAsState()
    val allGrades by viewModel.allGrades.collectAsState()
    val classes by viewModel.allClasses.collectAsState()

    var selectedClass by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf("") }

    LaunchedEffect(classes) {
        if (classes.isNotEmpty() && selectedClass.isEmpty()) {
            selectedClass = classes.first()
        }
    }

    // Determine unique subjects teaches in this class
    val subjectsInClass = remember(allGrades, selectedClass) {
        allGrades.filter { it.className == selectedClass }.map { it.subjectName }.distinct()
    }

    LaunchedEffect(subjectsInClass) {
        selectedSubject = subjectsInClass.firstOrNull() ?: ""
    }

    val studentsInClass = allStudents.filter { it.className == selectedClass }

    // Aggregate grades for all students for chosen subject
    val classGrades = remember(studentsInClass, allGrades, selectedSubject) {
        if (selectedSubject.isEmpty()) return@remember emptyList<RowClassGrade>()
        
        studentsInClass.map { student ->
            val grades = allGrades.filter {
                it.studentId == student.id &&
                it.subjectName == selectedSubject
            }
            val tugas = grades.filter { it.assessmentType == "Tugas" }.map { it.score }.average().let { if (it.isNaN()) 0.0 else it }
            val uh = grades.filter { it.assessmentType == "UH" }.map { it.score }.average().let { if (it.isNaN()) 0.0 else it }
            val uts = grades.filter { it.assessmentType == "UTS" }.map { it.score }.firstOrNull() ?: 0.0
            val uas = grades.filter { it.assessmentType == "UAS" }.map { it.score }.firstOrNull() ?: 0.0
            val finalScore = (tugas * 0.3) + (uh * 0.2) + (uts * 0.25) + (uas * 0.25)

            RowClassGrade(
                student = student,
                tugas = tugas,
                uh = uh,
                uts = uts,
                uas = uas,
                finalScore = finalScore
            )
        }
    }

    Scaffold(
        topBar = {
            ReportScreenHeader(
                title = "Nilai per Kelas",
                onBack = { viewModel.navigateTo(AppScreen.DASHBOARD) },
                onExportPdf = {
                    val headers = listOf("No", "Nama Siswa", "NISN", "Tugas", "UH", "UTS", "UAS", "Akhir")
                    val rows = classGrades.mapIndexed { idx, item ->
                        listOf(
                            (idx + 1).toString(),
                            item.student.name,
                            item.student.nisn,
                            String.format("%.0f", item.tugas),
                            String.format("%.0f", item.uh),
                            String.format("%.0f", item.uts),
                            String.format("%.0f", item.uas),
                            String.format("%.0f", item.finalScore)
                        )
                    }
                    ReportExporter.exportToPdf(
                        context = context,
                        fileName = "Rekap_Nilai_Kelas_${selectedClass}_${selectedSubject.replace(" ", "_")}.pdf",
                        title = "REKAPITULASI CAPAIAN NILAI PER KELAS",
                        subtitle = "Kelas: $selectedClass | Mata Pelajaran: $selectedSubject",
                        headers = headers,
                        rows = rows
                    )
                },
                onExportExcel = {
                    val headers = listOf("No", "Nama Siswa", "NISN", "Nilai Tugas", "Nilai UH", "Nilai UTS", "Nilai UAS", "Nilai Akhir")
                    val rows = classGrades.mapIndexed { idx, item ->
                        listOf(
                            (idx + 1).toString(),
                            item.student.name,
                            item.student.nisn,
                            String.format("%.1f", item.tugas),
                            String.format("%.1f", item.uh),
                            String.format("%.1f", item.uts),
                            String.format("%.1f", item.uas),
                            String.format("%.1f", item.finalScore)
                        )
                    }
                    ReportExporter.exportToExcel(
                        context = context,
                        fileName = "Rekap_Nilai_Kelas_${selectedClass}_${selectedSubject.replace(" ", "_")}.csv",
                        headers = headers,
                        rows = rows
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Selections Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    var classExpanded by remember { mutableStateOf(false) }
                    var subjectExpanded by remember { mutableStateOf(false) }

                    // Class Select
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { classExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (selectedClass.isEmpty()) "Pilih Kelas" else "Kelas $selectedClass")
                        }
                        DropdownMenu(expanded = classExpanded, onDismissRequest = { classExpanded = false }) {
                            classes.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text("Kelas $c") },
                                    onClick = {
                                        selectedClass = c
                                        classExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Subject Select
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { subjectExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            enabled = subjectsInClass.isNotEmpty()
                        ) {
                            Text(if (selectedSubject.isEmpty()) "Pilih Mapel" else selectedSubject)
                        }
                        DropdownMenu(expanded = subjectExpanded, onDismissRequest = { subjectExpanded = false }) {
                            subjectsInClass.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text(s) },
                                    onClick = {
                                        selectedSubject = s
                                        subjectExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Grades Table
            if (classGrades.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Tidak ada data nilai atau siswa di kelas ini.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                ) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        item {
                            // Header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.secondaryContainer)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("No", modifier = Modifier.width(30.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Text("Nama Siswa", modifier = Modifier.weight(1.8f), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Row(
                                    modifier = Modifier.weight(1.8f),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    Text("Tgs", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text("UH", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text("UTS", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text("UAS", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                                Text("Akhir", modifier = Modifier.width(45.dp), fontWeight = FontWeight.Bold, textAlign = TextAlign.End, fontSize = 11.sp)
                            }
                            HorizontalDivider()
                        }

                        items(classGrades.size) { idx ->
                            val item = classGrades[idx]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text((idx + 1).toString(), modifier = Modifier.width(30.dp), fontSize = 12.sp)
                                Column(modifier = Modifier.weight(1.8f)) {
                                    Text(item.student.name, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    Text("NISN: ${item.student.nisn}", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(
                                    modifier = Modifier.weight(1.8f),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    Text(String.format("%.0f", item.tugas), fontSize = 11.sp)
                                    Text(String.format("%.0f", item.uh), fontSize = 11.sp)
                                    Text(String.format("%.0f", item.uts), fontSize = 11.sp)
                                    Text(String.format("%.0f", item.uas), fontSize = 11.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .width(45.dp)
                                        .background(
                                            if (item.finalScore >= 75) Color(0xFFD1FAE5) else Color(0xFFFEE2E2),
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .padding(vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = String.format("%.0f", item.finalScore),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = if (item.finalScore >= 75) Color(0xFF065F46) else Color(0xFF991B1B)
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                        }
                    }
                }
            }
        }
    }
}

private data class RowClassGrade(
    val student: Student,
    val tugas: Double,
    val uh: Double,
    val uts: Double,
    val uas: Double,
    val finalScore: Double
)


// --- SCREEN 5: LEGER NILAI (GRADE LEDGER) ---
@Composable
fun LegerNilaiScreen(viewModel: TeacherAdminViewModel) {
    val context = LocalContext.current
    val allStudents by viewModel.allStudents.collectAsState()
    val allGrades by viewModel.allGrades.collectAsState()
    val classes by viewModel.allClasses.collectAsState()

    var selectedClass by remember { mutableStateOf("") }

    LaunchedEffect(classes) {
        if (classes.isNotEmpty() && selectedClass.isEmpty()) {
            selectedClass = classes.first()
        }
    }

    val studentsInClass = allStudents.filter { it.className == selectedClass }
    
    // Dynamic column headers (all subjects taught in this class)
    val subjectsInClass = remember(allGrades, selectedClass) {
        allGrades.filter { it.className == selectedClass }.map { it.subjectName }.distinct().sorted()
    }

    // Ledger Data
    val ledgerRows = remember(studentsInClass, allGrades, subjectsInClass) {
        studentsInClass.map { student ->
            val finalScores = subjectsInClass.map { subj ->
                val grades = allGrades.filter { it.studentId == student.id && it.subjectName == subj }
                val tugas = grades.filter { it.assessmentType == "Tugas" }.map { it.score }.average().let { if (it.isNaN()) 0.0 else it }
                val uh = grades.filter { it.assessmentType == "UH" }.map { it.score }.average().let { if (it.isNaN()) 0.0 else it }
                val uts = grades.filter { it.assessmentType == "UTS" }.map { it.score }.firstOrNull() ?: 0.0
                val uas = grades.filter { it.assessmentType == "UAS" }.map { it.score }.firstOrNull() ?: 0.0
                (tugas * 0.3) + (uh * 0.2) + (uts * 0.25) + (uas * 0.25)
            }
            
            val validScores = finalScores.filter { it > 0 }
            val average = if (validScores.isNotEmpty()) validScores.average() else 0.0

            RowLedger(
                student = student,
                subjectScores = finalScores,
                averageScore = average
            )
        }
    }

    Scaffold(
        topBar = {
            ReportScreenHeader(
                title = "Leger Nilai Kelas",
                onBack = { viewModel.navigateTo(AppScreen.DASHBOARD) },
                onExportPdf = {
                    val headers = mutableListOf("No", "Nama Siswa", "NISN")
                    headers.addAll(subjectsInClass)
                    headers.add("Rata2")
                    
                    val rows = ledgerRows.mapIndexed { idx, item ->
                        val rowList = mutableListOf(
                            (idx + 1).toString(),
                            item.student.name,
                            item.student.nisn
                        )
                        item.subjectScores.forEach { rowList.add(String.format("%.0f", it)) }
                        rowList.add(String.format("%.1f", item.averageScore))
                        rowList
                    }
                    ReportExporter.exportToPdf(
                        context = context,
                        fileName = "Leger_Nilai_Kelas_${selectedClass}.pdf",
                        title = "LEGER NILAI AKADEMIK RESMI",
                        subtitle = "Kelas: $selectedClass | Tahun Ajaran 2026/2027",
                        headers = headers,
                        rows = rows
                    )
                },
                onExportExcel = {
                    val headers = mutableListOf("No", "Nama Siswa", "NISN")
                    headers.addAll(subjectsInClass)
                    headers.add("Rata-rata Kelas")

                    val rows = ledgerRows.mapIndexed { idx, item ->
                        val rowList = mutableListOf(
                            (idx + 1).toString(),
                            item.student.name,
                            item.student.nisn
                        )
                        item.subjectScores.forEach { rowList.add(String.format("%.1f", it)) }
                        rowList.add(String.format("%.1f", item.averageScore))
                        rowList
                    }
                    ReportExporter.exportToExcel(
                        context = context,
                        fileName = "Leger_Nilai_Kelas_${selectedClass}.csv",
                        headers = headers,
                        rows = rows
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Class selector
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    var classExpanded by remember { mutableStateOf(false) }
                    Text("Pilih Kelas Target:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    
                    Box {
                        OutlinedButton(
                            onClick = { classExpanded = true },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (selectedClass.isEmpty()) "Pilih Kelas" else "Kelas $selectedClass")
                        }
                        DropdownMenu(expanded = classExpanded, onDismissRequest = { classExpanded = false }) {
                            classes.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text("Kelas $c") },
                                    onClick = {
                                        selectedClass = c
                                        classExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Ledger Wide Scrollable Table
            if (ledgerRows.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Tidak ada data siswa atau nilai untuk leger ini.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                ) {
                    val horizontalScrollState = rememberScrollState()

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .horizontalScroll(horizontalScrollState)
                    ) {
                        // Table Header row with dynamic columns
                        Row(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .padding(vertical = 12.dp)
                        ) {
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("No", modifier = Modifier.width(35.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text("Nama Siswa", modifier = Modifier.width(180.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text("NISN", modifier = Modifier.width(85.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            
                            subjectsInClass.forEach { subj ->
                                Text(
                                    text = if (subj.length > 8) subj.take(6) + ".." else subj,
                                    modifier = Modifier.width(75.dp),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Text("Rata2", modifier = Modifier.width(65.dp), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.End)
                            Spacer(modifier = Modifier.width(12.dp))
                        }
                        HorizontalDivider()

                        LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f)) {
                            items(ledgerRows.size) { idx ->
                                val item = ledgerRows[idx]
                                Row(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text((idx + 1).toString(), modifier = Modifier.width(35.dp), fontSize = 12.sp)
                                    Text(item.student.name, modifier = Modifier.width(180.dp), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    Text(item.student.nisn, modifier = Modifier.width(85.dp), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    
                                    item.subjectScores.forEach { score ->
                                        Text(
                                            text = if (score > 0) String.format("%.0f", score) else "-",
                                            modifier = Modifier.width(75.dp),
                                            fontSize = 11.sp,
                                            textAlign = TextAlign.Center,
                                            fontWeight = if (score > 0) FontWeight.Medium else FontWeight.Normal
                                        )
                                    }
                                    Text(
                                        text = String.format("%.1f", item.averageScore),
                                        modifier = Modifier.width(65.dp),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.End,
                                        color = if (item.averageScore >= 75) Color(0xFF10B981) else Color(0xFFEF4444)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class RowLedger(
    val student: Student,
    val subjectScores: List<Double>,
    val averageScore: Double
)


// --- SCREEN 6: MATA PELAJARAN (SUBJECTS LIST) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MataPelajaranScreen(viewModel: TeacherAdminViewModel) {
    val allSchedules by viewModel.allSchedules.collectAsState()
    val allGrades by viewModel.allGrades.collectAsState()
    
    // Derived static list with dynamic additions from schedules or grades
    val subjects = remember(allSchedules, allGrades) {
        val list1 = allSchedules.map { it.subjectName }
        val list2 = allGrades.map { it.subjectName }
        (list1 + list2).distinct().sorted()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Mata Pelajaran", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📚", fontSize = 32.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Manajemen Kurikulum", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Daftar mata pelajaran aktif yang diajarkan pada jadwal kelas atau tercatat di penilaian akademik.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Text("Mata Pelajaran Aktif (${subjects.size})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

            if (subjects.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Belum ada data mata pelajaran. Tambahkan jadwal atau nilai terlebih dahulu.", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
            } else {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(subjects) { subj ->
                            val taughtClasses = allSchedules.filter { it.subjectName == subj }.map { it.className }.distinct().joinToString(", ")
                            val teachers = allSchedules.filter { it.subjectName == subj }.map { it.teacherName }.distinct().joinToString(", ")
                            
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("📖", fontSize = 16.sp)
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(subj, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        if (taughtClasses.isNotEmpty()) {
                                            Text("Kelas: $taughtClasses", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        if (teachers.isNotEmpty()) {
                                            Text("Guru: $teachers", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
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
