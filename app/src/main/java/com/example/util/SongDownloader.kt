package com.example.util

import android.app.DownloadManager
import android.content.Context
import android.os.Environment
import android.net.Uri
import com.example.data.model.Song

/** Downloads a song with Android's DownloadManager (shows its own progress notification). */
object SongDownloader {

    /** Returns true if the download was queued. */
    fun download(context: Context, song: Song): Boolean {
        if (song.url.isBlank()) return false
        val kbps = AudioQuality.get(context)
        val url = AudioQuality.applyTo(song.url, kbps)
        val name = buildFileName(song, kbps)
        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
            ?: return false

        fun request(): DownloadManager.Request =
            DownloadManager.Request(Uri.parse(url))
                .setTitle("${song.title} - ${song.artist}")
                .setDescription("Storm Music • $kbps kbps")
                .setMimeType("audio/mp4")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)

        return try {
            // Public Music/Storm Music folder (no permission needed on Android 10+).
            manager.enqueue(
                request().setDestinationInExternalPublicDir(Environment.DIRECTORY_MUSIC, "Storm Music/$name")
            )
            true
        } catch (_: Exception) {
            // Older Android without storage permission: use the app's own music folder instead.
            try {
                manager.enqueue(
                    request().setDestinationInExternalFilesDir(context, Environment.DIRECTORY_MUSIC, name)
                )
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    private fun buildFileName(song: Song, kbps: Int): String {
        val raw = "${song.title} - ${song.firstArtist} ($kbps kbps)"
        val safe = raw.replace(Regex("[\\\\/:*?\"<>|]"), "").replace(Regex("\\s+"), " ").trim().take(100)
        return "${safe.ifBlank { "Storm Music song" }}.m4a"
    }
}
