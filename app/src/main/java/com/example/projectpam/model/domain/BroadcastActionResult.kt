package com.example.projectpam.model.domain

/**
 * Hasil operasi CRUD pesan broadcast oleh Dosen sesuai REQ-DSN-1 s/d REQ-DSN-5.
 */
sealed interface BroadcastActionResult {
    data class Success(val message: BroadcastMessage? = null) : BroadcastActionResult
    data object UnauthorizedRole : BroadcastActionResult
    data object CourseNotTaughtByDosen : BroadcastActionResult
    data object InvalidClass : BroadcastActionResult
    data object EmptyTitleOrBody : BroadcastActionResult
    data object TitleTooLong : BroadcastActionResult
    data object BodyTooLong : BroadcastActionResult
    data object NotFound : BroadcastActionResult
}
