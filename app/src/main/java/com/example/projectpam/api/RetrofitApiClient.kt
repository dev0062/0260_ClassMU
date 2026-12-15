package com.example.projectpam.api

import android.os.Build
import com.example.projectpam.BuildConfig
import com.example.projectpam.api.service.ServiceApiClassMu
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

/**
 * Factory Retrofit REST API ClassMU pada paket `api`.
 * Base URL dibaca dari `BuildConfig.API_BASE_URL` (gradle.properties: CLASSMU_API_BASE_URL).
 * Jika URL memakai 127.0.0.1/localhost dan aplikasi berjalan di Emulator Android,
 * alamat otomatis diarahkan ke host bridge 10.0.2.2 agar Emulator & HP fisik (adb reverse) sama-sama terhubung.
 */
object RetrofitApiClient {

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

    private fun isEmulator(): Boolean {
        return (Build.FINGERPRINT.startsWith("generic")
            || Build.FINGERPRINT.startsWith("unknown")
            || Build.FINGERPRINT.contains("emulator", ignoreCase = true)
            || Build.MODEL.contains("google_sdk")
            || Build.MODEL.contains("Emulator")
            || Build.MODEL.contains("Android SDK built for")
            || Build.MANUFACTURER.contains("Genymotion")
            || Build.HARDWARE.contains("goldfish")
            || Build.HARDWARE.contains("ranchu")
            || Build.PRODUCT.contains("sdk"))
    }

    fun resolveBaseUrl(configuredUrl: String = BuildConfig.API_BASE_URL): String {
        if (!isEmulator()) return configuredUrl
        return configuredUrl
            .replace("://127.0.0.1", "://10.0.2.2")
            .replace("://localhost", "://10.0.2.2")
    }

    fun createService(baseUrl: String = resolveBaseUrl()): ServiceApiClassMu =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(jsonConfig.asConverterFactory("application/json".toMediaType()))
            .client(okHttpClient)
            .build()
            .create(ServiceApiClassMu::class.java)
}
