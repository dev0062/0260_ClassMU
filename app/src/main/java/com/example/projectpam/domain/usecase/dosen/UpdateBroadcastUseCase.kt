package com.example.projectpam.domain.usecase.dosen

import com.example.projectpam.domain.model.BroadcastActionResult
import com.example.projectpam.domain.model.BroadcastCategory
import com.example.projectpam.domain.model.CourseInfo
import com.example.projectpam.domain.model.UserModel
import com.example.projectpam.domain.model.UserRole
import com.example.projectpam.domain.repository.ClassMuRepository
import com.example.projectpam.utils.ClassMuUtils

/**
 * Use Case Edit Broadcast oleh Dosen (REQ-DSN-5).
 * Menegakkan RBAC DOSEN, kepemilikan mata kuliah, batas karakter SRS, serta penanda status Diedit.
 */
class UpdateBroadcastUseCase(
    private val repository: ClassMuRepository
) {
    suspend operator fun invoke(
        dosen: UserModel,
        messageId: String,
        course: CourseInfo,
        category: BroadcastCategory,
        judul: String,
        isi: String,
        attachmentUri: String? = null,
        attachmentName: String? = null,
        bearerToken: String? = null
    ): BroadcastActionResult {
        if (dosen.role != UserRole.DOSEN) {
            return BroadcastActionResult.UnauthorizedRole
        }
        if (course.idDosen != dosen.id) {
            return BroadcastActionResult.CourseNotTaughtByDosen
        }

        val cleanTitle = judul.trim()
        val cleanBody = isi.trim()
        if (cleanTitle.isEmpty() || cleanBody.isEmpty()) {
            return BroadcastActionResult.EmptyTitleOrBody
        }
        if (cleanTitle.length > ClassMuUtils.MAX_BROADCAST_TITLE_LENGTH) {
            return BroadcastActionResult.TitleTooLong
        }
        if (cleanBody.length > ClassMuUtils.MAX_BROADCAST_BODY_LENGTH) {
            return BroadcastActionResult.BodyTooLong
        }

        val updated = repository.updateBroadcast(
            messageId = messageId,
            course = course,
            category = category,
            judul = cleanTitle,
            isi = cleanBody,
            attachmentUri = attachmentUri,
            attachmentName = attachmentName,
            bearerToken = bearerToken
        ) ?: return BroadcastActionResult.NotFound

        return BroadcastActionResult.Success(updated)
    }
}
