package com.yijunhao.emoapp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yijunhao.emoapp.ui.AppViewModel
import com.yijunhao.emoapp.ui.navigation.BottomNavBar
import com.yijunhao.emoapp.ui.navigation.BottomTab
import com.yijunhao.emoapp.ui.screens.ImportantScreen
import com.yijunhao.emoapp.ui.screens.MyScreen
import com.yijunhao.emoapp.ui.screens.NowScreen
import com.yijunhao.emoapp.ui.screens.RecommendScreen

@Composable
fun EmoAppRoot(
    vm: AppViewModel = viewModel(),
) {
    val state by vm.state.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    MaterialTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                BottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            },
        ) { innerPadding ->
            // 全局提醒弹窗（根据身份与压力+睡眠判断）
            state.alert?.let { alert ->
                AlertDialog(
                    onDismissRequest = { vm.dismissAlert() },
                    title = {
                        Text(
                            text = alert.title,
                            color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextPrimary,
                        )
                    },
                    text = {
                        Text(
                            text = alert.message,
                            color = com.yijunhao.emoapp.ui.theme.MorandiColors.CuteTextSecondary,
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { vm.dismissAlert() }) {
                            Text("知道了", color = com.yijunhao.emoapp.ui.theme.MorandiColors.CutePrimary)
                        }
                    },
                    containerColor = com.yijunhao.emoapp.ui.theme.FlatUiTokens.GlassCardStrong,
                )
            }

            NavHost(
                navController = navController,
                startDestination = BottomTab.NOW.route,
                modifier = Modifier
                    .fillMaxSize(),
            ) {
                composable(BottomTab.NOW.route) {
                    NowScreen(state = state, modifier = Modifier.padding(innerPadding))
                }
                composable(BottomTab.RECOMMEND.route) {
                    RecommendScreen(state = state, modifier = Modifier.padding(innerPadding), vm = vm)
                }
                composable(BottomTab.IMPORTANT.route) {
                    ImportantScreen(modifier = Modifier.padding(innerPadding), vm = vm)
                }
                composable(BottomTab.MY.route) {
                    MyScreen(modifier = Modifier.padding(innerPadding), vm = vm)
                }
            }
        }
    }
}
