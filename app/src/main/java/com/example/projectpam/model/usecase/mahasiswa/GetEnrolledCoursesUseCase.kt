package com.example.projectpam.model.usecase.mahasiswa

import com.example.projectpam.model.domain.CourseInfo
import com.example.projectpam.model.domain.KrsEntry
import com.example.projectpam.model.domain.UserModel
import com.example.projectpam.model.domain.UserRole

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
