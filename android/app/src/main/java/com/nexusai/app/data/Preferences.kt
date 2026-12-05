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

    var dismissedIds: Set<String>
        get() = prefs.getStringSet(KEY_DISMISSED, emptySet())?.toSet() ?: emptySet()
        set(value) {
            prefs.edit().putStringSet(KEY_DISMISSED, value).apply()
        }

    fun dismiss(id: String) {
        dismissedIds = dismissedIds + id
    }

    fun resetDismissed() {
        dismissedIds = emptySet()
    }

    var savedLinks: Set<String>
        get() = prefs.getStringSet(KEY_SAVED, emptySet())?.toSet() ?: emptySet()
        set(value) {
            prefs.edit().putStringSet(KEY_SAVED, value).apply()
        }

    fun saveLink(title: String, url: String) {
        val cleanUrl = url.trim()
        if (cleanUrl.isBlank()) return
        val cleanTitle = title.trim().ifBlank { cleanUrl }
        savedLinks = savedLinks + (cleanTitle + "|||" + cleanUrl)
    }

    fun removeSavedLink(entry: String) {
        savedLinks = savedLinks - entry
    }

    companion object {
        private const val NAME = "nexus_prefs"
        private const val KEY_API = "api_base_url"
        private const val KEY_DOMAINS = "selected_domains"
        private const val KEY_PACKAGES = "enabled_packages"
        private const val KEY_DIFFICULTY = "difficulty"
        private const val KEY_DISMISSED = "dismissed_ids"
        private const val KEY_SAVED = "saved_links"

        const val DEFAULT_BASE_URL = ""

        val DOMAINS = listOf(
            "AI",
            "Software Engineering",
            "Semiconductor",
            "Cybersecurity",
            "Data Engineering",
            "Embedded Systems",
            "Cloud & DevOps",
            "Tech History",
        )

        val DEFAULT_DOMAINS = setOf("AI", "Software Engineering", "Semiconductor", "Tech History")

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

        fun contextLabel(packageName: String): String = when {
            packageName.contains("instagram") -> "Instagram"
            packageName.contains("youtube") -> "YouTube"
            packageName.contains("chrome") -> "Chrome"
            packageName.contains("whatsapp") -> "WhatsApp"
            packageName.contains("linkedin") -> "LinkedIn"
            packageName.contains("reddit") -> "Reddit"
            packageName.contains("github") -> "GitHub"
            packageName.isBlank() -> "your feed"
            else -> packageName.substringAfterLast('.')
        }
    }
}
