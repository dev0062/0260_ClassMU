package com.example.projectpam.ui.screen.dosen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.projectpam.R
import com.example.projectpam.data.local.DummyData
import com.example.projectpam.domain.model.BroadcastCategory
import com.example.projectpam.domain.model.BroadcastMessage
import com.example.projectpam.domain.model.CourseInfo
import com.example.projectpam.domain.model.UserRole
import com.example.projectpam.presentation.mapper.labelRes
import com.example.projectpam.ui.components.FilterChipRow
import com.example.projectpam.ui.theme.ProjectPAMTheme
import com.example.projectpam.utils.ClassMuUtils

/**
 * Form Buat & Edit Broadcast sesuai REQ-DSN-1, REQ-DSN-2, REQ-DSN-3, REQ-DSN-5:
 * - Mata kuliah hanya yang diampu dosen login
 * - Kategori: Jadwal, Tugas, Ruangan, Umum
 * - Judul maksimal 100 karakter, Isi maksimal 1.000 karakter
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateBroadcastScreen(
    taughtCourses: List<CourseInfo>,
    editingMessage: BroadcastMessage? = null,
    onBack: () -> Unit,
    onSubmit: (
        course: CourseInfo,
        category: BroadcastCategory,
        judul: String,
        isi: String
    ) -> Unit
) {
    val isEditMode = editingMessage != null

    var selectedCourse by remember(taughtCourses, editingMessage) {
        mutableStateOf(
            if (editingMessage != null) {
                taughtCourses.firstOrNull { it.idMk == editingMessage.idMk } ?: taughtCourses.firstOrNull()
            } else {
                taughtCourses.firstOrNull()
            }
        )
    }
    var selectedCategory by remember(editingMessage) {
        mutableStateOf(editingMessage?.kategori ?: BroadcastCategory.UMUM)
    }
    var judul by remember(editingMessage) { mutableStateOf(editingMessage?.judul ?: "") }
    var isi by remember(editingMessage) { mutableStateOf(editingMessage?.isi ?: "") }

    var showCourseError by remember { mutableStateOf(false) }
    var titleErrorRes by remember { mutableStateOf<Int?>(null) }
    var bodyErrorRes by remember { mutableStateOf<Int?>(null) }

    fun validateAndSubmit() {
        val course = selectedCourse
        showCourseError = course == null

        titleErrorRes = when {
            judul.isBlank() -> R.string.broadcast_form_error_title_empty
            judul.length > ClassMuUtils.MAX_BROADCAST_TITLE_LENGTH -> R.string.broadcast_form_error_title_max
            else -> null
        }

        bodyErrorRes = when {
            isi.isBlank() -> R.string.broadcast_form_error_body_empty
            isi.length > ClassMuUtils.MAX_BROADCAST_BODY_LENGTH -> R.string.broadcast_form_error_body_max
            else -> null
        }

        if (course != null && titleErrorRes == null && bodyErrorRes == null) {
            onSubmit(course, selectedCategory, judul.trim(), isi.trim())
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(
                                if (isEditMode) {
                                    R.string.broadcast_form_edit_title
                                } else {
                                    R.string.broadcast_form_create_title
                                }
                            ),
                            style = MaterialTheme.typography.titleMedium
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = stringResource(R.string.action_back)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Button(
                        onClick = ::validateAndSubmit,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(
                            imageVector = if (isEditMode) {
                                Icons.Outlined.Save
                            } else {
                                Icons.AutoMirrored.Outlined.Send
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = stringResource(
                                if (isEditMode) {
                                    R.string.broadcast_form_submit_edit
                                } else {
                                    R.string.broadcast_form_submit_create
                                }
                            ),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.broadcast_form_target_course),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                taughtCourses.forEach { course ->
                    val isSelected = selectedCourse?.idMk == course.idMk
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                selectedCourse = course
                                showCourseError = false
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${course.kode} · ${course.kelas}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = course.nama,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${course.jadwal} · ${course.ruang}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = if (isSelected) {
                                    Icons.Outlined.CheckCircle
                                } else {
                                    Icons.Outlined.RadioButtonUnchecked
                                },
                                contentDescription = null,
                                tint = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                },
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
                if (showCourseError) {
                    Text(
                        text = stringResource(R.string.broadcast_form_error_course),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.broadcast_form_category),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                FilterChipRow(
                    items = BroadcastCategory.entries,
                    selectedItem = selectedCategory,
                    itemLabel = { stringResource(it.labelRes) },
                    onSelect = { selectedCategory = it },
                    contentPadding = PaddingValues(horizontal = 20.dp)
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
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
                                style = MaterialTheme.typography.bodySmall,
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
                                judul = it.take(ClassMuUtils.MAX_BROADCAST_TITLE_LENGTH)
                                titleErrorRes = null
                            },
                            placeholder = {
                                Text(stringResource(R.string.broadcast_form_subject_placeholder))
                            },
                            isError = titleErrorRes != null,
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (titleErrorRes != null) {
                            Text(
                                text = if (titleErrorRes == R.string.broadcast_form_error_title_max) {
                                    stringResource(titleErrorRes!!, ClassMuUtils.MAX_BROADCAST_TITLE_LENGTH)
                                } else {
                                    stringResource(titleErrorRes!!)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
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
                                style = MaterialTheme.typography.bodySmall,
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
                                isi = it.take(ClassMuUtils.MAX_BROADCAST_BODY_LENGTH)
                                bodyErrorRes = null
                            },
                            placeholder = {
                                Text(stringResource(R.string.broadcast_form_body_placeholder))
                            },
                            isError = bodyErrorRes != null,
                            minLines = 6,
                            maxLines = 10,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (bodyErrorRes != null) {
                            Text(
                                text = if (bodyErrorRes == R.string.broadcast_form_error_body_max) {
                                    stringResource(bodyErrorRes!!, ClassMuUtils.MAX_BROADCAST_BODY_LENGTH)
                                } else {
                                    stringResource(bodyErrorRes!!)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CreateBroadcastPreview() {
    ProjectPAMTheme(activeRole = UserRole.DOSEN, darkTheme = false) {
        CreateBroadcastScreen(
            taughtCourses = DummyData.initialCourses.take(2),
            onBack = {},
            onSubmit = { _, _, _, _ -> }
        )
    }
}
