package com.example.projectpam.model.usecase.admin

import com.example.projectpam.model.domain.UserModel
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.model.repository.ClassMuRepository

/**
 * Use Case Manajemen Mata Kuliah (Prodi TI & MKWU) oleh Admin (TU).
 * Menegakkan aturan DB: Kode MK maks. 10 karakter, Nama MK maks. 50 karakter, Semester 1..14.
 */
class ManageCourseUseCase(
    private val repository: ClassMuRepository
) {
    private fun isValidPayload(kodeMk: String, namaMk: String, semester: String, dosenNidn: String): Boolean {
        val cleanKode = kodeMk.trim()
        val cleanNama = namaMk.trim()
        val semInt = semester.trim().toIntOrNull()
        return cleanKode.length in 1..10 &&
            cleanNama.length in 1..50 &&
            semInt != null && semInt in 1..14 &&
            dosenNidn.trim().isNotBlank()
    }

    suspend fun add(
        actor: UserModel,
        kodeMk: String,
        namaMk: String,
        semester: String,
        dosenNidn: String,
        bearerToken: String? = null
    ): Boolean {
        if (actor.role != UserRole.ADMIN) return false
        if (!isValidPayload(kodeMk, namaMk, semester, dosenNidn)) return false
        return repository.addCourse(
            kodeMk = kodeMk.trim().uppercase(),
            namaMk = namaMk.trim(),
            semester = semester.trim(),
            dosenNidn = dosenNidn.trim(),
            bearerToken = bearerToken
        )
    }

    suspend fun update(
        actor: UserModel,
        courseId: String,
        kodeMk: String,
        namaMk: String,
        semester: String,
        dosenNidn: String,
        bearerToken: String? = null
    ): Boolean {
        if (actor.role != UserRole.ADMIN || courseId.isBlank()) return false
        if (!isValidPayload(kodeMk, namaMk, semester, dosenNidn)) return false
        return repository.updateCourse(
            courseId = courseId,
            kodeMk = kodeMk.trim().uppercase(),
            namaMk = namaMk.trim(),
            semester = semester.trim(),
            dosenNidn = dosenNidn.trim(),
            bearerToken = bearerToken
        )
    }

    suspend fun delete(
        actor: UserModel,
        courseId: String,
        bearerToken: String? = null
    ): Boolean {
        if (actor.role != UserRole.ADMIN || courseId.isBlank()) return false
        return repository.deleteCourse(courseId = courseId, bearerToken = bearerToken)
    }
}
