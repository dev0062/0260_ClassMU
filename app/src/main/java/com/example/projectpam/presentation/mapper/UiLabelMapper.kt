package com.example.projectpam.presentation.mapper

import androidx.annotation.StringRes
import com.example.projectpam.R
import com.example.projectpam.domain.model.BroadcastCategory
import com.example.projectpam.domain.model.UserRole

/**
 * Pemetaan entitas Domain ke Android String Resource pada Lapisan Presentation.
 * Memisahkan dependensi Android `R` dari lapisan Domain.
 */
@get:StringRes
val UserRole.labelRes: Int
    get() = when (this) {
        UserRole.MAHASISWA -> R.string.role_mahasiswa
        UserRole.DOSEN -> R.string.role_dosen
        UserRole.ADMIN -> R.string.role_admin
    }

@get:StringRes
val BroadcastCategory.labelRes: Int
    get() = when (this) {
        BroadcastCategory.JADWAL -> R.string.category_jadwal
        BroadcastCategory.TUGAS -> R.string.category_tugas
        BroadcastCategory.RUANGAN -> R.string.category_ruangan
        BroadcastCategory.UMUM -> R.string.category_umum
    }
