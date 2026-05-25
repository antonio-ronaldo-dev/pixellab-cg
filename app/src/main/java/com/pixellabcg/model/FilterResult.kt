package com.pixellabcg.model

import android.graphics.Bitmap

data class FilterResult(
    val original: Bitmap,
    val grayscale: Bitmap,
    val processed: Bitmap,
    val histogram: IntArray,
    val cumulativeHistogram: IntArray
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is FilterResult) return false
        return original == other.original &&
            grayscale == other.grayscale &&
            processed == other.processed &&
            histogram.contentEquals(other.histogram) &&
            cumulativeHistogram.contentEquals(other.cumulativeHistogram)
    }

    override fun hashCode(): Int {
        var result = original.hashCode()
        result = 31 * result + grayscale.hashCode()
        result = 31 * result + processed.hashCode()
        result = 31 * result + histogram.contentHashCode()
        result = 31 * result + cumulativeHistogram.contentHashCode()
        return result
    }
}
