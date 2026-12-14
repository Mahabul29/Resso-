package com.example.data.remote

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Downloads the API base URL from the repository's api_config.json.
 *
 * The last valid URL is cached locally. If GitHub is unavailable, the app
 * continues using the last valid URL (or DEFAULT_URL on first launch).
 */
object RemoteApiConfig {

    private const val CONFIG_URL =
        "https://raw.githubusercontent.com/Mahabul29/Resso-/main/api_config.json"

    private const val PREFS_NAME = "remote_api_config"
    private const val API_URL_KEY = "api_base_url"

    private const val DEFAULT_URL =
        "https://shnwazdev-jiosaavn-apii.vercel.app/"

    private val configClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(15, TimeUnit.SECONDS)
        .build()

    fun currentBaseUrl(context: Context): String {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(API_URL_KEY, DEFAULT_URL)
            ?: DEFAULT_URL
    }

    suspend fun refresh(context: Context): Boolean = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext

        try {
            val request = Request.Builder()
                .url("$CONFIG_URL?cache_bust=${System.currentTimeMillis()}")
                .header("Cache-Control", "no-cache")
                .build()

            configClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext false

                val body = response.body?.string()
                    ?: return@withContext false
                val json = JSONObject(body)

                val prefs = appContext.getSharedPreferences(
                    PREFS_NAME,
                    Context.MODE_PRIVATE
                )

                if (!json.optBoolean("enabled", false)) {
                    prefs.edit().putString(API_URL_KEY, DEFAULT_URL).apply()
                    return@withContext true
                }

                val rawUrl = json.optString("api_base_url").trim()
                val parsedUrl = rawUrl.toHttpUrlOrNull()
                    ?: return@withContext false

                // Only HTTPS API origins are accepted. Query/fragment values are
                // intentionally disallowed because this value is a base URL.
                if (parsedUrl.scheme != "https" ||
                    parsedUrl.host.isBlank() ||
                    parsedUrl.query != null ||
                    parsedUrl.fragment != null
                ) {
                    return@withContext false
                }

                val normalizedUrl = parsedUrl.newBuilder()
                    .encodedPath(
                        parsedUrl.encodedPath.let {
                            if (it.endsWith("/")) it else "$it/"
                        }
                    )
                    .build()
                    .toString()

                prefs.edit()
                    .putString(API_URL_KEY, normalizedUrl)
                    .apply()

                true
            }
        } catch (_: Exception) {
            false
        }
    }
}
