package com.yijunhao.emoapp.core.llm

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatCompletionsRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Double? = null,
)

@Serializable
data class ChatMessage(
    val role: String,
    val content: String,
)

@Serializable
data class ChatCompletionsResponse(
    val id: String? = null,
    val choices: List<ChatChoice> = emptyList(),
    val error: ApiError? = null,
)

@Serializable
data class ChatChoice(
    val index: Int? = null,
    val message: ChatMessage? = null,
)

@Serializable
data class ApiError(
    val message: String? = null,
    val type: String? = null,
    val code: String? = null,
)














