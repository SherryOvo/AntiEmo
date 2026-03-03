package com.yijunhao.emoapp.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.yijunhao.emoapp.ui.theme.FlatUiTokens

enum class BottomTab(val route: String, val label: String) {
    NOW("now", "现在"),
    RECOMMEND("recommend", "推荐"),
    IMPORTANT("important", "重要"),
    MY("my", "我的"),
}

@Composable
fun BottomNavBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
) {
    val containerShape = RoundedCornerShape(999.dp)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = containerShape,
        color = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = null,
    ) {
        Row(
            modifier = Modifier
                .height(56.dp)
                .clip(containerShape)
                .background(com.yijunhao.emoapp.ui.theme.AppBackgroundBrush)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
        TabItem(BottomTab.NOW, currentRoute, onNavigate)
        TabItem(BottomTab.RECOMMEND, currentRoute, onNavigate)
        TabItem(BottomTab.IMPORTANT, currentRoute, onNavigate)
        TabItem(BottomTab.MY, currentRoute, onNavigate)
        }
    }
}

@Composable
private fun RowScope.TabItem(
    tab: BottomTab,
    currentRoute: String?,
    onNavigate: (String) -> Unit,
) {
    val selected = currentRoute == tab.route

    val pillShape = RoundedCornerShape(999.dp)
    val selectedBg = com.yijunhao.emoapp.ui.theme.MorandiColors.CutePrimary
    val unselectedBg = Color.Transparent

    Surface(
        modifier = Modifier
            .weight(1f)
            .clip(pillShape)
            .background(if (selected) selectedBg else unselectedBg),
        color = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        onClick = { onNavigate(tab.route) },
        shape = pillShape,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = tab.label,
                color = if (selected) Color.White else com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextPrimary,
    )
}
    }
}
