package com.nexusai.app.data

import com.google.gson.annotations.SerializedName

data class RecommendationResponse(
    val context: String = "",
    @SerializedName("package_name") val packageName: String = "",
    val recommendations: List<Recommendation> = emptyList(),
    @SerializedName("generated_by") val generatedBy: String = "",
    @SerializedName("model_version") val modelVersion: String = "",
    val cached: Boolean = false,
)

data class Recommendation(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val domain: String = "",
    val subdomain: String = "",
    val difficulty: String = "mixed",
    @SerializedName("source_type") val sourceType: String = "",
    val url: String = "",
    @SerializedName("relevance_score") val relevanceScore: Double = 0.0,
    val reason: String = "",
)

data class HealthResponse(
    val status: String = "",
    val version: String = "",
    @SerializedName("content_count") val contentCount: Int = 0,
)
