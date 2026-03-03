package com.yijunhao.emowear.presentation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.NightlightRound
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.yijunhao.emowear.presentation.theme.CuteAccent
import com.yijunhao.emowear.presentation.theme.CutePrimary
import com.yijunhao.emowear.presentation.theme.CuteSecondary
import com.yijunhao.emowear.presentation.theme.CuteTextPrimary
import com.yijunhao.emowear.presentation.theme.CuteTextSecondary
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun OverviewScreen() {
    var progress by remember { mutableStateOf(0f) }
    var hrv by remember { mutableStateOf(0) }
    
    // Status Logic
    val statusText = if (progress > 0.8f) "状态爆炸" else "状态正常"
    val statusColor = if (progress > 0.8f) CutePrimary else CuteTextPrimary

    LaunchedEffect(Unit) {
        delay(300)
        progress = 0.72f // Simulated stress level
        hrv = 45 // Simulated HRV
    }
    
    // Clock
    var currentTime by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = LocalDateTime.now()
            delay(1000)
        }
    }
    val timeStr = currentTime.format(DateTimeFormatter.ofPattern("HH:mm"))
    val dateStr = currentTime.format(DateTimeFormatter.ofPattern("MM月dd日 E"))

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
        label = "Progress"
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Arc Gauge
        ArcGauge(
            progress = animatedProgress,
            modifier = Modifier.fillMaxSize()
        )

        // Main Layout
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize().padding(bottom = 20.dp) // Nudge up slightly to make room
        ) {
            // Top: Time & Date (Enlarged)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = timeStr,
                    style = MaterialTheme.typography.display2.copy(
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = CuteTextPrimary
                    )
                )
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.body2.copy(
                        fontSize = 12.sp,
                        color = CuteTextSecondary
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Center: Rabbit & Status
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RabbitIcon(modifier = Modifier.size(36.dp))
                
                Column {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.title3.copy(
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                    )
                    Text(
                        text = "HRV $hrv ms",
                        style = MaterialTheme.typography.caption2.copy(
                            fontWeight = FontWeight.Medium,
                            color = CuteTextSecondary
                        )
                    )
                }
            }
            
            // Removed bottom spacer to reduce height
        }

        // Bottom Complications
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 46.dp), // Moved up further to clear the screen edge and gauge
            contentAlignment = Alignment.BottomCenter
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp), // Reduced spacing to fit in the arc gap
                verticalAlignment = Alignment.CenterVertically
            ) {
                SmallMetric(Icons.Rounded.Favorite, "86", CutePrimary)
                SmallMetric(Icons.Rounded.NightlightRound, "7.2h", CuteAccent)
                SmallMetric(Icons.Rounded.BatteryStd, "88%", CuteSecondary)
            }
        }
    }
}

@Composable
private fun ArcGauge(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val trackColor = CuteTextSecondary.copy(alpha = 0.15f)
    val startAngle = 135f
    val sweepAngle = 270f
    
    val gradient = Brush.sweepGradient(
        0.0f to CuteAccent,
        0.5f to CuteSecondary,
        1.0f to CutePrimary,
        center = Offset.Unspecified
    )

    Canvas(modifier = modifier.padding(12.dp)) {
        val strokeWidth = 14.dp.toPx()
        val diameter = size.minDimension - strokeWidth
        val topLeft = Offset(
            (size.width - diameter) / 2,
            (size.height - diameter) / 2
        )
        val sizeArc = Size(diameter, diameter)

        // Track
        drawArc(
            color = trackColor,
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Progress
        drawArc(
            brush = gradient,
            startAngle = startAngle,
            sweepAngle = sweepAngle * progress,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
        
        // Dot Indicator
        val endAngleRad = Math.toRadians((startAngle + sweepAngle * progress).toDouble())
        val radius = diameter / 2
        val cx = size.width / 2
        val cy = size.height / 2
        val dotX = cx + radius * cos(endAngleRad).toFloat()
        val dotY = cy + radius * sin(endAngleRad).toFloat()
        
        drawCircle(
            color = Color.White,
            radius = strokeWidth * 0.4f,
            center = Offset(dotX, dotY)
        )
    }
}

@Composable
private fun RabbitIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
         Canvas(modifier = Modifier.fillMaxSize()) {
             // Left Ear
             drawOval(
                 color = CuteSecondary,
                 topLeft = Offset(size.width * 0.25f, 0f),
                 size = Size(size.width * 0.2f, size.height * 0.6f)
             )
             // Right Ear
             drawOval(
                 color = CuteSecondary,
                 topLeft = Offset(size.width * 0.55f, 0f),
                 size = Size(size.width * 0.2f, size.height * 0.6f)
             )
             // Head
             drawCircle(
                 color = Color.White,
                 radius = size.width * 0.45f,
                 center = Offset(size.width / 2, size.height * 0.65f)
             )
             // Eyes
             drawCircle(
                 color = CuteTextPrimary,
                 radius = 2.dp.toPx(),
                 center = Offset(size.width * 0.35f, size.height * 0.6f)
             )
             drawCircle(
                 color = CuteTextPrimary,
                 radius = 2.dp.toPx(),
                 center = Offset(size.width * 0.65f, size.height * 0.6f)
             )
         }
    }
}

@Composable
private fun SmallMetric(
    icon: ImageVector,
    value: String,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.5f))
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(10.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.caption2.copy(fontSize = 10.sp),
            fontWeight = FontWeight.Bold,
            color = CuteTextPrimary
        )
    }
}
