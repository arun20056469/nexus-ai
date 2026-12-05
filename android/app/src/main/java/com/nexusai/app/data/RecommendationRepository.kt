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
        val dismissed = prefs.dismissedIds
        val fallback = SampleData.recommend(
            packageName = packageName,
            domains = domains,
            difficulty = difficulty,
            limit = limit + dismissed.size,
        ).filterNot { it.id in dismissed }.take(limit).ifEmpty {
            SampleData.recommend(packageName = packageName, domains = domains, difficulty = difficulty, limit = limit)
        }

        if (prefs.apiBaseUrl.isBlank()) {
            return FeedResult(fallback, true, contextLabel(packageName, offline = true))
        }
        return withContext(Dispatchers.IO) {
            try {
                val response = api().recommendations(
                    packageName = packageName,
                    domains = domains.joinToString(","),
                    difficulty = difficulty,
                    limit = limit,
                )
                val items = response.recommendations.filterNot { it.id in dismissed }
                if (items.isNotEmpty()) {
                    FeedResult(items.take(limit), false, contextLabel(packageName, offline = false, apiContext = response.context))
                } else {
                    FeedResult(fallback, true, contextLabel(packageName, offline = true))
                }
            } catch (_: Throwable) {
                FeedResult(fallback, true, contextLabel(packageName, offline = true))
            }
        }
    }

    private fun contextLabel(packageName: String, offline: Boolean, apiContext: String = ""): String {
        val app = Preferences.contextLabel(packageName)
        return when {
            packageName.isBlank() -> if (offline) "offline" else "personalized"
            else -> app
        }
    }
}
