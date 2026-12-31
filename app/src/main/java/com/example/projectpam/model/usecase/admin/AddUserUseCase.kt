package com.example.projectpam.model.usecase.admin

import com.example.projectpam.model.domain.CourseAssignmentInput
import com.example.projectpam.model.domain.CsvImportResult
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.model.domain.UserSaveResult
import com.example.projectpam.model.repository.ClassMuRepository
import com.example.projectpam.utils.ClassMuUtils

/**
 * Use Case Tambah User oleh Admin (REQ-ADM-3).
 * Memvalidasi input wajib, format email, panjang password awal, serta anti-duplikat NIM/NIDN & email.
 */
class AddUserUseCase(
    private val repository: ClassMuRepository
) {
    suspend operator fun invoke(
        nama: String,
        nomorInduk: String,
        email: String,
        password: String,
        role: UserRole,
        prodi: String,
        isActive: Boolean,
        bearerToken: String? = null,
        kodeMk: String? = null,
        namaMk: String? = null,
        semester: String? = null,
        kelas: String? = null,
        courseAssignments: List<CourseAssignmentInput> = emptyList()
    ): UserSaveResult {
        val cleanName = nama.trim()
        val cleanId = nomorInduk.trim()
        val cleanEmail = email.trim()
        val cleanPass = password.trim()

        if (!ClassMuUtils.isValidFullName(cleanName) ||
            !ClassMuUtils.isValidNomorInduk(role, cleanId) ||
            !ClassMuUtils.isValidUmyEmail(role, cleanEmail)
        ) {
            return UserSaveResult.InvalidInput
        }
        if (!ClassMuUtils.isStrongPassword(cleanPass)) {
            return UserSaveResult.InvalidInput
        }
        val cleanNamaMk = namaMk?.trim()?.ifBlank { null }
        if (cleanNamaMk != null && cleanNamaMk.length > ClassMuUtils.MAX_COURSE_NAME_LENGTH) {
            return UserSaveResult.InvalidInput
        }
        val cleanSemester = semester?.trim()?.ifBlank { null }
        if (cleanSemester != null && !ClassMuUtils.isSemesterInActiveTerm(cleanSemester)) {
            return UserSaveResult.InvalidInput
        }

        return repository.addUser(
            nama = cleanName,
            nomorInduk = cleanId,
            email = cleanEmail,
            password = cleanPass,
            role = role,
            prodi = prodi.trim(),
            isActive = isActive,
            bearerToken = bearerToken,
            kodeMk = kodeMk?.trim()?.uppercase()?.ifBlank { null },
            namaMk = namaMk?.trim()?.ifBlank { null },
            semester = semester?.trim()?.ifBlank { null },
            kelas = kelas?.trim()?.uppercase()?.ifBlank { null },
            courseAssignments = courseAssignments
        )
    }

    suspend fun importCsv(
        csvText: String,
        defaultRole: UserRole? = null,
        bearerToken: String? = null
    ): CsvImportResult? {
        if (csvText.isBlank()) return null
        return repository.importUsersCsv(
            csvText = csvText,
            defaultRole = defaultRole,
            bearerToken = bearerToken
        )
    }
}
