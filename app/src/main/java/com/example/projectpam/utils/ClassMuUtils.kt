package com.example.projectpam.utils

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

    fun isValidEmail(email: String): Boolean {
        val trimmed = email.trim()
        return trimmed.contains("@") && trimmed.substringAfter("@").contains(".")
    }
}
