package com.pixellabcg.processing

import android.graphics.Bitmap
import android.graphics.Color

object HistogramUtils {
    fun calculateHistogram(bitmap: Bitmap): IntArray {
        val histogram = IntArray(256)
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        pixels.forEach { pixel ->
            val intensity = Color.red(pixel)
            histogram[intensity]++
        }
        return histogram
    }

    fun calculateCumulativeHistogram(histogram: IntArray): IntArray {
        val cumulative = IntArray(histogram.size)
        var runningTotal = 0
        histogram.forEachIndexed { index, value ->
            runningTotal += value
            cumulative[index] = runningTotal
        }
        return cumulative
    }
}
