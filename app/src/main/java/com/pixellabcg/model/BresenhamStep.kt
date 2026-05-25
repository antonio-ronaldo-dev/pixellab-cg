package com.pixellabcg.model

data class BresenhamStep(
    val x: Int,
    val y: Int,
    val erro: Int,
    val decisao: String,
    val dx: Int,
    val dy: Int,
    val stepIndex: Int
)
