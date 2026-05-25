package com.pixellabcg.processing

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlin.math.roundToInt

object BitmapUtils {
    fun loadBitmapFromUri(context: Context, uri: Uri, maxSize: Int = 1400): Bitmap? {
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        }?.let { bitmap ->
            bitmap.copy(Bitmap.Config.ARGB_8888, false).scaleDown(maxSize)
        }
    }

    fun Bitmap.scaleDown(maxSize: Int): Bitmap {
        val longestSide = maxOf(width, height)
        if (longestSide <= maxSize) return this
        val scale = maxSize.toFloat() / longestSide
        val targetWidth = (width * scale).roundToInt().coerceAtLeast(1)
        val targetHeight = (height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(this, targetWidth, targetHeight, true)
    }

    fun Bitmap.aspectRatio(): Float = width.toFloat() / height.toFloat().coerceAtLeast(1f)
}
