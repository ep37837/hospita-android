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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.R
import com.rongchengyishu.his.data.RememberPrefs
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.HisAgreementRow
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
 * 登录页：账号统一入口（账号决定进入患者端还是员工端）。
 * 深松绿品牌头 + 米色纸片卡 + 标签在输入框上方 + 深绿胶囊 CTA。
 */
@Composable
fun LoginScreen(
    ui: AppUiState,
    vm: AppViewModel,
    onNavigate: (String) -> Unit = {},
    onGuest: () -> Unit = {},
) {
    // 记住密码（课程实验）：仅在本机私有 SharedPreferences 中保存，用于演示
    val context = LocalContext.current
    val rememberPrefs = remember { RememberPrefs.get(context) }
    val hasSavedLogin = remember { rememberPrefs.remember && rememberPrefs.loginId.isNotBlank() }
    var rememberPassword by rememberSaveable { mutableStateOf(rememberPrefs.remember) }
    // 首次安装默认填真实后端账号；演示账号（H001/K001/Y001/A001）仍可离线登录。
    var loginId by rememberSaveable {
        mutableStateOf(if (hasSavedLogin) rememberPrefs.loginId else "patient_liu@hospitalfx.local")
    }
    var password by rememberSaveable {
        mutableStateOf(
            if (hasSavedLogin && rememberPrefs.password.isNotBlank()) rememberPrefs.password else "123456",
        )
    }
    var captchaInput by rememberSaveable { mutableStateOf("") }
    var agreed by rememberSaveable { mutableStateOf(false) }
    var agreeError by rememberSaveable { mutableStateOf(false) }
    var legalDoc by remember { mutableStateOf<Pair<String, String>?>(null) }
    // 登录方式：PASSWORD 账号口令 / EMAIL_CODE 邮箱验证码
    var loginMode by rememberSaveable { mutableStateOf("PASSWORD") }
    var email by rememberSaveable { mutableStateOf("patient_liu@hospitalfx.local") }
    var emailCode by rememberSaveable { mutableStateOf("") }
    var codeCountdown by rememberSaveable { mutableIntStateOf(0) }
    var formError by rememberSaveable { mutableStateOf<String?>(null) }
    var codeHint by rememberSaveable { mutableStateOf<String?>(null) }
    val focusManager = LocalFocusManager.current

    // 验证码 60 秒倒计时
    LaunchedEffect(codeCountdown) {
        if (codeCountdown > 0) {
            kotlinx.coroutines.delay(1000)
            codeCountdown -= 1
        }
    }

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
            // 登录前也能修改后端地址：登录失败时不必先进 App
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = "连接设置",
                tint = CreamOnPine,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 20.dp, end = 20.dp)
                    .size(28.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .clickable { onNavigate("settings") },
            )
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
                    .clip(RoundedCornerShape(28.dp))
                    .background(Paper)
                    .border(1.dp, LineColor, RoundedCornerShape(28.dp))
                    .padding(horizontal = 24.dp, vertical = 24.dp),
            ) {
                // 标题：不区分身份，统一入口，由账号决定进入哪个端
                Text(
                    "账号登录",
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink,
                )
                Spacer(Modifier.height(14.dp))

                // 登录方式切换：两段式，选中项深绿加粗 + 2dp 下划线
                Row(horizontalArrangement = Arrangement.spacedBy(26.dp)) {
                    listOf("PASSWORD" to "密码登录", "EMAIL_CODE" to "验证码登录").forEach { (mode, label) ->
                        val active = loginMode == mode
                        Column(
                            modifier = Modifier
                                .width(IntrinsicSize.Max)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    loginMode = mode
                                    formError = null
                                    agreeError = false
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (active) Pine else Muted,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                            )
                            Spacer(Modifier.height(5.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(if (active) Pine else Color.Transparent),
                            )
                            Spacer(Modifier.height(6.dp))
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))

                if (loginMode == "PASSWORD") {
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
                    Spacer(Modifier.height(2.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { rememberPassword = !rememberPassword },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = rememberPassword,
                            onCheckedChange = { rememberPassword = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Pine,
                                uncheckedColor = Muted,
                                checkmarkColor = CreamOnPine,
                            ),
                        )
                        Text(text = "记住密码", color = Ink, fontSize = 13.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(text = "仅保存在本机，演示用途", color = Muted, fontSize = 11.sp)
                    }
                } else {
                    FloatingLabelField(
                        value = email,
                        onValueChange = { email = it },
                        label = "邮箱",
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    )
                    Spacer(Modifier.height(16.dp))
                    // 验证码框与邮箱框同宽，「获取验证码」作为框内右侧后缀，右缘对齐
                    val counting = codeCountdown > 0
                    FloatingLabelField(
                        value = emailCode,
                        onValueChange = { emailCode = it },
                        label = "邮箱验证码",
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                        trailing = {
                            Text(
                                if (counting) "${codeCountdown}s" else "获取验证码",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (counting) Muted else Pine,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .padding(end = 14.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(enabled = !counting) {
                                        focusManager.clearFocus()
                                        formError = null
                                        vm.sendLoginEmailCode(email) { ok, msg ->
                                            codeHint = if (ok) "验证码已发送 · 演示环境固定为 000000" else msg
                                            if (ok) codeCountdown = 60 else formError = msg
                                        }
                                    }
                                    .padding(horizontal = 4.dp, vertical = 6.dp),
                            )
                        },
                    )
                    codeHint?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            it,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (it.startsWith("验证码已发送")) PineSoft else MaterialTheme.colorScheme.error,
                        )
                    }
                }

                if (loginMode == "PASSWORD" && ui.captchaRequired) {
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FloatingLabelField(
                            value = captchaInput,
                            onValueChange = { captchaInput = it },
                            label = "图形验证码",
                            imeAction = ImeAction.Done,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(10.dp))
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
                                .fillMaxHeight()
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFEEF3FB))
                                .border(1.dp, LineColor, RoundedCornerShape(12.dp))
                                .clickable { vm.refreshCaptcha() },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (captchaBitmap != null) {
                                Image(
                                    bitmap = captchaBitmap.asImageBitmap(),
                                    contentDescription = "图形验证码，点击刷新",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Text("点此刷新", style = MaterialTheme.typography.bodySmall, color = Muted)
                            }
                        }
                    }
                }

                // 注册与忘记密码并排一行：位于图形验证码下方，左注册、右忘记密码
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "注册患者账号",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Pine,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                focusManager.clearFocus()
                                onNavigate("signup")
                            }
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                    )
                    Text(
                        "忘记密码？",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PineSoft,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                focusManager.clearFocus()
                                onNavigate("forgot")
                            }
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                    )
                }

                Spacer(Modifier.height(8.dp))
                HisAgreementRow(
                    checked = agreed,
                    onCheckedChange = {
                        agreed = it
                        if (it) agreeError = false
                    },
                    onOpenTerms = { legalDoc = TERMS to TERMS_BODY },
                    onOpenPrivacy = { legalDoc = PRIVACY to PRIVACY_BODY },
                    modifier = Modifier.fillMaxWidth(),
                    // 协议链接单独占一行，实名说明另起一行，避免窄屏把「实名信息仅」拆成两半
                    suffix = "\n实名信息仅用于院内建档。",
                )
                Spacer(Modifier.height(16.dp))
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
                        onClick = {
                            focusManager.clearFocus()
                            formError = null
                            when {
                                !agreed -> {
                                    agreeError = true
                                }

                                loginMode == "EMAIL_CODE" -> {
                                    if (email.isBlank()) {
                                        formError = "请输入邮箱"
                                    } else if (emailCode.isBlank()) {
                                        formError = "请输入邮箱验证码"
                                    } else {
                                        agreeError = false
                                        vm.login(
                                            loginId = email,
                                            password = "",
                                            demoMode = false,
                                            method = "EMAIL_CODE",
                                            emailCode = emailCode,
                                            // v1 接口缺省按员工入口，邮箱账号这里显式走患者端
                                            portal = "patient",
                                        )
                                    }
                                }

                                else -> {
                                    agreeError = false
                                    val prefs = RememberPrefs.get(context)
                                    if (rememberPassword) {
                                        prefs.save(loginId, password)
                                    } else {
                                        prefs.clear()
                                    }
                                    // 登录一律走真实后端；离线演示只能从「我的 → 连接与通用设置」显式开启。
                                    vm.login(
                                        loginId = loginId,
                                        password = password,
                                        demoMode = ui.config.demoMode,
                                        captchaCode = captchaInput.ifBlank { null },
                                    )
                                }
                            }
                        },
                    )
                }

                // 错误提示统一放在按钮下方居中，避免占位跳动影响按钮位置
                val errorText = when {
                    agreeError -> "请先阅读并勾选同意《服务协议》与《隐私政策》"
                    !formError.isNullOrBlank() -> formError
                    !ui.message.isNullOrBlank() -> ui.message
                    else -> null
                }
                if (errorText != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        errorText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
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

    legalDoc?.let { (title, body) ->
        AlertDialog(
            onDismissRequest = { legalDoc = null },
            containerColor = Paper,
            tonalElevation = 0.dp,
            shape = RoundedCornerShape(24.dp),
            titleContentColor = Pine,
            textContentColor = Ink,
            title = { Text(title, style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(body, style = MaterialTheme.typography.bodySmall, color = Ink)
                }
            },
            confirmButton = {
                TextButton(onClick = { legalDoc = null }) {
                    Text("我知道了", color = Pine, fontWeight = FontWeight.SemiBold)
                }
            },
        )
    }
}

private const val TERMS = "服务协议"
private const val PRIVACY = "隐私政策"

private const val TERMS_BODY =
    "一、项目性质\n" +
        "蓉城医家（蓉城医枢 HIS）为教学演示项目，仅用于展示医院信息系统的挂号、建档与智能分诊流程，不提供真实医疗服务，也不能替代医生面诊。\n\n" +
        "二、使用规则\n" +
        "1. 请按真实情况填写就诊人信息，信息不实可能影响分诊结果。\n" +
        "2. 请妥善保管账号与密码，不要与他人共用。\n" +
        "3. 症状描述中请只填写与就诊相关的内容，不要填写身份证号、银行卡号等无关敏感信息。\n\n" +
        "三、免责说明\n" +
        "分诊结果为系统依据本地模型与规则给出的参考建议。出现胸痛、呼吸困难、意识障碍、大出血等急危重症，请立即拨打 120 或前往急诊。"

private const val PRIVACY_BODY =
    "一、我们收集什么\n" +
        "建档与分诊所必需的信息：姓名、性别、出生日期、年龄、就诊卡号、居住地址、邮箱与手机号，以及您主动填写的症状描述。\n\n" +
        "二、信息怎么用\n" +
        "实名信息仅用于院内建档、就诊记录关联与分诊，不对外提供、不用于商业广告或其他用途。\n\n" +
        "三、您的权利\n" +
        "您可以随时查看并更正本人信息；如需删除账号或更正实名信息，请联系院内管理员处理。\n\n" +
        "四、数据安全\n" +
        "账号数据由管理员统一维护，密码以加密方式存储，演示环境的就诊数据仅用于功能验证。"

@Composable
private fun FloatingLabelField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    // 浮动标签：未输入时标签在框内，聚焦或有内容后缩小上浮到边框上方并一直保留
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        textStyle = MaterialTheme.typography.bodyLarge,
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        modifier = modifier.fillMaxWidth(),
        trailingIcon = trailing,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Paper,
            unfocusedContainerColor = CreamDeep.copy(alpha = 0.45f),
            disabledContainerColor = CreamDeep.copy(alpha = 0.45f),
            focusedBorderColor = Pine,
            unfocusedBorderColor = LineColor,
            disabledBorderColor = LineColor,
            focusedTextColor = Ink,
            unfocusedTextColor = Ink,
            cursorColor = Pine,
            focusedLabelColor = Pine,
            unfocusedLabelColor = Muted,
        ),
    )
}

