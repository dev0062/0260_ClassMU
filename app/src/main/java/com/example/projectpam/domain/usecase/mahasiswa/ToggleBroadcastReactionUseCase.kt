package com.example.projectpam.domain.usecase.mahasiswa

import com.example.projectpam.domain.model.BroadcastReactions
import com.example.projectpam.domain.repository.ClassMuRepository

/**
 * Use Case Reaksi Emoji 1-Pilihan per Mahasiswa (SRS v0.2).
 */
class ToggleBroadcastReactionUseCase(
    private val repository: ClassMuRepository
) {
    suspend operator fun invoke(messageId: String, userId: String, emoji: String) {
        if (emoji !in BroadcastReactions.SUPPORTED) return
        repository.toggleBroadcastReaction(messageId, userId, emoji)
    }
}
