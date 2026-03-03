package com.yijunhao.emowear.presentation.theme

import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.Colors

val CuteBackground = Color(0xFFFFFBF0) // Warm Cream
val CutePrimary = Color(0xFFFF8A80)    // Soft Red/Pink
val CuteSecondary = Color(0xFFFFD180)  // Soft Orange
val CuteAccent = Color(0xFFA7FFEB)     // Soft Teal
val CuteTextPrimary = Color(0xFF4E342E) // Dark Brown
val CuteTextSecondary = Color(0xFF8D6E63) // Light Brown
val CuteCardBg = Color(0xFFFFFFFF)

val WearColorPalette = Colors(
    primary = CutePrimary,
    primaryVariant = CuteSecondary,
    secondary = CuteAccent,
    background = CuteBackground,
    surface = CuteCardBg,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = CuteTextPrimary,
    onSurface = CuteTextPrimary,
    onError = Color.White
)
