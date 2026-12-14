package com.example.projectpam.domain.usecase.mahasiswa

import com.example.projectpam.domain.model.UserModel
import com.example.projectpam.domain.repository.ClassMuRepository

/**
 * Use Case Pull-to-Refresh & Fallback Cache Offline Room (REQ-MHS-3 & REQ-MHS-5).
 */
class RefreshFeedUseCase(
    private val repository: ClassMuRepository
) {
    suspend operator fun invoke(
        bearerToken: String?,
        currentUser: UserModel? = null
    ): Boolean {
        return repository.syncFromServerIfAvailable(bearerToken, currentUser)
    }
}
