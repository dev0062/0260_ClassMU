package com.example.projectpam.domain.usecase.mahasiswa

import com.example.projectpam.domain.model.BroadcastMessage
import com.example.projectpam.domain.model.CourseInfo
import com.example.projectpam.domain.model.KrsEntry
import com.example.projectpam.domain.model.UserModel
import com.example.projectpam.domain.repository.ClassMuRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use Case inisialisasi seed data lokal serta observasi aliran data reaktif
 * (Users, MataKuliah, KRS, dan Broadcast) dari Repository.
 */
class ObserveClassMuDataUseCase(
    private val repository: ClassMuRepository
) {
    suspend fun ensureSeedData() {
        repository.ensureSeedDataIfEmpty()
    }

    fun observeUsers(): Flow<List<UserModel>> = repository.observeUsers()
    fun observeCourses(): Flow<List<CourseInfo>> = repository.observeCourses()
    fun observeKrs(): Flow<List<KrsEntry>> = repository.observeKrs()
    fun observeBroadcasts(): Flow<List<BroadcastMessage>> = repository.observeBroadcasts()
}
