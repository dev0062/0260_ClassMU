package com.example.projectpam.utils.fcm

import com.example.projectpam.api.dto.FcmTokenRequest
import com.example.projectpam.api.service.ServiceApiClassMu
import com.example.projectpam.model.domain.CourseInfo
import com.example.projectpam.model.domain.UserModel
import com.example.projectpam.model.domain.UserRole
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Helper pendaftaran token perangkat FCM ke Backend PostgreSQL (PUT /api/auth/fcm-token)
 * serta langganan topik mata kuliah `course_<id_mk>` untuk Mahasiswa.
 */
object FcmRegistrationHelper {

    suspend fun syncForUser(
        apiService: ServiceApiClassMu,
        user: UserModel,
        courses: List<CourseInfo>,
        bearerToken: String
    ) {
        if (bearerToken.isBlank()) return
        val token = fetchCurrentToken()
        if (!token.isNullOrBlank()) {
            runCatching {
                apiService.updateFcmToken("Bearer $bearerToken", FcmTokenRequest(token))
            }
        }
        if (user.role == UserRole.MAHASISWA) {
            val messaging = FirebaseMessaging.getInstance()
            courses.forEach { course ->
                runCatching {
                    messaging.subscribeToTopic("course_${course.idMk}")
                }
                val cleanKelas = course.kelas.trim().uppercase()
                if (cleanKelas.isNotBlank() && cleanKelas != "ALL") {
                    runCatching {
                        messaging.subscribeToTopic("course_${course.idMk}_$cleanKelas")
                    }
                }
            }
        }
    }

    suspend fun clearForUser(
        apiService: ServiceApiClassMu,
        courses: List<CourseInfo>,
        bearerToken: String?
    ) {
        if (!bearerToken.isNullOrBlank()) {
            runCatching {
                apiService.clearFcmToken("Bearer $bearerToken")
            }
        }
        val messaging = runCatching { FirebaseMessaging.getInstance() }.getOrNull() ?: return
        courses.forEach { course ->
            runCatching {
                messaging.unsubscribeFromTopic("course_${course.idMk}")
            }
            val cleanKelas = course.kelas.trim().uppercase()
            if (cleanKelas.isNotBlank() && cleanKelas != "ALL") {
                runCatching {
                    messaging.unsubscribeFromTopic("course_${course.idMk}_$cleanKelas")
                }
            }
        }
    }

    private suspend fun fetchCurrentToken(): String? = suspendCancellableCoroutine { cont ->
        runCatching {
            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { token ->
                    if (cont.isActive) cont.resume(token)
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume(null)
                }
        }.onFailure {
            if (cont.isActive) cont.resume(null)
        }
    }
}
