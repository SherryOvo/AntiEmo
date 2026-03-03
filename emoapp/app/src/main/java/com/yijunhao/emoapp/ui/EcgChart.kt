package com.yijunhao.emoapp.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min

@Composable
fun EcgChart(
    values: List<Double>,
    modifier: Modifier = Modifier,
) {
    val color = MaterialTheme.colorScheme.primary
    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        ) {
            if (values.size < 2) return@Canvas

            val w = size.width
            val h = size.height

            val minV = values.minOrNull() ?: -1.0
            val maxV = values.maxOrNull() ?: 1.0
            val range = max(1e-6, maxV - minV)

            fun mapX(i: Int): Float = (i.toFloat() / (values.size - 1).toFloat()) * w
            fun mapY(v: Double): Float {
                val norm = (v - minV) / range
                return (h - (norm * h)).toFloat()
            }

            val path = Path()
            path.moveTo(mapX(0), mapY(values[0]))
            for (i in 1 until values.size) {
                val x = mapX(i)
                val y = mapY(values[i])
                path.lineTo(x, y)
            }

            drawPath(
                path = path,
                color = color,
                style = Stroke(width = 3f, cap = StrokeCap.Round),
            )

            // baseline
            val midY = mapY((minV + maxV) * 0.5)
            drawLine(
                color = color.copy(alpha = 0.15f),
                start = Offset(0f, midY),
                end = Offset(w, midY),
                strokeWidth = 2f,
            )
        }
    }
}

