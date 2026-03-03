package com.yijunhao.emowear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.wear.compose.material.TimeText
import com.yijunhao.emowear.presentation.OverviewScreen
import com.yijunhao.emowear.presentation.theme.CuteBackground
import com.yijunhao.emowear.presentation.theme.EmoWearTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EmoWearTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CuteBackground),
                    contentAlignment = Alignment.Center
                ) {
                    OverviewScreen()
                    TimeText()
                }
            }
        }
    }
}
