package com.example.projectpam.model.usecase.dosen

import com.example.projectpam.model.domain.CourseInfo
import com.example.projectpam.model.domain.UserModel
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.utils.ClassMuUtils

/**
 * Use Case Daftar Mata Kuliah Diampu oleh Dosen pada semester berjalan (REQ-DSN-1).
 */
class GetTaughtCoursesUseCase {
    operator fun invoke(currentUser: UserModel?, allCourses: List<CourseInfo>): List<CourseInfo> {
        if (currentUser == null || currentUser.role != UserRole.DOSEN) {
            return emptyList()
        }
        return allCourses.filter {
            it.idDosen == currentUser.id && ClassMuUtils.isSemesterInActiveTerm(it.semester)
        }
    }
}
