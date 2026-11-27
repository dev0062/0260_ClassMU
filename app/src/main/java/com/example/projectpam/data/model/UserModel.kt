package com.example.projectpam.data.model

import androidx.annotation.StringRes
import com.example.projectpam.R

enum class UserRole(@param:StringRes val labelRes: Int) {
    MAHASISWA(R.string.role_mahasiswa),
    DOSEN(R.string.role_dosen),
    ADMIN(R.string.role_admin)
}

data class CourseInfo(
    val kode: String,
    val nama: String,
    val kelas: String,
    val jadwal: String,
    val ruang: String,
    val namaDosen: String
)

data class UserModel(
    val id: String,
    val nama: String,
    val nomorInduk: String,
    val email: String,
    val role: UserRole,
    val prodi: String,
    val mataKuliahDiampu: List<String> = emptyList(),
    val isActive: Boolean = true
)
