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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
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

/**
 * 患者自助注册：手机号 + 姓名 + 性别 + 出生日期 + 年龄 + 住址 + 密码。
 * 注册成功直接返回患者首页；医生 / 药房账号只能由管理员开通。
 */
@Composable
fun SignupScreen(ui: AppUiState, vm: AppViewModel, onBack: () -> Unit) {
    var realName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("男") }
    var birthdate by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Cream,
        topBar = { HisTopBar(title = "患者注册") },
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
            SignupField("手机号", phone, KeyboardType.Phone) { phone = it }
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
            SignupField("出生日期（yyyy-MM-dd）", birthdate) {
                birthdate = it
                calcAge(it)?.let { years -> age = years.toString() }
            }
            SignupField("年龄", age, KeyboardType.Number) { age = it }
            SignupField("就诊卡号（选填）", cardNumber) { cardNumber = it }
            SignupField("居住地址", address) { address = it }
            SignupField("密码（8~64 位，含字母与数字）", password, isPassword = true) { password = it }
            SignupField("确认密码", confirm, isPassword = true) { confirm = it }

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
                    onClick = {
                        vm.registerPatient(
                            realName = realName,
                            phone = phone,
                            gender = gender,
                            birthdate = birthdate,
                            age = age.trim().toIntOrNull() ?: 0,
                            cardNumber = cardNumber,
                            homeAddress = address,
                            password = password,
                            confirmPassword = confirm,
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