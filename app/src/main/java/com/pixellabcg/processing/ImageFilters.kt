package com.pixellabcg.processing

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.roundToInt

object ImageFilters {
    private val highPassKernel = arrayOf(
        floatArrayOf(-1f, -1f, -1f),
        floatArrayOf(-1f, 8f, -1f),
        floatArrayOf(-1f, -1f, -1f)
    )

    private val lowPassKernel = arrayOf(
        floatArrayOf(1f / 9f, 1f / 9f, 1f / 9f),
        floatArrayOf(1f / 9f, 1f / 9f, 1f / 9f),
        floatArrayOf(1f / 9f, 1f / 9f, 1f / 9f)
    )

    fun toGrayscale(source: Bitmap): Bitmap {
        val bitmap = source.copy(Bitmap.Config.ARGB_8888, false)
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        val output = IntArray(pixels.size)
        pixels.forEachIndexed { index, pixel ->
            val gray = (
                Color.red(pixel) * 0.299f +
                    Color.green(pixel) * 0.587f +
                    Color.blue(pixel) * 0.114f
                ).roundToInt().coerceIn(0, 255)
            output[index] = Color.argb(Color.alpha(pixel), gray, gray, gray)
        }

        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(output, 0, width, 0, 0, width, height)
        }
    }

    fun applyHighPassFilter(source: Bitmap, intensity: Float): Bitmap {
        val grayscale = toGrayscale(source)
        val width = grayscale.width
        val height = grayscale.height
        val input = IntArray(width * height)
        val output = IntArray(width * height)
        grayscale.getPixels(input, 0, width, 0, 0, width, height)

        for (y in 0 until height) {
            for (x in 0 until width) {
                val centerGray = Color.red(input[y * width + x])
                val response = convolutionAt(input, width, height, x, y, highPassKernel)
                // High-boost: preserva a base em cinza e soma a resposta passa-alto.
                val enhanced = (centerGray + response * intensity).roundToInt().coerceIn(0, 255)
                output[y * width + x] = Color.rgb(enhanced, enhanced, enhanced)
            }
        }

        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(output, 0, width, 0, 0, width, height)
        }
    }

    fun applyLowPassFilter(source: Bitmap): Bitmap {
        val grayscale = toGrayscale(source)
        return applyConvolution(grayscale, lowPassKernel)
    }

    fun applyConvolution(source: Bitmap, kernel: Array<FloatArray>): Bitmap {
        val width = source.width
        val height = source.height
        val input = IntArray(width * height)
        val output = IntArray(width * height)
        source.getPixels(input, 0, width, 0, 0, width, height)

        for (y in 0 until height) {
            for (x in 0 until width) {
                val value = convolutionAt(input, width, height, x, y, kernel).roundToInt().coerceIn(0, 255)
                output[y * width + x] = Color.rgb(value, value, value)
            }
        }

        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(output, 0, width, 0, 0, width, height)
        }
    }

    fun createSampleBitmap(width: Int = 960, height: Int = 640): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val w = width.toFloat()
        val h = height.toFloat()

        paint.shader = LinearGradient(
            0f,
            0f,
            w,
            h,
            intArrayOf(
                Color.rgb(8, 16, 38),
                Color.rgb(21, 56, 92),
                Color.rgb(72, 40, 126),
                Color.rgb(10, 18, 42)
            ),
            floatArrayOf(0f, 0.34f, 0.72f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, paint)

        drawSoftGlow(canvas, paint, w * 0.26f, h * 0.25f, w * 0.24f, Color.rgb(34, 211, 238))
        drawSoftGlow(canvas, paint, w * 0.78f, h * 0.68f, w * 0.30f, Color.rgb(124, 58, 237))
        drawBackgroundGrid(canvas, paint, width, height)
        drawDeterministicTexture(canvas, paint, width, height)

        paint.shader = LinearGradient(
            w * 0.08f,
            h * 0.14f,
            w * 0.46f,
            h * 0.56f,
            Color.rgb(236, 254, 255),
            Color.rgb(165, 180, 252),
            Shader.TileMode.CLAMP
        )
        paint.style = Paint.Style.FILL
        canvas.drawRoundRect(RectF(w * 0.08f, h * 0.13f, w * 0.45f, h * 0.57f), 28f, 28f, paint)

        paint.shader = null
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 6f
        paint.color = Color.argb(210, 255, 255, 255)
        canvas.drawRoundRect(RectF(w * 0.08f, h * 0.13f, w * 0.45f, h * 0.57f), 28f, 28f, paint)

        drawCheckerPatch(canvas, paint, w * 0.12f, h * 0.20f, 24f, columns = 8, rows = 6)
        drawLineField(canvas, paint, w * 0.31f, h * 0.20f, w * 0.10f, h * 0.28f)

        paint.style = Paint.Style.FILL
        paint.color = Color.rgb(15, 23, 42)
        paint.textSize = 42f
        paint.isFakeBoldText = true
        canvas.drawText("EDGE", w * 0.13f, h * 0.51f, paint)
        paint.isFakeBoldText = false

        paint.color = Color.rgb(248, 250, 252)
        canvas.drawRoundRect(RectF(w * 0.52f, h * 0.15f, w * 0.88f, h * 0.48f), 24f, 24f, paint)
        paint.color = Color.rgb(15, 23, 42)
        paint.textSize = 52f
        paint.isFakeBoldText = true
        canvas.drawText("Teste CG", w * 0.56f, h * 0.28f, paint)
        paint.textSize = 30f
        paint.isFakeBoldText = false
        canvas.drawText("CG / PDI", w * 0.56f, h * 0.36f, paint)

        paint.style = Paint.Style.FILL
        val barColors = listOf(
            Color.rgb(34, 211, 238),
            Color.rgb(37, 99, 235),
            Color.rgb(124, 58, 237),
            Color.rgb(244, 114, 182)
        )
        barColors.forEachIndexed { index, color ->
            paint.color = color
            val top = h * 0.40f + index * 18f
            canvas.drawRoundRect(RectF(w * 0.56f, top, w * (0.82f - index * 0.035f), top + 10f), 8f, 8f, paint)
        }

        val triangle = Path().apply {
            moveTo(w * 0.18f, h * 0.78f)
            lineTo(w * 0.34f, h * 0.61f)
            lineTo(w * 0.49f, h * 0.82f)
            close()
        }
        paint.style = Paint.Style.FILL
        paint.color = Color.rgb(14, 165, 233)
        canvas.drawPath(triangle, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 10f
        paint.color = Color.rgb(250, 204, 21)
        canvas.drawCircle(w * 0.69f, h * 0.72f, w * 0.10f, paint)

        paint.strokeWidth = 6f
        paint.color = Color.rgb(248, 250, 252)
        canvas.drawLine(w * 0.09f, h * 0.88f, w * 0.91f, h * 0.88f, paint)
        canvas.drawLine(w * 0.09f, h * 0.88f, w * 0.91f, h * 0.59f, paint)

        paint.style = Paint.Style.FILL
        paint.textSize = 24f
        paint.color = Color.argb(230, 255, 255, 255)
        canvas.drawText("gradiente + textura + bordas + padrões finos", w * 0.10f, h * 0.94f, paint)

        paint.shader = null
        paint.style = Paint.Style.FILL
        paint.isFakeBoldText = false

        return bitmap
    }

    private fun drawSoftGlow(
        canvas: Canvas,
        paint: Paint,
        cx: Float,
        cy: Float,
        radius: Float,
        color: Int
    ) {
        paint.shader = RadialGradient(
            cx,
            cy,
            radius,
            intArrayOf(Color.argb(150, Color.red(color), Color.green(color), Color.blue(color)), Color.TRANSPARENT),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
        paint.style = Paint.Style.FILL
        canvas.drawCircle(cx, cy, radius, paint)
        paint.shader = null
    }

    private fun drawBackgroundGrid(canvas: Canvas, paint: Paint, width: Int, height: Int) {
        paint.shader = null
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.2f
        paint.color = Color.argb(42, 255, 255, 255)
        val spacing = 40f
        var x = 0f
        while (x <= width) {
            canvas.drawLine(x, 0f, x, height.toFloat(), paint)
            x += spacing
        }
        var y = 0f
        while (y <= height) {
            canvas.drawLine(0f, y, width.toFloat(), y, paint)
            y += spacing
        }
    }

    private fun drawDeterministicTexture(canvas: Canvas, paint: Paint, width: Int, height: Int) {
        paint.shader = null
        paint.color = Color.rgb(245, 245, 255)
        paint.alpha = 42
        paint.style = Paint.Style.FILL
        for (y in 0 until height step 9) {
            for (x in 0 until width step 9) {
                if ((x * 31 + y * 17) % 43 < 8) {
                    canvas.drawPoint(x.toFloat(), y.toFloat(), paint)
                }
            }
        }
        paint.alpha = 255
    }

    private fun drawCheckerPatch(
        canvas: Canvas,
        paint: Paint,
        left: Float,
        top: Float,
        cell: Float,
        columns: Int,
        rows: Int
    ) {
        paint.shader = null
        paint.style = Paint.Style.FILL
        for (row in 0 until rows) {
            for (column in 0 until columns) {
                paint.color = if ((row + column) % 2 == 0) {
                    Color.rgb(15, 23, 42)
                } else {
                    Color.rgb(241, 245, 249)
                }
                canvas.drawRect(
                    left + column * cell,
                    top + row * cell,
                    left + (column + 1) * cell,
                    top + (row + 1) * cell,
                    paint
                )
            }
        }
    }

    private fun drawLineField(
        canvas: Canvas,
        paint: Paint,
        left: Float,
        top: Float,
        width: Float,
        height: Float
    ) {
        paint.shader = null
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = Color.rgb(30, 41, 59)
        var offset = -height
        while (offset < width) {
            canvas.drawLine(left + offset, top + height, left + offset + height, top, paint)
            offset += 10f
        }
    }

    private fun convolutionAt(
        pixels: IntArray,
        width: Int,
        height: Int,
        x: Int,
        y: Int,
        kernel: Array<FloatArray>
    ): Float {
        var sum = 0f
        // Amostragem com borda replicada evita acessar pixels fora da imagem.
        for (ky in -1..1) {
            for (kx in -1..1) {
                val sampleX = (x + kx).coerceIn(0, width - 1)
                val sampleY = (y + ky).coerceIn(0, height - 1)
                val sample = Color.red(pixels[sampleY * width + sampleX])
                sum += sample * kernel[ky + 1][kx + 1]
            }
        }
        return sum
    }
}
