package com.example.projectpam.domain.usecase.mahasiswa

import com.example.projectpam.domain.model.CourseInfo
import com.example.projectpam.domain.model.KrsEntry
import com.example.projectpam.domain.model.UserModel
import com.example.projectpam.domain.model.UserRole

/**
 * Use Case Daftar Mata Kuliah KRS Mahasiswa (REQ-MHS-1).
 */
class GetEnrolledCoursesUseCase {
    operator fun invoke(
        currentUser: UserModel?,
        allCourses: List<CourseInfo>,
        krsEntries: List<KrsEntry>
    ): List<CourseInfo> {
        if (currentUser == null || currentUser.role != UserRole.MAHASISWA) {
            return emptyList()
        }
        val takenCourseIds = krsEntries
            .filter { it.idMahasiswa == currentUser.id }
            .map { it.idMk }
            .toSet()

        return allCourses.filter { it.idMk in takenCourseIds }
    }
}
