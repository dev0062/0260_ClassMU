package com.example.projectpam.model.domain

/**
 * Hasil operasi CRUD pesan broadcast oleh Dosen sesuai REQ-DSN-1 s/d REQ-DSN-5.
 */
sealed interface BroadcastActionResult {
    data class Success(val message: BroadcastMessage? = null) : BroadcastActionResult
    data object AccountInactive : BroadcastActionResult
    data object UnauthorizedRole : BroadcastActionResult
    data object CourseNotTaughtByDosen : BroadcastActionResult
    data object InactiveSemesterTerm : BroadcastActionResult
    data object InvalidClass : BroadcastActionResult
    data object EmptyTitleOrBody : BroadcastActionResult
    data object TitleTooLong : BroadcastActionResult
    data object BodyTooLong : BroadcastActionResult
    data object NotFound : BroadcastActionResult
    data object Failed : BroadcastActionResult
}

/**
 * Penanda error API ketika sesi pengguna masih ada namun akun telah dinonaktifkan oleh Admin (HTTP 403).
 */
class AccountInactiveException(
    message: String = "Akun Anda dinonaktifkan, hubungi Admin."
) : IllegalStateException(message)
