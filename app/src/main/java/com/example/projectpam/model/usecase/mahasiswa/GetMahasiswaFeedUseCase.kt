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
        return allBroadcasts.filter { it.idMk in takenCourseIds }
    }
}
