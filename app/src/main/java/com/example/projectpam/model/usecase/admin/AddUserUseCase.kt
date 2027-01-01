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
        val singleClassRegex = Regex("^[A-Z]{1,2}$")
        val cleanKodeMk = kodeMk?.trim()?.uppercase()?.ifBlank { null }
        if (cleanKodeMk != null && cleanKodeMk.length > 10) {
            return UserSaveResult.InvalidInput
        }
        val cleanNamaMk = namaMk?.trim()?.ifBlank { null }
        if (cleanNamaMk != null && cleanNamaMk.length > ClassMuUtils.MAX_COURSE_NAME_LENGTH) {
            return UserSaveResult.InvalidInput
        }
        val cleanSemester = semester?.trim()?.ifBlank { null }
        if (cleanSemester != null) {
            val semNum = cleanSemester.toIntOrNull()
            if (semNum != null && semNum !in 1..14) return UserSaveResult.InvalidInput
            if (!ClassMuUtils.isSemesterInActiveTerm(cleanSemester)) {
                return UserSaveResult.InvalidInput
            }
        }
        val cleanKelas = kelas?.trim()?.uppercase()?.ifBlank { null }
        if (cleanKelas != null) {
            val kelasTokens = cleanKelas.split(",").map { it.trim() }.filter { it.isNotBlank() }
            if (kelasTokens.isEmpty() || kelasTokens.any { !singleClassRegex.matches(it) }) {
                return UserSaveResult.InvalidInput
            }
        }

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

        return repository.addUser(
            nama = cleanName,
            nomorInduk = cleanId,
            email = cleanEmail,
            password = cleanPass,
            role = role,
            prodi = prodi.trim(),
            isActive = isActive,
            bearerToken = bearerToken,
            kodeMk = cleanKodeMk,
            namaMk = cleanNamaMk,
            semester = cleanSemester,
            kelas = cleanKelas,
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
