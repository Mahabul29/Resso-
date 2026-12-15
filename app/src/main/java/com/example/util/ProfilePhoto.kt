package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File

/** Saves the profile photo the listener picked: cropped to a square and shrunk, kept on the phone. */
object ProfilePhoto {
    private const val SIZE = 512

    /** Returns the path of the saved photo, or null if the picture could not be read. */
    fun save(context: Context, uri: Uri): String? {
        return try {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= SIZE && bounds.outHeight / (sample * 2) >= SIZE) {
                sample *= 2
            }
            val bitmap = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
            } ?: return null

            val side = minOf(bitmap.width, bitmap.height)
            val cropped = Bitmap.createBitmap(
                bitmap, (bitmap.width - side) / 2, (bitmap.height - side) / 2, side, side
            )
            val scaled = Bitmap.createScaledBitmap(cropped, SIZE, SIZE, true)

            // A new file name each time so the picture refreshes right away.
            context.filesDir.listFiles { f -> f.name.startsWith("profile_photo_") }?.forEach { it.delete() }
            val target = File(context.filesDir, "profile_photo_${System.currentTimeMillis()}.jpg")
            target.outputStream().use { scaled.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            target.absolutePath
        } catch (e: Exception) {
            null
        }
    }
}
