package com.example.projectpam.domain.usecase

import com.example.projectpam.domain.model.BroadcastCategory
import com.example.projectpam.domain.model.BroadcastMessage
import com.example.projectpam.domain.model.UserModel
import com.example.projectpam.domain.model.UserRole
import com.example.projectpam.domain.usecase.admin.FilterUsersUseCase
import com.example.projectpam.domain.usecase.mahasiswa.FilterBroadcastsUseCase
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit test Use Case pencarian & filter Admin (REQ-ADM-2) dan Mahasiswa (REQ-MHS-3).
 */
class ClassMuFilterUseCaseTest {

    private val sampleUsers = listOf(
        UserModel("1", "20240140260", "Dev Alldino Zain", "zain@student.umy.ac.id", "pass", UserRole.MAHASISWA, "TI", true, "t", "t"),
        UserModel("2", "0512038901", "Dr. Budi Santoso", "budi@umy.ac.id", "pass", UserRole.DOSEN, "TI", true, "t", "t"),
        UserModel("3", "ADM001", "Admin Akademik", "admin@umy.ac.id", "pass", UserRole.ADMIN, "TI", true, "t", "t")
    )

    private val sampleBroadcasts = listOf(
        BroadcastMessage(
            id = "bc-1", idMk = "mk-1", kodeMatkul = "TI501", namaMatkul = "Pengembangan Aplikasi Mobile",
            kelas = "A", dosenId = "2", namaDosen = "Dr. Budi", judul = "Pindah Ruangan Lab",
            isi = "Kuliah dipindah ke Lab 302", kategori = BroadcastCategory.RUANGAN, createdAt = "11 Des 2026"
        ),
        BroadcastMessage(
            id = "bc-2", idMk = "mk-2", kodeMatkul = "TI502", namaMatkul = "Basis Data",
            kelas = "B", dosenId = "2", namaDosen = "Dr. Budi", judul = "Deadline Tugas 4",
            isi = "Kumpulkan ERD 3NF besok", kategori = BroadcastCategory.TUGAS, createdAt = "11 Des 2026"
        )
    )

    @Test
    fun `REQ-ADM-2 FilterUsersUseCase menyaring berdasarkan role dan kata kunci nama atau NIM`() {
        val filterUsers = FilterUsersUseCase()

        assertEquals(1, filterUsers(sampleUsers, query = "20240140260").size)
        assertEquals(1, filterUsers(sampleUsers, selectedRole = UserRole.DOSEN).size)
        assertEquals("Dr. Budi Santoso", filterUsers(sampleUsers, query = "budi", selectedRole = UserRole.DOSEN).first().nama)
        assertEquals(0, filterUsers(sampleUsers, query = "budi", selectedRole = UserRole.ADMIN).size)
    }

    @Test
    fun `REQ-MHS-3 FilterBroadcastsUseCase menyaring berdasarkan mata kuliah, kategori, dan teks`() {
        val filterBroadcasts = FilterBroadcastsUseCase()

        assertEquals(1, filterBroadcasts(sampleBroadcasts, selectedCourseId = "mk-1").size)
        assertEquals(1, filterBroadcasts(sampleBroadcasts, selectedCategory = BroadcastCategory.TUGAS).size)
        assertEquals("bc-2", filterBroadcasts(sampleBroadcasts, query = "3NF").first().id)
        assertEquals(0, filterBroadcasts(sampleBroadcasts, query = "Lab", selectedCategory = BroadcastCategory.TUGAS).size)
    }
}
