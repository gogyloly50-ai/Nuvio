package com.nuvio.app.features.player

/** Aligns seek preview extraction to a reusable 50-second frame bucket. */
internal fun seekPreviewBucketMs(positionMs: Long): Long =
    (positionMs.coerceAtLeast(0L) / 50_000L) * 50_000L
