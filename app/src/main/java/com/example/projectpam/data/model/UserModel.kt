package com.example.projectpam.data.model

import androidx.annotation.StringRes
import com.example.projectpam.R

enum class UserRole(@param:StringRes val labelRes: Int) {
    MAHASISWA(R.string.role_mahasiswa),
    DOSEN(R.string.role_dosen),
    ADMIN(R.string.role_admin)
}

/**
 * Selaras Tabel MataKuliah pada SRS Kamus Data.
 */
data class CourseInfo(
    val idMk: String,
    val kode: String,
    val nama: String,
    val kelas: String,
    val idDosen: String,
    val namaDosen: String,
    val jadwal: String,
    val ruang: String,
    val semester: String
)

/**
 * Selaras Tabel KRS pada SRS Kamus Data.
 */
data class KrsEntry(
    val idKrs: String,
    val idMahasiswa: String,
    val idMk: String,
    val semester: String
)

/**
 * Selaras Tabel User pada SRS Kamus Data.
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
