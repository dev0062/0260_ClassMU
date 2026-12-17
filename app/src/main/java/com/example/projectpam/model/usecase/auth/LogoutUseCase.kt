package com.example.projectpam.model.usecase.auth

import com.example.projectpam.model.domain.CourseInfo
import com.example.projectpam.model.repository.ClassMuRepository
import com.example.projectpam.model.repository.SessionRepository

/**
 * Use Case Logout (REQ-AUTH-5): menghapus sesi login, token FCM, dan cache lokal perangkat.
 */
class LogoutUseCase(
    private val sessionRepository: SessionRepository,
    private val classMuRepository: ClassMuRepository? = null
) {
    suspend operator fun invoke(
        bearerToken: String? = null,
        courses: List<CourseInfo> = emptyList()
    ) {
        classMuRepository?.clearLocalSessionData(bearerToken = bearerToken, courses = courses)
        sessionRepository.clearUserSession()
    }
}
