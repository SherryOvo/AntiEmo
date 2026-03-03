package com.yijunhao.emoapp.core.llm

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit
import android.util.Log

class DashScopeClient(
    private val apiKey: String,
    private val baseUrl: String = "https://dashscope.aliyuncs.com/compatible-mode/v1",
    okHttpClient: OkHttpClient? = null,
) {
    private val client: OkHttpClient = okHttpClient ?: OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .callTimeout(90, TimeUnit.SECONDS)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun chatOnce(
        model: String,
        messages: List<ChatMessage>,
        temperature: Double? = 0.7,
    ): Result<String> {
        val url = baseUrl.trimEnd('/') + "/chat/completions"

        return try {
            val body = ChatCompletionsRequest(
                model = model,
                messages = messages,
                temperature = temperature,
            )
            val bodyStr = json.encodeToString(body)

            Log.i("DashScopeClient", "POST $url")
            Log.i("DashScopeClient", "model=$model messages=${messages.size} bodyBytes=${bodyStr.toByteArray().size}")

            val req = Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
                .post(bodyStr.toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(req).execute().use { resp ->
                val respStr = resp.body?.string().orEmpty()
                Log.i("DashScopeClient", "HTTP ${resp.code} bodyLen=${respStr.length}")

                if (!resp.isSuccessful) {
                    // 不要打印 API Key；只打印响应内容（通常包含错误原因）
                    return Result.failure(IllegalStateException("HTTP ${resp.code}: $respStr"))
                }

                val parsed = try {
                    json.decodeFromString(ChatCompletionsResponse.serializer(), respStr)
                } catch (e: Exception) {
                    return Result.failure(IllegalStateException("解析失败: ${e.message ?: e}\n$respStr"))
                }

                parsed.error?.message?.let { msg ->
                    return Result.failure(IllegalStateException(msg))
                }

                val content = parsed.choices.firstOrNull()?.message?.content
                    ?.trim()
                    .orEmpty()

                if (content.isBlank()) {
                    Result.failure(IllegalStateException("模型返回为空"))
                } else {
                    Result.success(content)
                }
            }
        } catch (e: Exception) {
            Log.e("DashScopeClient", "Request failed: ${e::class.java.name}: ${e.message}", e)
            Result.failure(e)
        }
    }
}














