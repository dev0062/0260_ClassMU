package com.example.projectpam.domain.usecase.mahasiswa

import com.example.projectpam.domain.model.BroadcastMessage
import com.example.projectpam.domain.repository.ClassMuRepository

/**
 * Use Case Penanda Status Baca Mahasiswa (REQ-MHS-2 / Tabel DetailBroadcast).
 */
class MarkBroadcastReadUseCase(
    private val repository: ClassMuRepository
) {
    suspend operator fun invoke(
        messageId: String,
        userId: String,
        bearerToken: String? = null
    ) {
        repository.markBroadcastRead(messageId, userId, bearerToken)
    }

    suspend fun markAll(
        userId: String,
        feed: List<BroadcastMessage>,
        bearerToken: String? = null
    ) {
        val unreadIds = feed
            .filter { !it.isReadBy(userId) }
            .map { it.id }
        if (unreadIds.isNotEmpty()) {
            repository.markAllBroadcastsRead(userId, unreadIds, bearerToken)
        }
    }
}
