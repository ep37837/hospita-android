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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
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
import com.rongchengyishu.his.ui.components.SvgCaptcha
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
@Composable
fun LoginScreen(
    ui: AppUiState,
    vm: AppViewModel,
    onNavigate: (String) -> Unit = {},
    onGuest: () -> Unit = {},
) {
    var loginId by rememberSaveable { mutableStateOf("patient_liu@hospitalfx.local") }
    var password by rememberSaveable { mutableStateOf("123456") }
    var captchaInput by rememberSaveable { mutableStateOf("") }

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
                    scaleX = 1.30f
                    scaleY = 1.30f
                    translationX = 48.dp.toPx()
                },
                contentScale = ContentScale.Crop,
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                PineDeep.copy(alpha = 0.80f),
                                PineDeep.copy(alpha = 0.42f),
                                PineDeep.copy(alpha = 0.05f),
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
                            style = MaterialTheme.typography.headlineSmall,
                            color = CreamOnPine,
                        )
                        Text(
                            "RONGCHENG MEDICAL HOME",
                            style = MaterialTheme.typography.labelSmall,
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
            TextButton(
                onClick = onGuest,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 8.dp, end = 10.dp),
            ) {
                Text(
                    "游客浏览",
                    style = MaterialTheme.typography.labelLarge,
                    color = CreamOnPine,
                )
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
                // 标题：不区分身份，统一入口，由账号决定进入哪个端
                Text(
                    "账号登录",
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink,
                )
                Spacer(Modifier.height(18.dp))

                FloatingLabelField(
                    value = loginId,
                    onValueChange = { loginId = it },
                    label = "账号",
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next,
                )
                Spacer(Modifier.height(16.dp))
                FloatingLabelField(
                    value = password,
                    onValueChange = { password = it },
                    label = "密码",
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
                                    // 后端下发的是 SVG，先按文本判断，再退回位图解码
                                    val svg = String(bytes, Charsets.UTF_8)
                                    if (SvgCaptcha.looksLikeSvg(svg)) {
                                        SvgCaptcha.render(svg)
                                    } else {
                                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                    }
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
                                Text("加载失败，点换一张", style = MaterialTheme.typography.bodySmall, color = Muted)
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
                        onClick = { vm.login(loginId, password, false, captchaInput.ifBlank { null }) },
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
                Spacer(Modifier.height(10.dp))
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

        Column(modifier = Modifier.padding(horizontal = 22.dp).offset(y = (-14).dp)) {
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
private fun FloatingLabelField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.bodyLarge) },
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            focusedBorderColor = Pine,
            unfocusedBorderColor = LineColor,
            disabledBorderColor = LineColor,
            focusedTextColor = Ink,
            unfocusedTextColor = Ink,
            focusedLabelColor = Pine,
            unfocusedLabelColor = Muted,
            cursorColor = Pine,
        ),
    )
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

