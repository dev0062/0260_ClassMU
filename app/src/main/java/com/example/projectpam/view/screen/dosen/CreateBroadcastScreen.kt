package com.example.projectpam.view.screen.dosen

import android.content.Intent
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.projectpam.R
import com.example.projectpam.model.domain.BroadcastCategory
import com.example.projectpam.model.domain.BroadcastMessage
import com.example.projectpam.model.domain.CourseInfo
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.viewmodel.mapper.labelRes
import com.example.projectpam.view.components.AttachmentImagePreview
import com.example.projectpam.view.components.SymmetricTopBar
import com.example.projectpam.view.components.classMuTonalTextFieldColors
import com.example.projectpam.view.theme.ClassMuTheme
import com.example.projectpam.view.theme.MonoSmallTextStyle
import com.example.projectpam.view.theme.ProjectPAMTheme
import com.example.projectpam.utils.ClassMuUtils

private const val MAX_ATTACHMENT_BYTES = 2L * 1024L * 1024L

/**
 * Form Buat & Edit Broadcast bergaya Stitch (REQ-DSN-1..5 & SRS v0.2):
 * Dropdown Mata Kuliah Tujuan, 4-kolom kategori pill, counter monospace 0/100 & 0/1000,
 * pemilih lampiran foto opsional (maks. 2 MB), banner info FCM, dan tombol kirim Teal.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateBroadcastScreen(
    taughtCourses: List<CourseInfo>,
    editingMessage: BroadcastMessage? = null,
    onBack: () -> Unit,
    onSubmit: (
        course: CourseInfo,
        category: BroadcastCategory,
        judul: String,
        isi: String,
        targetKelas: String,
        attachmentUri: String?,
        attachmentName: String?
    ) -> Unit
) {
    val context = LocalContext.current
    val isEditMode = editingMessage != null

    val sortedCourses = remember(taughtCourses) {
        taughtCourses.sortedWith(
            compareBy<CourseInfo>(
                { it.semester.toIntOrNull() ?: 99 },
                { it.kode }
            )
        )
    }

    var selectedCourse by remember(sortedCourses, editingMessage) {
        mutableStateOf(
            if (editingMessage != null) {
                sortedCourses.firstOrNull { it.idMk == editingMessage.idMk } ?: sortedCourses.firstOrNull()
            } else {
                sortedCourses.firstOrNull()
            }
        )
    }
    val availableClasses = remember(selectedCourse) {
        selectedCourse?.kelas.orEmpty()
            .split(",")
            .map { it.trim().uppercase() }
            .filter { it.isNotBlank() && it != "ALL" && it != "SEMUA" }
            .distinct()
    }
    var selectedKelas by remember(selectedCourse, editingMessage) {
        val editingKelas = editingMessage?.kelas?.trim()?.uppercase().orEmpty()
        val initial = if (editingKelas.isNotBlank() && editingKelas in availableClasses) {
            editingKelas
        } else {
            availableClasses.firstOrNull().orEmpty()
        }
        mutableStateOf(initial)
    }
    var courseDropdownExpanded by remember { mutableStateOf(false) }
    var selectedCategory by remember(editingMessage) {
        mutableStateOf(editingMessage?.kategori ?: BroadcastCategory.JADWAL)
    }
    var judul by remember(editingMessage) { mutableStateOf(editingMessage?.judul ?: "") }
    var isi by remember(editingMessage) { mutableStateOf(editingMessage?.isi ?: "") }
    var attachmentUri by remember(editingMessage) { mutableStateOf(editingMessage?.attachmentUri) }
    var attachmentName by remember(editingMessage) { mutableStateOf(editingMessage?.attachmentName) }

    var formErrorRes by remember { mutableStateOf<Int?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            var displayName = uri.lastPathSegment ?: "foto.jpg"
            var fileSizeBytes = -1L
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                        displayName = cursor.getString(nameIdx)
                    }
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                        fileSizeBytes = cursor.getLong(sizeIdx)
                    }
                }
            }

            if (fileSizeBytes > MAX_ATTACHMENT_BYTES) {
                formErrorRes = R.string.broadcast_form_attachment_too_large
            } else {
                val sizeSuffix = if (fileSizeBytes > 0) " (${(fileSizeBytes / 1024).coerceAtLeast(1)} KB)" else ""
                attachmentUri = uri.toString()
                attachmentName = displayName + sizeSuffix
                formErrorRes = null
            }
        }
    }

    fun handleSubmit() {
        val course = selectedCourse
        if (course == null) {
            formErrorRes = R.string.broadcast_form_error_course
            return
        }
        if (selectedKelas.isBlank() || selectedKelas !in availableClasses) {
            formErrorRes = R.string.broadcast_form_error_class
            return
        }
        val cleanTitle = ClassMuUtils.sanitizeBroadcastText(judul).replace(Regex("[\\r\\n]+"), " ")
        val cleanBody = ClassMuUtils.sanitizeBroadcastText(isi)
        when {
            cleanTitle.isEmpty() -> {
                formErrorRes = R.string.broadcast_form_error_title_empty
                return
            }
            cleanTitle.length > ClassMuUtils.MAX_BROADCAST_TITLE_LENGTH -> {
                formErrorRes = R.string.broadcast_form_error_title_max
                return
            }
            cleanBody.isEmpty() -> {
                formErrorRes = R.string.broadcast_form_error_body_empty
                return
            }
            cleanBody.length > ClassMuUtils.MAX_BROADCAST_BODY_LENGTH -> {
                formErrorRes = R.string.broadcast_form_error_body_max
                return
            }
        }
        formErrorRes = null
        onSubmit(course, selectedCategory, cleanTitle, cleanBody, selectedKelas, attachmentUri, attachmentName)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            SymmetricTopBar(
                title = stringResource(
                    if (isEditMode) R.string.broadcast_form_edit_title else R.string.broadcast_form_create_title
                ),
                onBack = onBack,
                trailingContent = {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = stringResource(R.string.role_dosen),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Mata Kuliah Tujuan Dropdown (Filled Tonal)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.broadcast_form_target_course, ClassMuUtils.activePeriodLabel()),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = sortedCourses.isNotEmpty()) {
                                courseDropdownExpanded = true
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ClassMuTheme.colors.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = selectedCourse?.let {
                                    if (it.semester.isNotBlank()) {
                                        "${it.kode} · ${it.nama} (Sem ${it.semester})"
                                    } else {
                                        "${it.kode} · ${it.nama}"
                                    }
                                } ?: stringResource(R.string.broadcast_form_error_course),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (selectedCourse != null) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.outline
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = courseDropdownExpanded,
                        onDismissRequest = { courseDropdownExpanded = false },
                        modifier = Modifier.heightIn(max = 360.dp)
                    ) {
                        sortedCourses.forEach { course ->
                            val courseLabel = if (course.semester.isNotBlank()) {
                                "${course.kode} · ${course.nama} (Sem ${course.semester})"
                            } else {
                                "${course.kode} · ${course.nama}"
                            }
                            DropdownMenuItem(
                                text = { Text(courseLabel) },
                                onClick = {
                                    selectedCourse = course
                                    val nextClasses = course.kelas
                                        .split(",")
                                        .map { it.trim().uppercase() }
                                        .filter { it.isNotBlank() && it != "ALL" && it != "SEMUA" }
                                        .distinct()
                                    selectedKelas = nextClasses.firstOrNull().orEmpty()
                                    courseDropdownExpanded = false
                                    formErrorRes = null
                                }
                            )
                        }
                    }
                }
            }

            // Kelas Tujuan Picker (Hanya kelas spesifik yang diampu Dosen pada mata kuliah ini)
            Column(
                modifier = Modifier.animateContentSize(spring(stiffness = Spring.StiffnessMediumLow)),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.broadcast_form_target_class),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (availableClasses.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                    ) {
                        Text(
                            text = stringResource(R.string.broadcast_form_no_active_class),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                } else {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableClasses.forEach { kelasOption ->
                            val isSelected = selectedKelas.equals(kelasOption, ignoreCase = true)
                            val bgColor by animateColorAsState(
                                targetValue = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                animationSpec = tween(durationMillis = 160),
                                label = "kelasPillBg"
                            )
                            val fgColor by animateColorAsState(
                                targetValue = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                animationSpec = tween(durationMillis = 160),
                                label = "kelasPillFg"
                            )
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        selectedKelas = kelasOption
                                        formErrorRes = null
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = bgColor,
                                border = if (isSelected) null else BorderStroke(1.dp, ClassMuTheme.colors.cardBorder)
                            ) {
                                Text(
                                    text = stringResource(R.string.broadcast_class_badge, kelasOption),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = fgColor,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4-Column Category Pills
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.broadcast_form_category),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BroadcastCategory.entries.forEach { category ->
                        val isSelected = selectedCategory == category
                        val bgColor by animateColorAsState(
                            targetValue = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            animationSpec = tween(durationMillis = 160),
                            label = "catPillBg"
                        )
                        val fgColor by animateColorAsState(
                            targetValue = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            animationSpec = tween(durationMillis = 160),
                            label = "catPillFg"
                        )
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedCategory = category },
                            shape = RoundedCornerShape(12.dp),
                            color = bgColor,
                            border = if (isSelected) null else BorderStroke(1.dp, ClassMuTheme.colors.cardBorder)
                        ) {
                            Text(
                                text = stringResource(category.labelRes),
                                style = MaterialTheme.typography.labelMedium,
                                color = fgColor,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            // Judul Pesan (Max 100 chars)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.broadcast_form_subject_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(
                            R.string.broadcast_form_counter,
                            judul.length,
                            ClassMuUtils.MAX_BROADCAST_TITLE_LENGTH
                        ),
                        style = MonoSmallTextStyle,
                        color = if (judul.length > ClassMuUtils.MAX_BROADCAST_TITLE_LENGTH) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
                OutlinedTextField(
                    value = judul,
                    onValueChange = {
                        if (it.length <= ClassMuUtils.MAX_BROADCAST_TITLE_LENGTH) {
                            judul = it
                            formErrorRes = null
                        }
                    },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.broadcast_form_subject_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.outline
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = classMuTonalTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Isi Pesan (Max 1000 chars)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.broadcast_form_body_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(
                            R.string.broadcast_form_counter,
                            isi.length,
                            ClassMuUtils.MAX_BROADCAST_BODY_LENGTH
                        ),
                        style = MonoSmallTextStyle,
                        color = if (isi.length > ClassMuUtils.MAX_BROADCAST_BODY_LENGTH) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
                OutlinedTextField(
                    value = isi,
                    onValueChange = {
                        if (it.length <= ClassMuUtils.MAX_BROADCAST_BODY_LENGTH) {
                            isi = it
                            formErrorRes = null
                        }
                    },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.broadcast_form_body_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.outline
                        )
                    },
                    minLines = 5,
                    maxLines = 8,
                    shape = RoundedCornerShape(14.dp),
                    colors = classMuTonalTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Lampiran Gambar Opsional (Maks. 2 MB)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.broadcast_form_attachment_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.broadcast_form_attachment_limit),
                        style = MonoSmallTextStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AnimatedContent(
                    targetState = attachmentUri,
                    transitionSpec = {
                        fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                    },
                    label = "attachmentSwapTransition"
                ) { currentUri ->
                    if (currentUri.isNullOrBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ClassMuTheme.colors.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AddPhotoAlternate,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.broadcast_form_attachment_hint),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = stringResource(R.string.broadcast_form_attachment_pick),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Column {
                                AttachmentImagePreview(
                                    uriString = currentUri,
                                    contentDescription = attachmentName,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = attachmentName ?: stringResource(R.string.label_photo),
                                        style = MonoSmallTextStyle,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(
                                        onClick = {
                                            attachmentUri = null
                                            attachmentName = null
                                        }
                                    ) {
                                        Text(
                                            text = stringResource(R.string.broadcast_form_attachment_remove),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Inline Error Banner
            AnimatedVisibility(
                visible = formErrorRes != null,
                enter = expandVertically(tween(220)) + fadeIn(tween(200)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(150))
            ) {
                formErrorRes?.let { errRes ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            val errText = when (errRes) {
                                R.string.broadcast_form_error_title_max ->
                                    stringResource(R.string.broadcast_form_error_title_max, ClassMuUtils.MAX_BROADCAST_TITLE_LENGTH)
                                R.string.broadcast_form_error_body_max ->
                                    stringResource(R.string.broadcast_form_error_body_max, ClassMuUtils.MAX_BROADCAST_BODY_LENGTH)
                                else -> stringResource(errRes)
                            }
                            Text(
                                text = errText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }

            // FCM Info Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.broadcast_form_fcm_info),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Submit Button
            Button(
                onClick = ::handleSubmit,
                enabled = availableClasses.isNotEmpty(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(
                    imageVector = if (isEditMode) Icons.Outlined.Save else Icons.AutoMirrored.Outlined.Send,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = stringResource(
                        if (isEditMode) R.string.broadcast_form_submit_edit else R.string.broadcast_form_submit_create
                    ),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CreateBroadcastPreview() {
    ProjectPAMTheme(activeRole = UserRole.DOSEN, darkTheme = false) {
        CreateBroadcastScreen(
            taughtCourses = emptyList(),
            onBack = {},
            onSubmit = { _, _, _, _, _, _, _ -> }
        )
    }
}
