package com.example.projectpam.api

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

    fun createService(baseUrl: String = BuildConfig.API_BASE_URL): ServiceApiClassMu =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(jsonConfig.asConverterFactory("application/json".toMediaType()))
            .client(okHttpClient)
            .build()
            .create(ServiceApiClassMu::class.java)
}
