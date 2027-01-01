package com.example.projectpam.view.screen.admin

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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.projectpam.R
import com.example.projectpam.model.domain.CourseAssignmentInput
import com.example.projectpam.model.domain.CourseInfo
import com.example.projectpam.model.domain.UserModel
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.model.domain.UserSaveResult
import com.example.projectpam.viewmodel.mapper.labelRes
import com.example.projectpam.view.components.FilterChipRow
import com.example.projectpam.view.components.classMuTonalTextFieldColors
import com.example.projectpam.view.theme.ClassMuTheme
import com.example.projectpam.utils.ClassMuUtils

/**
 * Bottom Sheet Tambah & Edit User sesuai REQ-ADM-3 & REQ-ADM-4:
 * - Password awal saat tambah user
 * - Validasi duplikat NIM/NIDN dan Email dengan pesan error inline merah
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UserFormSheet(
    initialUser: UserModel?,
    isEditingSelf: Boolean = false,
    availableCourses: List<CourseInfo> = emptyList(),
    allUsers: List<UserModel> = emptyList(),
    assignedCoursesSummary: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onSubmitAdd: suspend (
        nama: String,
        nomorInduk: String,
        email: String,
        password: String,
        role: UserRole,
        prodi: String,
        isActive: Boolean,
        kodeMk: String?,
        namaMk: String?,
        semester: String?,
        kelas: String?,
        courseAssignments: List<CourseAssignmentInput>
    ) -> UserSaveResult,
    onSubmitEdit: suspend (
        userId: String,
        nama: String,
        nomorInduk: String,
        email: String,
        role: UserRole,
        prodi: String,
        isActive: Boolean,
        courseAssignments: List<CourseAssignmentInput>?
    ) -> UserSaveResult
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isAddMode = initialUser == null

    val initialKey = initialUser?.id
    var nama by remember(initialKey) { mutableStateOf(initialUser?.nama ?: "") }
    var role by remember(initialKey) { mutableStateOf(initialUser?.role ?: UserRole.MAHASISWA) }
    var nomorInduk by remember(initialKey) { mutableStateOf(initialUser?.nomorInduk ?: "") }
    var email by remember(initialKey) { mutableStateOf(initialUser?.email ?: "") }
    var password by remember(initialKey) { mutableStateOf("") }
    var isActive by remember(initialKey) { mutableStateOf(initialUser?.isActive ?: true) }

    var courseQuery by remember(initialKey) { mutableStateOf("") }
    var selectedCourse by remember(initialKey) { mutableStateOf<CourseInfo?>(null) }
    var newCourseCode by remember(initialKey) { mutableStateOf("") }
    var newCourseSemester by remember(initialKey) { mutableStateOf("1") }
    var kelasInput by remember(initialKey) { mutableStateOf("") }

    // Daftar Multi-MK untuk Dosen (baik Tambah maupun Edit + Alihkan Dosen Pengampu)
    // Di-key hanya berdasarkan initialKey agar pembaruan SSE/Room di background tidak mereset edit yang belum disimpan.
    val dosenAssignments = remember(initialKey) {
        mutableStateListOf<CourseAssignmentInput>().apply {
            if (initialUser?.role == UserRole.DOSEN) {
                availableCourses
                    .filter {
                        (it.idDosen == initialUser.id || it.idDosen == initialUser.nomorInduk) &&
                            ClassMuUtils.isSemesterInActiveTerm(it.semester)
                    }
                    .forEach { c ->
                        add(
                            CourseAssignmentInput(
                                kodeMk = c.kode,
                                namaMk = c.nama,
                                semester = c.semester,
                                kelas = c.kelas
                            )
                        )
                    }
            }
        }
    }

    var nameErrorRes by remember { mutableStateOf<Int?>(null) }
    var idErrorText by remember { mutableStateOf<String?>(null) }
    var emailErrorRes by remember { mutableStateOf<Int?>(null) }
    var passwordErrorRes by remember { mutableStateOf<Int?>(null) }
    var courseErrorRes by remember { mutableStateOf<Int?>(null) }
    var submitErrorRes by remember { mutableStateOf<Int?>(null) }
    var submitErrorText by remember { mutableStateOf<String?>(null) }

    val activeAvailableCourses = remember(availableCourses) {
        availableCourses.filter { ClassMuUtils.isSemesterInActiveTerm(it.semester) }
    }
    val userNameByIdOrNidn = remember(allUsers) {
        buildMap {
            allUsers.forEach { u ->
                put(u.id, u.nama)
                put(u.nomorInduk, u.nama)
            }
        }
    }
    val assignedCodeSet = dosenAssignments.map { it.kodeMk.trim().uppercase() }.toSet()
    val matchingCourses = remember(courseQuery, activeAvailableCourses, assignedCodeSet, role) {
        val q = courseQuery.trim()
        if (q.isEmpty()) {
            emptyList()
        } else {
            activeAvailableCourses
                .filter { c ->
                    (role != UserRole.DOSEN || c.kode.uppercase() !in assignedCodeSet) &&
                        (c.kode.contains(q, ignoreCase = true) || c.nama.contains(q, ignoreCase = true))
                }
                .take(5)
        }
    }
    val resolvedExistingCourse = remember(selectedCourse, courseQuery, activeAvailableCourses) {
        selectedCourse ?: activeAvailableCourses.firstOrNull {
            val q = courseQuery.trim()
            q.isNotEmpty() && (it.kode.equals(q, ignoreCase = true) || it.nama.equals(q, ignoreCase = true))
        }
    }

    fun tryAppendPendingDosenCourse(requireNonEmpty: Boolean = false): Boolean {
        val hasPending = courseQuery.isNotBlank() || kelasInput.isNotBlank() || newCourseCode.isNotBlank()
        if (!hasPending) {
            if (requireNonEmpty) {
                courseErrorRes = R.string.user_form_course_error_name_empty
                return false
            }
            return true
        }

        val singleClassRegex = Regex("^[A-Z]{1,2}$")
        val cleanClasses = kelasInput.split(",")
            .map { it.trim().uppercase() }
            .filter { it.isNotBlank() }
            .distinct()

        val err = when {
            resolvedExistingCourse == null && courseQuery.trim().isEmpty() ->
                R.string.user_form_course_error_name_empty
            resolvedExistingCourse == null && courseQuery.trim().length > ClassMuUtils.MAX_COURSE_NAME_LENGTH ->
                R.string.user_form_course_error_name_max
            resolvedExistingCourse == null && newCourseCode.trim().isEmpty() ->
                R.string.user_form_course_error_code_empty
            resolvedExistingCourse == null && (newCourseSemester.trim().toIntOrNull() !in 1..14) ->
                R.string.user_form_course_error_semester
            resolvedExistingCourse == null && !ClassMuUtils.isSemesterInActiveTerm(newCourseSemester) ->
                R.string.user_form_course_error_inactive_semester
            cleanClasses.isEmpty() || cleanClasses.any { !singleClassRegex.matches(it) } ->
                R.string.user_form_course_error_class
            else -> null
        }
        if (err != null) {
            courseErrorRes = err
            return false
        }

        val entry = CourseAssignmentInput(
            kodeMk = resolvedExistingCourse?.kode ?: newCourseCode.trim().uppercase(),
            namaMk = resolvedExistingCourse?.nama ?: courseQuery.trim(),
            semester = resolvedExistingCourse?.semester ?: newCourseSemester.trim().ifBlank { "1" },
            kelas = cleanClasses.sorted().joinToString(",")
        )
        val existingIdx = dosenAssignments.indexOfFirst {
            it.kodeMk.equals(entry.kodeMk, ignoreCase = true)
        }
        if (existingIdx >= 0) {
            dosenAssignments[existingIdx] = entry
        } else {
            dosenAssignments.add(entry)
        }
        courseQuery = ""
        selectedCourse = null
        newCourseCode = ""
        newCourseSemester = "1"
        kelasInput = ""
        courseErrorRes = null
        return true
    }

    val idLabel = stringResource(
        when (role) {
            UserRole.MAHASISWA -> R.string.user_form_id_nim
            UserRole.DOSEN -> R.string.user_form_id_nidn
            UserRole.ADMIN -> R.string.user_form_id_admin
        }
    )
    val expectedIdLength = ClassMuUtils.expectedNomorIndukLength(role)

    fun handleSubmit() {
        nameErrorRes = when {
            nama.isBlank() -> R.string.user_form_error_name
            !ClassMuUtils.isValidFullName(nama) -> R.string.user_form_error_name_invalid
            else -> null
        }
        idErrorText = when {
            nomorInduk.isBlank() -> context.getString(R.string.user_form_error_id_empty)
            !nomorInduk.trim().all { it.isDigit() } ->
                context.getString(R.string.user_form_error_id_digits, idLabel)
            nomorInduk.trim().length != expectedIdLength ->
                context.getString(R.string.user_form_error_id_length, idLabel, expectedIdLength)
            nomorInduk.trim().all { it == '0' } ->
                context.getString(R.string.user_form_error_id_zeros, idLabel)
            else -> null
        }
        emailErrorRes = when {
            email.isBlank() -> R.string.user_form_error_email_empty
            email.trim().length > ClassMuUtils.MAX_EMAIL_LENGTH -> R.string.user_form_error_email_length
            !ClassMuUtils.isValidUmyEmail(role, email) -> R.string.user_form_error_email_invalid
            else -> null
        }
        passwordErrorRes = if (isAddMode && !ClassMuUtils.isStrongPassword(password)) {
            R.string.user_form_error_password
        } else {
            null
        }

        val singleClassRegex = Regex("^[A-Z]{1,2}$")
        var submitCourseAssignments: List<CourseAssignmentInput> = emptyList()
        var submitKodeMk: String? = null
        var submitNamaMk: String? = null
        var submitSemester: String? = null
        var submitKelas: String? = null

        if (role == UserRole.DOSEN) {
            if (!tryAppendPendingDosenCourse()) {
                return
            }
            // Validasi kelas di setiap kartu MK dosen (minimal 1 kelas valid per MK)
            for (item in dosenAssignments) {
                val clsTokens = item.kelas.split(",")
                    .map { it.trim().uppercase() }
                    .filter { it.isNotBlank() }
                if (clsTokens.isEmpty() || clsTokens.any { !singleClassRegex.matches(it) }) {
                    courseErrorRes = R.string.user_form_course_error_class
                    return
                }
            }
            courseErrorRes = null
            submitCourseAssignments = dosenAssignments.toList()
            val first = submitCourseAssignments.firstOrNull()
            submitKodeMk = first?.kodeMk?.trim()?.uppercase()?.ifBlank { null }
            submitNamaMk = first?.namaMk?.trim()?.ifBlank { null }
            submitSemester = first?.semester?.trim()?.ifBlank { "1" }
            submitKelas = first?.kelas?.trim()?.uppercase()?.ifBlank { null }
        } else {
            val hasCourseInput = isAddMode && role == UserRole.MAHASISWA &&
                (courseQuery.isNotBlank() || kelasInput.isNotBlank() || newCourseCode.isNotBlank())
            val cleanClasses = kelasInput.split(",")
                .map { it.trim().uppercase() }
                .filter { it.isNotBlank() }
                .distinct()

            courseErrorRes = if (hasCourseInput) {
                when {
                    resolvedExistingCourse == null -> R.string.user_form_course_error_not_found_mhs
                    cleanClasses.size != 1 || !singleClassRegex.matches(cleanClasses.first()) ->
                        R.string.user_form_course_error_class
                    else -> null
                }
            } else {
                null
            }
            if (hasCourseInput) {
                submitKodeMk = resolvedExistingCourse?.kode ?: newCourseCode.trim().uppercase().ifBlank { null }
                submitNamaMk = resolvedExistingCourse?.nama ?: courseQuery.trim().ifBlank { null }
                submitKelas = cleanClasses.joinToString(",").ifBlank { null }
            }
        }

        if (nameErrorRes != null || idErrorText != null || emailErrorRes != null ||
            passwordErrorRes != null || courseErrorRes != null
        ) {
            return
        }
        submitErrorRes = null
        submitErrorText = null

        val defaultProdi = initialUser?.prodi.orEmpty()
        coroutineScope.launch {
            val result = if (isAddMode) {
                onSubmitAdd(
                    nama,
                    nomorInduk,
                    email,
                    password.trim(),
                    role,
                    defaultProdi,
                    isActive,
                    submitKodeMk,
                    submitNamaMk,
                    submitSemester,
                    submitKelas,
                    submitCourseAssignments
                )
            } else {
                onSubmitEdit(
                    initialUser.id,
                    nama,
                    nomorInduk,
                    email,
                    role,
                    defaultProdi,
                    isActive,
                    if (role == UserRole.DOSEN) submitCourseAssignments else null
                )
            }

            when (result) {
                UserSaveResult.DuplicateIdentifier ->
                    idErrorText = context.getString(R.string.user_form_error_id_duplicate)
                UserSaveResult.DuplicateEmail -> emailErrorRes = R.string.user_form_error_email_duplicate
                UserSaveResult.InvalidInput -> submitErrorRes = R.string.user_form_error_server_rejected
                is UserSaveResult.ServerError -> submitErrorText = result.message
                UserSaveResult.NetworkError -> submitErrorRes = R.string.user_form_error_network
                is UserSaveResult.Success -> Unit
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
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Symmetric centered Modal Sheet Header (V2)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Text(
                        text = stringResource(
                            if (isAddMode) R.string.user_form_add_title else R.string.user_form_edit_title
                        ),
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
                                contentDescription = stringResource(R.string.action_cancel),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = ClassMuTheme.colors.cardBorder,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.user_form_role_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                if (isAddMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UserRole.entries.forEach { roleOption ->
                            val isSelected = role == roleOption
                            val chipBg by animateColorAsState(
                                targetValue = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                animationSpec = tween(170),
                                label = "roleSelectorBg"
                            )
                            val chipFg by animateColorAsState(
                                targetValue = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                animationSpec = tween(170),
                                label = "roleSelectorFg"
                            )
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        role = roleOption
                                        nomorInduk = nomorInduk.take(ClassMuUtils.expectedNomorIndukLength(roleOption))
                                        idErrorText = null
                                        emailErrorRes = null
                                        courseQuery = ""
                                        selectedCourse = null
                                        newCourseCode = ""
                                        newCourseSemester = "1"
                                        kelasInput = ""
                                        dosenAssignments.clear()
                                        courseErrorRes = null
                                        submitErrorRes = null
                                        submitErrorText = null
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = chipBg,
                                border = if (isSelected) null else BorderStroke(1.dp, ClassMuTheme.colors.cardBorder)
                            ) {
                                Text(
                                    text = stringResource(roleOption.labelRes),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = chipFg,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                )
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = stringResource(role.labelRes),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.user_form_role_locked_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FormField(
                    label = stringResource(R.string.user_form_name_label),
                    value = nama,
                    onValueChange = { incoming ->
                        val cleanLetters = incoming
                            .filter { ch -> !ch.isDigit() && ch != '\n' && ch != '\r' && ch != '\t' }
                            .take(ClassMuUtils.MAX_FULL_NAME_LENGTH)
                        nama = cleanLetters
                        nameErrorRes = when {
                            incoming.any { ch -> ch.isDigit() } -> R.string.user_form_error_name_invalid
                            cleanLetters.isNotBlank() &&
                                cleanLetters.count { it.isLetter() } >= 2 &&
                                !ClassMuUtils.isValidFullName(cleanLetters) -> R.string.user_form_error_name_invalid
                            else -> null
                        }
                    },
                    placeholder = stringResource(R.string.user_form_name_placeholder),
                    errorText = nameErrorRes?.let { stringResource(it) }
                )
                FormField(
                    label = idLabel,
                    value = nomorInduk,
                    onValueChange = { incoming ->
                        val hasNonDigit = incoming.any { ch -> !ch.isDigit() }
                        val digitsOnly = incoming
                            .filter { ch -> ch.isDigit() }
                            .take(expectedIdLength)
                        nomorInduk = digitsOnly
                        idErrorText = if (hasNonDigit) {
                            context.getString(R.string.user_form_error_id_digits, idLabel)
                        } else {
                            null
                        }
                    },
                    placeholder = stringResource(R.string.user_form_id_placeholder, idLabel),
                    keyboardType = KeyboardType.Number,
                    errorText = idErrorText
                )
                FormField(
                    label = stringResource(R.string.user_form_email_label),
                    value = email,
                    onValueChange = {
                        email = it.take(ClassMuUtils.MAX_EMAIL_LENGTH)
                        emailErrorRes = null
                    },
                    placeholder = stringResource(R.string.user_form_email_placeholder),
                    keyboardType = KeyboardType.Email,
                    errorText = emailErrorRes?.let { stringResource(it) }
                )

                if (isAddMode) {
                    FormField(
                        label = stringResource(R.string.user_form_password_label),
                        value = password,
                        onValueChange = {
                            password = it
                            passwordErrorRes = null
                        },
                        placeholder = stringResource(R.string.user_form_password_placeholder),
                        keyboardType = KeyboardType.Password,
                        isPassword = true,
                        errorText = passwordErrorRes?.let { stringResource(it) }
                    )
                }

                AnimatedVisibility(
                    visible = role == UserRole.DOSEN || (isAddMode && role == UserRole.MAHASISWA),
                    enter = expandVertically(tween(240)) + fadeIn(tween(220)),
                    exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ClassMuTheme.colors.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = stringResource(
                                    if (role == UserRole.DOSEN) {
                                        R.string.user_form_course_section_dosen
                                    } else {
                                        R.string.user_form_course_section_mhs
                                    }
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            // Daftar Multi-MK Dosen yang sudah ditambahkan (masing-masing punya kelas sendiri)
                            if (role == UserRole.DOSEN && dosenAssignments.isNotEmpty()) {
                                dosenAssignments.forEachIndexed { idx, item ->
                                    val existingOwnerCourse = availableCourses.firstOrNull {
                                        it.kode.equals(item.kodeMk, ignoreCase = true)
                                    }
                                    val isReassigning = existingOwnerCourse != null &&
                                        existingOwnerCourse.idDosen.isNotBlank() &&
                                        existingOwnerCourse.idDosen != initialUser?.id &&
                                        existingOwnerCourse.idDosen != initialUser?.nomorInduk
                                    val oldOwnerName = if (isReassigning) {
                                        userNameByIdOrNidn[existingOwnerCourse?.idDosen]
                                            ?: existingOwnerCourse?.namaDosen?.ifBlank { existingOwnerCourse.idDosen }
                                            ?: ""
                                    } else {
                                        ""
                                    }
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        border = BorderStroke(0.75.dp, ClassMuTheme.colors.cardBorder)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "${item.kodeMk} · ${item.namaMk}",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "Semester ${item.semester.ifBlank { "-" }}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                IconButton(
                                                    onClick = {
                                                        dosenAssignments.removeAt(idx)
                                                        courseErrorRes = null
                                                    },
                                                    modifier = Modifier.size(30.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Delete,
                                                        contentDescription = "Hapus MK",
                                                        tint = MaterialTheme.colorScheme.error,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            if (isReassigning && oldOwnerName.isNotBlank()) {
                                                Text(
                                                    text = "Dialihkan dari $oldOwnerName",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            val rowClassSet = item.kelas
                                                .split(",")
                                                .map { it.trim().uppercase() }
                                                .filter { it.isNotBlank() }
                                                .toSet()
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                listOf("A", "B", "C", "D", "E", "F").forEach { cls ->
                                                    val isPicked = cls in rowClassSet
                                                    FilterChip(
                                                        selected = isPicked,
                                                        onClick = {
                                                            val next = if (isPicked) rowClassSet - cls else rowClassSet + cls
                                                            dosenAssignments[idx] = item.copy(
                                                                kelas = next.sorted().joinToString(",")
                                                            )
                                                            courseErrorRes = null
                                                        },
                                                        label = { Text(cls) }
                                                    )
                                                }
                                            }
                                            OutlinedTextField(
                                                value = item.kelas,
                                                onValueChange = { raw ->
                                                    val filtered = raw.uppercase()
                                                        .filter { ch -> ch.isLetter() || ch == ',' || ch == ' ' }
                                                        .take(30)
                                                    dosenAssignments[idx] = item.copy(kelas = filtered)
                                                    courseErrorRes = null
                                                },
                                                placeholder = {
                                                    Text(stringResource(R.string.user_form_course_class_placeholder_dosen))
                                                },
                                                singleLine = true,
                                                shape = RoundedCornerShape(12.dp),
                                                colors = classMuTonalTextFieldColors(),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                            FormField(
                                label = stringResource(R.string.user_form_course_search_label),
                                value = courseQuery,
                                onValueChange = {
                                    val hadSelection = selectedCourse != null
                                    courseQuery = it.take(ClassMuUtils.MAX_COURSE_NAME_LENGTH)
                                    selectedCourse = null
                                    if (it.isBlank() || hadSelection) {
                                        newCourseCode = ""
                                        if (hadSelection && role == UserRole.DOSEN) {
                                            kelasInput = ""
                                        }
                                    }
                                    courseErrorRes = null
                                },
                                placeholder = stringResource(R.string.user_form_course_search_placeholder)
                            )

                            if (matchingCourses.isNotEmpty() && selectedCourse == null) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        matchingCourses.forEachIndexed { idx, course ->
                                            if (idx > 0) {
                                                HorizontalDivider(
                                                    thickness = 0.5.dp,
                                                    color = MaterialTheme.colorScheme.outlineVariant
                                                )
                                            }
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        selectedCourse = course
                                                        courseQuery = "${course.kode} - ${course.nama}"
                                                        newCourseCode = course.kode
                                                        newCourseSemester = course.semester.ifBlank { "1" }
                                                        if (role == UserRole.DOSEN) {
                                                            kelasInput = course.kelas
                                                        }
                                                        courseErrorRes = null
                                                    }
                                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                                            ) {
                                                Text(
                                                    text = "${course.kode} · ${course.nama}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = buildString {
                                                        append("Semester ${course.semester.ifBlank { "-" }}")
                                                        if (course.kelas.isNotBlank()) {
                                                            append(" · Kelas: ${course.kelas}")
                                                        }
                                                        val owner = userNameByIdOrNidn[course.idDosen] ?: course.namaDosen
                                                        if (role == UserRole.DOSEN && owner.isNotBlank() &&
                                                            course.idDosen != initialUser?.id &&
                                                            course.idDosen != initialUser?.nomorInduk
                                                        ) {
                                                            append(" · Saat ini: $owner")
                                                        }
                                                    },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (resolvedExistingCourse != null) {
                                Text(
                                    text = stringResource(
                                        R.string.user_form_course_found_hint,
                                        resolvedExistingCourse.kode
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else if (role == UserRole.DOSEN && courseQuery.isNotBlank()) {
                                Text(
                                    text = stringResource(R.string.user_form_course_new_hint),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        FormField(
                                            label = stringResource(R.string.user_form_course_code_label),
                                            value = newCourseCode,
                                            onValueChange = {
                                                newCourseCode = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(10)
                                                courseErrorRes = null
                                            },
                                            placeholder = stringResource(R.string.user_form_course_code_placeholder)
                                        )
                                    }
                                    Box(modifier = Modifier.weight(1f)) {
                                        FormField(
                                            label = stringResource(R.string.user_form_course_semester_label),
                                            value = newCourseSemester,
                                            onValueChange = {
                                                newCourseSemester = it.filter { ch -> ch.isDigit() }.take(2)
                                                courseErrorRes = null
                                            },
                                            placeholder = stringResource(R.string.user_form_course_semester_placeholder),
                                            keyboardType = KeyboardType.Number
                                        )
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = stringResource(R.string.user_form_course_class_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val selectedClassSet = kelasInput
                                    .split(",")
                                    .map { it.trim().uppercase() }
                                    .filter { it.isNotBlank() }
                                    .toSet()
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf("A", "B", "C", "D", "E", "F").forEach { cls ->
                                        val isPicked = cls in selectedClassSet
                                        FilterChip(
                                            selected = isPicked,
                                            onClick = {
                                                kelasInput = if (role == UserRole.DOSEN) {
                                                    val next = if (isPicked) selectedClassSet - cls else selectedClassSet + cls
                                                    next.sorted().joinToString(",")
                                                } else {
                                                    if (isPicked) "" else cls
                                                }
                                                courseErrorRes = null
                                            },
                                            label = { Text(cls) }
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = kelasInput,
                                    onValueChange = { raw ->
                                        kelasInput = if (role == UserRole.DOSEN) {
                                            raw.uppercase().filter { ch -> ch.isLetter() || ch == ',' || ch == ' ' }.take(30)
                                        } else {
                                            raw.uppercase().filter { ch -> ch.isLetter() }.take(2)
                                        }
                                        courseErrorRes = null
                                    },
                                    placeholder = {
                                        Text(
                                            stringResource(
                                                if (role == UserRole.DOSEN) {
                                                    R.string.user_form_course_class_placeholder_dosen
                                                } else {
                                                    R.string.user_form_course_class_placeholder_mhs
                                                }
                                            )
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = classMuTonalTextFieldColors(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            if (role == UserRole.DOSEN) {
                                OutlinedButton(
                                    onClick = { tryAppendPendingDosenCourse(requireNonEmpty = true) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text("Tambahkan MK ke Daftar")
                                }
                            }

                            courseErrorRes?.let { errRes ->
                                val errMsg = if (errRes == R.string.user_form_course_error_inactive_semester) {
                                    stringResource(errRes, ClassMuUtils.activePeriodLabel())
                                } else {
                                    stringResource(errRes)
                                }
                                Text(
                                    text = errMsg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
                if (!isAddMode && role == UserRole.MAHASISWA) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ClassMuTheme.colors.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(
                                    if (role == UserRole.DOSEN) {
                                        R.string.user_form_readonly_courses_title_dosen
                                    } else {
                                        R.string.user_form_readonly_courses_title_mhs
                                    },
                                    ClassMuUtils.activePeriodLabel()
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (assignedCoursesSummary.isEmpty()) {
                                Text(
                                    text = stringResource(
                                        if (role == UserRole.DOSEN) {
                                            R.string.admin_mk_dosen_empty
                                        } else {
                                            R.string.admin_mk_mhs_empty
                                        }
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                assignedCoursesSummary.forEachIndexed { idx, line ->
                                    if (idx > 0) {
                                        HorizontalDivider(
                                            thickness = 0.5.dp,
                                            color = ClassMuTheme.colors.cardBorder
                                        )
                                    }
                                    Text(
                                        text = line,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            Text(
                                text = stringResource(R.string.user_form_readonly_courses_note),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.user_form_status_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(
                                if (isEditingSelf) {
                                    R.string.user_form_status_self_locked
                                } else {
                                    R.string.user_form_status_subtitle
                                }
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isActive,
                        enabled = !isEditingSelf,
                        onCheckedChange = { isActive = it }
                    )
                }

                AnimatedVisibility(
                    visible = submitErrorRes != null || submitErrorText != null,
                    enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                    exit = shrinkVertically(tween(160)) + fadeOut(tween(140))
                ) {
                    val errText = submitErrorText ?: submitErrorRes?.let { stringResource(it) }
                    errText?.let { message ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = ::handleSubmit,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = stringResource(
                            if (isAddMode) {
                                R.string.user_form_submit_add
                            } else {
                                R.string.action_save_changes
                            }
                        ),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    errorText: String? = null
) {
    var passwordVisible by remember(isPassword) { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder) },
            isError = errorText != null,
            singleLine = true,
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Outlined.VisibilityOff
                            } else {
                                Icons.Outlined.Visibility
                            },
                            contentDescription = stringResource(
                                if (passwordVisible) {
                                    R.string.login_hide_password
                                } else {
                                    R.string.login_show_password
                                }
                            ),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(14.dp),
            colors = classMuTonalTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        if (errorText != null) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
