package com.example.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/**
 * Saves a finished MP4 reel locally to the user's phone Gallery under Movies/ReelCraft
 * via MediaStore (scoped storage, zero broad media permissions on Android 10+).
 */
object MediaStoreSaver {
    suspend fun saveVideoUrlToGallery(
        context: Context,
        videoUrl: String,
        fileNamePrefix: String,
    ): Result<Uri> = withContext(Dispatchers.IO) {
        if (!videoUrl.startsWith("https://") && !videoUrl.startsWith("http://")) {
            return@withContext Result.failure(IllegalArgumentException("INVALID_VIDEO_URL"))
        }
        val resolver = context.contentResolver
        val safeName = fileNamePrefix
            .replace(Regex("[^a-zA-Z0-9_-]"), "_")
            .take(40)
            .ifBlank { "reelcraft" }
        val displayName = "${safeName}_${System.currentTimeMillis()}.mp4"

        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/ReelCraft")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
        }

        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        }

        val uri = resolver.insert(collection, values)
            ?: return@withContext Result.failure(IllegalStateException("MEDIASTORE_INSERT_FAILED"))

        var conn: HttpURLConnection? = null
        try {
            conn = (URL(videoUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10000
                readTimeout = 30000
                instanceFollowRedirects = true
            }
            if (conn.responseCode !in 200..299) {
                resolver.delete(uri, null, null)
                return@withContext Result.failure(
                    IllegalStateException("HTTP_${conn.responseCode}"),
                )
            }
            resolver.openOutputStream(uri)?.use { out ->
                conn.inputStream.use { input ->
                    input.copyTo(out)
                }
            } ?: run {
                resolver.delete(uri, null, null)
                return@withContext Result.failure(IllegalStateException("OUTPUT_STREAM_NULL"))
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val complete = ContentValues().apply {
                    put(MediaStore.Video.Media.IS_PENDING, 0)
                }
                resolver.update(uri, complete, null, null)
            }
            Result.success(uri)
        } catch (e: Exception) {
            runCatching { resolver.delete(uri, null, null) }
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }
}
