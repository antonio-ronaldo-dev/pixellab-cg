package com.pixellabcg.processing

import androidx.compose.ui.geometry.Offset
import com.pixellabcg.model.ShapeType

object GeometryUtils {
    fun polygonFor(shapeType: ShapeType, size: Float): List<Offset> {
        val half = size / 2f
        return when (shapeType) {
            ShapeType.Square -> listOf(
                Offset(-half, -half),
                Offset(half, -half),
                Offset(half, half),
                Offset(-half, half)
            )
            ShapeType.Triangle -> listOf(
                Offset(0f, -half),
                Offset(half, half),
                Offset(-half, half)
            )
            ShapeType.Circle -> emptyList()
        }
    }
}
