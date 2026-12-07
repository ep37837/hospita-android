package com.rongchengyishu.his.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisPrimaryButton
import com.rongchengyishu.his.ui.components.HisTopBar
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamDeep
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine
import kotlinx.coroutines.delay

/**
 * 忘记密码：邮箱 + 邮箱验证码 + 新密码。
 * 后端校验验证码（scene=RESET）后重置密码，并撤销该账号的全部登录会话。
 */
@Composable
fun ForgotPasswordScreen(ui: AppUiState, vm: AppViewModel, onBack: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var emailCode by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf<String?>(null) }
    var noticeIsError by remember { mutableStateOf(false) }
    var countdown by remember { mutableStateOf(0) }
    var done by remember { mutableStateOf(false) }

    LaunchedEffect(countdown) {
        if (countdown > 0) {
            delay(1000)
            countdown -= 1
        }
    }
    LaunchedEffect(done) {
        if (done) {
            delay(900)
            onBack()
        }
    }

    Scaffold(
        containerColor = Cream,
        topBar = { HisTopBar(title = "忘记密码", onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 18.dp),
        ) {
            Eyebrow("RESET PASSWORD")
            Spacer(Modifier.height(10.dp))
            Text("找回账号", style = MaterialTheme.typography.headlineMedium, color = Pine)
            Spacer(Modifier.height(6.dp))
            Text(
                "通过账号绑定的邮箱验证身份，验证后即可设置新密码；重置成功会撤销该账号在其他设备上的登录。",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            Spacer(Modifier.height(18.dp))

            ForgotField("邮箱（账号绑定的邮箱）", email, KeyboardType.Email) { email = it }
            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TextField(
                    value = emailCode,
                    onValueChange = { emailCode = it.filter(Char::isDigit).take(6) },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("邮箱验证码", color = Muted, fontSize = 14.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Paper,
                        unfocusedContainerColor = Paper,
                        focusedIndicatorColor = Pine,
                        unfocusedIndicatorColor = CreamDeep,
                        cursorColor = Pine,
                    ),
                )
                TextButton(
                    enabled = countdown == 0 && !done,
                    onClick = {
                        notice = null
                        vm.sendResetEmailCode(email) { ok, message, devCode ->
                            notice = message
                            noticeIsError = !ok
                            if (ok) {
                                countdown = 60
                                if (!devCode.isNullOrBlank()) emailCode = devCode
                            }
                        }
                    },
                ) {
                    Text(
                        text = if (countdown > 0) "${countdown}s 后重发" else "获取验证码",
                        color = if (countdown > 0) Muted else Pine,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            if (countdown > 0) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "没有收到？请检查垃圾邮件，或 ${countdown} 秒后重新发送。",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
            Spacer(Modifier.height(12.dp))
            ForgotField("新密码（8~64 位，含字母与数字）", newPassword, isPassword = true) { newPassword = it }
            Spacer(Modifier.height(10.dp))
            ForgotField("确认新密码", confirmPassword, isPassword = true) { confirmPassword = it }

            notice?.let {
                Spacer(Modifier.height(10.dp))
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (noticeIsError) MaterialTheme.colorScheme.error else Pine,
                )
            }

            Spacer(Modifier.height(18.dp))
            HisPrimaryButton(
                text = if (done) "重置成功，返回登录" else "重置密码",
                enabled = !done,
                onClick = {
                    notice = null
                    vm.resetPassword(email, emailCode, newPassword, confirmPassword) { ok, message ->
                        notice = message
                        noticeIsError = !ok
                        if (ok) done = true
                    }
                },
            )
            Spacer(Modifier.height(14.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TextButton(onClick = onBack) {
                    Text("返回登录", color = Pine, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun ForgotField(
    label: String,
    value: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    onValueChange: (String) -> Unit,
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Muted)
        Spacer(Modifier.height(6.dp))
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = if (isPassword) KeyboardType.Password else keyboardType),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Paper,
                unfocusedContainerColor = Paper,
                focusedIndicatorColor = Pine,
                unfocusedIndicatorColor = CreamDeep,
                cursorColor = Pine,
            ),
        )
    }
}