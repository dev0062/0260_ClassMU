package com.example.projectpam.model.usecase.auth

import com.example.projectpam.model.domain.CourseInfo
import com.example.projectpam.model.domain.UserModel
import com.example.projectpam.model.repository.ClassMuRepository
import com.example.projectpam.model.repository.SessionRepository

/**
 * Use Case Pengaturan Notifikasi Push (FCM) oleh pengguna dari halaman Profil.
 */
class UpdatePushNotificationsUseCase(
    private val sessionRepository: SessionRepository,
    private val classMuRepository: ClassMuRepository
) {
    suspend operator fun invoke(
        enabled: Boolean,
        user: UserModel,
        courses: List<CourseInfo>,
        bearerToken: String?
    ) {
        sessionRepository.setNotificationsEnabled(enabled)
        classMuRepository.updatePushNotificationSubscription(
            enabled = enabled,
            user = user,
            courses = courses,
            bearerToken = bearerToken
        )
    }
}
