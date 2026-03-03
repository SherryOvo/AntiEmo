package com.yijunhao.emoapp.core.advice

import com.yijunhao.emoapp.core.emotion.EmotionState
import com.yijunhao.emoapp.core.hrv.HrvMetrics

object AdviceEngine {
    fun localAdvice(metrics: HrvMetrics, emotion: EmotionState): AdviceResponse {
        return when (emotion.label) {
            "紧张/焦虑" -> AdviceResponse(
                title = "快速安抚处方",
                message = "检测到压力偏高。建议做 2 分钟呼吸引导：吸气 4s-屏息 2s-呼气 6s。然后听 10 分钟降噪/白噪音。",
                actions = listOf("呼吸引导(2分钟)", "降噪/白噪音(10分钟)", "喝水并起身走动(1分钟)")
            )

            "疲惫" -> AdviceResponse(
                title = "恢复精力处方",
                message = "检测到可能疲惫。建议 3-5 分钟闭眼休息，补水，进行轻度拉伸，并将接下来 25 分钟任务拆分为单一目标。",
                actions = listOf("闭眼休息(3分钟)", "补水", "轻度拉伸(2分钟)", "番茄钟(25分钟)")
            )

            "平静" -> AdviceResponse(
                title = "保持状态",
                message = "状态良好。建议保持当前节奏：每 45-60 分钟做一次 30 秒放松，维持专注。",
                actions = listOf("保持专注", "定时微休息(30秒)")
            )

            else -> AdviceResponse(
                title = "建议",
                message = "数据不足，建议保持放松与规律呼吸。",
                actions = listOf("规律呼吸", "短暂放松")
            )
        }
    }
}

