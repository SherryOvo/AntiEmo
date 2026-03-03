package com.yijunhao.emoapp.core.advice

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.TimeUnit

class AdviceHttpClient(
    private val baseUrl: String = "http://10.0.2.2:8000",
    okHttpClient: OkHttpClient? = null,
) {
    private val client: OkHttpClient = okHttpClient ?: OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .writeTimeout(8, TimeUnit.SECONDS)
        .callTimeout(12, TimeUnit.SECONDS)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    /**
     * Async HTTP demo call.
     * This will never block the UI thread.
     */
    fun fetchAdviceAsync(
        request: AdviceRequest,
        onResult: (Result<AdviceResponse>) -> Unit,
    ) {
        val httpReq = try {
            val bodyStr = json.encodeToString(request)
            val body = bodyStr.toRequestBody("application/json".toMediaType())
            Request.Builder()
                .url("$baseUrl/advice")
                .post(body)
                .build()
        } catch (e: Exception) {
            onResult(Result.failure(e))
            return
        }

        client.newCall(httpReq).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                onResult(Result.failure(e))
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { resp ->
                    if (!resp.isSuccessful) {
                        onResult(Result.failure(IllegalStateException("HTTP ${resp.code}")))
                        return
                    }
                    val respBody = resp.body?.string().orEmpty()
                    val parsed = try {
                        json.decodeFromString(AdviceResponse.serializer(), respBody)
                    } catch (_: Exception) {
                        AdviceResponse(title = "云端建议", message = respBody)
                    }
                    onResult(Result.success(parsed))
                }
            }
        })
    }
}
