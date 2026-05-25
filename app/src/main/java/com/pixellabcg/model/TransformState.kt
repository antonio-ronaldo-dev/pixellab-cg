package com.pixellabcg.model

data class TransformState(
    val rotation: Float = 0f,
    val scale: Float = 1f,
    val translationX: Float = 0f,
    val translationY: Float = 0f
)

enum class ShapeType(val label: String) {
    Square("Quadrado"),
    Triangle("Triângulo"),
    Circle("Círculo")
}
