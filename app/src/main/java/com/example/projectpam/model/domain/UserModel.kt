package com.example.projectpam.model.domain

/**
 * Peran pengguna sesuai SRS Bab 2.3 (User Classes and Characteristics):
 * - MAHASISWA: Read-only informasi perkuliahan & filter sesuai KRS.
 * - DOSEN: CRUD broadcast untuk mata kuliah yang diampu.
 * - ADMIN: CRUD manajemen user tanpa akses broadcast.
 */
enum class UserRole {
    MAHASISWA,
    DOSEN,
    ADMIN
}

/**
 * Entitas domain pengguna selaras Tabel User pada Kamus Data SRS.
 * Murni Kotlin tanpa dependensi Android/Room agar lapisan domain independen.
 */
data class UserModel(
    val id: String,
    val nomorInduk: String,
    val nama: String,
    val email: String,
    val password: String,
    val role: UserRole,
    val prodi: String,
    val isActive: Boolean = true,
    val createdAt: String,
    val updatedAt: String
)
