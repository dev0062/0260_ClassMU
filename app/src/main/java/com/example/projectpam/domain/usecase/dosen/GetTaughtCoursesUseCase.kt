package com.example.projectpam.domain.usecase.dosen

import com.example.projectpam.domain.model.CourseInfo
import com.example.projectpam.domain.model.UserModel
import com.example.projectpam.domain.model.UserRole

/**
 * Use Case Daftar Mata Kuliah Diampu oleh Dosen (REQ-DSN-1).
 */
class GetTaughtCoursesUseCase {
    operator fun invoke(currentUser: UserModel?, allCourses: List<CourseInfo>): List<CourseInfo> {
        if (currentUser == null || currentUser.role != UserRole.DOSEN) {
            return emptyList()
        }
        return allCourses.filter { it.idDosen == currentUser.id }
    }
}
