package com.example.projectpam.model.usecase.mahasiswa

import com.example.projectpam.model.domain.BroadcastMessage
import com.example.projectpam.model.domain.CourseInfo
import com.example.projectpam.model.domain.KrsEntry
import com.example.projectpam.model.domain.UserModel

/**
 * Use Case Feed Pengumuman Mahasiswa berbasis KRS (REQ-MHS-1).
 * Hanya menampilkan pengumuman dari mata kuliah yang diambil oleh Mahasiswa login.
 */
class GetMahasiswaFeedUseCase(
    private val getEnrolledCourses: GetEnrolledCoursesUseCase
) {
    operator fun invoke(
        currentUser: UserModel?,
        allCourses: List<CourseInfo>,
        krsEntries: List<KrsEntry>,
        allBroadcasts: List<BroadcastMessage>
    ): List<BroadcastMessage> {
        val takenCourseIds = getEnrolledCourses(currentUser, allCourses, krsEntries)
            .map { it.idMk }
            .toSet()
        val enrolledClassesByMk = if (currentUser == null) {
            emptyMap()
        } else {
            krsEntries
                .filter { it.idMahasiswa == currentUser.id }
                .groupBy { it.idMk }
                .mapValues { (_, rows) ->
                    rows.map { it.kelas.trim().uppercase() }
                        .filter { it.isNotBlank() }
                        .toSet()
                }
        }

        return allBroadcasts.filter { msg ->
            if (msg.idMk !in takenCourseIds) return@filter false
            val targetKelas = msg.kelas.trim().uppercase()
            if (targetKelas.isBlank() || targetKelas == "ALL") return@filter true
            val myClasses = enrolledClassesByMk[msg.idMk].orEmpty()
            myClasses.isEmpty() || targetKelas in myClasses
        }
    }
}
