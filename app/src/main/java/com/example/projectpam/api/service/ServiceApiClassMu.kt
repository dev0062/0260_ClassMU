package com.example.projectpam.api.service

import com.example.projectpam.api.dto.BroadcastDto
import com.example.projectpam.api.dto.BroadcastPayloadRequest
import com.example.projectpam.api.dto.CourseDto
import com.example.projectpam.api.dto.CoursePayloadRequest
import com.example.projectpam.api.dto.CreateKrsRequest
import com.example.projectpam.api.dto.CreateUserRequest
import com.example.projectpam.api.dto.FcmTokenRequest
import com.example.projectpam.api.dto.KrsDto
import com.example.projectpam.api.dto.LoginRequest
import com.example.projectpam.api.dto.LoginResponse
import com.example.projectpam.api.dto.ReactionRequest
import com.example.projectpam.api.dto.ReactionResponse
import com.example.projectpam.api.dto.ResetPasswordRequest
import com.example.projectpam.api.dto.ToggleUserStatusRequest
import com.example.projectpam.api.dto.UpdateUserRequest
import com.example.projectpam.api.dto.UploadResponse
import com.example.projectpam.api.dto.UserDto
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

/**
 * Kontrak REST API ClassMU (selaras pola ServiceApiSiswa Praktikum 10 & SRS 4.3/4.4).
 * Endpoint ditujukan untuk Backend REST API yang terhubung ke database PostgreSQL.
 */
interface ServiceApiClassMu {

    // Autentikasi (REQ-AUTH-1..5)
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @PUT("auth/fcm-token")
    suspend fun updateFcmToken(
        @Header("Authorization") bearerToken: String,
        @Body request: FcmTokenRequest
    ): Response<Unit>

    // Manajemen User oleh Admin (REQ-ADM-1..5)
    @GET("users")
    suspend fun getUsers(@Header("Authorization") bearerToken: String): List<UserDto>

    @POST("users")
    suspend fun createUser(
        @Header("Authorization") bearerToken: String,
        @Body request: CreateUserRequest
    ): UserDto

    @PUT("users/{id}")
    suspend fun updateUser(
        @Header("Authorization") bearerToken: String,
        @Path("id") userId: String,
        @Body request: UpdateUserRequest
    ): UserDto

    @PATCH("users/{id}/status")
    suspend fun toggleUserStatus(
        @Header("Authorization") bearerToken: String,
        @Path("id") userId: String,
        @Body request: ToggleUserStatusRequest
    ): UserDto

    @POST("users/{id}/reset-password")
    suspend fun resetUserPassword(
        @Header("Authorization") bearerToken: String,
        @Path("id") userId: String,
        @Body request: ResetPasswordRequest
    ): Response<Unit>

    @DELETE("users/{id}")
    suspend fun deleteUser(
        @Header("Authorization") bearerToken: String,
        @Path("id") userId: String
    ): Response<Unit>

    // Mata Kuliah (REQ-DSN-1, REQ-MHS-1 & CRUD Admin)
    @GET("courses")
    suspend fun getCourses(@Header("Authorization") bearerToken: String): List<CourseDto>

    @POST("courses")
    suspend fun createCourse(
        @Header("Authorization") bearerToken: String,
        @Body request: CoursePayloadRequest
    ): CourseDto

    @PUT("courses/{id}")
    suspend fun updateCourse(
        @Header("Authorization") bearerToken: String,
        @Path("id") courseId: String,
        @Body request: CoursePayloadRequest
    ): CourseDto

    @DELETE("courses/{id}")
    suspend fun deleteCourse(
        @Header("Authorization") bearerToken: String,
        @Path("id") courseId: String
    ): Response<Unit>

    // KRS Mahasiswa & Kelas per Mata Kuliah (Admin & Mahasiswa)
    @GET("krs")
    suspend fun getKrs(@Header("Authorization") bearerToken: String): List<KrsDto>

    @POST("krs")
    suspend fun createKrs(
        @Header("Authorization") bearerToken: String,
        @Body request: CreateKrsRequest
    ): KrsDto

    @DELETE("krs/{id}")
    suspend fun deleteKrs(
        @Header("Authorization") bearerToken: String,
        @Path("id") krsId: String
    ): Response<Unit>

    // Broadcast Pengumuman (REQ-DSN-1..5 & REQ-MHS-1..5)
    @GET("broadcasts")
    suspend fun getBroadcasts(@Header("Authorization") bearerToken: String): List<BroadcastDto>

    @POST("broadcasts")
    suspend fun createBroadcast(
        @Header("Authorization") bearerToken: String,
        @Body request: BroadcastPayloadRequest
    ): BroadcastDto

    @PUT("broadcasts/{id}")
    suspend fun updateBroadcast(
        @Header("Authorization") bearerToken: String,
        @Path("id") broadcastId: String,
        @Body request: BroadcastPayloadRequest
    ): BroadcastDto

    @DELETE("broadcasts/{id}")
    suspend fun deleteBroadcast(
        @Header("Authorization") bearerToken: String,
        @Path("id") broadcastId: String
    ): Response<Unit>

    @POST("broadcasts/{id}/read")
    suspend fun markBroadcastRead(
        @Header("Authorization") bearerToken: String,
        @Path("id") broadcastId: String
    ): Response<Unit>

    @POST("broadcasts/{id}/reaction")
    suspend fun toggleReaction(
        @Header("Authorization") bearerToken: String,
        @Path("id") broadcastId: String,
        @Body request: ReactionRequest
    ): ReactionResponse

    @Multipart
    @POST("uploads")
    suspend fun uploadImage(
        @Header("Authorization") bearerToken: String,
        @Part file: MultipartBody.Part
    ): UploadResponse
}
