package com.nexusai.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

data class FeedResult(
    val items: List<Recommendation>,
    val offline: Boolean,
    val context: String,
)

class RecommendationRepository(context: Context) {
    private val prefs = Preferences(context)
    private var cachedBase: String? = null
    private var cachedApi: ApiService? = null

    private fun api(): ApiService {
        val base = normalize(prefs.apiBaseUrl)
        val existing = cachedApi
        if (existing != null && cachedBase == base) return existing

        val client = OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        val created = Retrofit.Builder()
            .baseUrl(base)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)

        cachedBase = base
        cachedApi = created
        return created
    }

    private fun normalize(url: String): String {
        val trimmed = url.trim()
        val withScheme = if (trimmed.startsWith("http")) trimmed else "https://$trimmed"
        return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
    }

    suspend fun fetch(
        packageName: String,
        domains: List<String>,
        difficulty: String,
        limit: Int = 10,
    ): FeedResult {
        val fallback = SampleData.recommend(
            packageName = packageName,
            domains = domains,
            difficulty = difficulty,
            limit = limit,
        )
        if (prefs.apiBaseUrl.isBlank()) {
            return FeedResult(fallback, true, "offline")
        }
        return withContext(Dispatchers.IO) {
            try {
                val response = api().recommendations(
                    packageName = packageName,
                    domains = domains.joinToString(","),
                    difficulty = difficulty,
                    limit = limit,
                )
                if (response.recommendations.isNotEmpty()) {
                    FeedResult(response.recommendations, false, response.context)
                } else {
                    FeedResult(fallback, true, "offline")
                }
            } catch (t: Throwable) {
                FeedResult(fallback, true, "offline")
            }
        }
    }
}
