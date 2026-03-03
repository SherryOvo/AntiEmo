package com.yijunhao.emoapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yijunhao.emoapp.R
import com.yijunhao.emoapp.ui.AppUiState
import com.yijunhao.emoapp.ui.AppViewModel
import com.yijunhao.emoapp.ui.Gender
import com.yijunhao.emoapp.ui.Relationship
import com.yijunhao.emoapp.ui.ViewerRole
import com.yijunhao.emoapp.ui.components.GlassCard
import com.yijunhao.emoapp.ui.theme.AppBackgroundBrush
import com.yijunhao.emoapp.ui.theme.FlatUiTokens
import com.yijunhao.emoapp.ui.theme.MorandiColors

@Composable
fun MyScreen(
    modifier: Modifier = Modifier,
    vm: AppViewModel = viewModel(),
) {
    val state by vm.state.collectAsStateWithLifecycle()

    var bindCode by remember { mutableStateOf("") }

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
            Text(
                text = "我的",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                color = MorandiColors.CuteTextPrimary,
            )
            Spacer(modifier = Modifier.height(12.dp))

            ProfileCard(
                state = state,
                onPhoneChange = { vm.setUserPhone(it) },
                onGenderChange = { vm.setUserGender(it) },
                onBirthdayChange = { vm.setUserBirthday(it) },
                onLoginToggle = {
                    if (state.userProfile.loggedIn) vm.logout() else vm.login()
                },
            )

            Spacer(modifier = Modifier.height(12.dp))

            GlassCard {
                Text(
                    text = "身份与绑定",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MorandiColors.CuteTextPrimary,
                )
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "你正在查看：",
                    style = MaterialTheme.typography.bodySmall,
                    color = MorandiColors.CuteTextSecondary,
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ViewerRoleChip(
                        text = "伴侣",
                        selected = state.bindingState.viewerRole == ViewerRole.PARTNER,
                        onClick = { vm.setViewerRole(ViewerRole.PARTNER) },
                        enabled = state.bindingState.relationship == Relationship.PARTNER,
                        modifier = Modifier.weight(1f),
                    )
                    ViewerRoleChip(
                        text = "亲人",
                        selected = state.bindingState.viewerRole == ViewerRole.RELATIVE,
                        onClick = { vm.setViewerRole(ViewerRole.RELATIVE) },
                        enabled = state.bindingState.relationship == Relationship.RELATIVE,
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = bindCode,
                    onValueChange = { bindCode = it },
                    label = {
                        Text(
                            text = "输入绑定码",
                            color = MorandiColors.CuteTextSecondary,
                        )
                    },
                    placeholder = {
                        Text(
                            text = "请输入绑定码",
                            color = MorandiColors.CuteTextSecondary.copy(alpha = 0.5f),
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    shape = RoundedCornerShape(FlatUiTokens.ControlCorner),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MorandiColors.CuteTextPrimary,
                        unfocusedTextColor = MorandiColors.CuteTextPrimary,
                        focusedBorderColor = MorandiColors.CuteTextSecondary,
                        unfocusedBorderColor = MorandiColors.CuteTextSecondary.copy(alpha = 0.5f),
                        cursorColor = MorandiColors.CutePrimary,
                        focusedLabelColor = MorandiColors.CuteTextSecondary,
                        unfocusedLabelColor = MorandiColors.CuteTextSecondary.copy(alpha = 0.5f),
                    ),
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = {
                            vm.bindRelationship("测试123")
                            bindCode = ""
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(FlatUiTokens.ControlCorner),
                    ) {
                        Text("绑定伴侣", color = Color.White)
                    }

                    Button(
                        onClick = {
                            vm.bindRelationship("测试456")
                            bindCode = ""
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(FlatUiTokens.ControlCorner),
                    ) {
                        Text("绑定亲人", color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "提示：输入 测试123 绑定伴侣，输入 测试456 绑定亲人",
                    style = MaterialTheme.typography.bodySmall,
                    color = MorandiColors.CuteTextSecondary,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (state.showBindingSuccessDialog) {
        AlertDialog(
            onDismissRequest = { vm.dismissBindingSuccessDialog() },
            title = {
                Text(
                    text = "绑定成功！",
                    color = MorandiColors.CuteTextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
            },
            text = {
                Text(
                    text = when (state.bindingState.relationship) {
                        Relationship.PARTNER -> "已成功绑定伴侣"
                        Relationship.RELATIVE -> "已成功绑定亲人"
                        null -> "绑定成功"
                    },
                    color = MorandiColors.CuteTextSecondary,
                )
            },
            confirmButton = {
                TextButton(onClick = { vm.dismissBindingSuccessDialog() }) {
                    Text("确定", color = Color.White)
                }
            },
            containerColor = FlatUiTokens.GlassCardStrong,
        )
    }
}

@Composable
private fun ProfileCard(
    state: AppUiState,
    onPhoneChange: (String) -> Unit,
    onGenderChange: (Gender) -> Unit,
    onBirthdayChange: (String) -> Unit,
    onLoginToggle: () -> Unit,
) {
    // Local state for login inputs
    var loginPhone by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }

    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.cover),
                    contentDescription = "Avatar",
                    modifier = Modifier.size(60.dp)
                )
            }

            Column {
                Text(
                    text = if (state.userProfile.loggedIn) "已登录" else "欢迎来到 EmoApp",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MorandiColors.CuteTextPrimary
                )
                Text(
                    text = if (state.userProfile.loggedIn) state.userProfile.phone.ifBlank { "手机号未设置" } else "请输入账号密码登录",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MorandiColors.CuteTextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (!state.userProfile.loggedIn) {
            // LOGIN FORM
            OutlinedTextField(
                value = loginPhone,
                onValueChange = { loginPhone = it },
                label = { Text("手机号", color = MorandiColors.CuteTextSecondary) },
                placeholder = { Text("请输入手机号", color = MorandiColors.CuteTextSecondary.copy(alpha = 0.5f)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(FlatUiTokens.ControlCorner),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = MorandiColors.CuteTextPrimary,
                    unfocusedTextColor = MorandiColors.CuteTextPrimary,
                    focusedBorderColor = MorandiColors.CuteTextSecondary,
                    unfocusedBorderColor = MorandiColors.CuteTextSecondary.copy(alpha = 0.5f),
                    cursorColor = MorandiColors.CutePrimary,
                    focusedLabelColor = MorandiColors.CuteTextSecondary,
                    unfocusedLabelColor = MorandiColors.CuteTextSecondary.copy(alpha = 0.5f),
                ),
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = loginPassword,
                onValueChange = { loginPassword = it },
                label = { Text("密码", color = MorandiColors.CuteTextSecondary) },
                placeholder = { Text("请输入密码", color = MorandiColors.CuteTextSecondary.copy(alpha = 0.5f)) },
                singleLine = true,
                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape = RoundedCornerShape(FlatUiTokens.ControlCorner),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = MorandiColors.CuteTextPrimary,
                    unfocusedTextColor = MorandiColors.CuteTextPrimary,
                    focusedBorderColor = MorandiColors.CuteTextSecondary,
                    unfocusedBorderColor = MorandiColors.CuteTextSecondary.copy(alpha = 0.5f),
                    cursorColor = MorandiColors.CutePrimary,
                    focusedLabelColor = MorandiColors.CuteTextSecondary,
                    unfocusedLabelColor = MorandiColors.CuteTextSecondary.copy(alpha = 0.5f),
                ),
            )
        } else {
            // PROFILE EDIT FORM
            val phoneValue = state.userProfile.phone
            OutlinedTextField(
                value = phoneValue,
                onValueChange = {
                    val filtered = it.filter { ch -> ch.isDigit() }.take(11)
                    onPhoneChange(filtered)
                },
                label = { Text("手机号", color = MorandiColors.CuteTextSecondary) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(FlatUiTokens.ControlCorner),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = MorandiColors.CuteTextPrimary,
                    unfocusedTextColor = MorandiColors.CuteTextPrimary,
                    focusedBorderColor = MorandiColors.CuteTextSecondary,
                    unfocusedBorderColor = MorandiColors.CuteTextSecondary.copy(alpha = 0.5f),
                    cursorColor = MorandiColors.CutePrimary,
                    focusedLabelColor = MorandiColors.CuteTextSecondary,
                    unfocusedLabelColor = MorandiColors.CuteTextSecondary.copy(alpha = 0.5f),
                ),
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Birthday
            val ctx = androidx.compose.ui.platform.LocalContext.current
            val today = java.time.LocalDate.now()
            val initial = runCatching { java.time.LocalDate.parse(state.userProfile.birthday) }.getOrNull() ?: today
            val dp = DatePickerDialog(
                ctx,
                { _, y, m, d ->
                    val v = java.time.LocalDate.of(y, m + 1, d).toString()
                    onBirthdayChange(v)
                },
                initial.year,
                initial.monthValue - 1,
                initial.dayOfMonth,
            )

            OutlinedTextField(
                value = state.userProfile.birthday,
                onValueChange = {},
                readOnly = true,
                label = { Text("生日", color = MorandiColors.CuteTextSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(FlatUiTokens.ControlCorner),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { dp.show() },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = MorandiColors.CuteTextPrimary,
                    unfocusedTextColor = MorandiColors.CuteTextPrimary,
                    focusedBorderColor = MorandiColors.CuteTextSecondary,
                    unfocusedBorderColor = MorandiColors.CuteTextSecondary.copy(alpha = 0.5f),
                    cursorColor = MorandiColors.CutePrimary,
                    focusedLabelColor = MorandiColors.CuteTextSecondary,
                    unfocusedLabelColor = MorandiColors.CuteTextSecondary.copy(alpha = 0.5f),
                    disabledTextColor = MorandiColors.CuteTextSecondary.copy(alpha = 0.5f),
                    disabledBorderColor = MorandiColors.CuteTextSecondary.copy(alpha = 0.2f),
                    disabledLabelColor = MorandiColors.CuteTextSecondary.copy(alpha = 0.5f),
                ),
                trailingIcon = {
                    IconButton(onClick = { dp.show() }) {
                        Icon(
                            painter = painterResource(id = android.R.drawable.ic_menu_my_calendar),
                            contentDescription = null,
                            tint = MorandiColors.CuteTextSecondary,
                        )
                    }
                }
            )
            
            Spacer(modifier = Modifier.height(10.dp))

            // Gender
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GenderChip("女", state.userProfile.gender == Gender.FEMALE, { onGenderChange(Gender.FEMALE) }, Modifier.weight(1f))
                GenderChip("男", state.userProfile.gender == Gender.MALE, { onGenderChange(Gender.MALE) }, Modifier.weight(1f))
                GenderChip("暂不设定", state.userProfile.gender == Gender.UNSPECIFIED, { onGenderChange(Gender.UNSPECIFIED) }, Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (!state.userProfile.loggedIn) {
                    // Update global phone if logging in
                    if (loginPhone.isNotBlank()) onPhoneChange(loginPhone)
                }
                onLoginToggle()
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(FlatUiTokens.ControlCorner),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = MorandiColors.CutePrimary,
                contentColor = Color.White
            )
        ) {
            Text(if (state.userProfile.loggedIn) "退出登录" else "登录", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun GenderChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (selected) FlatUiTokens.GlassCardStrong else Color.White.copy(alpha = 0.10f)
    Box(
        modifier = modifier
            .height(44.dp)
            .background(bg, RoundedCornerShape(FlatUiTokens.ControlCorner))
            .clip(RoundedCornerShape(FlatUiTokens.ControlCorner))
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = MorandiColors.CuteTextPrimary,
        )
    }
}

@Composable
private fun ViewerRoleChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val bg = when {
        !enabled -> Color.White.copy(alpha = 0.06f)
        selected -> FlatUiTokens.GlassCardStrong
        else -> Color.White.copy(alpha = 0.10f)
    }

    Box(
        modifier = modifier
            .height(44.dp)
            .background(bg, RoundedCornerShape(FlatUiTokens.ControlCorner))
            .clip(RoundedCornerShape(FlatUiTokens.ControlCorner))
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (enabled) Color.White else Color.White.copy(alpha = 0.45f),
        )
    }
}
