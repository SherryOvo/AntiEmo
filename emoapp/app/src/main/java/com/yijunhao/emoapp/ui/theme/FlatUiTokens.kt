package com.yijunhao.emoapp.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object FlatUiTokens {
    val CardCorner = 32.dp
    val ControlCorner = 24.dp

    // Flat Cute Style (Solid, no glass)
    val GlassBase = MorandiColors.CutePrimary
    val GlassCard = MorandiColors.CuteCardBg
    val GlassCardStrong = MorandiColors.CuteCardBg
    
    // Low contrast border or no border for flat look
    val GlassBorderStart = Color(0x19000000) // Very subtle shadow/border
    val GlassBorderEnd = Color(0x05000000)

    val GlassBorderBrush: Brush = Brush.linearGradient(
        colors = listOf(Color.Transparent, Color.Transparent) // No border for cleaner flat look
    )
}






