package com.example.projectpam.model.usecase.mahasiswa

import com.example.projectpam.model.domain.BroadcastReactions
import com.example.projectpam.model.repository.ClassMuRepository

/**
 * Use Case Reaksi Emoji 1-Pilihan per Mahasiswa (SRS v0.2).
 */
class ToggleBroadcastReactionUseCase(
    private val repository: ClassMuRepository
) {
    suspend operator fun invoke(
        messageId: String,
        userId: String,
        emoji: String,
        bearerToken: String? = null
    ) {
        if (emoji !in BroadcastReactions.SUPPORTED) return
        repository.toggleBroadcastReaction(messageId, userId, emoji, bearerToken)
    }
}
