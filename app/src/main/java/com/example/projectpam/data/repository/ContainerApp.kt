package com.example.projectpam.data.repository

import android.content.Context
import com.example.projectpam.data.local.SessionManager
import com.example.projectpam.data.local.room.DatabaseClassMu
import com.example.projectpam.data.remote.ServiceApiClassMu
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

/**
 * Dependency Container ClassMU (selaras pola ContainerApp pada Praktikum 8 & 10).
 * Menggabungkan Room Database lokal, DataStore Preferences, dan Retrofit API PostgreSQL.
 */
interface ContainerApp {
    val classMuRepository: ClassMuRepository
    val sessionManager: SessionManager
}

class ContainerDataApp(private val context: Context) : ContainerApp {

    // Base URL untuk Backend REST API PostgreSQL lokal via Emulator Android (10.0.2.2)
    private val baseUrl = "http://10.0.2.2:8080/api/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(4, TimeUnit.SECONDS)
            .writeTimeout(4, TimeUnit.SECONDS)
            .build()
    }

    private val jsonConfig = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        isLenient = true
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(jsonConfig.asConverterFactory("application/json".toMediaType()))
            .client(okHttpClient)
            .build()
    }

    private val apiService: ServiceApiClassMu by lazy {
        retrofit.create(ServiceApiClassMu::class.java)
    }

    private val database: DatabaseClassMu by lazy {
        DatabaseClassMu.getDatabase(context)
    }

    override val sessionManager: SessionManager by lazy {
        SessionManager(context)
    }

    override val classMuRepository: ClassMuRepository by lazy {
        OfflineFirstClassMuRepository(
            dao = database.classMuDao(),
            apiService = apiService
        )
    }
}
