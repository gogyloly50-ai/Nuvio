package com.nuvio.app.features.player

/**
 * Conservative, heap-aware defaults for remote VOD streams. Manual buffer settings and
 * downloaded-file playback continue to use their existing paths.
 */
internal data class SmartPlaybackBufferProfile(
    val minBufferMs: Int,
    val maxBufferMs: Int,
    val startBufferMs: Int,
    val rebufferMs: Int,
    val targetBufferMb: Int,
) {
    companion object {
        fun forHeap(maxHeapMb: Long): SmartPlaybackBufferProfile = when {
            maxHeapMb >= 512L -> SmartPlaybackBufferProfile(
                minBufferMs = 25_000,
                maxBufferMs = 75_000,
                startBufferMs = 1_000,
                rebufferMs = 6_000,
                targetBufferMb = 128,
            )
            maxHeapMb >= 384L -> SmartPlaybackBufferProfile(
                minBufferMs = 20_000,
                maxBufferMs = 60_000,
                startBufferMs = 1_000,
                rebufferMs = 5_000,
                targetBufferMb = 96,
            )
            maxHeapMb >= 256L -> SmartPlaybackBufferProfile(
                minBufferMs = 15_000,
                maxBufferMs = 45_000,
                startBufferMs = 1_000,
                rebufferMs = 4_000,
                targetBufferMb = 64,
            )
            else -> SmartPlaybackBufferProfile(
                minBufferMs = 10_000,
                maxBufferMs = 30_000,
                startBufferMs = 1_000,
                rebufferMs = 3_000,
                targetBufferMb = 48,
            )
        }
    }
}

internal fun smartMpvCacheBytes(totalRamBytes: Long): Int {
    val gb = 1024L * 1024L * 1024L
    return when {
        totalRamBytes >= 6L * gb -> 128 * 1024 * 1024
        totalRamBytes >= 3L * gb -> 96 * 1024 * 1024
        else -> 64 * 1024 * 1024
    }
}
