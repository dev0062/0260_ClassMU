package com.example.projectpam.data.model

import androidx.annotation.StringRes
import com.example.projectpam.R

/**
 * Kategori info sesuai REQ-DSN-2 & Tabel InfoPengumuman:
 * JADWAL, TUGAS, RUANGAN, UMUM.
 */
enum class BroadcastCategory(@param:StringRes val labelRes: Int) {
    JADWAL(R.string.category_jadwal),
    TUGAS(R.string.category_tugas),
    RUANGAN(R.string.category_ruangan),
    UMUM(R.string.category_umum)
}

/**
 * Selaras Tabel InfoPengumuman + DetailBroadcast pada SRS Kamus Data.
 */
data class BroadcastMessage(
    val id: String,
    val idMk: String,
    val kodeMatkul: String,
    val namaMatkul: String,
    val kelas: String,
    val dosenId: String,
    val namaDosen: String,
    val judul: String,
    val isi: String,
    val kategori: BroadcastCategory,
    val createdAt: String,
    val updatedAt: String? = null,
    val readByUserIds: Set<String> = emptySet()
) {
    val isEdited: Boolean
        get() = !updatedAt.isNullOrBlank()

    fun isReadBy(userId: String): Boolean = userId in readByUserIds
}
