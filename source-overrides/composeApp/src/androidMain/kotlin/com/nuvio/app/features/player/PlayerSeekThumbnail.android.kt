package com.nuvio.app.features.player

import android.media.MediaMetadataRetriever
import android.graphics.Bitmap
import android.util.LruCache
import java.io.File
import java.io.FileInputStream
import java.net.URI
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

private val playerSeekThumbnailCache = object : LruCache<String, Bitmap>(24 * 1024) {
    override fun sizeOf(key: String, value: Bitmap): Int = (value.byteCount / 1024).coerceAtLeast(1)
}

internal actual suspend fun loadPlayerSeekThumbnail(
    sourceUrl: String,
    headers: Map<String, String>,
    positionMs: Long,
    maxWidth: Int,
): ImageBitmap? = withContext(Dispatchers.IO) {
    val isRemote = sourceUrl.startsWith("https://", ignoreCase = true) ||
        sourceUrl.startsWith("http://", ignoreCase = true)
    val localFile = runCatching {
        when {
            sourceUrl.startsWith("file://", ignoreCase = true) -> File(URI(sourceUrl))
            !sourceUrl.contains("://") -> File(sourceUrl)
            else -> null
        }
    }.getOrNull()
    if (!isRemote && (localFile == null || !localFile.isFile)) return@withContext null

    val bucketMs = (positionMs.coerceAtLeast(0L) / 50_000L) * 50_000L
    val cacheKey = buildString {
        append(sourceUrl)
        append('|')
        headers.toSortedMap(String.CASE_INSENSITIVE_ORDER).forEach { (key, value) ->
            append(key.lowercase()).append(':').append(value).append(';')
        }
        append('|').append(bucketMs).append('|').append(maxWidth.coerceIn(120, 1280))
    }
    currentCoroutineContext().ensureActive()
    playerSeekThumbnailCache.get(cacheKey)?.let { return@withContext it.asImageBitmap() }

    val retriever = MediaMetadataRetriever()
    try {
        if (isRemote) {
            retriever.setDataSource(sourceUrl, headers)
        } else {
            FileInputStream(localFile!!).use { input ->
                retriever.setDataSource(input.fd)
                val frame = retriever.getFrameAtTime(
                    bucketMs * 1_000L,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                ) ?: return@withContext null
                currentCoroutineContext().ensureActive()
                val targetWidth = maxWidth.coerceIn(120, 1280)
                val targetHeight = (frame.height * (targetWidth.toFloat() / frame.width)).toInt().coerceAtLeast(1)
                val scaled = if (frame.width > targetWidth) {
                    Bitmap.createScaledBitmap(frame, targetWidth, targetHeight, true).also {
                        if (it !== frame) frame.recycle()
                    }
                } else frame
                playerSeekThumbnailCache.put(cacheKey, scaled)
                return@withContext scaled.asImageBitmap()
            }
        }
        val frame = retriever.getFrameAtTime(
            bucketMs * 1_000L,
            MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
        ) ?: return@withContext null
        currentCoroutineContext().ensureActive()
        val targetWidth = maxWidth.coerceIn(120, 1280)
        val targetHeight = (frame.height * (targetWidth.toFloat() / frame.width)).toInt().coerceAtLeast(1)
        val scaled = if (frame.width > targetWidth) {
            Bitmap.createScaledBitmap(frame, targetWidth, targetHeight, true).also {
                if (it !== frame) frame.recycle()
            }
        } else frame
        playerSeekThumbnailCache.put(cacheKey, scaled)
        scaled.asImageBitmap()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    } finally {
        runCatching { retriever.release() }
    }
}
