package com.example.projectpam.utils

import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object ClassMuUtils {
    const val MAX_BROADCAST_TITLE_LENGTH = 100
    const val MAX_BROADCAST_BODY_LENGTH = 1000
    const val MIN_PASSWORD_LENGTH = 6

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
}
