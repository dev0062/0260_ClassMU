package com.example.projectpam.model.domain

/**
 * Hasil autentikasi sesuai REQ-AUTH-1 s/d REQ-AUTH-4.
 */
sealed interface AuthResult {
    data class Success(val user: UserModel, val token: String) : AuthResult
    data object EmptyFields : AuthResult
    data object InvalidEmailFormat : AuthResult
    data object InvalidCredentials : AuthResult
    data object TooManyAttempts : AuthResult
    data object AccountInactive : AuthResult
    data object ServerUnreachable : AuthResult
}
