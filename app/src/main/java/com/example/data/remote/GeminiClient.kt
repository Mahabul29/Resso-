package com.example.data.remote

import com.example.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/** A song Gemini recommends. Still has to be looked up on the music API to become playable. */
data class AiSongPick(val title: String, val artist: String)

/**
 * Minimal Gemini REST client used for "AI Suggestions".
 *
 * The API key comes from BuildConfig.GEMINI_API_KEY (filled from the GitHub secret DOT_ENV at
 * build time). It is sent in the x-goog-api-key header, never in the URL, so it can't leak
 * into logs.
 */
object GeminiClient {

    private const val PLACEHOLDER = "MY_GEMINI_API_KEY"
    private const val ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/"

    // Tried in order until one answers.
    private val MODELS = listOf("gemini-2.5-flash", "gemini-flash-latest")

    private val apiKey: String = BuildConfig.GEMINI_API_KEY.trim()

    val isConfigured: Boolean
        get() = apiKey.isNotEmpty() && apiKey != PLACEHOLDER

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS)
        .callTimeout(45, TimeUnit.SECONDS)
        .build()

    private val jsonType = "application/json; charset=utf-8".toMediaType()

    /** Asks Gemini for song picks. Throws on failure. */
    fun suggestSongs(prompt: String): List<AiSongPick> {
        check(isConfigured) { "Gemini API key is not set." }
        var lastError: Exception? = null
        for ((index, model) in MODELS.withIndex()) {
            try {
                val text = generate(model, prompt, disableThinking = index == 0)
                val picks = parsePicks(text)
                if (picks.isNotEmpty()) return picks
                lastError = IllegalStateException("Gemini returned no songs.")
            } catch (e: Exception) {
                lastError = e
            }
        }
        throw lastError ?: IllegalStateException("Gemini request failed.")
    }

    private fun generate(model: String, prompt: String, disableThinking: Boolean): String {
        val generationConfig = JSONObject()
            .put("responseMimeType", "application/json")
            .put("temperature", 1.0)
        if (disableThinking) {
            generationConfig.put("thinkingConfig", JSONObject().put("thinkingBudget", 0))
        }
        val body = JSONObject()
            .put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", prompt))
                    )
                )
            )
            .put("generationConfig", generationConfig)

        val request = Request.Builder()
            .url("$ENDPOINT$model:generateContent")
            .header("x-goog-api-key", apiKey)
            .post(body.toString().toRequestBody(jsonType))
            .build()

        client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                // Keep only Gemini's short error message (it never contains our key).
                val message = runCatching {
                    JSONObject(raw).getJSONObject("error").getString("message")
                }.getOrDefault("HTTP ${response.code}")
                throw IllegalStateException("Gemini error ${response.code}: $message")
            }
            val parts = JSONObject(raw)
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
            val sb = StringBuilder()
            for (i in 0 until parts.length()) sb.append(parts.getJSONObject(i).optString("text"))
            return sb.toString()
        }
    }

    private fun parsePicks(text: String): List<AiSongPick> {
        val cleaned = text.trim()
            .removePrefix("```json").removePrefix("```")
            .removeSuffix("```").trim()
        val array = if (cleaned.startsWith("[")) {
            JSONArray(cleaned)
        } else {
            // e.g. {"songs":[...]}
            val obj = JSONObject(cleaned)
            obj.keys().asSequence().map { obj.opt(it) }.filterIsInstance<JSONArray>().firstOrNull()
                ?: JSONArray()
        }
        val out = ArrayList<AiSongPick>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val title = item.optString("title").trim()
            val artist = item.optString("artist").trim()
            if (title.isNotEmpty()) out.add(AiSongPick(title, artist))
        }
        return out
    }
}
