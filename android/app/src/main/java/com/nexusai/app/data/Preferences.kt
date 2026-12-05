package com.nexusai.app.data

import android.content.Context

class Preferences(context: Context) {
    private val prefs =
        context.applicationContext.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    var apiBaseUrl: String
        get() = prefs.getString(KEY_API, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL
        set(value) {
            prefs.edit().putString(KEY_API, value.trim()).apply()
        }

    var difficulty: String
        get() = prefs.getString(KEY_DIFFICULTY, "mixed") ?: "mixed"
        set(value) {
            prefs.edit().putString(KEY_DIFFICULTY, value).apply()
        }

    var selectedDomains: Set<String>
        get() = prefs.getStringSet(KEY_DOMAINS, DEFAULT_DOMAINS)?.toSet() ?: DEFAULT_DOMAINS
        set(value) {
            prefs.edit().putStringSet(KEY_DOMAINS, value).apply()
        }

    var enabledPackages: Set<String>
        get() = prefs.getStringSet(KEY_PACKAGES, DEFAULT_PACKAGES)?.toSet() ?: DEFAULT_PACKAGES
        set(value) {
            prefs.edit().putStringSet(KEY_PACKAGES, value).apply()
        }

    companion object {
        private const val NAME = "nexus_prefs"
        private const val KEY_API = "api_base_url"
        private const val KEY_DOMAINS = "selected_domains"
        private const val KEY_PACKAGES = "enabled_packages"
        private const val KEY_DIFFICULTY = "difficulty"

        const val DEFAULT_BASE_URL = "https://your-nexus-api.onrender.com/"

        val DOMAINS = listOf(
            "AI",
            "Software Engineering",
            "Semiconductor",
            "Cybersecurity",
            "Data Engineering",
            "Embedded Systems",
            "Cloud & DevOps",
        )

        val DEFAULT_DOMAINS = setOf("AI", "Software Engineering", "Semiconductor")

        val PACKAGE_LABELS = linkedMapOf(
            "com.instagram.android" to "Instagram",
            "com.google.android.youtube" to "YouTube",
            "com.android.chrome" to "Chrome",
            "com.whatsapp" to "WhatsApp",
            "com.linkedin.android" to "LinkedIn",
            "com.reddit.frontpage" to "Reddit",
            "com.github.android" to "GitHub",
        )

        val DEFAULT_PACKAGES: Set<String> = PACKAGE_LABELS.keys
    }
}
