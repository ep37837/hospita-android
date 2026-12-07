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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.data.model.User
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.HisPrimaryButton
import com.rongchengyishu.his.ui.components.HisTopBar
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.components.SectionHeader
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamDeep
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine

/**
 * 管理员开通职工账号：医生 / 药房。
 * 账号与初始密码由管理员发放，患者端不提供职工注册入口。
 */
@Composable
fun StaffAccountsScreen(ui: AppUiState, vm: AppViewModel, onBack: (() -> Unit)? = null) {
    var realName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var roleCode by remember { mutableStateOf("DOCTOR") }
    var dept by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { vm.loadStaffAccounts() }

    Scaffold(
        containerColor = Cream,
        topBar = { HisTopBar(title = "用户与角色", onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 16.dp),
        ) {
            Eyebrow("STAFF ACCOUNTS")
            Spacer(Modifier.height(8.dp))
            Text("职工账号发放", style = MaterialTheme.typography.headlineMedium, color = Pine)
            Spacer(Modifier.height(4.dp))
            Text(
                "医生、药房账号只能由管理员在这里开通；患者请用邮箱自助注册。",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )

            Spacer(Modifier.height(18.dp))
            SectionHeader(title = "已发放账号", eyebrow = "EXISTING")
            Spacer(Modifier.height(8.dp))
            if (ui.staffAccounts.isEmpty()) {
                Text("暂无职工账号或尚未加载", style = MaterialTheme.typography.bodySmall, color = Muted)
            } else {
                ui.staffAccounts.forEach { user -> StaffRow(user) }
            }

            Spacer(Modifier.height(20.dp))
            SectionHeader(title = "开通新账号", eyebrow = "NEW ACCOUNT")
            Spacer(Modifier.height(8.dp))
            HisCard {
                Column(Modifier.padding(16.dp)) {
                    StaffField("姓名", realName) { realName = it }
                    StaffField("邮箱（用于登录与接收通知）", email, KeyboardType.Email) { email = it }
                    Spacer(Modifier.height(10.dp))
                    Text("角色", style = MaterialTheme.typography.labelMedium, color = Muted)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("DOCTOR" to "医生", "PHARMACIST" to "药房").forEach { (code, label) ->
                            Box(modifier = Modifier.clickable { roleCode = code }) {
                                Pill(
                                    text = label,
                                    containerColor = if (roleCode == code) Pine else Paper,
                                    contentColor = if (roleCode == code) Color.White else Ink,
                                )
                            }
                        }
                    }
                    if (roleCode == "DOCTOR") {
                        StaffField("科室（如：心血管内科）", dept) { dept = it }
                        StaffField("号别（如：主任医师）", level) { level = it }
                    }
                    StaffField("初始密码（8~64 位，含字母与数字）", password, isPassword = true) { password = it }

                    if (ui.message != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            ui.message ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = Pine,
                        )
                    }

                    Spacer(Modifier.height(14.dp))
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
                            text = "开通账号",
                            onClick = {
                                vm.createStaffAccount(
                                    realName = realName,
                                    email = email,
                                    roleCode = roleCode,
                                    deptName = dept,
                                    registLevel = level,
                                    password = password,
                                )
                            },
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StaffRow(user: User) {
    HisCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(user.realName.ifBlank { user.username }, style = MaterialTheme.typography.titleSmall, color = Ink)
                Text(
                    "${user.loginCode.ifBlank { "-" }} · ${user.email ?: "未填邮箱"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
            Pill(text = user.roleLabel)
        }
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun StaffField(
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