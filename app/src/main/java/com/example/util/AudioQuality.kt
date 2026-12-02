package com.example.util

import android.content.Context

/**
 * Audio quality (kbps) used for streaming and downloads. JioSaavn serves every song in
 * 12 / 48 / 96 / 160 / 320 kbps; the file name only differs by the number before ".mp4".
 * Stored in SharedPreferences so the player can read it synchronously.
 */
object AudioQuality {
    val OPTIONS = listOf(12, 48, 96, 160, 320)
    const val DEFAULT = 320

    private const val PREFS = "eva_settings"
    private const val KEY = "audio_quality_kbps"
    private val QUALITY_SUFFIX = Regex("_\\d+\\.mp4", RegexOption.IGNORE_CASE)

    fun get(context: Context): Int {
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY, DEFAULT)
        return if (saved in OPTIONS) saved else DEFAULT
    }

    fun set(context: Context, kbps: Int) {
        if (kbps !in OPTIONS) return
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY, kbps).apply()
    }

    /** Points a saavncdn URL ("..._320.mp4") at the chosen quality. Other URLs are left alone. */
    fun applyTo(url: String, kbps: Int): String {
        if (!url.contains("saavncdn.com", ignoreCase = true)) return url
        return QUALITY_SUFFIX.replace(url, "_$kbps.mp4")
    }
}
