package com.example.projectpam.model.usecase.mahasiswa

import com.example.projectpam.model.domain.BroadcastMessage
import com.example.projectpam.model.domain.CourseInfo
import com.example.projectpam.model.domain.KrsEntry
import com.example.projectpam.model.domain.UserModel
import com.example.projectpam.model.repository.ClassMuRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use Case observasi aliran data reaktif (Users, MataKuliah, KRS, dan Broadcast) dari Repository.
 */
class ObserveClassMuDataUseCase(
    private val repository: ClassMuRepository
) {
    fun observeUsers(): Flow<List<UserModel>> = repository.observeUsers()
    fun observeCourses(): Flow<List<CourseInfo>> = repository.observeCourses()
    fun observeKrs(): Flow<List<KrsEntry>> = repository.observeKrs()
    fun observeBroadcasts(): Flow<List<BroadcastMessage>> = repository.observeBroadcasts()
}
