package com.rongchengyishu.his.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.data.model.UserSummaryDto
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.HisGhostButton
import com.rongchengyishu.his.ui.components.HisPrimaryButton
import com.rongchengyishu.his.ui.components.HisTopBar
import com.rongchengyishu.his.ui.components.LoadingBox
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.components.StatTile
import com.rongchengyishu.his.ui.theme.BrandRed
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamDeep
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.MintSoft
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine

/**
 * 管理员：用户与角色管理。
 * 支持账户统计、按角色筛选、开通职工账号、编辑用户角色与启停状态。
 */
@Composable
fun StaffAccountsScreen(ui: AppUiState, vm: AppViewModel, onBack: (() -> Unit)? = null) {
    val staff = ui.staff
    val accounts = staff.accountStats
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<UserSummaryDto?>(null) }

    LaunchedEffect(ui.session?.user?.id) {
        vm.loadUsersSummary()
        vm.loadAdminUsers(null)
        vm.loadDirectoryDoctors()
    }

    Scaffold(
        containerColor = Cream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            HisTopBar(
                title = "用户与角色",
                onBack = onBack,
                windowInsets = WindowInsets(0, 0, 0, 0),
            )
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HisCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                            StatTile("账号总数", "${accounts?.total ?: 0}", "个")
                        }
                        HisCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                            StatTile("已启用", "${accounts?.enabled ?: 0}", "个", accent = Pine)
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HisCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                            StatTile("待审核", "${accounts?.pendingReview ?: 0}", "个", accent = if ((accounts?.pendingReview ?: 0) > 0) BrandRed else Pine)
                        }
                        HisCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                            StatTile("本月新增", "${accounts?.newThisMonth ?: 0}", "个", accent = Pine)
                        }
                    }
                }

                item {
                    HisGhostButton(
                        text = if (showForm) "收起开通表单" else "＋ 开通职工账号（医生 / 药房 / 管理员）",
                        onClick = { showForm = !showForm },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (showForm) {
                    item { CreateStaffCard(ui, vm) { showForm = false } }
                }

                item {
                    Text("在册用户", style = MaterialTheme.typography.titleMedium, color = Ink)
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf<Pair<String?, String>>(null to "全部", "ADMIN" to "管理员", "DOCTOR" to "医生", "PHARMACIST" to "药房", "PATIENT" to "患者").forEach { (code, label) ->
                            FilterChip(
                                selected = staff.usersRole == code,
                                onClick = { vm.loadAdminUsers(code) },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Pine,
                                    selectedLabelColor = Mint,
                                    labelColor = Muted,
                                ),
                            )
                        }
                    }
                }

                if (staff.usersLoading && staff.users.isEmpty()) {
                    item { LoadingBox("正在加载用户列表…") }
                }
                if (!staff.usersLoading && staff.users.isEmpty()) {
                    item {
                        HisCard {
                            Text("没有符合条件的用户。", style = MaterialTheme.typography.bodySmall, color = Muted)
                        }
                    }
                }
                items(staff.users, key = { it.id ?: 0 }) { user ->
                    UserRow(user, vm) { editing = user }
                }
                if (staff.users.size.toLong() < staff.usersTotal) {
                    item {
                        HisGhostButton(
                            text = if (staff.usersLoading) "加载中…" else "加载更多（共 ${staff.usersTotal} 个）",
                            onClick = { if (!staff.usersLoading) vm.loadAdminUsers(more = true) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            editing?.let { user ->
                EditUserOverlay(ui, vm, user) { editing = null }
            }
        }
    }
}

@Composable
private fun CreateStaffCard(ui: AppUiState, vm: AppViewModel, onCreated: () -> Unit) {
    var realName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var roleCode by remember { mutableStateOf("DOCTOR") }
    var dept by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    HisCard(containerColor = Paper) {
        Column {
            Eyebrow("NEW STAFF ACCOUNT")
            Text("开通职工账号", style = MaterialTheme.typography.titleLarge, color = Ink)
            Text(
                "医生 / 药房 / 管理员账号由管理员在此开通；患者请使用邮箱自助注册。",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            Spacer(Modifier.height(8.dp))
            RoleField("姓名", realName) { realName = it }
            RoleField("手机号（11 位，用于登录）", phone, KeyboardType.Phone) { phone = it }
            Spacer(Modifier.height(8.dp))
            Text("角色", style = MaterialTheme.typography.labelMedium, color = Muted)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("DOCTOR" to "医生", "PHARMACIST" to "药房", "ADMIN" to "管理员").forEach { (code, label) ->
                    FilterChip(
                        selected = roleCode == code,
                        onClick = { roleCode = code },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Pine,
                            selectedLabelColor = Mint,
                            labelColor = Muted,
                        ),
                    )
                }
            }
            if (roleCode == "DOCTOR") {
                RoleField("科室（如：心血管内科）", dept) { dept = it }
                RoleField("号别（如：普通号 / 专家号）", level) { level = it }
            }
            RoleField("初始密码（8~64 位，含字母与数字）", password, isPassword = true) { password = it }
            if (error.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(error, style = MaterialTheme.typography.labelSmall, color = BrandRed)
            }
            Spacer(Modifier.height(12.dp))
            HisPrimaryButton(
                text = if (ui.busy) "开通中…" else "开通账号",
                enabled = !ui.busy,
                onClick = {
                    error = ""
                    vm.createStaffAccount(
                        realName = realName,
                        phoneNumber = phone,
                        roleCode = roleCode,
                        deptName = dept,
                        registLevel = level,
                        password = password,
                    ) { ok, err ->
                        if (ok) {
                            realName = ""
                            phone = ""
                            dept = ""
                            level = ""
                            password = ""
                            onCreated()
                        } else {
                            error = err
                        }
                    }
                },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun UserRow(user: UserSummaryDto, vm: AppViewModel, onEdit: () -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    var showToggleConfirm by remember { mutableStateOf(false) }
    val enabled = user.enabled != false
    val displayName = user.realName?.ifBlank { user.username }.orEmpty().ifBlank { "未命名用户" }

    Box {
        HisCard(
            modifier = Modifier.combinedClickable(
                onClick = {},
                onLongClick = { menuOpen = true },
            ),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            user.realName?.ifBlank { user.username }.orEmpty().ifBlank { "未命名用户" },
                            style = MaterialTheme.typography.titleSmall,
                            color = Ink,
                        )
                        Spacer(Modifier.width(8.dp))
                        Pill(text = vm.roleLabel(user.roleCode))
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        listOfNotNull(
                            user.loginCode?.takeIf { it.isNotBlank() }?.let { "账号 $it" },
                            user.phoneNumber?.takeIf { it.isNotBlank() },
                            user.email?.takeIf { it.isNotBlank() },
                            user.doctorId?.takeIf { it.isNotBlank() }?.let { "医生编码 $it" },
                        ).joinToString(" · ").ifBlank { "未填写联系方式" },
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Pill(
                        text = if (user.enabled == false) "已停用" else "已启用",
                        containerColor = if (user.enabled == false) CreamDeep else MintSoft,
                        contentColor = if (user.enabled == false) Muted else Pine,
                    )
                    Spacer(Modifier.height(6.dp))
                    ActionPill("编辑", primary = false, onClick = onEdit)
                }
            }
        }

        DropdownMenu(
            expanded = menuOpen,
            onDismissRequest = { menuOpen = false },
            containerColor = Paper,
        ) {
            DropdownMenuItem(
                text = {
                    Text(
                        if (enabled) "停用账号" else "启用账号",
                        fontSize = 13.sp,
                        color = if (enabled) BrandRed else Pine,
                    )
                },
                onClick = {
                    menuOpen = false
                    showToggleConfirm = true
                },
            )
        }
    }

    if (showToggleConfirm) {
        val action = if (enabled) "停用" else "启用"
        AlertDialog(
            onDismissRequest = { showToggleConfirm = false },
            containerColor = Paper,
            shape = RoundedCornerShape(22.dp),
            title = { Text("${action}账号", style = MaterialTheme.typography.titleLarge, color = Ink) },
            text = {
                Text(
                    if (enabled) {
                        "确定停用「$displayName」的账号吗？停用后该账号将无法继续登录。"
                    } else {
                        "确定启用「$displayName」的账号吗？启用后该账号可恢复登录。"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ink,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showToggleConfirm = false
                        val id = user.id
                        if (id != null) {
                            vm.updateUserStatus(id, if (enabled) "REJECTED" else "ACTIVE")
                        }
                    },
                ) {
                    Text("确认$action", color = if (enabled) BrandRed else Pine, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showToggleConfirm = false }) {
                    Text("取消", color = Muted)
                }
            },
        )
    }
}

@Composable
private fun EditUserOverlay(ui: AppUiState, vm: AppViewModel, user: UserSummaryDto, onClose: () -> Unit) {
    val dir = ui.staff.doctorsDir.firstOrNull { it.doctorId == user.doctorId || it.userId == user.id }
    var roleCode by remember(user.id) { mutableStateOf(user.roleCode ?: "PATIENT") }
    var enabled by remember(user.id) { mutableStateOf(user.enabled != false) }
    var dept by remember(user.id) { mutableStateOf(dir?.deptName.orEmpty()) }
    var level by remember(user.id) { mutableStateOf(dir?.registLevel.orEmpty()) }
    var error by remember(user.id) { mutableStateOf("") }
    var busy by remember(user.id) { mutableStateOf(false) }
    var resetConfirm by remember(user.id) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink.copy(alpha = 0.45f))
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        HisCard(containerColor = Paper) {
            Column(modifier = Modifier.heightIn(max = 600.dp).verticalScroll(rememberScrollState())) {
                Eyebrow("EDIT ACCOUNT")
                Text("编辑账号 · ${user.realName.orEmpty()}", style = MaterialTheme.typography.titleLarge, color = Ink)
                Text(
                    "登录编码 ${user.loginCode.orEmpty().ifBlank { "-" }} · ${user.phoneNumber ?: user.email ?: "未填写联系方式"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
                Spacer(Modifier.height(10.dp))
                Text("角色", style = MaterialTheme.typography.labelMedium, color = Muted)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ADMIN" to "管理员", "DOCTOR" to "医生", "PHARMACIST" to "药房", "PATIENT" to "患者").forEach { (code, label) ->
                        FilterChip(
                            selected = roleCode == code,
                            onClick = { roleCode = code },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Pine,
                                selectedLabelColor = Mint,
                                labelColor = Muted,
                            ),
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("账号启用", style = MaterialTheme.typography.titleSmall, color = Ink)
                        Text(
                            if (enabled) "启用后可正常登录" else "停用后该账号无法登录（已有会话失效）",
                            style = MaterialTheme.typography.labelSmall,
                            color = Muted,
                        )
                    }
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
                if (roleCode == "DOCTOR") {
                    Spacer(Modifier.height(4.dp))
                    RoleField("科室（医生必填）", dept) { dept = it }
                    RoleField("号别（医生必填，如：普通号 / 专家号）", level) { level = it }
                }
                if (error.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(error, style = MaterialTheme.typography.labelSmall, color = BrandRed)
                }
                Spacer(Modifier.height(12.dp))
                HisPrimaryButton(
                    text = if (busy) "保存中…" else "保存修改",
                    enabled = !busy,
                    onClick = {
                        busy = true
                        error = ""
                        vm.updateUserRole(
                            id = user.id ?: 0,
                            roleCode = roleCode,
                            enabled = enabled,
                            deptName = dept.trim().takeIf { it.isNotBlank() },
                            registLevel = level.trim().takeIf { it.isNotBlank() },
                        ) { ok, err ->
                            busy = false
                            if (ok) onClose() else error = err
                        }
                    },
                )
                Spacer(Modifier.height(8.dp))
                HisGhostButton(text = "取消", onClick = onClose, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                Text(
                    "重置密码（将密码恢复为默认口令 123456，并强制该用户重新登录）",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )
                Spacer(Modifier.height(4.dp))
                HisGhostButton(
                    text = if (resetConfirm) "确认重置为 123456" else "重置该账号密码",
                    onClick = {
                        if (!resetConfirm) {
                            resetConfirm = true
                        } else {
                            resetConfirm = false
                            vm.adminResetPassword(user.id ?: 0) { ok, err ->
                                if (ok) {
                                    onClose()
                                } else {
                                    error = err
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun RoleField(
    label: String,
    value: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
    )
}