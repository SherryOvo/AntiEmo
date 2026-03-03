package com.yijunhao.emoapp.ui.screens

import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yijunhao.emoapp.ui.AppViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.yijunhao.emoapp.R
import com.yijunhao.emoapp.core.llm.ChatMessage
import com.yijunhao.emoapp.core.llm.DashScopeClient
import com.yijunhao.emoapp.ui.LlmLocalConfig
import com.yijunhao.emoapp.ui.components.GlassCard
import com.yijunhao.emoapp.ui.theme.AppBackgroundBrush
import com.yijunhao.emoapp.ui.theme.FlatUiTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

@Composable
fun ImportantScreen(
    modifier: Modifier = Modifier,
    vm: AppViewModel = viewModel(),
) {
    val bg = AppBackgroundBrush
    val state by vm.state.collectAsStateWithLifecycle()
    val isBound = state.bindingState.relationship != null

    val partner = rememberPartnerSimState(active = isBound && state.bindingState.relationship == com.yijunhao.emoapp.ui.Relationship.PARTNER)
    val relative = rememberRelativeSimState(active = isBound && state.bindingState.relationship == com.yijunhao.emoapp.ui.Relationship.RELATIVE)

    var suggestion by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    fun refreshSuggestion() {
        if (loading) return
        loading = true
        error = null

        scope.launch {
            val res = withContext(Dispatchers.IO) { 
                if (state.bindingState.relationship == com.yijunhao.emoapp.ui.Relationship.PARTNER) {
                    generateCareWords(partner)
                } else if (state.bindingState.relationship == com.yijunhao.emoapp.ui.Relationship.RELATIVE) {
                    generateRelativeCareWords(relative)
                } else {
                    Result.success("")
                }
            }
            res.onSuccess {
                suggestion = it
                error = null
            }.onFailure {
                error = it.message ?: it.toString()
            }
            loading = false
        }
    }

    LaunchedEffect(isBound) {
        if (!isBound) {
            suggestion = ""
            error = null
            loading = false
            return@LaunchedEffect
        }

        if (suggestion.isBlank() && !loading && error == null) {
            refreshSuggestion()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Text(
                text = "重要",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextPrimary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "绑定伴侣/亲人，查看状态并获得关心建议",
                style = MaterialTheme.typography.bodyMedium,
                color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextSecondary,
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (!isBound) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 80.dp),
                    contentAlignment = Alignment.Center,
                    ) {
                Text(
                        text = "快去'我的'页面，绑定你生命中重要的人吧",
                        style = MaterialTheme.typography.bodyLarge,
                        color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextSecondary,
                )
            }
            } else {
                when (state.bindingState.relationship) {
                    com.yijunhao.emoapp.ui.Relationship.PARTNER -> {
                        PartnerHeroCard(partner = partner)
                        Spacer(modifier = Modifier.height(12.dp))
                        PartnerStatusCard(partner = partner)

                        Spacer(modifier = Modifier.height(12.dp))

                        CareWordsCard(
                            loading = loading,
                            error = error,
                            content = suggestion,
                            onRefresh = { refreshSuggestion() },
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    com.yijunhao.emoapp.ui.Relationship.RELATIVE -> {
                        RelativeHeroCard(relative = relative)
                        Spacer(modifier = Modifier.height(12.dp))
                        RelativeStatusCard(relative = relative)

                        Spacer(modifier = Modifier.height(12.dp))

                        CareWordsCard(
                            loading = loading,
                            error = error,
                            content = suggestion,
                            onRefresh = { refreshSuggestion() },
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    null -> {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

private data class PartnerSimState(
    val moodLabel: String,
    val moodScore: Int,
    val hrBpm: Int,
    val sleepHours: Double,
)

private data class RelativeSimState(
    val hrBpm: Int,
    val spo2: Int,
    val steps: Int,
)

@Composable
private fun rememberRelativeSimState(active: Boolean): RelativeSimState {
    var hr by remember { mutableStateOf(82) }
    var spo2 by remember { mutableStateOf(96) }
    var steps by remember { mutableStateOf(6432) }

    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        while (true) {
            hr = (hr + Random.nextInt(-2, 3)).coerceIn(55, 130)
            spo2 = (spo2 + Random.nextInt(-1, 2)).coerceIn(90, 100)
            steps = (steps + Random.nextInt(10, 120)).coerceAtMost(20000)
            delay(1200)
        }
    }

    return RelativeSimState(
        hrBpm = hr,
        spo2 = spo2,
        steps = steps,
    )
}

@Composable
private fun rememberPartnerSimState(active: Boolean): PartnerSimState {
    var moodScore by remember { mutableStateOf(22) }
    var hr by remember { mutableStateOf(96) }
    var sleep by remember { mutableStateOf(5.4) }

    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        while (true) {
            moodScore = (moodScore + listOf(-2, -1, 0, 0, 1).random()).coerceIn(10, 35)
            hr = (hr + Random.nextInt(-2, 3)).coerceIn(72, 130)
            sleep = (sleep + (Random.nextDouble(-0.1, 0.1))).coerceIn(3.5, 8.5)
            delay(1200)
        }
    }

    val moodLabel = when {
        moodScore <= 18 -> "心情低落"
        moodScore <= 28 -> "有点难过"
        else -> "需要安慰"
    }

    return PartnerSimState(
        moodLabel = moodLabel,
        moodScore = moodScore,
        hrBpm = hr,
        sleepHours = sleep,
    )
}

@Composable
private fun RelativeHeroCard(relative: RelativeSimState) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 亲人：复用现有动图资源，避免引入新资源
            AnimatedGifFromDrawable(
                resId = R.drawable.partner,
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(22.dp)),
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "亲人状态",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "心率 ${relative.hrBpm} bpm · 血氧 ${relative.spo2}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextSecondary.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = "记得电话问候一下",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun PartnerHeroCard(partner: PartnerSimState) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            AnimatedGifFromDrawable(
                resId = R.drawable.partner,
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(22.dp)),
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "她在想你哦",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "当前心情：${partner.moodLabel} · 心率 ${partner.hrBpm} bpm",
                    style = MaterialTheme.typography.bodySmall,
                    color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextSecondary.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = "去说一句暖心的话吧",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun RelativeStatusCard(relative: RelativeSimState) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "亲人状态",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextPrimary,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "重点关注心率与血氧",
                    style = MaterialTheme.typography.bodySmall,
                    color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextSecondary,
                )
            }

            Surface(
                color = Color.White.copy(alpha = 0.10f),
                shape = RoundedCornerShape(999.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Brush.horizontalGradient(listOf(ImportantPalette.sleep.gradStart, ImportantPalette.sleep.gradEnd)))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "血氧 ${relative.spo2}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricTile(
                title = "心率",
                value = relative.hrBpm.toString(),
                unit = "bpm",
                palette = ImportantPalette.hr,
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                title = "血氧",
                value = relative.spo2.toString(),
                unit = "%",
                palette = ImportantPalette.sleep,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        MetricTile(
            title = "步数",
            value = String.format("%,d", relative.steps),
            unit = "步",
            palette = ImportantPalette.mood,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun PartnerStatusCard(partner: PartnerSimState) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "伴侣状态",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextPrimary,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "她现在可能需要你的陪伴",
                    style = MaterialTheme.typography.bodySmall,
                    color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextSecondary,
                )
            }

            Surface(
                color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextSecondary.copy(alpha = 0.10f),
                shape = RoundedCornerShape(999.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Brush.horizontalGradient(listOf(ImportantPalette.mood.gradStart, ImportantPalette.mood.gradEnd)))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = partner.moodLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricTile(
                title = "心率",
                value = partner.hrBpm.toString(),
                unit = "bpm",
                palette = ImportantPalette.hr,
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                title = "睡眠",
                value = String.format("%.1f", partner.sleepHours),
                unit = "小时",
                palette = ImportantPalette.sleep,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        MetricTile(
            title = "心情指数",
            value = partner.moodScore.toString(),
            unit = "/100",
            palette = ImportantPalette.mood,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    unit: String,
    palette: ImportantSectionPalette,
    modifier: Modifier = Modifier,
) {
    GlassCard(modifier = modifier, padding = 12.dp) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
            color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextSecondary,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextPrimary,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = unit,
                    style = MaterialTheme.typography.bodyMedium,
                color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextSecondary,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextSecondary.copy(alpha = 0.10f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .height(6.dp)
                    .background(Brush.horizontalGradient(listOf(palette.gradStart, palette.gradEnd)))
            )
        }
    }
}

@Composable
private fun CareWordsCard(
    loading: Boolean,
    error: String?,
    content: String,
    onRefresh: () -> Unit,
) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "关心建议",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextPrimary,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "大模型为你生成可直接说出口的话",
                    style = MaterialTheme.typography.bodySmall,
                    color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Button(
                onClick = onRefresh,
                enabled = !loading,
                colors = ButtonDefaults.buttonColors(containerColor = com.yijunhao.emoapp.ui.theme.MorandiColors.CutePrimary),
                shape = RoundedCornerShape(999.dp),
            ) {
                Text(
                    text = if (loading) "生成中" else "刷新",
                    color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        error?.let {
            Surface(
                color = Color(0xFFFF5A6A).copy(alpha = 0.16f),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(
                    text = "错误：$it",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextPrimary,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (loading && content.isBlank()) {
            SkeletonLines(palette = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextSecondary)
        } else {
            Text(
                text = content.ifBlank { "" },
                style = MaterialTheme.typography.bodyMedium,
                color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextSecondary,
            )
        }
    }
}

@Composable
private fun SkeletonLines(palette: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(3) { idx ->
            val w = when (idx) {
                0 -> 1.0f
                1 -> 0.86f
                else -> 0.70f
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth(w)
                    .height(12.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.copy(alpha = 0.10f))
            )
        }
    }
}

private fun generateCareWords(partner: PartnerSimState): Result<String> {
    val baseUrl = LlmLocalConfig.BASE_URL.trim()
    val apiKey = LlmLocalConfig.API_KEY.trim()
    val model = LlmLocalConfig.MODEL.trim().ifBlank { "qwen3-max" }

    if (baseUrl.isBlank() || apiKey.isBlank()) {
        return Result.success(
            "你的女朋友心情有点低落，快去安慰她吧。\n" +
                "你可以这样说：\n" +
                "- 我在呢，想不想抱抱？\n" +
                "- 今天辛苦了，我们一起散步 10 分钟，好吗？"
        )
    }

    val client = DashScopeClient(apiKey = apiKey, baseUrl = baseUrl)

    val prompt = """
你是一个温柔、简洁的情感支持助手。用户已绑定伴侣，系统检测到伴侣心情低落。
请基于以下数据，生成：
1) 一句提醒（例如：你的女朋友心情低落，快去安慰她吧）
2) 5 句可以直接对她说的关心话（每句不超过 20 字，中文，真诚、自然、不油腻）
3) 3 个可以立刻做的小行动（例如：抱抱、倒杯热水、一起散步）

【伴侣状态（模拟）】
- 心情：${partner.moodLabel}（指数 ${partner.moodScore}/100）
- 心率：${partner.hrBpm} bpm
- 睡眠：${String.format("%.1f", partner.sleepHours)} 小时

限制：不要涉及医疗诊断，不要输出任何代码。
""".trimIndent()

    return client.chatOnce(
        model = model,
        messages = listOf(
            ChatMessage(role = "system", content = "你是情感支持助手。输出要温柔、简短、可执行。"),
            ChatMessage(role = "user", content = prompt),
        ),
        temperature = 0.7,
    )
}

private fun generateRelativeCareWords(relative: RelativeSimState): Result<String> {
    val baseUrl = LlmLocalConfig.BASE_URL.trim()
    val apiKey = LlmLocalConfig.API_KEY.trim()
    val model = LlmLocalConfig.MODEL.trim().ifBlank { "qwen3-max" }

    if (baseUrl.isBlank() || apiKey.isBlank()) {
        return Result.success(
            "检测到亲人可能压力较大，记得多关心哦。\n" +
                "建议通话问候：\n" +
                "- 妈/爸，最近身体怎么样？记得按时休息。\n" +
                "- 我看到你步数不错，但也要注意放松哦。"
        )
    }

    val client = DashScopeClient(apiKey = apiKey, baseUrl = baseUrl)

    val prompt = """
    你是一个贴心的家庭健康助手。用户已绑定亲人（如父母），系统检测到亲人健康数据。
    请基于以下数据，生成：
    1) 一句温馨提醒（例如：亲人最近心率稍快，提醒他注意休息）
    2) 3 句适合发微信或打电话说的问候语（温暖、孝顺、不强硬）
    3) 2 个健康小贴士（针对老年人或长辈）

    【亲人状态（模拟）】
    - 心率：${relative.hrBpm} bpm
    - 血氧：${relative.spo2}%
    - 步数：${relative.steps}

    限制：不要涉及医疗诊断，不要输出任何代码。
    """.trimIndent()

    return client.chatOnce(
        model = model,
        messages = listOf(
            ChatMessage(role = "system", content = "你是家庭健康助手。输出要温暖、体贴。"),
            ChatMessage(role = "user", content = prompt),
        ),
        temperature = 0.7,
    )
}

private data class ImportantSectionPalette(
    val base: Color,
    val bg: Color,
    val gradStart: Color,
    val gradEnd: Color,
)

private object ImportantPalette {
    val primary = Color(0xFF7D7AFF)

    val hr = ImportantSectionPalette(
        base = Color(0xFFFF375F),
        bg = Color(0x1AFF375F),
        gradStart = Color(0xFFFFB3C1),
        gradEnd = Color(0xFFFF375F),
    )

    val sleep = ImportantSectionPalette(
        base = Color(0xFF5AC8FA),
        bg = Color(0x1A5AC8FA),
        gradStart = Color(0xFFBEEBFF),
        gradEnd = Color(0xFF5AC8FA),
    )

    val mood = ImportantSectionPalette(
        base = Color(0xFF7D7AFF),
        bg = Color(0x1A7D7AFF),
        gradStart = Color(0xFFB8B7FF),
        gradEnd = Color(0xFF7D7AFF),
    )
}

@Composable
private fun AnimatedGifFromDrawable(
    resId: Int,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            android.widget.ImageView(context).apply {
                scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                val source = ImageDecoder.createSource(context.resources, resId)
                val drawable: Drawable = ImageDecoder.decodeDrawable(source)
                setImageDrawable(drawable)
                (drawable as? AnimatedImageDrawable)?.start()
            }
        },
        update = { view ->
            (view.drawable as? AnimatedImageDrawable)?.start()
        },
    )
}
