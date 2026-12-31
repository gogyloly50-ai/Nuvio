package com.nuvio.app.features.player

import androidx.compose.ui.graphics.ImageBitmap

internal expect suspend fun loadPlayerSeekThumbnail(
    sourceUrl: String,
    headers: Map<String, String>,
    positionMs: Long,
    maxWidth: Int,
): ImageBitmap?
