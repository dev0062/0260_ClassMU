package com.example.projectpam.domain.model

/**
 * Kategori pengumuman perkuliahan sesuai REQ-DSN-2 & Tabel InfoPengumuman:
 * JADWAL, TUGAS, RUANGAN, UMUM.
 */
enum class BroadcastCategory {
    JADWAL,
    TUGAS,
    RUANGAN,
    UMUM
}

/**
 * Entitas domain pengumuman selaras Tabel InfoPengumuman + DetailBroadcast pada SRS.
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
