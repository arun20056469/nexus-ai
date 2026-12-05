package com.nexusai.app.data

import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("api/v1/recommendations")
    suspend fun recommendations(
        @Query("package_name") packageName: String,
        @Query("domains") domains: String,
        @Query("difficulty") difficulty: String,
        @Query("limit") limit: Int,
        @Query("user_id") userId: String = "local",
    ): RecommendationResponse

    @GET("health")
    suspend fun health(): HealthResponse
}
