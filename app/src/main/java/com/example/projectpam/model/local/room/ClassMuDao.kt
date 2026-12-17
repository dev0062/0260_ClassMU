package com.example.projectpam.model.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ClassMuDao {
    // --- Users ---
    @Query("SELECT * FROM users ORDER BY created_at DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users")
    suspend fun getAllUsersOnce(): List<UserEntity>

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Query("SELECT * FROM users WHERE id_user = :id LIMIT 1")
    suspend fun getUserById(id: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:identifier) LIMIT 1")
    suspend fun findUserByIdentifier(identifier: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users WHERE LOWER(nomor_induk) = LOWER(:nomorInduk) AND id_user != :excludeId")
    suspend fun countByNomorInduk(nomorInduk: String, excludeId: String = ""): Int

    @Query("SELECT COUNT(*) FROM users WHERE LOWER(email) = LOWER(:email) AND id_user != :excludeId")
    suspend fun countByEmail(email: String, excludeId: String = ""): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserEntity>)

    @Query("DELETE FROM users WHERE id_user NOT IN (:keepIds)")
    suspend fun deleteUsersNotIn(keepIds: List<String>)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("DELETE FROM users WHERE id_user = :userId")
    suspend fun deleteUserById(userId: String)

    // --- Mata Kuliah & KRS ---
    @Query("SELECT * FROM mata_kuliah ORDER BY kode_mk ASC")
    fun observeAllCourses(): Flow<List<MataKuliahEntity>>

    @Query("SELECT * FROM mata_kuliah ORDER BY kode_mk ASC")
    suspend fun getAllCoursesOnce(): List<MataKuliahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourses(courses: List<MataKuliahEntity>)

    @Query("DELETE FROM mata_kuliah WHERE id_mk = :courseId")
    suspend fun deleteCourseById(courseId: String)

    @Query("DELETE FROM mata_kuliah")
    suspend fun deleteAllCourses()

    @Query("SELECT * FROM krs")
    fun observeAllKrs(): Flow<List<KrsEntity>>

    @Query("SELECT * FROM krs WHERE id_mahasiswa = :mahasiswaId")
    suspend fun getKrsForMahasiswa(mahasiswaId: String): List<KrsEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKrsEntries(entries: List<KrsEntity>)

    @Query("DELETE FROM krs WHERE id_mahasiswa = :mahasiswaId")
    suspend fun deleteKrsByMahasiswa(mahasiswaId: String)

    @Query("DELETE FROM krs WHERE id_krs = :krsId")
    suspend fun deleteKrsById(krsId: String)

    @Query("DELETE FROM krs")
    suspend fun deleteAllKrs()

    // --- Info Pengumuman & Detail Broadcast ---
    @Query("SELECT * FROM info_pengumuman ORDER BY created_epoch DESC")
    fun observeAllBroadcasts(): Flow<List<InfoPengumumanEntity>>

    @Query("SELECT * FROM info_pengumuman WHERE id_pengumuman = :id LIMIT 1")
    suspend fun getBroadcastById(id: String): InfoPengumumanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBroadcast(broadcast: InfoPengumumanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBroadcasts(broadcasts: List<InfoPengumumanEntity>)

    @Update
    suspend fun updateBroadcast(broadcast: InfoPengumumanEntity)

    @Query("DELETE FROM info_pengumuman WHERE id_pengumuman = :messageId")
    suspend fun deleteBroadcastById(messageId: String)

    @Query("DELETE FROM info_pengumuman WHERE id_pengumuman NOT IN (:keepIds)")
    suspend fun deleteBroadcastsNotIn(keepIds: List<String>)

    @Query("DELETE FROM info_pengumuman")
    suspend fun deleteAllBroadcasts()

    @Query("SELECT * FROM detail_broadcast")
    fun observeAllReadReceipts(): Flow<List<DetailBroadcastEntity>>

    @Query("SELECT * FROM detail_broadcast WHERE id_pengumuman = :messageId AND id_mahasiswa = :userId LIMIT 1")
    suspend fun getReadReceipt(messageId: String, userId: String): DetailBroadcastEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadReceipt(receipt: DetailBroadcastEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadReceipts(receipts: List<DetailBroadcastEntity>)

    @Query(
        "UPDATE detail_broadcast SET reaction = NULL " +
            "WHERE id_pengumuman = :broadcastId AND id_mahasiswa NOT IN (:keepReactorIds) AND reaction IS NOT NULL"
    )
    suspend fun clearStaleReactions(broadcastId: String, keepReactorIds: List<String>)

    @Query("UPDATE detail_broadcast SET reaction = NULL WHERE id_pengumuman = :broadcastId AND reaction IS NOT NULL")
    suspend fun clearAllReactionsForBroadcast(broadcastId: String)
}
