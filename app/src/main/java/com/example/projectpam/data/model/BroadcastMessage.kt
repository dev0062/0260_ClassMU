package com.example.projectpam.data.model

import androidx.annotation.StringRes
import com.example.projectpam.R

enum class BroadcastCategory(@param:StringRes val labelRes: Int) {
    PENTING(R.string.category_penting),
    JADWAL(R.string.category_jadwal),
    TUGAS(R.string.category_tugas),
    PENGUMUMAN(R.string.category_pengumuman)
}

data class BroadcastMessage(
    val id: String,
    val judul: String,
    val isi: String,
    val kodeMatkul: String,
    val namaMatkul: String,
    val kelas: String,
    val namaDosen: String,
    val dosenId: String,
    val waktuKirim: String,
    val kategori: BroadcastCategory,
    val infoTambahan: String? = null,
    val isPinned: Boolean = false,
    val isRead: Boolean = false
)
