package com.example.projectpam.model.domain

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
 * Daftar 6 reaksi emoji 1-pilihan per mahasiswa sesuai SRS v0.2.
 */
object BroadcastReactions {
    val SUPPORTED: List<String> = listOf("👍", "❤️", "😂", "😮", "😢", "🙏")
}

/**
 * Entitas domain pengumuman selaras Tabel InfoPengumuman + DetailBroadcast pada SRS v0.2.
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
    val attachmentUri: String? = null,
    val attachmentName: String? = null,
    val readByUserIds: Set<String> = emptySet(),
    val reactionsByUserId: Map<String, String> = emptyMap()
) {
    val isEdited: Boolean
        get() = !updatedAt.isNullOrBlank()

    val hasAttachment: Boolean
        get() = !attachmentUri.isNullOrBlank()

    val totalReactions: Int
        get() = reactionsByUserId.size

    val reactionCounts: Map<String, Int>
        get() {
            val grouped = reactionsByUserId.values.groupingBy { it }.eachCount()
            return BroadcastReactions.SUPPORTED.associateWith { grouped[it] ?: 0 }
        }

    fun isReadBy(userId: String): Boolean = userId in readByUserIds

    fun reactionFor(userId: String): String? = reactionsByUserId[userId]
}
