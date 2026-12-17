package com.example.projectpam.model.usecase.admin

import com.example.projectpam.model.domain.UserModel
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.model.repository.ClassMuRepository

/**
 * Use Case Manajemen KRS & Kelas Mahasiswa oleh Admin (TU).
 * Menetapkan mata kuliah dan kelas (A/B/C/D) untuk tiap mahasiswa.
 */
class ManageKrsUseCase(
    private val repository: ClassMuRepository
) {
    suspend fun add(
        actor: UserModel,
        nim: String,
        kodeMk: String,
        kelas: String,
        bearerToken: String? = null
    ): Boolean {
        if (actor.role != UserRole.ADMIN) return false
        val cleanNim = nim.trim()
        val cleanKodeMk = kodeMk.trim()
        val cleanKelas = kelas.trim().uppercase()
        if (cleanNim.isBlank() || cleanKodeMk.isBlank() || cleanKelas.length !in 1..2) {
            return false
        }
        return repository.addKrs(
            nim = cleanNim,
            kodeMk = cleanKodeMk,
            kelas = cleanKelas,
            bearerToken = bearerToken
        )
    }

    suspend fun delete(
        actor: UserModel,
        krsId: String,
        bearerToken: String? = null
    ): Boolean {
        if (actor.role != UserRole.ADMIN || krsId.isBlank()) return false
        return repository.deleteKrs(krsId = krsId, bearerToken = bearerToken)
    }
}
