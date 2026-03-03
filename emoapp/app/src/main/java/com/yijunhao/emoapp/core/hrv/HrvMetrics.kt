package com.yijunhao.emoapp.core.hrv

data class HrvMetrics(
    val hrBpm: Double,
    val rmssdMs: Double,
    val sdnnMs: Double,
    val pnn50: Double,
    val rrCount: Int,
)

