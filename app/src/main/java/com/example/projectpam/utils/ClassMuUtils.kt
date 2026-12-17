package com.example.projectpam.utils

import com.example.projectpam.model.domain.UserRole
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object ClassMuUtils {
    const val MAX_BROADCAST_TITLE_LENGTH = 100
    const val MAX_BROADCAST_BODY_LENGTH = 1000
    const val MIN_PASSWORD_LENGTH = 8
    const val MAX_NIK_LENGTH = 16
    const val MAX_NIDN_LENGTH = 10
    const val MAX_NIM_LENGTH = 11

    private val adminEmailRegex = Regex("^[A-Za-z0-9._%+-]+@(mail\\.)?umy\\.ac\\.id$", RegexOption.IGNORE_CASE)
    private val dosenEmailRegex = Regex("^[A-Za-z0-9._%+-]+@mail\\.umy\\.ac\\.id$", RegexOption.IGNORE_CASE)
    private val mhsEmailRegex = Regex("^[A-Za-z0-9._%+-]+\\.[A-Za-z]+\\d{2}@mail\\.umy\\.ac\\.id$", RegexOption.IGNORE_CASE)

    private val wibZone: ZoneId = ZoneId.of("Asia/Jakarta")
    private val wibFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern(
        "dd MMM yyyy, HH:mm 'WIB'",
        Locale.forLanguageTag("id-ID")
    )

    fun currentWibTimestamp(): String {
        return ZonedDateTime.now(wibZone).format(wibFormatter)
    }

    fun formatWibTimestamp(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || trimmed.endsWith("WIB")) return trimmed
        val instant = runCatching { Instant.parse(trimmed) }.getOrNull()
            ?: runCatching { OffsetDateTime.parse(trimmed).toInstant() }.getOrNull()
        return instant?.atZone(wibZone)?.format(wibFormatter) ?: trimmed
    }

    fun parseEpochMillis(raw: String, fallback: Long = System.currentTimeMillis()): Long {
        val trimmed = raw.trim()
        val instant = runCatching { Instant.parse(trimmed) }.getOrNull()
            ?: runCatching { OffsetDateTime.parse(trimmed).toInstant() }.getOrNull()
        return instant?.toEpochMilli() ?: fallback
    }

    fun isValidEmail(email: String): Boolean {
        val trimmed = email.trim()
        return trimmed.contains("@") && trimmed.substringAfter("@").contains(".")
    }

    fun isStrongPassword(password: String): Boolean {
        val trimmed = password.trim()
        return trimmed.length >= MIN_PASSWORD_LENGTH &&
            trimmed.any { it.isLowerCase() } &&
            trimmed.any { it.isUpperCase() } &&
            trimmed.any { it.isDigit() }
    }

    fun isValidUmyEmail(role: UserRole, email: String): Boolean {
        val trimmed = email.trim()
        return when (role) {
            UserRole.ADMIN -> adminEmailRegex.matches(trimmed)
            UserRole.DOSEN -> dosenEmailRegex.matches(trimmed)
            UserRole.MAHASISWA -> mhsEmailRegex.matches(trimmed)
        }
    }
}
