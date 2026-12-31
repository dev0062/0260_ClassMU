package com.example.projectpam.api.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    @SerialName("email") val email: String,
    val password: String
)

@Serializable
data class LoginResponse(
    val token: String,
    val user: UserDto
)

@Serializable
data class UserDto(
    @SerialName("id_user") val idUser: String,
    @SerialName("nomor_induk") val nomorInduk: String,
    @SerialName("nama_lengkap") val namaLengkap: String,
    val email: String,
    val role: String,
    val prodi: String = "",
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = ""
)

@Serializable
data class CourseAssignmentDto(
    @SerialName("kode_mk") val kodeMk: String = "",
    @SerialName("nama_mk") val namaMk: String = "",
    val semester: String = "",
    val kelas: String = ""
)

@Serializable
data class CsvImportRequest(
    @SerialName("csv_text") val csvText: String,
    @SerialName("default_role") val defaultRole: String? = null
)

@Serializable
data class CsvImportRowErrorDto(
    val row: Int = 0,
    val message: String = ""
)

@Serializable
data class CsvImportResponse(
    @SerialName("created_users") val createdUsers: Int = 0,
    @SerialName("reused_users") val reusedUsers: Int = 0,
    @SerialName("assigned_courses") val assignedCourses: Int = 0,
    @SerialName("assigned_krs") val assignedKrs: Int = 0,
    @SerialName("failed_rows") val failedRows: Int = 0,
    val errors: List<CsvImportRowErrorDto> = emptyList()
)

@Serializable
data class CreateUserRequest(
    @SerialName("nomor_induk") val nomorInduk: String,
    @SerialName("nama_lengkap") val namaLengkap: String,
    val email: String,
    val password: String,
    val role: String,
    val prodi: String,
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("kode_mk") val kodeMk: String? = null,
    @SerialName("nama_mk") val namaMk: String? = null,
    val semester: String? = null,
    val kelas: String? = null,
    @SerialName("course_assignments") val courseAssignments: List<CourseAssignmentDto>? = null
)

@Serializable
data class UpdateUserRequest(
    @SerialName("nomor_induk") val nomorInduk: String,
    @SerialName("nama_lengkap") val namaLengkap: String,
    val email: String,
    val role: String,
    val prodi: String,
    @SerialName("is_active") val isActive: Boolean,
    @SerialName("course_assignments") val courseAssignments: List<CourseAssignmentDto>? = null
)

@Serializable
data class ResetPasswordRequest(
    @SerialName("new_password") val newPassword: String
)

@Serializable
data class ToggleUserStatusRequest(
    @SerialName("is_active") val isActive: Boolean
)

@Serializable
data class CourseDto(
    @SerialName("id_mk") val idMk: String,
    @SerialName("kode_mk") val kodeMk: String,
    @SerialName("nama_mk") val namaMk: String,
    val kelas: String,
    @SerialName("id_dosen") val idDosen: String,
    @SerialName("nama_dosen") val namaDosen: String = "",
    val jadwal: String = "",
    val ruang: String = "",
    val semester: String = ""
)

@Serializable
data class KrsDto(
    @SerialName("id_krs") val idKrs: String,
    @SerialName("id_mahasiswa") val idMahasiswa: String = "",
    val nim: String = "",
    @SerialName("nama_mahasiswa") val namaMahasiswa: String = "",
    @SerialName("id_mk") val idMk: String,
    @SerialName("kode_mk") val kodeMk: String = "",
    @SerialName("nama_mk") val namaMk: String = "",
    val kelas: String = "",
    val semester: String = ""
)

@Serializable
data class BroadcastDto(
    @SerialName("id_pengumuman") val idPengumuman: String,
    @SerialName("id_mk") val idMk: String,
    @SerialName("kode_mk") val kodeMk: String = "",
    @SerialName("nama_mk") val namaMk: String = "",
    val kelas: String = "",
    @SerialName("id_dosen") val idDosen: String,
    @SerialName("nama_dosen") val namaDosen: String = "",
    val judul: String,
    @SerialName("isi_pesan") val isiPesan: String,
    val kategori: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("attachment_uri") val attachmentUri: String? = null,
    @SerialName("attachment_name") val attachmentName: String? = null,
    @SerialName("is_read") val isRead: Boolean = false,
    @SerialName("read_at") val readAt: String? = null,
    @SerialName("reactions_by_user") val reactionsByUser: Map<String, String> = emptyMap()
)

@Serializable
data class BroadcastPayloadRequest(
    @SerialName("id_mk") val idMk: String,
    val kelas: String = "ALL",
    val kategori: String,
    val judul: String,
    @SerialName("isi_pesan") val isiPesan: String,
    @SerialName("attachment_uri") val attachmentUri: String? = null,
    @SerialName("attachment_name") val attachmentName: String? = null
)

@Serializable
data class ReactionRequest(
    val emoji: String
)

@Serializable
data class ReactionResponse(
    @SerialName("id_pengumuman") val idPengumuman: String,
    val reaction: String? = null,
    @SerialName("reactions_by_user") val reactionsByUser: Map<String, String> = emptyMap()
)

@Serializable
data class UploadResponse(
    val url: String,
    val filename: String = "",
    @SerialName("original_name") val originalName: String = ""
)

@Serializable
data class FcmTokenRequest(
    @SerialName("fcm_token") val fcmToken: String
)
