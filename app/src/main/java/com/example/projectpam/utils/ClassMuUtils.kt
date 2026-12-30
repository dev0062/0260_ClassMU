package com.example.projectpam.utils

import com.example.projectpam.model.domain.UserRole
import java.security.MessageDigest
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
    const val MAX_PASSWORD_LENGTH = 72
    const val MAX_FULL_NAME_LENGTH = 50
    const val MAX_EMAIL_LENGTH = 50
    const val MAX_COURSE_NAME_LENGTH = 50
    const val MAX_NIK_LENGTH = 16
    const val MAX_NIDN_LENGTH = 10
    const val MAX_NIM_LENGTH = 11
    const val ACTIVE_ACADEMIC_YEAR = "2026/2027"
    const val ACTIVE_SEMESTER_TERM = "GANJIL"

    fun activePeriodLabel(
        academicYear: String = ACTIVE_ACADEMIC_YEAR,
        activeTerm: String = ACTIVE_SEMESTER_TERM
    ): String = when (activeTerm.trim().uppercase()) {
        "GANJIL" -> "$academicYear Ganjil"
        "GENAP" -> "$academicYear Genap"
        else -> "$academicYear"
    }

    /**
     * Validasi ringan periode semester berjalan (SRS Kamus Data):
     * GANJIL -> semester 1, 3, 5, 7, ... ; GENAP -> semester 2, 4, 6, 8, ...
     */
    fun isSemesterInActiveTerm(
        semester: String,
        activeTerm: String = ACTIVE_SEMESTER_TERM
    ): Boolean {
        val term = activeTerm.trim().uppercase()
        if (term == "ALL") return true
        val clean = semester.trim().lowercase()
        if (clean.isEmpty()) return true
        if (clean.contains("ganjil")) return term == "GANJIL"
        if (clean.contains("genap")) return term == "GENAP"
        val number = Regex("\\d+").find(clean)?.value?.toIntOrNull() ?: return true
        if (number <= 0) return true
        return if (term == "GANJIL") number % 2 == 1 else number % 2 == 0
    }

    private val fullNameRegex = Regex("^[\\p{L}][\\p{L} .,'’-]{1,49}$")
    private val repeatedNamePunctRegex = Regex("(\\.\\.|,,|--|''|’’|[.,'’-]{3,})")
    private val multiSpaceRegex = Regex(" {2,}")
    private val invisibleCharRegex = Regex("[\\u200B-\\u200D\\uFEFF\\u00AD]")
    private val adminEmailRegex = Regex("^[A-Za-z0-9._%+-]+@(mail\\.)?umy\\.ac\\.id$", RegexOption.IGNORE_CASE)
    private val dosenEmailRegex = Regex("^[A-Za-z0-9._%+-]+@mail\\.umy\\.ac\\.id$", RegexOption.IGNORE_CASE)
    private val mhsEmailRegex = Regex("^[A-Za-z0-9._%+-]+\\.[A-Za-z]+\\d{2}@mail\\.umy\\.ac\\.id$", RegexOption.IGNORE_CASE)

    private fun hasValidEmailLocalPart(cleanEmail: String): Boolean {
        val atIdx = cleanEmail.indexOf('@')
        if (atIdx <= 0) return false
        val local = cleanEmail.substring(0, atIdx)
        return !local.startsWith('.') && !local.endsWith('.') && !local.contains("..")
    }

    fun sanitizeBroadcastText(raw: String): String {
        return raw.replace(invisibleCharRegex, "").trim()
    }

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

    fun isValidFullName(name: String): Boolean {
        val clean = name.trim()
        return clean.length in 2..MAX_FULL_NAME_LENGTH &&
            clean.none { it.isDigit() || it == '\n' || it == '\r' || it == '\t' } &&
            fullNameRegex.matches(clean) &&
            !repeatedNamePunctRegex.containsMatchIn(clean) &&
            !multiSpaceRegex.containsMatchIn(clean) &&
            clean.count { it.isLetter() } >= 2
    }

    fun expectedNomorIndukLength(role: UserRole): Int = when (role) {
        UserRole.ADMIN -> MAX_NIK_LENGTH
        UserRole.DOSEN -> MAX_NIDN_LENGTH
        UserRole.MAHASISWA -> MAX_NIM_LENGTH
    }

    fun isValidNomorInduk(role: UserRole, nomorInduk: String): Boolean {
        val clean = nomorInduk.trim()
        return clean.length == expectedNomorIndukLength(role) &&
            clean.all { it.isDigit() } &&
            !clean.all { it == '0' }
    }

    fun isValidEmail(email: String): Boolean {
        val trimmed = email.trim()
        return trimmed.length <= MAX_EMAIL_LENGTH &&
            trimmed.contains("@") &&
            trimmed.substringAfter("@").contains(".") &&
            hasValidEmailLocalPart(trimmed)
    }

    fun isStrongPassword(password: String): Boolean {
        val trimmed = password.trim()
        return trimmed.length in MIN_PASSWORD_LENGTH..MAX_PASSWORD_LENGTH &&
            trimmed.none { it.isWhitespace() } &&
            trimmed.any { it.isLowerCase() } &&
            trimmed.any { it.isUpperCase() } &&
            trimmed.any { it.isDigit() }
    }

    fun isValidAnyUmyEmail(email: String): Boolean {
        val trimmed = email.trim()
        return trimmed.length <= MAX_EMAIL_LENGTH &&
            adminEmailRegex.matches(trimmed) &&
            hasValidEmailLocalPart(trimmed)
    }

    fun isValidUmyEmail(role: UserRole, email: String): Boolean {
        val trimmed = email.trim()
        if (trimmed.length > MAX_EMAIL_LENGTH || !hasValidEmailLocalPart(trimmed)) return false
        return when (role) {
            UserRole.ADMIN -> adminEmailRegex.matches(trimmed)
            UserRole.DOSEN -> dosenEmailRegex.matches(trimmed)
            UserRole.MAHASISWA -> mhsEmailRegex.matches(trimmed)
        }
    }

    /**
     * Menghasilkan digest SHA-256 dengan salt userId untuk cache autentikasi offline Room
     * agar kata sandi pengguna tidak pernah disimpan dalam bentuk plaintext di SQLite.
     */
    fun hashOfflinePassword(userId: String, rawPassword: String): String {
        val clean = rawPassword.trim()
        if (clean.isEmpty()) return ""
        val material = "ClassMU::OfflineAuth::${userId.trim().lowercase()}::$clean"
        val digest = MessageDigest.getInstance("SHA-256").digest(material.toByteArray(Charsets.UTF_8))
        return "sha256:" + digest.joinToString("") { "%02x".format(it) }
    }

    fun verifyOfflinePassword(storedHash: String, userId: String, rawPassword: String): Boolean {
        if (storedHash.isBlank()) return false
        val clean = rawPassword.trim()
        return if (storedHash.startsWith("sha256:")) {
            storedHash == hashOfflinePassword(userId, clean)
        } else {
            storedHash == clean
        }
    }
}
