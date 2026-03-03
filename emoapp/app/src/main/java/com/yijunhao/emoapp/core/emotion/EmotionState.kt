package com.yijunhao.emoapp.core.emotion

data class EmotionState(
    val valence: Double,
    val arousal: Double,
    val label: String,
    val confidence: Double,
)

