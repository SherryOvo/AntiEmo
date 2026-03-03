package com.yijunhao.emoapp.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yijunhao.emoapp.ui.AppUiState
import com.yijunhao.emoapp.ui.AppViewModel
import com.yijunhao.emoapp.ui.components.GlassCard
import com.yijunhao.emoapp.ui.theme.AppBackgroundBrush

@Composable
fun RecommendScreen(
    state: AppUiState,
    modifier: Modifier = Modifier,
    vm: AppViewModel,
) {
    val rec by vm.recommendation.collectAsStateWithLifecycle()

    LaunchedEffect(rec.loading, rec.content, rec.error) {
        if (!rec.loading && rec.content.isBlank() && rec.error == null) {
            vm.generateRecommendation()
        }
    }

    val sections = rememberSections(rec.content)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackgroundBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp),
        ) {
            Header(
                loading = rec.loading,
                onGenerate = { vm.generateRecommendation() },
            )

            rec.error?.let { err ->
                Spacer(modifier = Modifier.height(12.dp))
                SoftAlert(text = err)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 减少文字密度：先给一个“今日概览”卡片
            GlassCard(padding = 14.dp) {
                Text(
                    text = "今日概览",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextPrimary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                val overviewText = "心率 ${String.format("%.0f", state.hrv.hrBpm)} bpm · 情绪 ${state.emotion.label} · 置信度 ${String.format("%.0f", state.emotion.confidence * 100)}%"
                Text(
                    text = overviewText.ifBlank { "正在汇总今日数据…" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 主要建议：保留大卡片
            RecommendationSectionCard(
                title = "放松指导",
                subtitle = "可直接朗读",
                palette = RecommendPalette.relax,
                content = sections.relax.ifBlank {
                    if (rec.content.isBlank() && !rec.loading) {
                        "正在为你生成专属建议…"
                    } else ""
                },
                loading = rec.loading,
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 次要建议：2x2 小卡片，内容限制行数
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                RecommendationCompactCard(
                    title = "睡眠",
                    palette = RecommendPalette.sleep,
                    content = sections.sleep,
                    loading = rec.loading,
                    modifier = Modifier.weight(1f),
                )

                RecommendationCompactCard(
                    title = "风险",
                    palette = RecommendPalette.risk,
                    content = sections.risk,
                    loading = rec.loading,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                RecommendationCompactCard(
                    title = "饮食",
                    palette = RecommendPalette.food,
                    content = sections.food,
                    loading = rec.loading,
                    modifier = Modifier.weight(1f),
                )

                RecommendationCompactCard(
                    title = "用药",
                    palette = RecommendPalette.meds,
                    content = sections.meds,
                    loading = rec.loading,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun Header(
    loading: Boolean,
    onGenerate: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "推荐",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextPrimary,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "由大模型基于你的生理数据生成",
                style = MaterialTheme.typography.bodyMedium,
                color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Button(
            onClick = onGenerate,
            enabled = !loading,
            colors = ButtonDefaults.buttonColors(containerColor = RecommendPalette.primary),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(if (loading) "生成中" else "刷新", color = Color.White)
        }
    }
}

@Composable
private fun RecommendationSectionCard(
    title: String,
    subtitle: String,
    palette: SectionPalette,
    content: String,
    loading: Boolean,
    modifier: Modifier = Modifier.fillMaxWidth(),
) {
    GlassCard(modifier = modifier, padding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextPrimary,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Surface(
                color = Color.White.copy(alpha = 0.10f),
                shape = RoundedCornerShape(999.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Brush.horizontalGradient(listOf(palette.gradStart, palette.gradEnd)))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "建议",
                        style = MaterialTheme.typography.labelLarge,
                        color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (loading && content.isBlank()) {
            SkeletonLines(palette = palette)
        } else {
            Text(
                text = content.ifBlank { "" },
                style = MaterialTheme.typography.bodyMedium,
                color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextSecondary,
                maxLines = 10,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun RecommendationCompactCard(
    title: String,
    palette: SectionPalette,
    content: String,
    loading: Boolean,
    modifier: Modifier = Modifier,
) {
    GlassCard(modifier = modifier, padding = 14.dp) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextPrimary,
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (loading && content.isBlank()) {
            SkeletonLines(palette = palette)
        } else {
            Text(
                text = content.ifBlank { "" },
                style = MaterialTheme.typography.bodyMedium,
                color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextSecondary,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SkeletonLines(palette: SectionPalette) {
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
                    .background(palette.base.copy(alpha = 0.10f))
            )
        }
    }
}

@Composable
private fun SoftAlert(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.10f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Text(
            text = "错误：$text",
            modifier = Modifier.padding(12.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
    }
}

private data class ParsedSections(
    val relax: String,
    val sleep: String,
    val risk: String,
    val food: String,
    val meds: String,
)

@Composable
private fun rememberSections(raw: String): ParsedSections {
    if (raw.isBlank()) return ParsedSections("", "", "", "", "")

    val relax = extractSection(raw, listOf("1)", "1.", "放松"))
    val sleep = extractSection(raw, listOf("2)", "2.", "睡眠"))
    val risk = extractSection(raw, listOf("3)", "3.", "风险", "心脏"))
    val food = extractSection(raw, listOf("4)", "4.", "营养", "饮食"))
    val meds = extractSection(raw, listOf("5)", "5.", "用药", "药物"))

    return if (relax.isBlank() && sleep.isBlank() && risk.isBlank() && food.isBlank() && meds.isBlank()) {
        ParsedSections(relax = raw.trim(), sleep = "", risk = "", food = "", meds = "")
    } else {
        ParsedSections(relax, sleep, risk, food, meds)
    }
}

private fun extractSection(text: String, starters: List<String>): String {
    val lower = text.lowercase()
    val startIndex = starters
        .map { lower.indexOf(it.lowercase()) }
        .filter { it >= 0 }
        .minOrNull() ?: return ""

    val after = text.substring(startIndex)
    val lowerAfter = after.lowercase()

    val nextMarkers = listOf("\n1)", "\n2)", "\n3)", "\n4)", "\n5)")
    val nextIdx = nextMarkers
        .map { lowerAfter.indexOf(it) }
        .filter { it > 0 }
        .minOrNull() ?: after.length

    return after.substring(0, nextIdx).trim()
}

private data class SectionPalette(
    val base: Color,
    val bg: Color,
    val gradStart: Color,
    val gradEnd: Color,
)

private object RecommendPalette {
    val primary = Color(0xFF7D7AFF)

    val relax = SectionPalette(
        base = Color(0xFF7D7AFF),
        bg = Color(0x1A7D7AFF),
        gradStart = Color(0xFFB8B7FF),
        gradEnd = Color(0xFF7D7AFF),
    )

    val sleep = SectionPalette(
        base = Color(0xFF5AC8FA),
        bg = Color(0x1A5AC8FA),
        gradStart = Color(0xFFBEEBFF),
        gradEnd = Color(0xFF5AC8FA),
    )

    val risk = SectionPalette(
        base = Color(0xFFFF9F0A),
        bg = Color(0x1AFF9F0A),
        gradStart = Color(0xFFFFE0B5),
        gradEnd = Color(0xFFFF9F0A),
    )

    val food = SectionPalette(
        base = Color(0xFF34C759),
        bg = Color(0x1A34C759),
        gradStart = Color(0xFFBDF6C9),
        gradEnd = Color(0xFF34C759),
    )

    val meds = SectionPalette(
        base = Color(0xFFFF375F),
        bg = Color(0x1AFF375F),
        gradStart = Color(0xFFFFB3C1),
        gradEnd = Color(0xFFFF375F),
    )
}
