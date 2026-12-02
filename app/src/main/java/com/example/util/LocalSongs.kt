package com.example.util

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import com.example.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Songs stored on the phone itself (MediaStore), shown in Me > Local. */
object LocalSongs {

    /** The permission needed to read audio files on this Android version. */
    val permission: String =
        if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
        else Manifest.permission.READ_EXTERNAL_STORAGE

    fun hasPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    suspend fun load(context: Context): List<Song> = withContext(Dispatchers.IO) {
        val songs = ArrayList<Song>()
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION
        )
        // Music only (skips ringtones, notifications) and clips shorter than 30 seconds.
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} >= 30000"
        try {
            context.contentResolver.query(
                collection, projection, selection, null,
                "${MediaStore.Audio.Media.DATE_ADDED} DESC"
            )?.use { c ->
                val idCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val albumIdCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                val durCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                while (c.moveToNext()) {
                    val id = c.getLong(idCol)
                    val uri = ContentUris.withAppendedId(collection, id)
                    val artist = c.getString(artistCol).orEmpty()
                        .let { if (it.isBlank() || it == "<unknown>") "Unknown artist" else it }
                    val albumArt: Uri = ContentUris.withAppendedId(
                        Uri.parse("content://media/external/audio/albumart"), c.getLong(albumIdCol)
                    )
                    songs += Song(
                        id = "local_$id",
                        title = c.getString(titleCol).orEmpty().ifBlank { "Unknown title" },
                        artist = artist,
                        album = c.getString(albumCol).orEmpty(),
                        duration = (c.getLong(durCol) / 1000L).toInt(),
                        image = albumArt.toString(),
                        url = uri.toString()
                    )
                }
            }
        } catch (_: Exception) {
            // Permission revoked or MediaStore unavailable: show an empty list.
        }
        songs
    }
}
