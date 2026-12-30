package com.nuvio.app.features.player

import androidx.compose.ui.graphics.ImageBitmap

internal actual suspend fun loadPlayerSeekThumbnail(
    sourceUrl: String,
    headers: Map<String, String>,
    positionMs: Long,
    maxWidth: Int,
): ImageBitmap? = null
