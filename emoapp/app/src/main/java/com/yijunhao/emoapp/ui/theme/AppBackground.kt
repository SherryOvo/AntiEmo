package com.yijunhao.emoapp.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val AppBackgroundBrush: Brush = Brush.linearGradient(
    // Flat Cute Style: Warm Cream Background
    colors = listOf(
        Color(0xFFFFFBF0),
        Color(0xFFFFFBF0)
    ),
    start = Offset(0f, 0f),
    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
)



