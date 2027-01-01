package com.example.projectpam.model.usecase.admin

import com.example.projectpam.model.domain.CourseAssignmentInput
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.model.domain.UserSaveResult
import com.example.projectpam.model.repository.ClassMuRepository
import com.example.projectpam.utils.ClassMuUtils

/**
 * Use Case Ubah Data User oleh Admin (REQ-ADM-4).
 */
class UpdateUserUseCase(
    private val repository: ClassMuRepository
) {
    suspend operator fun invoke(
        userId: String,
        nama: String,
        nomorInduk: String,
        email: String,
        role: UserRole,
        prodi: String,
        isActive: Boolean,
        bearerToken: String? = null,
        courseAssignments: List<CourseAssignmentInput>? = null
    ): UserSaveResult {
        val cleanName = nama.trim()
        val cleanId = nomorInduk.trim()
        val cleanEmail = email.trim()

        if (!ClassMuUtils.isValidFullName(cleanName) ||
            !ClassMuUtils.isValidNomorInduk(role, cleanId) ||
            !ClassMuUtils.isValidUmyEmail(role, cleanEmail)
        ) {
            return UserSaveResult.InvalidInput
        }

        if (courseAssignments != null) {
            val singleClassRegex = Regex("^[A-Z]{1,2}$")
            for (item in courseAssignments) {
                val itemKode = item.kodeMk.trim().uppercase()
                val itemNama = item.namaMk.trim()
                if (itemKode.isBlank() && itemNama.isBlank()) return UserSaveResult.InvalidInput
                if (itemKode.length > 10) return UserSaveResult.InvalidInput
                if (itemNama.length > ClassMuUtils.MAX_COURSE_NAME_LENGTH) return UserSaveResult.InvalidInput
                val itemSem = item.semester.trim()
                if (itemSem.isNotBlank()) {
                    val semNum = itemSem.toIntOrNull()
                    if (semNum != null && semNum !in 1..14) return UserSaveResult.InvalidInput
                    if (!ClassMuUtils.isSemesterInActiveTerm(itemSem)) return UserSaveResult.InvalidInput
                }
                val itemClasses = item.kelas.split(",").map { it.trim().uppercase() }.filter { it.isNotBlank() }
                if (role == UserRole.DOSEN && itemClasses.isEmpty()) return UserSaveResult.InvalidInput
                if (itemClasses.any { !singleClassRegex.matches(it) }) return UserSaveResult.InvalidInput
            }
        }

        return repository.updateUser(
            userId = userId,
            nama = cleanName,
            nomorInduk = cleanId,
            email = cleanEmail,
            role = role,
            prodi = prodi.trim(),
            isActive = isActive,
            bearerToken = bearerToken,
            courseAssignments = courseAssignments
        )
    }
}
