package com.yijunhao.emoapp.ui

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class LlmConfig(
    val baseUrl: String = "https://dashscope.aliyuncs.com/compatible-mode/v1",
    val apiKey: String = "",
    val model: String = "qwen3-max",
)

object AppConfig {
    private val _llm = MutableStateFlow(LlmConfig())
    val llm: StateFlow<LlmConfig> = _llm

    fun updateLlm(transform: (LlmConfig) -> LlmConfig) {
        _llm.value = transform(_llm.value)
    }
}














