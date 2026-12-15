package com.example.projectpam.model.usecase.mahasiswa

import com.example.projectpam.model.domain.BroadcastCategory
import com.example.projectpam.model.domain.BroadcastMessage

/**
 * Use Case Pencarian & Filter Pengumuman Perkuliahan (REQ-MHS-3):
 * mendukung pencarian judul/isi/mata kuliah, filter mata kuliah, dan filter kategori.
 */
class FilterBroadcastsUseCase {
    operator fun invoke(
        broadcasts: List<BroadcastMessage>,
        query: String = "",
        selectedCourseId: String? = null,
        selectedCategory: BroadcastCategory? = null
    ): List<BroadcastMessage> {
        val cleanQuery = query.trim().lowercase()
        return broadcasts.filter { message ->
            val matchesCourse = selectedCourseId.isNullOrBlank() || message.idMk == selectedCourseId
            val matchesCategory = selectedCategory == null || message.kategori == selectedCategory
            val matchesQuery = cleanQuery.isEmpty() ||
                message.judul.lowercase().contains(cleanQuery) ||
                message.isi.lowercase().contains(cleanQuery) ||
                message.namaMatkul.lowercase().contains(cleanQuery) ||
                message.kodeMatkul.lowercase().contains(cleanQuery)
            matchesCourse && matchesCategory && matchesQuery
        }
    }
}
