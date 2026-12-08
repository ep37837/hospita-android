package com.rongchengyishu.his.ui.screens

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.R
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.HisPrimaryButton
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamDeep
import com.rongchengyishu.his.ui.theme.CreamOnPine
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.LineColor
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine
import com.rongchengyishu.his.ui.theme.PineDeep
import com.rongchengyishu.his.ui.theme.PineSoft

/**
 * 登录页：按 design/登录页设计稿-单屏版-v8 落地。
 * 深松绿品牌头 + 护士吉祥物 + 米色纸片卡 + 患者/员工页签 + 胶囊输入 + 深绿胶囊 CTA。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoginScreen(ui: AppUiState, vm: AppViewModel, onNavigate: (String) -> Unit = {}) {
    var loginId by rememberSaveable { mutableStateOf("patient_liu@hospitalfx.local") }
    var password by rememberSaveable { mutableStateOf("123456") }
    var demoMode by rememberSaveable { mutableStateOf(false) }
    var captchaInput by rememberSaveable { mutableStateOf("") }
    var tab by rememberSaveable { mutableStateOf(0) } // 0 患者 1 员工
    val isPatient = tab == 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Cream),
    ) {
        // 品牌头
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.hero_visit),
                contentDescription = "医生与患者交谈",
                modifier = Modifier.matchParentSize().graphicsLayer {
                    scaleX = 1.22f
                    scaleY = 1.22f
                    translationX = 68.dp.toPx()
                },
                contentScale = ContentScale.Crop,
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                PineDeep.copy(alpha = 0.74f),
                                PineDeep.copy(alpha = 0.37f),
                                PineDeep.copy(alpha = 0.04f),
                            ),
                        ),
                    ),
            )
            Column(modifier = Modifier.statusBarsPadding().padding(start = 24.dp, top = 20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.emblem),
                        contentDescription = null,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(CreamOnPine),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "蓉城医家",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.45f),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 10f,
                                ),
                            ),
                            color = CreamOnPine,
                        )
                        Text(
                            "RONGCHENG MEDICAL HOME",
                            style = MaterialTheme.typography.labelSmall.copy(
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.40f),
                                    offset = Offset(0f, 1f),
                                    blurRadius = 6f,
                                ),
                            ),
                            color = CreamOnPine.copy(alpha = 0.55f),
                            letterSpacing = 2.sp,
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        "教学演示项目 · 智慧就医",
                        style = MaterialTheme.typography.labelSmall,
                        color = Mint,
                        letterSpacing = 1.sp,
                    )
                }
            }
        }

        // 纸片登录卡
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-34).dp)
                .padding(horizontal = 18.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(34.dp))
                    .background(Paper)
                    .border(1.dp, LineColor, RoundedCornerShape(34.dp))
                    .padding(horizontal = 22.dp, vertical = 22.dp),
            ) {
                // 页签
                Row(verticalAlignment = Alignment.Bottom) {
                    TabTitle("患者登录", selected = isPatient) {
                        if (!isPatient) { loginId = "patient_liu@hospitalfx.local"; password = "123456"; captchaInput = ""; tab = 0 }
                    }
                    Spacer(Modifier.width(22.dp))
                    TabTitle("员工登录", selected = !isPatient) {
                        if (isPatient) { loginId = ""; password = ""; captchaInput = ""; tab = 1 }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    if (isPatient) "邮箱 + 密码，查看预约与报告"
                    else "工号 + 密码，进入医生 / 药房 / 管理后台",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
                Spacer(Modifier.height(18.dp))

                PillField(
                    value = loginId,
                    onValueChange = { loginId = it },
                    placeholder = if (isPatient) "邮箱" else "工号 / 邮箱",
                    keyboardType = if (isPatient) KeyboardType.Phone else KeyboardType.Text,
                    imeAction = ImeAction.Next,
                )
                Spacer(Modifier.height(12.dp))
                PillField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "密码",
                    isPassword = true,
                    imeAction = ImeAction.Done,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = { onNavigate("forgot") }) {
                        Text(
                            "忘记密码？",
                            style = MaterialTheme.typography.labelLarge,
                            color = Pine,
                        )
                    }
                }

                if (ui.captchaRequired) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "请输入图形验证码",
                        style = MaterialTheme.typography.labelLarge,
                        color = Pine,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val captchaBitmap = remember(ui.captchaImageBase64) {
                            ui.captchaImageBase64?.let { raw ->
                                runCatching {
                                    val bytes = Base64.decode(raw, Base64.DEFAULT)
                                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                }.getOrNull()
                            }
                        }
                        Box(
                            modifier = Modifier
                                .height(46.dp)
                                .width(132.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CreamDeep),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (captchaBitmap != null) {
                                Image(
                                    bitmap = captchaBitmap.asImageBitmap(),
                                    contentDescription = "图形验证码",
                                    modifier = Modifier.height(42.dp).width(128.dp),
                                )
                            } else {
                                Text("加载中…", style = MaterialTheme.typography.bodySmall, color = Muted)
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        TextButton(onClick = { vm.refreshCaptcha() }) { Text("换一张", color = PineSoft) }
                    }
                    Spacer(Modifier.height(8.dp))
                    PillField(
                        value = captchaInput,
                        onValueChange = { captchaInput = it },
                        placeholder = "验证码",
                        imeAction = ImeAction.Done,
                    )
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("演示模式", style = MaterialTheme.typography.titleSmall, color = Ink)
                        Text(
                            "关闭后连接后端真实账号",
                            style = MaterialTheme.typography.labelSmall,
                            color = Muted,
                        )
                    }
                    Switch(
                        checked = demoMode,
                        onCheckedChange = { demoMode = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CreamOnPine,
                            checkedTrackColor = Pine,
                            uncheckedThumbColor = Paper,
                            uncheckedTrackColor = CreamDeep,
                            uncheckedBorderColor = LineColor,
                        ),
                    )
                }

                Spacer(Modifier.height(14.dp))
                if (ui.busy) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Pine),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = CreamOnPine,
                        )
                    }
                } else {
                    HisPrimaryButton(
                        text = "登 录",
                        onClick = { vm.login(loginId, password, demoMode, captchaInput.ifBlank { null }, isPatient) },
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("还没有账号？", style = MaterialTheme.typography.bodySmall, color = Muted)
                    Text(
                        "注册患者账号",
                        style = MaterialTheme.typography.bodySmall,
                        color = Pine,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .clickable { onNavigate("signup") },
                    )
                }
                if (ui.message != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        ui.message ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }

        // 演示账号
        Column(modifier = Modifier.padding(horizontal = 22.dp).offset(y = (-14).dp)) {
            Text(
                "演示账号 · 密码均为 123456",
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
                letterSpacing = 1.sp,
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DemoChip("患者 刘小明", selected = isPatient) {
                    loginId = "patient_liu@hospitalfx.local"; password = "123456"; demoMode = false; tab = 0
                }
                DemoChip("医生 K001", selected = !isPatient) {
                    loginId = "K001"; password = "123456"; demoMode = false; tab = 1
                }
                DemoChip("药房 Y001") {
                    loginId = "Y001"; password = "123456"; demoMode = false; tab = 1
                }
                DemoChip("管理员 A001") {
                    loginId = "A001"; password = "123456"; demoMode = false; tab = 1
                }
                DemoChip("离线演示 H001") {
                    loginId = "H001"; password = "123456"; demoMode = true; tab = 0
                }
            }
            Spacer(Modifier.height(18.dp))
            Spacer(Modifier.height(28.dp))
            Text(
                "© 2026 蓉城医家 · 教学演示项目",
                style = MaterialTheme.typography.labelSmall,
                color = Muted.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun TabTitle(text: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 2.dp, vertical = 2.dp),
    ) {
        Text(
            text,
            style = if (selected) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
            color = if (selected) Pine else Muted.copy(alpha = 0.75f),
        )
        Spacer(Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .height(2.dp)
                .width(if (selected) 26.dp else 0.dp)
                .background(Pine, RoundedCornerShape(1.dp)),
        )
    }
}

@Composable
private fun PillField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = Muted, style = MaterialTheme.typography.bodyLarge) },
        singleLine = true,
        shape = RoundedCornerShape(999.dp),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = CreamDeep,
            unfocusedContainerColor = CreamDeep,
            focusedBorderColor = Pine.copy(alpha = 0.45f),
            unfocusedBorderColor = Color.Transparent,
            focusedTextColor = Ink,
            unfocusedTextColor = Ink,
            cursorColor = Pine,
        ),
    )
}

@Composable
private fun DemoChip(label: String, selected: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .border(1.dp, if (selected) Color.Transparent else LineColor, RoundedCornerShape(999.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Pine else Muted,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}

