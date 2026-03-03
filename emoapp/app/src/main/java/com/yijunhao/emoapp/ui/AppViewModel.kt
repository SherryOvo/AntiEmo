package com.yijunhao.emoapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yijunhao.emoapp.core.advice.AdviceEngine
import com.yijunhao.emoapp.core.advice.AdviceHttpClient
import com.yijunhao.emoapp.core.advice.AdviceResponse
import com.yijunhao.emoapp.core.advice.buildAdviceRequest
import com.yijunhao.emoapp.core.ecg.EcgSimulator
import com.yijunhao.emoapp.core.ecg.EmotionMode
import com.yijunhao.emoapp.core.emotion.EmotionModel
import com.yijunhao.emoapp.core.emotion.EmotionState
import com.yijunhao.emoapp.core.hrv.HrvCalculator
import com.yijunhao.emoapp.core.hrv.HrvMetrics
import com.yijunhao.emoapp.core.llm.ChatMessage
import com.yijunhao.emoapp.core.llm.DashScopeClient
import com.yijunhao.emoapp.core.signal.SignalProcessing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class Relationship {
    PARTNER, RELATIVE
}

enum class ViewerRole {
    SELF,
    PARTNER,
    RELATIVE,
}

data class BindingState(
    val relationship: Relationship? = null,
    val viewerRole: ViewerRole = ViewerRole.SELF,
)

data class HealthAlert(
    val title: String,
    val message: String,
)

enum class Gender {
    UNSPECIFIED,
    FEMALE,
    MALE,
}

data class UserProfile(
    val loggedIn: Boolean = false,
    val phone: String = "",
    val gender: Gender = Gender.UNSPECIFIED,
    val birthday: String = "",
)

data class AppUiState(
    val mode: EmotionMode = EmotionMode.CALM,
    val sampleRateHz: Int = 250,
    val windowSec: Double = 10.0,
    val ecgWindow: List<Double> = emptyList(),
    val hrv: HrvMetrics = HrvMetrics(0.0, 0.0, 0.0, 0.0, 0),
    val emotion: EmotionState = EmotionState(0.5, 0.5, "愉悦", 0.2),
    val advice: AdviceResponse = AdviceResponse(title = "建议", message = "尚未生成"),
    val useCloud: Boolean = false,
    val cloudEndpoint: String = "http://10.0.2.2:8000",
    val lastError: String? = null,
    val running: Boolean = false,
    val bindingState: BindingState = BindingState(),
    val showBindingSuccessDialog: Boolean = false,
    val alert: HealthAlert? = null,

    // 个人信息（本地状态）
    val userProfile: UserProfile = UserProfile()
)

class AppViewModel : ViewModel() {
    private val simulator = EcgSimulator(sampleRateHz = 250)
    private var httpClient = AdviceHttpClient(baseUrl = "http://10.0.2.2:8000")

    private val _state = MutableStateFlow(AppUiState())
    val state: StateFlow<AppUiState> = _state

    private val _recommendation = MutableStateFlow(LlmRecommendationState())
    val recommendation: StateFlow<LlmRecommendationState> = _recommendation

    fun bindRelationship(code: String) {
        when (code.trim()) {
            "测试123" -> {
                _state.value = _state.value.copy(
                    bindingState = BindingState(
                        relationship = Relationship.PARTNER,
                        viewerRole = ViewerRole.PARTNER,
                    ),
                    showBindingSuccessDialog = true
                )
            }
            "测试456" -> {
                _state.value = _state.value.copy(
                    bindingState = BindingState(
                        relationship = Relationship.RELATIVE,
                        viewerRole = ViewerRole.RELATIVE,
                    ),
                    showBindingSuccessDialog = true
                )
            }
        }
    }

    fun dismissBindingSuccessDialog() {
        _state.value = _state.value.copy(showBindingSuccessDialog = false)
    }

    fun setViewerRole(role: ViewerRole) {
        _state.value = _state.value.copy(
            bindingState = _state.value.bindingState.copy(viewerRole = role)
        )
    }

    fun dismissAlert() {
        _state.value = _state.value.copy(alert = null)
    }

    fun setUserPhone(phone: String) {
        _state.value = _state.value.copy(
            userProfile = _state.value.userProfile.copy(phone = phone)
        )
    }

    fun setUserGender(gender: Gender) {
        _state.value = _state.value.copy(
            userProfile = _state.value.userProfile.copy(gender = gender)
        )
    }

    fun setUserBirthday(birthday: String) {
        _state.value = _state.value.copy(
            userProfile = _state.value.userProfile.copy(birthday = birthday)
        )
    }

    fun login() {
        _state.value = _state.value.copy(
            userProfile = _state.value.userProfile.copy(loggedIn = true)
        )
    }

    fun logout() {
        _state.value = _state.value.copy(
            userProfile = _state.value.userProfile.copy(loggedIn = false)
        )
    }

    fun setMode(mode: EmotionMode) {
        _state.value = _state.value.copy(mode = mode)
    }

    fun setUseCloud(useCloud: Boolean) {
        _state.value = _state.value.copy(useCloud = useCloud)
    }

    fun setCloudEndpoint(endpoint: String) {
        httpClient = AdviceHttpClient(baseUrl = endpoint)
        _state.value = _state.value.copy(cloudEndpoint = endpoint)
    }

    fun start() {
        if (_state.value.running) return
        _state.value = _state.value.copy(running = true, lastError = null)

        viewModelScope.launch {
            while (_state.value.running) {
                val mode = _state.value.mode
                val sr = _state.value.sampleRateHz
                val winSec = _state.value.windowSec

                val result = withContext(Dispatchers.Default) {
                    runOnce(mode, sr, winSec)
                }

                result.onSuccess { (window, hrv, emotion, localAdvice) ->
                    val useCloud = _state.value.useCloud

                    // 模拟：压力与睡眠（后续可接真实数据源）
                    val simulatedStress = 72
                    val simulatedSleepHours = 7.2
                    val alert = evaluateHealthAlert(simulatedStress, simulatedSleepHours)

                    _state.value = _state.value.copy(
                        ecgWindow = window,
                        hrv = hrv,
                        emotion = emotion,
                        advice = localAdvice,
                        lastError = null,
                        alert = alert,
                    )

                    if (useCloud) {
                        val req = buildAdviceRequest(hrv, emotion)
                        httpClient.fetchAdviceAsync(req) { res ->
                            viewModelScope.launch {
                                res.onSuccess { cloudAdvice ->
                                    _state.value = _state.value.copy(advice = cloudAdvice, lastError = null)
                                }.onFailure { err ->
                                    _state.value = _state.value.copy(lastError = "云端建议失败：${err.message ?: err}")
                                }
                            }
                        }
                    }
                }.onFailure { e ->
                    _state.value = _state.value.copy(lastError = e.message ?: e.toString())
                }

                delay(1500)
            }
        }
    }

    fun stop() {
        _state.value = _state.value.copy(running = false)
    }

    private fun evaluateHealthAlert(stress: Int, sleepHours: Double): HealthAlert? {
        val role = _state.value.bindingState.viewerRole

        // 这里用非常保守的非医疗性阈值（可后续参数化）
        val stressHigh = stress >= 75
        val sleepLow = sleepHours <= 5.5

        return when (role) {
            ViewerRole.PARTNER -> {
                if (stressHigh && sleepLow) {
                    HealthAlert(
                        title = "需要关注",
                        message = "检测到压力偏高且睡眠偏少。建议暂停高强度安排，做 3-5 分钟呼吸放松，并尽量保证今晚早点休息。也可以提醒对方多关心你。",
                    )
                } else null
            }
            ViewerRole.RELATIVE -> {
                if (stressHigh && sleepLow) {
                    HealthAlert(
                        title = "需要提醒",
                        message = "检测到压力偏高且睡眠偏少。建议你主动休息、补水，必要时与家人沟通获取支持。",
                    )
                } else null
            }
            ViewerRole.SELF -> {
                if (stressHigh && sleepLow) {
                    HealthAlert(
                        title = "需要关注",
                        message = "压力偏高且睡眠偏少。建议短暂休息、降低刺激（咖啡因/熬夜），并尝试放松训练。若持续不适，请考虑寻求专业帮助。",
                    )
                } else null
            }
        }
    }

    fun generateRecommendation() {
        val baseUrl = LlmLocalConfig.BASE_URL.trim()
        val apiKey = LlmLocalConfig.API_KEY.trim()
        val model = LlmLocalConfig.MODEL.trim().ifBlank { "qwen3-max" }

        if (baseUrl.isBlank() || apiKey.isBlank()) {
            _recommendation.value = LlmRecommendationState(
                loading = false,
                content = "",
                error = "请在代码中填写 LlmLocalConfig 的 BASE_URL 与 API_KEY。",
            )
            return
        }

        _recommendation.value = _recommendation.value.copy(loading = true, error = null)

        val snapshot = _state.value

        viewModelScope.launch(Dispatchers.IO) {
            val prompt = buildRecommendationPrompt(snapshot)
            val client = DashScopeClient(
                apiKey = apiKey,
                baseUrl = baseUrl,
            )

            val res = client.chatOnce(
                model = model,
                messages = listOf(
                    ChatMessage(
                        role = "system",
                        content = "你是健康与情绪管理助手。你不能给出医疗诊断或替代医生建议；如发现风险，只能给出非医疗性提醒并建议就医。请输出结构化建议，语言简洁、友好、可执行。",
                    ),
                    ChatMessage(role = "user", content = prompt),
                ),
                temperature = 0.7,
            )

            res.onSuccess { content ->
                _recommendation.value = LlmRecommendationState(
                    loading = false,
                    content = content,
                    error = null,
                )
            }.onFailure { e ->
                _recommendation.value = LlmRecommendationState(
                    loading = false,
                    content = "",
                    error = e.message ?: e.toString(),
                )
            }
        }
    }

    private fun buildRecommendationPrompt(state: AppUiState): String {
        val hr = state.hrv.hrBpm
        val rmssd = state.hrv.rmssdMs
        val sdnn = state.hrv.sdnnMs
        val pnn50 = state.hrv.pnn50
        val label = state.emotion.label
        val conf = state.emotion.confidence

        return """
你将基于用户的模拟生理数据，生成个性化建议。请按以下 5 个小节输出（每节 3-6 条即可，务必可执行）：
1) 放松指导（冥想/呼吸练习脚本，可直接朗读，建议 3-5 分钟）
2) 睡眠优化建议（睡眠 hygiene）
3) 心脏健康风险提醒（非医疗性：仅提醒 + 建议就医）
4) 营养饮食建议（减压/补能方向）
5) 用药提醒（如果用户有服药信息缺失，请给出提问与通用提醒，不要编造药物）

【数据摘要】
- HR(bpm): ${String.format("%.1f", hr)}
- RMSSD(ms): ${String.format("%.1f", rmssd)}
- SDNN(ms): ${String.format("%.1f", sdnn)}
- pNN50: ${String.format("%.2f", pnn50)}
- 当前情绪标签: $label
- 置信度: ${String.format("%.2f", conf)}

【额外要求】
- 语气像 Apple Watch 健康提示：温和、鼓励、简洁。
- 不要输出任何代码。
""".trimIndent()
    }

    private fun runOnce(
        mode: EmotionMode,
        sampleRateHz: Int,
        windowSec: Double,
    ): Result<Quad> {
        return try {
            val samples = simulator.generate(durationSec = windowSec, mode = mode)
            val raw = DoubleArray(samples.size) { samples[it].mv }
            val detrended = SignalProcessing.removeBaseline(raw, windowSize = (sampleRateHz * 0.75).toInt())
            val rPeaks = SignalProcessing.detectRPeaks(detrended, sampleRateHz)
            val rrMs = HrvCalculator.rrIntervalsMs(rPeaks, sampleRateHz)
            val hrv = HrvCalculator.compute(rrMs)
            val emotion = EmotionModel.infer(hrv)

            val window = detrended.takeLast((sampleRateHz * windowSec).toInt()).toList()

            val local = AdviceEngine.localAdvice(hrv, emotion)
            Result.success(Quad(window, hrv, emotion, local))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    data class Quad(
        val window: List<Double>,
        val hrv: HrvMetrics,
        val emotion: EmotionState,
        val advice: AdviceResponse,
    )
}
