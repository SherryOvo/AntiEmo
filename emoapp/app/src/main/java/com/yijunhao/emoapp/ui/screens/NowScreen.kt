package com.yijunhao.emoapp.ui.screens

import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.yijunhao.emoapp.R
import com.yijunhao.emoapp.ui.AppUiState
import com.yijunhao.emoapp.ui.components.GlassCard
import com.yijunhao.emoapp.ui.theme.AppBackgroundBrush
import com.yijunhao.emoapp.ui.theme.FlatUiTokens
import com.yijunhao.emoapp.ui.theme.MorandiColors
import kotlin.math.cos
import kotlin.math.sin

enum class TimeRange {
    DAY, WEEK, MONTH
}

@Composable
fun NowScreen(
    state: AppUiState,
    modifier: Modifier = Modifier,
) {
    var selectedTimeRange by remember { mutableStateOf(TimeRange.DAY) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackgroundBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            // 顶部标题和状态
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "现在",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MorandiColors.CuteTextPrimary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "今天很松弛",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MorandiColors.CuteTextSecondary,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.White.copy(alpha = 0.5f))
                    )
                    Text(
                        text = "运行中",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MorandiColors.CuteTextSecondary,
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            // 压力仪表盘（模拟实时数据占位）
            var simulatedStress by remember { mutableStateOf(72f) }
            LaunchedEffect(Unit) {
                var t = 0f
                while (true) {
                    kotlinx.coroutines.delay(33)
                    t += 0.033f
                    // 产生可预测波形：约 10~95 循环变化，方便观察指针是否跟随
                    val v = 52.5f + 42.5f * kotlin.math.sin(t)
                    simulatedStress = v
                }
            }
            StressDashboard(
                stress = simulatedStress.toInt().coerceIn(0, 100),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 动物GIF
            AnimalPlaceholder(modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(12.dp))

            // 时间选择器
            TimeRangeSelector(
                selected = selectedTimeRange,
                onSelected = { selectedTimeRange = it },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 全量展示（按你的要求：不再折叠“查看更多”）
            MetricsGrid(
                heartRate = state.hrv.hrBpm.toInt(),
                bloodOxygen = 93,
                steps = 9544,
                calories = 538,
                sleep = 7.2f,
                exercise = 64,
            )

            Spacer(modifier = Modifier.height(12.dp))

            MoodCard(
                emotion = state.emotion,
            )

            Spacer(modifier = Modifier.height(12.dp))

            HeartRateChart(
                heartRate = state.hrv.hrBpm.toInt(),
            )

            Spacer(modifier = Modifier.height(12.dp))

            CalorieChart()

            Spacer(modifier = Modifier.height(12.dp))

            SleepChart()

            Spacer(modifier = Modifier.height(12.dp))

            PeriodChart()

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StressDashboard(stress: Int, modifier: Modifier = Modifier) {
    val clamped = stress.coerceIn(0, 100)
    val adviceText = "压力偏高，建议休息呼吸"

    GlassCard(modifier = modifier) {
                    Column {
                        Text(
                text = "压力值",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                color = MorandiColors.CuteTextPrimary,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height)
                    val radius = size.width * 0.42f
                    val strokeWidth = 14.dp.toPx()

                    val startAngle = 180f
                    val sweepAngle = 180f

                    val arcTopLeft = Offset(center.x - radius, center.y - radius)
                    val arcSize = androidx.compose.ui.geometry.Size(radius * 2, radius * 2)

                    // 背景弧
                    drawArc(
                        color = Color.Black.copy(alpha = 0.08f),
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    val stressRatio = clamped / 100f
                    val stressSweep = sweepAngle * stressRatio

                    // 前景弧：分段渐变（颜色插值），保证“压力值=弧段长度=指针角度”严格对齐
                    val segments = 120
                    val filled = (segments * stressRatio).toInt().coerceIn(0, segments)
                    if (filled > 0) {
                        val segSweep = sweepAngle / segments

                        fun lerpColor(a: Color, b: Color, t: Float): Color {
                            val tt = t.coerceIn(0f, 1f)
                            return Color(
                                red = a.red + (b.red - a.red) * tt,
                                green = a.green + (b.green - a.green) * tt,
                                blue = a.blue + (b.blue - a.blue) * tt,
                                alpha = a.alpha + (b.alpha - a.alpha) * tt,
                            )
                        }

                        fun stressColor(t: Float): Color {
                            // 0..0.5 绿->黄，0.5..1 黄->红
                            return if (t <= 0.5f) {
                                lerpColor(Color(0xFF4CAF50), Color(0xFFFFEB3B), t / 0.5f)
                            } else {
                                lerpColor(Color(0xFFFFEB3B), Color(0xFFF44336), (t - 0.5f) / 0.5f)
                            }
                        }

                        for (i in 0 until filled) {
                            val t = i / (segments - 1f)
                            val color = stressColor(t)
                            drawArc(
                                color = color,
                                startAngle = startAngle + segSweep * i,
                                sweepAngle = segSweep,
                                useCenter = false,
                                topLeft = arcTopLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                            )
                        }
                    }

                    // 刻度（0, 20, 40, 60, 80, 100）
                    val tickCount = 5
                    val tickLen = 8.dp.toPx()
                    val tickStroke = 2.dp.toPx()
                    for (i in 0..tickCount) {
                        val t = i / tickCount.toFloat() // 0..1
                        val deg = startAngle + sweepAngle * t // 180 -> 360
                        val rad = Math.toRadians(deg.toDouble())
                        val sx = center.x + (radius - strokeWidth / 2) * cos(rad).toFloat()
                        val sy = center.y + (radius - strokeWidth / 2) * sin(rad).toFloat()
                        val ex = center.x + (radius - strokeWidth / 2 + tickLen) * cos(rad).toFloat()
                        val ey = center.y + (radius - strokeWidth / 2 + tickLen) * sin(rad).toFloat()
                        drawLine(
                            color = Color.Black.copy(alpha = 0.2f),
                            start = Offset(sx, sy),
                            end = Offset(ex, ey),
                            strokeWidth = tickStroke,
                            cap = StrokeCap.Round,
                        )
                    }

                    // 指针：半圆从左到右为 180° -> 360°，确保对准 stressRatio
                    val pointerDeg = startAngle + sweepAngle * stressRatio
                    val pointerRad = Math.toRadians(pointerDeg.toDouble())
                    val pointerLength = radius * 0.80f
                    val px = center.x + pointerLength * cos(pointerRad).toFloat()
                    val py = center.y + pointerLength * sin(pointerRad).toFloat()

                    drawLine(
                        color = MorandiColors.CuteTextPrimary,
                        start = center,
                        end = Offset(px, py),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    drawCircle(
                        color = MorandiColors.CuteTextPrimary,
                        radius = 5.dp.toPx(),
                        center = center
                    )

                    drawCircle(
                        color = MorandiColors.CuteTextPrimary,
                        radius = 4.dp.toPx(),
                        center = Offset(px, py)
                    )

                    // 中心数值（白色）
                    drawContext.canvas.nativeCanvas.apply {
                        val paint = android.graphics.Paint().apply {
                            color = android.graphics.Color.DKGRAY
                            textSize = 44.dp.toPx()
                            textAlign = android.graphics.Paint.Align.CENTER
                            isFakeBoldText = true
                        }
                        drawText(
                            clamped.toString(),
                            center.x,
                            center.y - 22.dp.toPx(),
                            paint
                        )

                        paint.textSize = 14.dp.toPx()
                        paint.isFakeBoldText = false
                        paint.color = android.graphics.Color.DKGRAY
                        paint.alpha = (0.55f * 255).toInt()
                        drawText(
                            "0-100",
                            center.x,
                            center.y + 6.dp.toPx(),
                            paint
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 底部建议：左对齐，贴近截图
            Text(
                text = adviceText,
                style = MaterialTheme.typography.bodyMedium,
                color = MorandiColors.CuteTextSecondary,
            )
        }
    }
}

@Composable
private fun AnimalPlaceholder(modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier, padding = 12.dp) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnimatedGifRaw(
                resId = R.raw.normal_state,
                        modifier = Modifier
                    .size(86.dp)
                    .clip(RoundedCornerShape(18.dp)),
            )
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "正常状态",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MorandiColors.CuteTextPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "今日建议: 保持节奏, 适当补水",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MorandiColors.CuteTextSecondary,
                )
            }
        }
    }
}

@Composable
private fun AnimatedGifRaw(resId: Int, modifier: Modifier = Modifier) {
    var decodeFailed by remember(resId) { mutableStateOf(false) }

    if (decodeFailed) {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black.copy(alpha = 0.05f))
        )
        return
    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            android.widget.ImageView(context).apply {
                scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                runCatching {
                    val source = ImageDecoder.createSource(context.resources, resId)
                    val drawable: Drawable = ImageDecoder.decodeDrawable(source)
                    setImageDrawable(drawable)
                    (drawable as? AnimatedImageDrawable)?.start()
                }.onFailure {
                    // 解码失败时兜底：避免整个页面渲染阶段崩溃导致空白
                    decodeFailed = true
                }
            }
        },
        update = { view ->
            runCatching {
                val d = view.drawable
                (d as? AnimatedImageDrawable)?.start()
            }.onFailure {
                decodeFailed = true
            }
        },
    )
}

@Composable
private fun TimeRangeSelector(
    selected: TimeRange,
    onSelected: (TimeRange) -> Unit,
    modifier: Modifier = Modifier,
) {
    // 白色分段控件外框
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(FlatUiTokens.ControlCorner))
            .background(Color.White.copy(alpha = 0.92f))
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        TimeRangeTab(
            label = "日",
            isSelected = selected == TimeRange.DAY,
            onClick = { onSelected(TimeRange.DAY) },
            modifier = Modifier.weight(1f)
        )
        TimeRangeTab(
            label = "周",
            isSelected = selected == TimeRange.WEEK,
            onClick = { onSelected(TimeRange.WEEK) },
            modifier = Modifier.weight(1f)
        )
        TimeRangeTab(
            label = "月",
            isSelected = selected == TimeRange.MONTH,
            onClick = { onSelected(TimeRange.MONTH) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TimeRangeTab(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (isSelected) Color(0xFF2F1A6E).copy(alpha = 0.12f) else Color.Transparent
    val textColor = if (isSelected) Color(0xFF2F1A6E) else Color.Black.copy(alpha = 0.78f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(FlatUiTokens.ControlCorner))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = textColor,
        )
    }
}

@Composable
private fun MetricsGrid(
    heartRate: Int,
    bloodOxygen: Int,
    steps: Int,
    calories: Int,
    sleep: Float,
    exercise: Int,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard(
                title = "心率",
                value = heartRate.toString(),
                unit = "bpm",
                progress = heartRate / 120f,
                progressColor = Color(0xFFFF5722),
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                title = "血氧",
                value = bloodOxygen.toString(),
                unit = "%",
                progress = bloodOxygen / 100f,
                progressColor = Color(0xFF4CAF50),
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard(
                title = "步数",
                value = String.format("%,d", steps),
                unit = "步",
                progress = (steps / 10000f).coerceAtMost(1f),
                progressColor = Color(0xFF2196F3),
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                title = "卡路里",
                value = calories.toString(),
                unit = "kcal",
                progress = (calories / 2000f).coerceAtMost(1f),
                progressColor = Color(0xFFFFC107),
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard(
                title = "睡眠",
                value = String.format("%.1f", sleep),
                unit = "小时",
                progress = (sleep / 8f).coerceAtMost(1f),
                progressColor = Color(0xFF4CAF50),
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                title = "锻炼",
                value = exercise.toString(),
                unit = "分钟",
                progress = (exercise / 120f).coerceAtMost(1f),
                progressColor = Color(0xFF2196F3),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    unit: String,
    progress: Float,
    progressColor: Color,
    modifier: Modifier = Modifier,
) {
    GlassCard(modifier = modifier, padding = 12.dp) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MorandiColors.CuteTextSecondary,
                )
                // 右上角圆形图标（圆形轮廓）
                Box(
                    modifier = Modifier
                        .size(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.4f),
                            radius = size.minDimension / 2f - 2.dp.toPx(),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MorandiColors.CuteTextPrimary,
                )
                Spacer(modifier = Modifier.size(4.dp))
                Text(
                    text = unit,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MorandiColors.CuteTextSecondary,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            // 进度条
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.Black.copy(alpha = 0.05f))
    ) {
        Box(
            modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(2.dp))
                        .background(progressColor)
                )
            }
        }
    }
}

@Composable
private fun MoodCard(
    emotion: com.yijunhao.emoapp.core.emotion.EmotionState,
) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "用户状态",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MorandiColors.CuteTextPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = emotion.label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.88f),
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "置信度 ${(emotion.confidence * 100).toInt()}% · 平静",
                    style = MaterialTheme.typography.bodySmall,
                    color = MorandiColors.CuteTextSecondary.copy(alpha = 0.7f),
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFF7B6AE0).copy(alpha = 0.3f))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(
                    text = "需要关注",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MorandiColors.CuteTextPrimary,
                )
            }
        }
    }
}

@Composable
private fun HeartRateChart(
    heartRate: Int,
) {
    val data = remember {
        // 模拟最近2分钟的心率数据
        (0..120).map { i ->
            val base = 85f
            val variation = sin(i / 10f) * 8f + cos(i / 7f) * 5f
            base + variation
        }
    }
    
    GlassCard {
        Column {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                        text = "心率变化",
                        style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                        color = MorandiColors.CuteTextPrimary,
            )
                    Spacer(modifier = Modifier.height(4.dp))
            Text(
                        text = "最近2分钟 (模拟)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MorandiColors.CuteTextSecondary.copy(alpha = 0.7f),
                    )
                }
                // 显示心率范围
                val minHr = data.minOrNull()?.toInt() ?: heartRate
                val maxHr = data.maxOrNull()?.toInt() ?: heartRate
            Box(
                modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFF7B6AE0).copy(alpha = 0.3f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
            Text(
                        text = "$minHr-$maxHr 次/分钟",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MorandiColors.CuteTextPrimary,
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val leftPad = 68f
                    val rightPad = 16f
                    val topPad = 16f
                    val bottomPad = 34f
                    val chartWidth = size.width - leftPad - rightPad
                    val chartHeight = size.height - topPad - bottomPad
                    val chartLeft = leftPad
                    val chartTop = topPad
                    val chartBottom = chartTop + chartHeight
                    
                    // 计算数据范围
                    val minValue = data.minOrNull() ?: 0f
                    val maxValue = data.maxOrNull() ?: 100f
                    val valueRange = (maxValue - minValue).let { if (it <= 0f) 1f else it }
                    
                    // 绘制Y轴标签（减少数量避免重叠）
                    val yAxisLabels = listOf(
                        maxValue.toInt(),
                        minValue.toInt()
                    )
                    
                    drawContext.canvas.nativeCanvas.apply {
                        val paint = android.graphics.Paint().apply {
                            color = android.graphics.Color.DKGRAY
                            textSize = 12.dp.toPx()
                            textAlign = android.graphics.Paint.Align.RIGHT
                        }
                        yAxisLabels.forEach { label ->
                            val y = chartBottom - ((label - minValue) / valueRange) * chartHeight
                            drawText(
                                label.toString(),
                                chartLeft - 8f,
                                y + 4f,
                                paint
                            )
                        }
                    }
                    
                    // 绘制X轴标签
                    val xAxisLabels = listOf("-120s", "-60s", "现在")
                    val xAxisPositions = listOf(0f, chartWidth / 2f, chartWidth)
                    
                    drawContext.canvas.nativeCanvas.apply {
                        val paint = android.graphics.Paint().apply {
                            color = android.graphics.Color.DKGRAY
                            textSize = 12.dp.toPx()
                            textAlign = android.graphics.Paint.Align.CENTER
                        }
                        xAxisLabels.forEachIndexed { index, label ->
                            val x = chartLeft + xAxisPositions[index]
                            drawText(
                                label,
                                x,
                                chartBottom + 20f,
                                paint
                            )
                        }
                    }
                    
                    // 绘制网格线
                    yAxisLabels.forEach { label ->
                        val y = chartBottom - ((label - minValue) / valueRange) * chartHeight
            drawLine(
                            color = Color.Black.copy(alpha = 0.05f),
                            start = Offset(chartLeft, y),
                            end = Offset(chartLeft + chartWidth, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))
                        )
                    }
                    
                    // 绘制折线
                    val pointSpacing = chartWidth / (data.size - 1)
                    val path = androidx.compose.ui.graphics.Path().apply {
                        data.forEachIndexed { index, value ->
                            val x = chartLeft + index * pointSpacing
                            val y = chartBottom - ((value - minValue) / valueRange) * chartHeight
                            if (index == 0) {
                                moveTo(x, y)
                            } else {
                                lineTo(x, y)
                            }
                        }
                    }
                    
                    drawPath(
                        path = path,
                        color = Color(0xFFFF6B9D),
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                    
                    // 绘制数据点
                    data.forEachIndexed { index, value ->
                        val x = chartLeft + index * pointSpacing
                        val y = chartBottom - ((value - minValue) / valueRange) * chartHeight
                        drawCircle(
                            color = Color(0xFFFF6B9D),
                            radius = 3.dp.toPx(),
                            center = Offset(x, y)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalorieChart() {
    val data = remember {
        // 模拟一天24小时的卡路里数据
        listOf(0, 0, 0, 0, 5, 8, 12, 15, 18, 22, 25, 28, 30, 28, 25, 22, 20, 18, 15, 12, 8, 5, 2, 0)
    }
    
    GlassCard {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "卡路里 (日)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MorandiColors.CuteTextPrimary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${data.sum()} kcal",
                        style = MaterialTheme.typography.bodySmall,
                        color = MorandiColors.CuteTextSecondary.copy(alpha = 0.7f),
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val leftPad = 68f
                    val rightPad = 16f
                    val topPad = 16f
                    val bottomPad = 34f
                    val chartWidth = size.width - leftPad - rightPad
                    val chartHeight = size.height - topPad - bottomPad
                    val chartLeft = leftPad
                    val chartTop = topPad
                    val chartBottom = chartTop + chartHeight
                    
                    val maxValue = (data.maxOrNull()?.toFloat() ?: 30f).let { if (it <= 0f) 1f else it }
                    
                    // 绘制Y轴标签
                    val yAxisLabels = listOf(maxValue.toInt(), 0)
                    
                    drawContext.canvas.nativeCanvas.apply {
                        val paint = android.graphics.Paint().apply {
                            color = android.graphics.Color.DKGRAY
                            textSize = 12.dp.toPx()
                            textAlign = android.graphics.Paint.Align.RIGHT
                        }
                        yAxisLabels.forEach { label ->
                            val y = chartBottom - ((label.toFloat() / maxValue) * chartHeight)
                            drawText(
                                label.toString(),
                                chartLeft - 8f,
                                y + 4f,
                                paint
                            )
                        }
                    }
                    
                    // 绘制X轴标签
                    val xAxisLabels = listOf("000", "06", "12", "18", "23")
                    val xAxisIndices = listOf(0, 6, 12, 18, 23)
                    val barWidth = chartWidth / data.size
                    
                    drawContext.canvas.nativeCanvas.apply {
                        val paint = android.graphics.Paint().apply {
                            color = android.graphics.Color.DKGRAY
                            textSize = 12.dp.toPx()
                            textAlign = android.graphics.Paint.Align.CENTER
                        }
                        xAxisLabels.forEachIndexed { index, label ->
                            val x = chartLeft + xAxisIndices[index] * barWidth
                            drawText(
                                label,
                                x,
                                chartBottom + 20f,
                                paint
                            )
                        }
                    }
                    
                    // 绘制柱状图
                    val barSpacing = 2.dp.toPx()
                    data.forEachIndexed { index, value ->
                        val barHeight = (value.toFloat() / maxValue) * chartHeight
                        val x = chartLeft + index * barWidth
                        val barActualWidth = barWidth - barSpacing
                        
                        drawRect(
                            color = Color(0xFFFFC107),
                            topLeft = Offset(x, chartBottom - barHeight),
                            size = androidx.compose.ui.geometry.Size(barActualWidth, barHeight)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SleepChart() {
    // 堆叠柱状图数据：每个时间段包含深睡、浅睡、快速眼动（单位：分钟）
    val sleepData = remember {
        listOf(
            Triple(30, 20, 10), // 00:00 - 深睡30min, 浅睡20min, REM10min
            Triple(40, 15, 5),
            Triple(35, 20, 5),
            Triple(30, 25, 5),
            Triple(20, 10, 0),
            Triple(0, 0, 0),
            Triple(0, 0, 0),
            Triple(0, 0, 0),
            Triple(0, 0, 0),
            Triple(0, 0, 0),
            Triple(0, 0, 0),
            Triple(0, 0, 0),
            Triple(0, 0, 0),
            Triple(0, 0, 0),
            Triple(0, 0, 0),
            Triple(0, 0, 0),
            Triple(0, 0, 0),
            Triple(0, 0, 0),
            Triple(0, 0, 0),
            Triple(0, 0, 0),
            Triple(0, 0, 0),
            Triple(0, 0, 0),
            Triple(15, 10, 5),
            Triple(25, 20, 15),
        )
    }
    
    val totalSleep = sleepData.sumOf { it.first + it.second + it.third }
    val totalHours = totalSleep / 60
    val totalMinutes = totalSleep % 60
    
    GlassCard {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "睡眠 (日)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MorandiColors.CuteTextPrimary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${totalHours}小时 ${totalMinutes}分钟",
                        style = MaterialTheme.typography.bodySmall,
                        color = MorandiColors.CuteTextSecondary.copy(alpha = 0.7f),
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val leftPad = 68f
                    val rightPad = 16f
                    val topPad = 16f
                    val bottomPad = 34f
                    val chartWidth = size.width - leftPad - rightPad
                    val chartHeight = size.height - topPad - bottomPad
                    val chartLeft = leftPad
                    val chartTop = topPad
                    val chartBottom = chartTop + chartHeight
                    
                    // 计算最大睡眠时长（分钟）
                    val maxSleepMinutes = (sleepData.maxOfOrNull { it.first + it.second + it.third }?.toFloat() ?: 60f).let { if (it <= 0f) 1f else it }
                    
                    // 绘制Y轴标签（转换为小时和分钟）
                    val maxHours = (maxSleepMinutes / 60f).toInt()
                    val maxMins = (maxSleepMinutes % 60f).toInt()
                    val yAxisMaxLabel = if (maxHours > 0) "${maxHours}h${maxMins}min" else "${maxMins}min"
                    
                    drawContext.canvas.nativeCanvas.apply {
                        val paint = android.graphics.Paint().apply {
                            color = android.graphics.Color.DKGRAY
                            textSize = 12.dp.toPx()
                            textAlign = android.graphics.Paint.Align.RIGHT
                        }
                        // 最大值
                        drawText(
                            yAxisMaxLabel,
                            chartLeft - 8f,
                            chartTop + 4f,
                            paint
                        )
                        // 0值
                        drawText(
                            "0min",
                            chartLeft - 8f,
                            chartBottom + 4f,
                            paint
                        )
                    }
                    
                    // 绘制X轴标签
                    val xAxisLabels = listOf("00:00", "06:00", "12:00", "18:00")
                    val xAxisIndices = listOf(0, 6, 12, 18)
                    val barWidth = chartWidth / sleepData.size
                    
                    drawContext.canvas.nativeCanvas.apply {
                        val paint = android.graphics.Paint().apply {
                            color = android.graphics.Color.DKGRAY
                            textSize = 12.dp.toPx()
                            textAlign = android.graphics.Paint.Align.CENTER
                        }
                        xAxisLabels.forEachIndexed { index, label ->
                            val x = chartLeft + xAxisIndices[index] * barWidth
                            drawText(
                                label,
                                x,
                                chartBottom + 20f,
                                paint
                            )
                        }
                    }
                    
                    // 绘制堆叠柱状图
                    val barSpacing = 2.dp.toPx()
                    sleepData.forEachIndexed { index, (deep, light, rem) ->
                        val x = chartLeft + index * barWidth
                        val barActualWidth = barWidth - barSpacing
                        
                        var currentY = chartBottom
                        
                        // 深睡（蓝色）
                        val deepHeight = (deep / maxSleepMinutes) * chartHeight
                        drawRect(
                            color = Color(0xFF1976D2),
                            topLeft = Offset(x, currentY - deepHeight),
                            size = androidx.compose.ui.geometry.Size(barActualWidth, deepHeight)
                        )
                        currentY -= deepHeight
                        
                        // 浅睡（浅蓝色）
                        val lightHeight = (light / maxSleepMinutes) * chartHeight
                        drawRect(
                            color = Color(0xFF42A5F5),
                            topLeft = Offset(x, currentY - lightHeight),
                            size = androidx.compose.ui.geometry.Size(barActualWidth, lightHeight)
                        )
                        currentY -= lightHeight
                        
                        // 快速眼动（紫色）
                        val remHeight = (rem / maxSleepMinutes) * chartHeight
                        drawRect(
                            color = Color(0xFF9C27B0),
                            topLeft = Offset(x, currentY - remHeight),
                            size = androidx.compose.ui.geometry.Size(barActualWidth, remHeight)
                        )
                    }
                }
            }
            
            // 图例
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SleepLegendItem("深睡", Color(0xFF1976D2))
                Spacer(modifier = Modifier.width(16.dp))
                SleepLegendItem("浅睡", Color(0xFF42A5F5))
                Spacer(modifier = Modifier.width(16.dp))
                SleepLegendItem("快速眼动", Color(0xFF9C27B0))
            }
        }
    }
}

@Composable
private fun SleepLegendItem(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MorandiColors.CuteTextSecondary,
        )
    }
}

@Composable
private fun PeriodChart() {
    // 仅选择经期开始日期（默认 5 天）+ 可翻月日历
    val periodLengthDays = 5
    val cycleLengthDays = 28

    // 默认经期开始：本月 1 号（可点击日期选择）
    val today = remember { java.time.LocalDate.now() }
    var periodStart by remember { mutableStateOf(today.withDayOfMonth(1)) }

    // 日历当前显示月份（可切换）
    var monthCursor by remember { mutableStateOf(today.withDayOfMonth(1)) }

    val periodRange = remember(periodStart) {
        (0 until periodLengthDays).map { periodStart.plusDays(it.toLong()) }.toSet()
    }

    // 预测经期：下次经期开始=periodStart+28天，预测期取其前3天
    val nextPeriodStart = remember(periodStart) { periodStart.plusDays(cycleLengthDays.toLong()) }
    val predictedRange = remember(nextPeriodStart) {
        (-3L..-1L).map { nextPeriodStart.plusDays(it) }.toSet() + setOf(nextPeriodStart)
    }

    // 排卵期：周期第 14 天左右（±2 天）
    val ovulationCenter = remember(periodStart) { periodStart.plusDays(13) } // 第14天（从0开始）
    val ovulationRange = remember(ovulationCenter) {
        (-2L..2L).map { ovulationCenter.plusDays(it) }.toSet()
    }

    val yearMonth = java.time.YearMonth.from(monthCursor)
    val firstDayOfMonth = yearMonth.atDay(1)

    // 以周一为一周开始，补齐前置空格
    val firstWeekday = firstDayOfMonth.dayOfWeek.value // 1..7
    val leadingBlanks = (firstWeekday - 1).coerceIn(0, 6)
    val daysInMonth = yearMonth.lengthOfMonth()

    GlassCard {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "生理周期",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MorandiColors.CuteTextPrimary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "经期开始：${periodStart.monthValue}月${periodStart.dayOfMonth}日（点击日历可修改）",
                        style = MaterialTheme.typography.bodySmall,
                        color = MorandiColors.CuteTextSecondary,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "<",
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { monthCursor = monthCursor.minusMonths(1) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        color = MorandiColors.CuteTextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "${yearMonth.year}年${yearMonth.monthValue}月",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MorandiColors.CuteTextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = ">",
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { monthCursor = monthCursor.plusMonths(1) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        color = MorandiColors.CuteTextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 日历星期标题
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("一", "二", "三", "四", "五", "六", "日").forEach { w ->
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text(
                            text = w,
                            style = MaterialTheme.typography.bodySmall,
                            color = MorandiColors.CuteTextSecondary,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 月历格子
            val totalCells = leadingBlanks + daysInMonth
            val rows = ((totalCells + 6) / 7)

            for (r in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (c in 0 until 7) {
                        val cellIndex = r * 7 + c
                        val dayNum = cellIndex - leadingBlanks + 1

                        if (dayNum in 1..daysInMonth) {
                            val date = yearMonth.atDay(dayNum)

                            val (bg, tagText, isToday) = when {
                                periodRange.contains(date) -> Triple(Color(0xFFE91E63).copy(alpha = 0.40f), "经", date == today)
                                ovulationRange.contains(date) -> Triple(Color(0xFFFF9F0A).copy(alpha = 0.35f), "卵", date == today)
                                predictedRange.contains(date) -> Triple(Color(0xFFFF6B9D).copy(alpha = 0.25f), "预", date == today)
                                else -> Triple(Color.Black.copy(alpha = 0.05f), "", date == today)
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bg)
                                    .clickable {
                                        // 仅选择经期开始日期
                                        periodStart = date
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = dayNum.toString(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MorandiColors.CuteTextPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    if (tagText.isNotBlank()) {
                                        Text(
                                            text = tagText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MorandiColors.CuteTextPrimary,
                                        )
                                    }
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 图例
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PeriodLegendItem("经期", Color(0xFFE91E63))
                Spacer(modifier = Modifier.width(12.dp))
                PeriodLegendItem("排卵期", Color(0xFFFF9F0A))
                Spacer(modifier = Modifier.width(12.dp))
                PeriodLegendItem("预测经期", Color(0xFFFF6B9D))
            }
        }
    }
}

@Composable
private fun MoreSection(
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit,
) {
    GlassCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggle() },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (expanded) "收起更多" else "查看更多",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MorandiColors.CuteTextPrimary,
            )
            Text(
                text = if (expanded) "-" else "+",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MorandiColors.CuteTextSecondary,
            )
        }
        if (expanded) {
            content()
        }
    }
}

@Composable
private fun PeriodLegendItem(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MorandiColors.CuteTextSecondary,
        )
    }
}
