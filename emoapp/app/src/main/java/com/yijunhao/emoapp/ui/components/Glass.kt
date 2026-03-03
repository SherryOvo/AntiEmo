package com.yijunhao.emoapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yijunhao.emoapp.ui.theme.FlatUiTokens

@Composable
internal fun GlassCard(
    modifier: Modifier = Modifier,
    corner: Dp = FlatUiTokens.CardCorner,
    padding: Dp = 16.dp,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(corner),
        colors = CardDefaults.cardColors(containerColor = FlatUiTokens.GlassCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, FlatUiTokens.GlassBorderBrush),
    ) {
        Column(modifier = Modifier.padding(padding)) {
            content()
        }
    }
}






