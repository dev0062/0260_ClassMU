package com.example.projectpam.api

import android.os.Build
import com.example.projectpam.BuildConfig
import com.example.projectpam.api.service.ServiceApiClassMu
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

/**
 * Factory Retrofit REST API ClassMU & klien SSE real-time pada paket `api`.
 * Base URL dibaca dari `BuildConfig.API_BASE_URL` (gradle.properties: CLASSMU_API_BASE_URL).
 */
object RetrofitApiClient {

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val sseOkHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.MILLISECONDS)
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

    /**
     * Membuka koneksi Server-Sent Events (`GET /api/events`) agar perubahan data
     * dari perangkat lain langsung memicu sinkronisasi otomatis secara real-time.
     */
     fun observeRealtimeSync(bearerToken: String, baseUrl: String = resolveBaseUrl()): Flow<Unit> = flow {
        val url = baseUrl.trimEnd('/') + "/events"
        val request = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $bearerToken")
            .header("Accept", "text/event-stream")
            .build()

        sseOkHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                if (response.code == 401 || response.code == 403) {
                    throw UnauthorizedSseException(response.code)
                }
                throw IllegalStateException("SSE HTTP ${response.code}")
            }
            val source = response.body?.source() ?: return@use
            while (currentCoroutineContext().isActive && !source.exhausted()) {
                val line = source.readUtf8Line() ?: break
                if (line.startsWith("data:")) {
                    emit(Unit)
                }
            }
        }
    }.flowOn(Dispatchers.IO)
}

class UnauthorizedSseException(val httpCode: Int) : IllegalStateException("SSE Unauthorized HTTP $httpCode")
