package com.pixellabcg.processing

import com.pixellabcg.model.BresenhamStep
import kotlin.math.abs

object BresenhamAlgorithm {
    fun bresenhamLine(x0: Int, y0: Int, x1: Int, y1: Int): List<BresenhamStep> {
        val steps = mutableListOf<BresenhamStep>()
        var x = x0
        var y = y0
        val dx = abs(x1 - x0)
        val dy = abs(y1 - y0)
        val sx = if (x0 < x1) 1 else -1
        val sy = if (y0 < y1) 1 else -1
        var err = dx - dy
        var index = 0

        while (true) {
            // O dobro do erro decide se o próximo passo avança em X, em Y ou nos dois.
            val e2 = 2 * err
            val advanceX = e2 > -dy
            val advanceY = e2 < dx
            val decision = when {
                x == x1 && y == y1 -> "ponto final"
                advanceX && advanceY -> "avançar em X e Y"
                advanceX -> "avançar em X"
                advanceY -> "avançar em Y"
                else -> "manter pixel"
            }

            steps += BresenhamStep(
                x = x,
                y = y,
                erro = err,
                decisao = decision,
                dx = dx,
                dy = dy,
                stepIndex = index
            )

            if (x == x1 && y == y1) break

            if (advanceX) {
                err -= dy
                x += sx
            }
            if (advanceY) {
                err += dx
                y += sy
            }
            index++
        }

        return steps
    }
}
