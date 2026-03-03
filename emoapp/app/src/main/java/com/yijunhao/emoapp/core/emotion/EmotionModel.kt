package com.yijunhao.emoapp.core.emotion

import com.yijunhao.emoapp.core.hrv.HrvMetrics

/**
 * Lightweight placeholder emotion mapper.
 * Replace with a small on-device model later.
 */
object EmotionModel {
    fun infer(metrics: HrvMetrics): EmotionState {
        if (metrics.rrCount < 3 || metrics.hrBpm <= 0.0) {
            return EmotionState(
                valence = 0.5,
                arousal = 0.5,
                label = "未知",
                confidence = 0.2,
            )
        }

        // Heuristics:
        // - higher HR + lower RMSSD -> stress/high arousal
        // - lower HR + moderate RMSSD but low energy -> tired/low arousal
        val hr = metrics.hrBpm
        val rmssd = metrics.rmssdMs

        val arousal = ((hr - 55.0) / 60.0).coerceIn(0.0, 1.0)
        val stressScore = (hr / 120.0).coerceIn(0.0, 1.0) * (1.0 - (rmssd / 80.0).coerceIn(0.0, 1.0))

        val label: String
        val valence: Double
        val conf: Double

        if (stressScore > 0.55) {
            label = "紧张/焦虑"
            valence = 0.35
            conf = 0.75
        } else if (hr < 62.0 && rmssd < 28.0) {
            label = "疲惫"
            valence = 0.45
            conf = 0.65
        } else {
            label = "平静"
            valence = 0.7
            conf = 0.65
        }

        return EmotionState(
            valence = valence,
            arousal = arousal,
            label = label,
            confidence = conf,
        )
    }
}

