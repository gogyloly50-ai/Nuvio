package com.nuvio.app.features.player

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SmartPlaybackBufferProfileTest {
    @Test
    fun highHeapProfileKeepsFastStartAndDeeperRebufferReserve() {
        val profile = SmartPlaybackBufferProfile.forHeap(512L)
        assertEquals(1_000, profile.startBufferMs)
        assertEquals(25_000, profile.minBufferMs)
        assertEquals(75_000, profile.maxBufferMs)
        assertEquals(6_000, profile.rebufferMs)
        assertEquals(128, profile.targetBufferMb)
    }

    @Test
    fun lowHeapProfileUsesSmallerMemoryBudget() {
        val profile = SmartPlaybackBufferProfile.forHeap(192L)
        assertEquals(48, profile.targetBufferMb)
        assertTrue(profile.maxBufferMs < SmartPlaybackBufferProfile.forHeap(512L).maxBufferMs)
    }

    @Test
    fun mpvCacheIsTieredByPhysicalMemory() {
        val gb = 1024L * 1024L * 1024L
        assertEquals(64 * 1024 * 1024, smartMpvCacheBytes(2L * gb))
        assertEquals(96 * 1024 * 1024, smartMpvCacheBytes(4L * gb))
        assertEquals(128 * 1024 * 1024, smartMpvCacheBytes(8L * gb))
    }
}
