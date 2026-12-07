package com.rongchengyishu.his.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamDeep
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * 患者自助注册：手机号 + 邮箱验证码 + 姓名 + 性别 + 出生日期 + 年龄 + 住址 + 密码。
 * 注册成功直接返回患者首页；医生 / 药房账号只能由管理员开通。
 */
@Composable
fun SignupScreen(ui: AppUiState, vm: AppViewModel, onBack: () -> Unit) {
    var realName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var emailCode by remember { mutableStateOf("") }
    var emailNotice by remember { mutableStateOf<String?>(null) }
    var emailNoticeIsError by remember { mutableStateOf(false) }
    var countdown by remember { mutableStateOf(0) }
    var gender by remember { mutableStateOf("男") }
    var birthdate by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showBirthPicker by remember { mutableStateOf(false) }

    // 发送成功后倒计时，避免连续点击触发后端频控
    LaunchedEffect(countdown) {
        if (countdown > 0) {
            delay(1000)
            countdown -= 1
        }
    }

    Scaffold(
        containerColor = Cream,
        topBar = { HisTopBar(title = "患者注册", onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 18.dp),
        ) {
            Eyebrow("CREATE PATIENT ACCOUNT")
            Spacer(Modifier.height(10.dp))
            Text(
                "建档，开始就医",
                style = MaterialTheme.typography.headlineMedium,
                color = Pine,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "注册成功后自动登录；医生与药房账号由管理员统一发放。",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            Spacer(Modifier.height(18.dp))

            SignupField("姓名", realName) { realName = it }
            SignupField("邮箱（接收注册验证码）", email, KeyboardType.Email) { email = it }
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
                    enabled = countdown == 0,
                    onClick = {
                        emailNotice = null
                        vm.sendRegisterEmailCode(email) { ok, message, devCode ->
                            emailNotice = message
                            emailNoticeIsError = !ok
                            if (ok) {
                                countdown = 60
                                // 本机演示环境后端会回显验证码，直接填入，免去翻日志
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
            emailNotice?.let {
                Spacer(Modifier.height(6.dp))
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (emailNoticeIsError) MaterialTheme.colorScheme.error else Muted,
                )
            }
            Spacer(Modifier.height(12.dp))
            Text("性别", style = MaterialTheme.typography.labelMedium, color = Muted)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("男", "女").forEach { option ->
                    Box(modifier = Modifier.clickable { gender = option }) {
                        Pill(
                            text = option,
                            containerColor = if (gender == option) Pine else Paper,
                            contentColor = if (gender == option) Color.White else Ink,
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                TextField(
                    value = birthdate,
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    placeholder = { Text("选择出生日期", color = Muted, fontSize = 14.sp) },
                    trailingIcon = { Text("📅", fontSize = 16.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Paper,
                        unfocusedContainerColor = Paper,
                        focusedIndicatorColor = Pine,
                        unfocusedIndicatorColor = CreamDeep,
                        cursorColor = Pine,
                    ),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { showBirthPicker = true },
                )
            }
            SignupField("年龄", age, KeyboardType.Number) { age = it }
            SignupField("就诊卡号（选填）", cardNumber) { cardNumber = it }
            SignupField("居住地址", address) { address = it }
            SignupField("密码（8~64 位，含字母与数字）", password, isPassword = true) { password = it }
            SignupField("确认密码", confirm, isPassword = true) { confirm = it }

            if (showBirthPicker) {
                BirthDatePickerDialog(
                    initial = birthdate,
                    onDismiss = { showBirthPicker = false },
                    onConfirm = { iso ->
                        birthdate = iso
                        calcAge(iso)?.let { years -> age = years.toString() }
                        showBirthPicker = false
                    },
                )
            }

            if (ui.message != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    ui.message ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (ui.session != null) Pine else MaterialTheme.colorScheme.error,
                )
            }

            Spacer(Modifier.height(18.dp))
            if (ui.busy) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .background(Pine, RoundedCornerShape(26.dp)),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(20.dp),
                        strokeWidth = 2.dp,
                        color = Color.White,
                    )
                }
            } else {
                HisPrimaryButton(
                    text = "注册并登录",
                    enabled = realName.isNotBlank() && email.isNotBlank() && emailCode.isNotBlank() &&
                        address.isNotBlank() && password.isNotBlank() && confirm.isNotBlank(),
                    onClick = {
                        vm.registerPatient(
                            realName = realName,
                            phone = "",
                            gender = gender,
                            birthdate = birthdate,
                            age = age.trim().toIntOrNull() ?: 0,
                            cardNumber = cardNumber,
                            homeAddress = address,
                            password = password,
                            confirmPassword = confirm,
                            email = email,
                            emailCode = emailCode,
                        )
                    },
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                Text("已有账号？", style = MaterialTheme.typography.bodySmall, color = Muted)
                Text(
                    "返回登录",
                    style = MaterialTheme.typography.bodySmall,
                    color = Pine,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .clickable { onBack() },
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SignupField(
    label: String,
    value: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    onValueChange: (String) -> Unit,
) {
    Spacer(Modifier.height(10.dp))
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(label, color = Muted, fontSize = 14.sp) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Paper,
            unfocusedContainerColor = Paper,
            focusedIndicatorColor = Pine,
            unfocusedIndicatorColor = CreamDeep,
            cursorColor = Pine,
        ),
    )
}

/** 根据出生日期自动推算年龄，避免与后端校验不一致。 */
private fun calcAge(birthdate: String): Int? = runCatching {
    val birth = java.time.LocalDate.parse(birthdate.trim())
    java.time.Period.between(birth, java.time.LocalDate.now()).years
}.getOrNull()

/** 出生日期选择器：限制不可选未来日期，确认后回填 yyyy-MM-dd。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BirthDatePickerDialog(
    initial: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val today = LocalDate.now()
    val formatter = remember { DateTimeFormatter.ofPattern("yyyy-MM-dd") }
    val initialMillis = remember(initial) {
        runCatching { LocalDate.parse(initial.trim()) }.getOrNull()
            ?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
    }
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis,
        // 未选择过时把日历停在 1990 年 1 月，避免每次都要从今年往回翻二十年。
        initialDisplayedMonthMillis = initialMillis
            ?: LocalDate.of(1990, 1, 1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        yearRange = 1900..today.year,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                utcTimeMillis <= today.atTime(23, 59, 59).toInstant(ZoneOffset.UTC).toEpochMilli()
        },
    )
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.94f),
            shape = RoundedCornerShape(28.dp),
            color = Paper,
        ) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                DatePicker(
                    state = state,
                    modifier = Modifier.fillMaxWidth(),
                    title = { Text("选择出生日期", modifier = Modifier.padding(16.dp)) },
                    headline = null,
                    showModeToggle = false,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) { Text("取消") }
                    TextButton(
                        enabled = state.selectedDateMillis != null,
                        onClick = {
                            val millis = state.selectedDateMillis
                            if (millis != null) {
                                onConfirm(
                                    Instant.ofEpochMilli(millis)
                                        .atZone(ZoneOffset.UTC)
                                        .toLocalDate()
                                        .format(formatter),
                                )
                            }
                        },
                    ) { Text("确定") }
                }
            }
        }
    }
}