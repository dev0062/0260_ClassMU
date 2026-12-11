package com.example.projectpam.domain.usecase.admin

import com.example.projectpam.domain.model.UserModel
import com.example.projectpam.domain.model.UserRole

/**
 * Use Case Pencarian & Filter Pengguna oleh Admin (REQ-ADM-2):
 * mendukung pencarian berdasarkan Nama/Nomor Induk/Email dan filter Role.
 */
class FilterUsersUseCase {
    operator fun invoke(
        users: List<UserModel>,
        query: String = "",
        selectedRole: UserRole? = null
    ): List<UserModel> {
        val cleanQuery = query.trim().lowercase()
        return users.filter { user ->
            val matchesRole = selectedRole == null || user.role == selectedRole
            val matchesQuery = cleanQuery.isEmpty() ||
                user.nama.lowercase().contains(cleanQuery) ||
                user.nomorInduk.lowercase().contains(cleanQuery) ||
                user.email.lowercase().contains(cleanQuery)
            matchesRole && matchesQuery
        }
    }
}
