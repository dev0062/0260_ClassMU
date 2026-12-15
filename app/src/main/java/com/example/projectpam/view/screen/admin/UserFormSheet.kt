package com.example.projectpam.view.screen.admin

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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.projectpam.R
import com.example.projectpam.model.domain.UserModel
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.model.domain.UserSaveResult
import com.example.projectpam.viewmodel.mapper.labelRes
import com.example.projectpam.view.components.FilterChipRow
import com.example.projectpam.utils.ClassMuUtils

/**
 * Bottom Sheet Tambah & Edit User sesuai REQ-ADM-3 & REQ-ADM-4:
 * - Password awal saat tambah user
 * - Validasi duplikat NIM/NIDN dan Email dengan pesan error inline merah
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserFormSheet(
    initialUser: UserModel?,
    onDismiss: () -> Unit,
    onSubmitAdd: suspend (
        nama: String,
        nomorInduk: String,
        email: String,
        password: String,
        role: UserRole,
        prodi: String,
        isActive: Boolean
    ) -> UserSaveResult,
    onSubmitEdit: suspend (
        userId: String,
        nama: String,
        nomorInduk: String,
        email: String,
        role: UserRole,
        prodi: String,
        isActive: Boolean
    ) -> UserSaveResult
) {
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isAddMode = initialUser == null

    var nama by remember(initialUser) { mutableStateOf(initialUser?.nama ?: "") }
    var role by remember(initialUser) { mutableStateOf(initialUser?.role ?: UserRole.MAHASISWA) }
    var nomorInduk by remember(initialUser) { mutableStateOf(initialUser?.nomorInduk ?: "") }
    var email by remember(initialUser) { mutableStateOf(initialUser?.email ?: "") }
    var password by remember(initialUser) { mutableStateOf("") }
    var prodi by remember(initialUser) { mutableStateOf(initialUser?.prodi ?: "") }
    var isActive by remember(initialUser) { mutableStateOf(initialUser?.isActive ?: true) }

    var nameErrorRes by remember { mutableStateOf<Int?>(null) }
    var idErrorRes by remember { mutableStateOf<Int?>(null) }
    var emailErrorRes by remember { mutableStateOf<Int?>(null) }
    var passwordErrorRes by remember { mutableStateOf<Int?>(null) }

    val idLabel = stringResource(
        when (role) {
            UserRole.MAHASISWA -> R.string.user_form_id_nim
            UserRole.DOSEN -> R.string.user_form_id_nidn
            UserRole.ADMIN -> R.string.user_form_id_admin
        }
    )

    fun handleSubmit() {
        nameErrorRes = if (nama.isBlank()) R.string.user_form_error_name else null
        idErrorRes = if (nomorInduk.isBlank()) R.string.user_form_error_id_empty else null
        emailErrorRes = when {
            email.isBlank() -> R.string.user_form_error_email_empty
            !ClassMuUtils.isValidEmail(email) -> R.string.user_form_error_email_invalid
            else -> null
        }
        passwordErrorRes = if (isAddMode && password.trim().length < ClassMuUtils.MIN_PASSWORD_LENGTH) {
            R.string.user_form_error_password
        } else {
            null
        }

        if (nameErrorRes != null || idErrorRes != null || emailErrorRes != null || passwordErrorRes != null) {
            return
        }

        val cleanProdi = prodi.trim()
        coroutineScope.launch {
            val result = if (isAddMode) {
                onSubmitAdd(nama, nomorInduk, email, password.trim(), role, cleanProdi, isActive)
            } else {
                onSubmitEdit(initialUser.id, nama, nomorInduk, email, role, cleanProdi, isActive)
            }

            when (result) {
                UserSaveResult.DuplicateIdentifier -> idErrorRes = R.string.user_form_error_id_duplicate
                UserSaveResult.DuplicateEmail -> emailErrorRes = R.string.user_form_error_email_duplicate
                UserSaveResult.InvalidInput -> Unit
                is UserSaveResult.Success -> Unit
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            if (isAddMode) R.string.user_form_add_title else R.string.user_form_edit_title
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.user_form_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    modifier = Modifier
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

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.user_form_role_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                FilterChipRow(
                    items = UserRole.entries,
                    selectedItem = role,
                    itemLabel = { stringResource(it.labelRes) },
                    onItemSelected = { role = it },
                    contentPadding = PaddingValues(horizontal = 20.dp)
                )
            }

            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FormField(
                    label = stringResource(R.string.user_form_name_label),
                    value = nama,
                    onValueChange = {
                        nama = it
                        nameErrorRes = null
                    },
                    placeholder = stringResource(R.string.user_form_name_placeholder),
                    errorText = nameErrorRes?.let { stringResource(it) }
                )
                FormField(
                    label = idLabel,
                    value = nomorInduk,
                    onValueChange = {
                        nomorInduk = it
                        idErrorRes = null
                    },
                    placeholder = stringResource(R.string.user_form_id_placeholder, idLabel),
                    errorText = idErrorRes?.let { stringResource(it) }
                )
                FormField(
                    label = stringResource(R.string.user_form_email_label),
                    value = email,
                    onValueChange = {
                        email = it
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

                FormField(
                    label = stringResource(R.string.user_form_prodi_label),
                    value = prodi,
                    onValueChange = { prodi = it },
                    placeholder = stringResource(R.string.user_form_prodi_placeholder)
                )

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
                            text = stringResource(R.string.user_form_status_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isActive,
                        onCheckedChange = { isActive = it }
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = ::handleSubmit,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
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
            visualTransformation = if (isPassword) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedBorderColor = MaterialTheme.colorScheme.primary
            ),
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
