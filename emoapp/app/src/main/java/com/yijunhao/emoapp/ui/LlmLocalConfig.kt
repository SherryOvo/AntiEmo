package com.yijunhao.emoapp.ui

/**
 * 比赛/演示用：把你的大模型 API 配置直接写在这里。
 * 注意：不要把真实 Key 提交到公开仓库。
 */
object LlmLocalConfig {
    // 阿里云百炼 OpenAI 兼容接口（北京）示例："https://dashscope.aliyuncs.com/compatible-mode/v1"
    // 如果你是自建服务，也可以改为例如 "http://192.168.1.10:8000/v1"
    const val BASE_URL: String = "https://dashscope.aliyuncs.com/compatible-mode/v1"

    // 你的 API Key（Bearer Token）
    const val API_KEY: String = "sk-6830d909c4a042f0ba57baa8b6c0c5a7"

    // 模型名，例如："qwen3-max" / "qwen-plus" / 你自建服务的模型名
    const val MODEL: String = "qwen3-max"
}
