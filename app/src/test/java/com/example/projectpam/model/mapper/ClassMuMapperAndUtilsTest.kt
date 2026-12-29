package com.example.projectpam.model.mapper

import com.example.projectpam.api.dto.BroadcastDto
import com.example.projectpam.api.dto.CourseDto
import com.example.projectpam.api.dto.UserDto
import com.example.projectpam.model.domain.BroadcastCategory
import com.example.projectpam.model.domain.KrsEntry
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.utils.ClassMuUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test Data Mappers (DTO <-> Entity <-> Domain) & ClassMuUtils (aturan SRS).
 */
class ClassMuMapperAndUtilsTest {

    @Test
    fun `UserDto dan CourseDto dipetakan akurat ke Room Entity dan Domain Model`() {
        val userDto = UserDto(
            idUser = "10",
            nomorInduk = "ID-010",
            namaLengkap = "Pengguna Uji",
            email = "pengguna@kampus.ac.id",
            role = "DOSEN",
            prodi = "Informatika",
            isActive = true,
            createdAt = "14 Des 2026, 09:00 WIB",
            updatedAt = "14 Des 2026, 09:00 WIB"
        )
        val userEntity = userDto.toEntity()
        val domainUser = userEntity.toDomain()
        assertEquals("10", domainUser.id)
        assertEquals(UserRole.DOSEN, domainUser.role)
        assertEquals("Informatika", domainUser.prodi)

        val courseDto = CourseDto(
            idMk = "mk-1",
            kodeMk = "MK101",
            namaMk = "Pemrograman Mobile",
            kelas = "A",
            idDosen = "10",
            namaDosen = "Pengguna Uji",
            jadwal = "Senin 08:00",
            ruang = "Lab 1",
            semester = "Ganjil"
        )
        val courseDomain = courseDto.toEntity().toDomain()
        assertEquals("mk-1", courseDomain.idMk)
        assertEquals("MK101", courseDomain.kode)
    }

    @Test
    fun `BroadcastDto dan KrsEntry mempertahankan status baca dan penanda Diedit`() {
        val krs = KrsEntry(idKrs = "k1", idMahasiswa = "m1", idMk = "mk-1", semester = "Ganjil")
        assertEquals(krs, krs.toEntity().toDomain())

        val dto = BroadcastDto(
            idPengumuman = "b1",
            idMk = "mk-1",
            kodeMk = "MK101",
            namaMk = "Pemrograman Mobile",
            kelas = "A",
            idDosen = "10",
            namaDosen = "Dosen",
            judul = "Info Jadwal",
            isiPesan = "Perubahan jam kuliah.",
            kategori = "JADWAL",
            createdAt = "14 Des 2026, 09:00 WIB",
            updatedAt = "14 Des 2026, 09:30 WIB"
        )
        val domainMsg = dto.toEntity(createdEpoch = 1000L).toDomain(readByUserIds = setOf("m1"))
        assertEquals(BroadcastCategory.JADWAL, domainMsg.kategori)
        assertTrue(domainMsg.isEdited)
        assertTrue(domainMsg.isReadBy("m1"))
        assertFalse(domainMsg.isReadBy("m2"))
    }

    @Test
    fun `ClassMuUtils menegakkan batas SRS 100 dan 1000 karakter, format email, serta stempel WIB`() {
        assertEquals(100, ClassMuUtils.MAX_BROADCAST_TITLE_LENGTH)
        assertEquals(1000, ClassMuUtils.MAX_BROADCAST_BODY_LENGTH)
        assertEquals(8, ClassMuUtils.MIN_PASSWORD_LENGTH)
        assertTrue(ClassMuUtils.isStrongPassword("Dev12345678"))
        assertFalse(ClassMuUtils.isStrongPassword("lemah123"))
        assertFalse(ClassMuUtils.isStrongPassword("LEMAH123"))
        assertFalse(ClassMuUtils.isStrongPassword("LemahAbc"))
        assertFalse(ClassMuUtils.isStrongPassword("Abc123"))

        assertTrue(ClassMuUtils.isValidEmail("user@kampus.ac.id"))
        assertFalse(ClassMuUtils.isValidEmail("tanpa-domain@localhost"))
        assertFalse(ClassMuUtils.isValidEmail("invalid"))
        assertTrue(ClassMuUtils.isValidAnyUmyEmail("fikri.tu@umy.ac.id"))
        assertTrue(ClassMuUtils.isValidAnyUmyEmail("rizky.pratama.ft24@mail.umy.ac.id"))
        assertFalse(ClassMuUtils.isValidAnyUmyEmail("hacker@gmail.com"))
        assertTrue(ClassMuUtils.isValidFullName("Dr. Hendra Wijaya, M.Kom."))
        assertTrue(ClassMuUtils.isValidFullName("M. Rizky Al-Faruq"))
        assertFalse(ClassMuUtils.isValidFullName("Rizky 123"))
        assertFalse(ClassMuUtils.isValidFullName("Budi99"))
        assertFalse(ClassMuUtils.isValidFullName("Budi@UMY"))
        assertTrue(ClassMuUtils.isValidNomorInduk(UserRole.MAHASISWA, "20240140260"))
        assertFalse(ClassMuUtils.isValidNomorInduk(UserRole.MAHASISWA, "2024abc0260"))
        assertFalse(ClassMuUtils.isValidNomorInduk(UserRole.MAHASISWA, "2024014"))
        assertTrue(ClassMuUtils.isValidNomorInduk(UserRole.DOSEN, "0518048501"))
        assertFalse(ClassMuUtils.isValidNomorInduk(UserRole.DOSEN, "051804850A"))
        assertTrue(ClassMuUtils.isValidNomorInduk(UserRole.ADMIN, "3404071505880001"))
        assertTrue(ClassMuUtils.currentWibTimestamp().endsWith("WIB"))

        val hashed = ClassMuUtils.hashOfflinePassword("20240140103", "BagasMhs2026")
        assertTrue(hashed.startsWith("sha256:"))
        assertFalse(hashed.contains("BagasMhs2026"))
        assertTrue(ClassMuUtils.verifyOfflinePassword(hashed, "20240140103", "BagasMhs2026"))
        assertFalse(ClassMuUtils.verifyOfflinePassword(hashed, "20240140103", "Salah123"))
    }
}
