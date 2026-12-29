package com.example.projectpam.model.domain

/**
 * Hasil penyimpanan atau pembaruan akun pengguna oleh Admin sesuai REQ-ADM-3 & REQ-ADM-4.
 */
sealed interface UserSaveResult {
    data class Success(val user: UserModel) : UserSaveResult
    data object DuplicateIdentifier : UserSaveResult
    data object DuplicateEmail : UserSaveResult
    data object InvalidInput : UserSaveResult
    data object NetworkError : UserSaveResult
}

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
