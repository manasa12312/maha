package com.example.data.remote

import com.squareup.moshi.JsonClass
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

@JsonClass(generateAdapter = true)
data class LoginRequest(
    val username: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class TokenResponse(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val fullName: String,
    val role: String,
    val assignedDistricts: List<String>
)

@JsonClass(generateAdapter = true)
data class RefreshRequest(
    val refreshToken: String
)

@JsonClass(generateAdapter = true)
data class DashboardStatsResponse(
    val assigned: Int,
    val completed: Int,
    val pending: Int
)

@JsonClass(generateAdapter = true)
data class MediaResponse(
    val url: String
)

interface MahaApiService {
    @POST("/api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<TokenResponse>

    @POST("/api/auth/refresh")
    suspend fun refresh(@Body request: RefreshRequest): Response<TokenResponse>

    @POST("/api/auth/logout")
    suspend fun logout(@Query("refresh_token") refreshToken: String): Response<Unit>

    @PATCH("/api/stakeholders/{id}/lock")
    suspend fun lockStakeholder(
        @Path("id") id: String,
        @Header("Authorization") token: String
    ): Response<Unit>

    @PATCH("/api/stakeholders/{id}/unlock")
    suspend fun unlockStakeholder(
        @Path("id") id: String,
        @Header("Authorization") token: String
    ): Response<Unit>

    @POST("/api/verifications")
    suspend fun submitVerification(
        @Body record: com.example.data.model.VerificationRecord,
        @Header("Authorization") token: String
    ): Response<Unit>

    @Multipart
    @POST("/api/media/upload/photo")
    suspend fun uploadPhoto(
        @Part file: MultipartBody.Part,
        @Header("Authorization") token: String
    ): Response<MediaResponse>

    @Multipart
    @POST("/api/media/upload/video")
    suspend fun uploadVideo(
        @Part file: MultipartBody.Part,
        @Header("Authorization") token: String
    ): Response<MediaResponse>

    @Multipart
    @POST("/api/media/upload/document")
    suspend fun uploadDocument(
        @Part file: MultipartBody.Part,
        @Header("Authorization") token: String
    ): Response<MediaResponse>

    @GET("/api/dashboard/enumerator")
    suspend fun getDashboardStats(
        @Header("Authorization") token: String
    ): Response<DashboardStatsResponse>
}
