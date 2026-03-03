package com.yijunhao.emoapp.core.advice

import com.yijunhao.emoapp.core.emotion.EmotionState
import com.yijunhao.emoapp.core.hrv.HrvMetrics
import kotlinx.serialization.Serializable

@Serializable
data class AdviceRequest(
    val timestampMs: Long,
    val context: ContextInfo,
    val hrv: HrvInfo,
    val emotion: EmotionInfo,
)

@Serializable
data class ContextInfo(
    val place: String,
    val timeOfDay: String,
)

@Serializable
data class HrvInfo(
    val hrBpm: Double,
    val rmssdMs: Double,
    val sdnnMs: Double,
    val pnn50: Double,
    val rrCount: Int,
)

@Serializable
data class EmotionInfo(
    val valence: Double,
    val arousal: Double,
    val label: String,
    val confidence: Double,
)

@Serializable
data class AdviceResponse(
    val title: String,
    val message: String,
    val actions: List<String> = emptyList(),
)

fun buildAdviceRequest(metrics: HrvMetrics, emotion: EmotionState): AdviceRequest {
    return AdviceRequest(
        timestampMs = System.currentTimeMillis(),
        context = ContextInfo(place = "办公室(模拟)", timeOfDay = "15:00(模拟)"),
        hrv = HrvInfo(
            hrBpm = metrics.hrBpm,
            rmssdMs = metrics.rmssdMs,
            sdnnMs = metrics.sdnnMs,
            pnn50 = metrics.pnn50,
            rrCount = metrics.rrCount,
        ),
        emotion = EmotionInfo(
            valence = emotion.valence,
            arousal = emotion.arousal,
            label = emotion.label,
            confidence = emotion.confidence,
        )
    )
}

