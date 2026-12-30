package com.nuvio.app.features.player

import kotlin.test.Test
import kotlin.test.assertEquals

class SeekPreviewPolicyTest {
    @Test
    fun mapsPositionsToFiftySecondBuckets() {
        assertEquals(0L, seekPreviewBucketMs(0L))
        assertEquals(0L, seekPreviewBucketMs(49_999L))
        assertEquals(50_000L, seekPreviewBucketMs(50_000L))
        assertEquals(50_000L, seekPreviewBucketMs(99_999L))
        assertEquals(100_000L, seekPreviewBucketMs(100_000L))
    }

    @Test
    fun negativePositionsMapToStart() {
        assertEquals(0L, seekPreviewBucketMs(-1L))
    }
}
