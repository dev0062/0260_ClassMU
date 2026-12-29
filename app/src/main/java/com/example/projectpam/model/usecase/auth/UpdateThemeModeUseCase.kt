package com.example.projectpam.model.usecase.auth

import com.example.projectpam.model.domain.AppThemeMode
import com.example.projectpam.model.repository.SessionRepository

/**
 * Use Case untuk menyimpan preferensi tema tampilan aplikasi (Sistem / Terang / Gelap).
 */
class UpdateThemeModeUseCase(
    private val sessionRepository: SessionRepository
) {
    suspend operator fun invoke(mode: AppThemeMode) {
        sessionRepository.setThemeMode(mode)
    }
}
