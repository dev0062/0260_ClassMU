package com.example.projectpam.ui.screen.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.projectpam.R
import com.example.projectpam.data.model.UserModel
import com.example.projectpam.data.model.UserRole
import com.example.projectpam.ui.components.FilterChipRow
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserFormSheet(
    initialUser: UserModel?,
    onDismiss: () -> Unit,
    onSave: (UserModel) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val defaultProdi = stringResource(R.string.default_prodi)

    var nama by remember(initialUser) { mutableStateOf(initialUser?.nama ?: "") }
    var role by remember(initialUser) { mutableStateOf(initialUser?.role ?: UserRole.MAHASISWA) }
    var nomorInduk by remember(initialUser) { mutableStateOf(initialUser?.nomorInduk ?: "") }
    var email by remember(initialUser) { mutableStateOf(initialUser?.email ?: "") }
    var prodi by remember(initialUser) { mutableStateOf(initialUser?.prodi ?: defaultProdi) }
    var matkulText by remember(initialUser) {
        mutableStateOf(initialUser?.mataKuliahDiampu?.joinToString(", ") ?: "")
    }
    var isActive by remember(initialUser) { mutableStateOf(initialUser?.isActive ?: true) }

    val idLabel = stringResource(
        when (role) {
            UserRole.MAHASISWA -> R.string.user_form_id_nim
            UserRole.DOSEN -> R.string.user_form_id_nidn
            UserRole.ADMIN -> R.string.user_form_id_admin
        }
    )

    val isValid = nama.isNotBlank() && nomorInduk.isNotBlank() && email.isNotBlank()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = stringResource(
                        if (initialUser == null) {
                            R.string.user_form_add_title
                        } else {
                            R.string.user_form_edit_title
                        }
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.user_form_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
                    onSelect = { role = it },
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
                    onValueChange = { nama = it },
                    placeholder = stringResource(R.string.user_form_name_placeholder)
                )
                FormField(
                    label = idLabel,
                    value = nomorInduk,
                    onValueChange = { nomorInduk = it },
                    placeholder = stringResource(R.string.user_form_id_placeholder, idLabel)
                )
                FormField(
                    label = stringResource(R.string.user_form_email_label),
                    value = email,
                    onValueChange = { email = it },
                    placeholder = stringResource(R.string.user_form_email_placeholder)
                )
                FormField(
                    label = stringResource(R.string.user_form_prodi_label),
                    value = prodi,
                    onValueChange = { prodi = it },
                    placeholder = stringResource(R.string.user_form_prodi_placeholder)
                )

                if (role == UserRole.DOSEN) {
                    FormField(
                        label = stringResource(R.string.user_form_courses_label),
                        value = matkulText,
                        onValueChange = { matkulText = it },
                        placeholder = stringResource(R.string.user_form_courses_placeholder)
                    )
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
                    onClick = {
                        val matkulList = if (role == UserRole.DOSEN) {
                            matkulText.split(",")
                                .map { it.trim() }
                                .filter { it.isNotBlank() }
                        } else {
                            emptyList()
                        }
                        onSave(
                            UserModel(
                                id = initialUser?.id ?: "u-${UUID.randomUUID().toString().take(6)}",
                                nama = nama.trim(),
                                nomorInduk = nomorInduk.trim(),
                                email = email.trim(),
                                role = role,
                                prodi = prodi.trim().ifBlank { defaultProdi },
                                mataKuliahDiampu = matkulList,
                                isActive = isActive
                            )
                        )
                    },
                    enabled = isValid,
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
                            if (initialUser == null) {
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
    placeholder: String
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
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedBorderColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
