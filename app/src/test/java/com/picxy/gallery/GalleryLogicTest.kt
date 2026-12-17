package com.picxy.gallery

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GalleryLogicTest {

    @Test
    fun formatDate_producesStableUsPattern() {
        val formatted = GalleryLogic.formatDate(0L) // 1970-01-01 00:00 UTC — TZ-independent assert
        assertTrue(formatted.contains("·"))
        assertTrue(Regex("""\w{3} \d{1,2}, \d{4} · \d{2}:\d{2}""").matches(formatted))
    }

    @Test
    fun isVideoMime_detectsVideoOnly() {
        assertTrue(GalleryLogic.isVideoMime("video/mp4"))
        assertTrue(GalleryLogic.isVideoMime("video/*"))
        assertFalse(GalleryLogic.isVideoMime("image/jpeg"))
        assertFalse(GalleryLogic.isVideoMime(""))
    }

    @Test
    fun libraryLabel_includesCount() {
        assertEquals("Library (0)", GalleryLogic.libraryLabel(0))
        assertEquals("Library (128)", GalleryLogic.libraryLabel(128))
    }

    @Test
    fun computeInSampleSize_isPowerOfTwoAndSafeOnBadInput() {
        // 8000×6000 → 2048 target: one halving (4000×3000) still >= 2048; two would drop below
        assertEquals(2, GalleryLogic.computeInSampleSize(8000, 6000, 2048, 2048))
        assertEquals(1, GalleryLogic.computeInSampleSize(4000, 3000, 2048, 2048))
        assertEquals(1, GalleryLogic.computeInSampleSize(300, 300, 2048, 2048))
        assertEquals(1, GalleryLogic.computeInSampleSize(0, 0, 2048, 2048))
        assertEquals(16, GalleryLogic.computeInSampleSize(16384, 16384, 1000, 1000))
    }
}
