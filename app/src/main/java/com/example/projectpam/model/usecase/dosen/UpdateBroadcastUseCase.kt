package com.example.projectpam.model.usecase.dosen

import com.example.projectpam.model.domain.AccountInactiveException
import com.example.projectpam.model.domain.BroadcastActionResult
import com.example.projectpam.model.domain.BroadcastCategory
import com.example.projectpam.model.domain.CourseInfo
import com.example.projectpam.model.domain.UserModel
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.model.repository.ClassMuRepository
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
        targetKelas: String = course.kelas.split(",").firstOrNull()?.trim()?.uppercase().orEmpty(),
        attachmentUri: String? = null,
        attachmentName: String? = null,
        bearerToken: String? = null
    ): BroadcastActionResult {
        if (dosen.role != UserRole.DOSEN) {
            return BroadcastActionResult.UnauthorizedRole
        }
        if (!dosen.isActive) {
            return BroadcastActionResult.AccountInactive
        }
        if (course.idDosen != dosen.id) {
            return BroadcastActionResult.CourseNotTaughtByDosen
        }
        if (!ClassMuUtils.isSemesterInActiveTerm(course.semester)) {
            return BroadcastActionResult.InactiveSemesterTerm
        }

        val allowedClasses = course.kelas
            .split(",")
            .map { it.trim().uppercase() }
            .filter { it.isNotBlank() && it != "ALL" && it != "SEMUA" }
        val cleanKelas = targetKelas.trim().uppercase()
        if (cleanKelas.isBlank() || cleanKelas == "ALL" || cleanKelas == "SEMUA" || cleanKelas !in allowedClasses) {
            return BroadcastActionResult.InvalidClass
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

        val updated = try {
            repository.updateBroadcast(
                messageId = messageId,
                course = course,
                category = category,
                judul = cleanTitle,
                isi = cleanBody,
                targetKelas = cleanKelas,
                attachmentUri = attachmentUri,
                attachmentName = attachmentName,
                bearerToken = bearerToken
            )
        } catch (_: AccountInactiveException) {
            return BroadcastActionResult.AccountInactive
        } catch (_: IllegalStateException) {
            return BroadcastActionResult.Failed
        } ?: return BroadcastActionResult.NotFound

        return BroadcastActionResult.Success(updated)
    }
}
