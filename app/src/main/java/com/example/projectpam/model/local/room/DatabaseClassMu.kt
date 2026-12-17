package com.example.projectpam.model.local.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Room Database lokal ClassMU (selaras pola DatabaseSiswa Praktikum 8 & SRS 2.4).
 */
@Database(
    entities = [
        UserEntity::class,
        MataKuliahEntity::class,
        KrsEntity::class,
        InfoPengumumanEntity::class,
        DetailBroadcastEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class DatabaseClassMu : RoomDatabase() {
    abstract fun classMuDao(): ClassMuDao

    companion object {
        @Volatile
        private var Instance: DatabaseClassMu? = null

        fun getDatabase(context: Context): DatabaseClassMu {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    DatabaseClassMu::class.java,
                    "classmu_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
