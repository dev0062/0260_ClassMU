package com.example.projectpam.view.screen.admin

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.projectpam.model.domain.CsvImportResult
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.view.components.classMuTonalTextFieldColors
import com.example.projectpam.view.theme.ClassMuTheme
import com.example.projectpam.view.theme.MonoSmallTextStyle
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

private const val MAX_CSV_UPLOAD_BYTES = 512 * 1024

private const val TEMPLATE_COMBINED =
    "role,nomor_induk,nama_lengkap,email,password,kode_mk,nama_mk,semester,kelas\n" +
        "DOSEN,0512038901,Dr. Asroni,asroni@mail.umy.ac.id,DosenTI2026,TI501,Pengembangan Aplikasi Mobile,5,\"A,B\"\n" +
        "DOSEN,0512038901,Dr. Asroni,asroni@mail.umy.ac.id,DosenTI2026,TI303,Implementasi Basis Data,3,\"C,D\"\n" +
        "MAHASISWA,20240140099,Citra Lestari,citra.lestari.ft24@mail.umy.ac.id,MhsTI2026,TI501,Pengembangan Aplikasi Mobile,5,A"

private const val TEMPLATE_DOSEN =
    "nomor_induk,nama_lengkap,email,password,kode_mk,nama_mk,semester,kelas\n" +
        "0512038901,Dr. Asroni,asroni@mail.umy.ac.id,DosenTI2026,TI501,Pengembangan Aplikasi Mobile,5,\"A,B\"\n" +
        "0512038901,Dr. Asroni,asroni@mail.umy.ac.id,DosenTI2026,TI303,Implementasi Basis Data,3,\"C,D\""

private const val TEMPLATE_MAHASISWA =
    "nomor_induk,nama_lengkap,email,password,kode_mk,nama_mk,semester,kelas\n" +
        "20240140099,Citra Lestari,citra.lestari.ft24@mail.umy.ac.id,MhsTI2026,TI501,Pengembangan Aplikasi Mobile,5,A\n" +
        "20240140099,Citra Lestari,citra.lestari.ft24@mail.umy.ac.id,MhsTI2026,TI303,Implementasi Basis Data,3,C"

/**
 * Bottom Sheet Import Massal CSV Admin:
 * - Mendukung 1 CSV gabungan (dengan kolom role) maupun mode khusus Dosen / Mahasiswa
 * - Mendukung koma (,) & titik koma (;) dari Excel Indonesia
 * - 1 baris = 1 pasangan user + MK (ulang NIDN/NIM untuk >1 MK dengan kelas berbeda)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CsvImportSheet(
    onDismiss: () -> Unit,
    onImport: suspend (csvText: String, defaultRole: UserRole?) -> CsvImportResult?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // null = Gabungan (pakai kolom role di CSV), DOSEN / MAHASISWA = khusus 1 role
    var selectedRoleMode by remember { mutableStateOf<UserRole?>(null) }
    var csvText by remember { mutableStateOf("") }
    var pickedFileName by remember { mutableStateOf<String?>(null) }
    var isImporting by remember { mutableStateOf(false) }
    var importResult by remember { mutableStateOf<CsvImportResult?>(null) }
    var localError by remember { mutableStateOf<String?>(null) }

    val template = when (selectedRoleMode) {
        null -> TEMPLATE_COMBINED
        UserRole.DOSEN -> TEMPLATE_DOSEN
        UserRole.MAHASISWA -> TEMPLATE_MAHASISWA
        UserRole.ADMIN -> TEMPLATE_COMBINED
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val out = ByteArrayOutputStream()
                    val buf = ByteArray(8192)
                    var total = 0
                    while (true) {
                        val read = stream.read(buf)
                        if (read <= 0) break
                        total += read
                        if (total > MAX_CSV_UPLOAD_BYTES) {
                            throw IllegalArgumentException("FILE_TOO_LARGE")
                        }
                        out.write(buf, 0, read)
                    }
                    out.toByteArray()
                } ?: ByteArray(0)
            }.onSuccess { bytes ->
                val isZipXlsx = bytes.size >= 4 &&
                    bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte() &&
                    bytes[2] == 0x03.toByte() && bytes[3] == 0x04.toByte()
                val hasBinaryNull = bytes.any { it == 0.toByte() }
                if (isZipXlsx || hasBinaryNull) {
                    localError = "File tampak bukan teks CSV (misal .xlsx). Di Excel, pilih Save As → CSV UTF-8 (.csv) lalu unggah ulang."
                    return@onSuccess
                }
                val content = bytes.toString(Charsets.UTF_8).removePrefix("\uFEFF")
                if (content.isBlank()) {
                    localError = "File CSV kosong atau tidak bisa dibaca."
                } else {
                    csvText = content
                    pickedFileName = uri.lastPathSegment?.substringAfterLast('/') ?: "file.csv"
                    localError = null
                    importResult = null
                }
            }.onFailure { err ->
                localError = if (err.message == "FILE_TOO_LARGE") {
                    "Ukuran file CSV melebihi batas maksimal 512 KB."
                } else {
                    "Gagal membaca file CSV yang dipilih."
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Import CSV Akun & MK",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 44.dp)
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Tutup",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = ClassMuTheme.colors.cardBorder)

            // Pilihan mode CSV
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Mode Format CSV",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedRoleMode == null,
                        onClick = {
                            selectedRoleMode = null
                            importResult = null
                        },
                        label = { Text("Gabungan") }
                    )
                    FilterChip(
                        selected = selectedRoleMode == UserRole.DOSEN,
                        onClick = {
                            selectedRoleMode = UserRole.DOSEN
                            importResult = null
                        },
                        label = { Text("Dosen") }
                    )
                    FilterChip(
                        selected = selectedRoleMode == UserRole.MAHASISWA,
                        onClick = {
                            selectedRoleMode = UserRole.MAHASISWA
                            importResult = null
                        },
                        label = { Text("Mahasiswa") }
                    )
                }
                Text(
                    text = "Ulang NIDN/NIM pada baris baru untuk menambah >1 MK dengan kelas berbeda. " +
                        "Mendukung pemisah koma (,) maupun titik koma (;).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Tombol pilih file + contoh
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        filePicker.launch(arrayOf("text/*", "text/csv", "application/csv", "*/*"))
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.UploadFile,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(5.dp))
                    Text("Pilih .csv", maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        csvText = template
                        pickedFileName = null
                        localError = null
                        importResult = null
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Contoh", maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Template CSV ClassMU", template))
                        Toast.makeText(context, "Contoh CSV disalin", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = "Salin contoh CSV",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            pickedFileName?.let { fileName ->
                Text(
                    text = "File dimuat: $fileName",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            OutlinedTextField(
                value = csvText,
                onValueChange = {
                    csvText = it
                    localError = null
                    importResult = null
                },
                label = { Text("Isi CSV (bisa tempel / edit langsung)") },
                placeholder = {
                    Text(
                        "role,nomor_induk,nama_lengkap,email,password,kode_mk,nama_mk,semester,kelas",
                        style = MonoSmallTextStyle
                    )
                },
                textStyle = MonoSmallTextStyle.copy(color = MaterialTheme.colorScheme.onSurface),
                minLines = 5,
                maxLines = 9,
                shape = RoundedCornerShape(14.dp),
                colors = classMuTonalTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            AnimatedVisibility(visible = localError != null) {
                localError?.let { err ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = importResult != null) {
                importResult?.let { res ->
                    val ext = ClassMuTheme.colors
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (res.failedRows == 0) ext.successBg else ext.warningBg,
                        border = BorderStroke(0.75.dp, ext.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = if (res.failedRows == 0) "Import Selesai" else "Import Selesai dengan Catatan",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (res.failedRows == 0) ext.successFg else ext.warningFg
                            )
                            Text(
                                text = "Akun baru: ${res.createdUsers} · Akun diperbarui: ${res.reusedUsers}\n" +
                                    "MK dosen: ${res.assignedCourses} · KRS mhs: ${res.assignedKrs} · Gagal: ${res.failedRows}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (res.errors.isNotEmpty()) {
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = ext.cardBorder,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                                res.errors.take(6).forEach { line ->
                                    Text(
                                        text = "• $line",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                if (res.errors.size > 6) {
                                    Text(
                                        text = "... dan ${res.errors.size - 6} error lainnya",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    if (csvText.isBlank()) {
                        localError = "Pilih file .csv atau tempel data CSV terlebih dahulu."
                        return@Button
                    }
                    localError = null
                    isImporting = true
                    scope.launch {
                        val res = onImport(csvText, selectedRoleMode)
                        isImporting = false
                        if (res == null) {
                            localError = "Gagal menghubungi server API. Pastikan server berjalan."
                        } else {
                            importResult = res
                        }
                    }
                },
                enabled = !isImporting,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (isImporting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Mengimport...")
                } else {
                    Text("Import CSV Sekarang", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
