package com.picxy.gallery

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Pure gallery formatting & decode math — no Android dependencies (unit-testable on JVM).
 */
object GalleryLogic {

    /** Epoch-seconds → "Dec 17, 2026 · 18:30" (US English, stable across devices). */
    fun formatDate(dateAddedSec: Long): String =
        SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.US).format(Date(dateAddedSec * 1000))

    fun isVideoMime(mime: String): Boolean = mime.startsWith("video")

    fun libraryLabel(total: Int): String = "Library ($total)"

    /**
     * Largest power-of-two decode sample size that still keeps the decoded image
     * at or above the requested dimensions (BitmapFactory.inSampleSize contract).
     */
    fun computeInSampleSize(srcWidth: Int, srcHeight: Int, reqWidth: Int, reqHeight: Int): Int {
        if (srcWidth <= 0 || srcHeight <= 0 || reqWidth <= 0 || reqHeight <= 0) return 1
        var sample = 1
        while (srcWidth / (sample * 2) >= reqWidth && srcHeight / (sample * 2) >= reqHeight) {
            sample *= 2
        }
        return sample
    }
}
