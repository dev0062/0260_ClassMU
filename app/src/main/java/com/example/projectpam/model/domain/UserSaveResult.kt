package com.example.projectpam.model.domain

/**
 * Hasil penyimpanan atau pembaruan akun pengguna oleh Admin sesuai REQ-ADM-3 & REQ-ADM-4.
 */
sealed interface UserSaveResult {
    data class Success(val user: UserModel) : UserSaveResult
    data object DuplicateIdentifier : UserSaveResult
    data object DuplicateEmail : UserSaveResult
    data object InvalidInput : UserSaveResult
    data class ServerError(val message: String) : UserSaveResult
    data object NetworkError : UserSaveResult
}

/**
 * Satu pasangan mata kuliah dan kelas yang diampu/diambil (mendukung Multi-MK per Dosen).
 */
data class CourseAssignmentInput(
    val kodeMk: String = "",
    val namaMk: String = "",
    val semester: String = "",
    val kelas: String = ""
)

/**
 * Ringkasan hasil import massal CSV oleh Admin.
 */
data class CsvImportResult(
    val createdUsers: Int,
    val reusedUsers: Int,
    val assignedCourses: Int,
    val assignedKrs: Int,
    val failedRows: Int,
    val errors: List<String> = emptyList()
)

/**
 * Hasil penghapusan akun oleh Admin sesuai REQ-ADM-5.
 */
sealed interface UserDeleteResult {
    data object Success : UserDeleteResult
    data object CannotDeleteSelf : UserDeleteResult
    data object CannotDeleteMahasiswa : UserDeleteResult
    data object HasRelatedData : UserDeleteResult
    data object Failed : UserDeleteResult
    data object Unauthorized : UserDeleteResult
}
