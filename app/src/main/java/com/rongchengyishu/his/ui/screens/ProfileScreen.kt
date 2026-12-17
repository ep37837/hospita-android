package com.rongchengyishu.his.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rongchengyishu.his.BuildConfig
import com.rongchengyishu.his.data.UserPrefs
import com.rongchengyishu.his.data.demo.NotificationStore
import com.rongchengyishu.his.data.model.User
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.Badge
import com.rongchengyishu.his.ui.components.DividerLine
import com.rongchengyishu.his.ui.components.DoctorAvatar
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.SectionHeader
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.MintSoft
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine
import java.io.File

@Composable
fun ProfileScreen(ui: AppUiState, vm: AppViewModel, onNavigate: (String) -> Unit) {
    val user = ui.session?.user
    val isPatient = user?.roleCode.equals("PATIENT", true)
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    val account = user?.loginCode?.takeIf { it.isNotBlank() }
        ?: user?.email?.takeIf { it.isNotBlank() }
        ?: user?.phoneNumber?.takeIf { it.isNotBlank() }
        ?: user?.username?.takeIf { it.isNotBlank() }
        ?: "-"

    // 相册选头像（课程实验）：把所选图片复制到应用私有目录，路径记在 SharedPreferences。
    val context = LocalContext.current
    val userPrefs = remember { UserPrefs.get(context) }
    var avatarRefresh by remember { mutableStateOf(0) }
    val avatarPath = remember(user?.id, avatarRefresh) {
        user?.let { userPrefs.avatarPath(it.id) }
    }
    val pickAvatar = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        val target = user
        if (uri != null && target != null) {
            val copied = runCatching {
                val dest = File(context.filesDir, "avatar_${target.id}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                } ?: error("无法读取所选图片")
                userPrefs.saveAvatarPath(target.id, dest.absolutePath)
            }
            if (copied.isSuccess) {
                avatarRefresh++
                android.widget.Toast.makeText(context, "头像已更新", android.widget.Toast.LENGTH_SHORT).show()
            } else {
                android.widget.Toast.makeText(context, "头像更新失败，请重试", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ProfileHero(
                user = user,
                account = account,
                demo = ui.session?.demo == true,
                avatarPath = avatarPath,
                canPickAvatar = isPatient,
                onPickAvatar = {
                    pickAvatar.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                },
                onEdit = { onNavigate("profile-edit") },
            )
        }

        // 预约/打卡/问诊是患者专属数据，医生与药房不展示。
        if (isPatient) {
            item {
                HisCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                    ) {
                        StatItem("预约", "${ui.appointments.size}") { onNavigate("appointments") }
                        StatItem("今日打卡", "${ui.checkIns.size}") { onNavigate("medication") }
                        StatItem("问诊消息", "${ui.messages.size}") { onNavigate("consult") }
                    }
                }
            }

            item {
                SectionHeader(title = "就医档案", eyebrow = "RECORDS")
            }
            item {
                HisCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)) {
                    MenuRow(
                        Icons.Filled.History,
                        "就诊记录",
                    ) { onNavigate("records-visits") }
                    DividerLine()
                    MenuRow(
                        Icons.Filled.Description,
                        "我的处方",
                    ) { onNavigate("records-rx") }
                    DividerLine()
                    MenuRow(
                        Icons.Filled.Assessment,
                        "检查检验报告",
                    ) { onNavigate("reports") }
                    DividerLine()
                    MenuRow(
                        Icons.Filled.ReceiptLong,
                        "费用与发票",
                    ) { onNavigate("billing") }
                }
            }
            item {
                HisCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)) {
                    MenuRow(
                        Icons.Filled.People,
                        "就诊人管理",
                    ) { onNavigate("family") }
                }
            }
        }

        item {
            SectionHeader(title = "服务与设置", eyebrow = "SERVICES")
        }
        item {
            HisCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)) {
                if (isPatient) {
                    MenuRow(
                        Icons.Filled.Notifications,
                        "消息与通知",
                        "用药提醒、医生回复提醒",
                    ) { onNavigate("patient-settings") }
                    DividerLine()
                    val unread = NotificationStore.unreadCount(user?.realName ?: "")
                    MenuRow(
                        Icons.Filled.Notifications,
                        "消息中心",
                        if (unread > 0) "$unread 条未读" else null,
                    ) { onNavigate("notifications") }
                    DividerLine()
                }
                MenuRow(
                    Icons.Filled.QrCodeScanner,
                    "扫一扫",
                ) { onNavigate("qr-scan") }
                DividerLine()
                MenuRow(
                    Icons.Filled.Settings,
                    "连接与通用设置",
                ) { onNavigate("settings") }
                DividerLine()
                MenuRow(
                    Icons.Filled.HelpOutline,
                    "帮助与反馈",
                ) { onNavigate("help") }
                DividerLine()
                MenuRow(
                    Icons.Filled.Info,
                    "关于蓉城医家",
                    "v${BuildConfig.VERSION_NAME}",
                ) { showAboutDialog = true }
            }
        }

        item {
            SectionHeader(title = "账号与安全", eyebrow = "ACCOUNT")
        }
        item {
            HisCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)) {
                MenuRow(
                    Icons.Filled.Lock,
                    "修改密码",
                ) { showPasswordDialog = true }
                DividerLine()
                MenuRow(
                    Icons.Filled.VerifiedUser,
                    "实名与账号安全",
                ) { onNavigate("account-security") }
            }
        }

        item {
            OutlinedButton(
                onClick = { vm.logout() },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("退出登录")
            }
        }

        item {
            Text(
                "蓉城医家 · 教学演示项目 v${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            )
        }
    }

    if (showPasswordDialog) {
        ChangePasswordDialog(vm) { showPasswordDialog = false }
    }
    if (showAboutDialog) {
        AboutDialog { showAboutDialog = false }
    }
}

@Composable
private fun ProfileHero(
    user: User?,
    account: String,
    demo: Boolean,
    avatarPath: String?,
    canPickAvatar: Boolean,
    onPickAvatar: () -> Unit,
    onEdit: () -> Unit,
) {
    HisCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val avatarBitmap = remember(avatarPath) {
                    avatarPath?.let { path ->
                        runCatching { BitmapFactory.decodeFile(path) }.getOrNull()
                    }
                }
                // 有本地相册头像时优先圆形显示；医生保留照片头像，其余回退默认人像。
                if (avatarBitmap != null) {
                    Image(
                        bitmap = avatarBitmap.asImageBitmap(),
                        contentDescription = "我的头像",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape),
                    )
                } else if (user != null && user.roleCode.equals("DOCTOR", true)) {
                    DoctorAvatar(doctorId = user.doctorId, name = user.realName, size = 64.dp)
                } else {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(MintSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Filled.Person,
                            contentDescription = null,
                            tint = Pine,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                }
                if (canPickAvatar) {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onPickAvatar)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Filled.PhotoCamera,
                            contentDescription = null,
                            tint = Pine,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "更换头像",
                            style = MaterialTheme.typography.labelSmall,
                            color = Pine,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        user?.realName?.takeIf { it.isNotBlank() } ?: "未登录",
                        style = MaterialTheme.typography.titleLarge,
                        color = Ink,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.width(8.dp))
                    Badge(text = if (demo) "演示会话" else "已登录", positive = !demo)
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    "${user?.roleLabel ?: "患者"} · 账号 $account",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(MintSoft)
                        .clickable(onClick = onEdit)
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = null,
                        tint = Pine,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "编辑资料",
                        style = MaterialTheme.typography.labelSmall,
                        color = Pine,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper,
        shape = RoundedCornerShape(26.dp),
        title = { Text("关于蓉城医家", style = MaterialTheme.typography.titleLarge, color = Ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "蓉城医家 · 教学演示项目",
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                )
                Text(
                    "版本 v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
                Text(
                    "面向患者的智慧就医 App：挂号预约、候诊查询、用药打卡、在线咨询与智能分诊。",
                    style = MaterialTheme.typography.bodySmall,
                    color = Ink,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("知道了", color = Pine, fontWeight = FontWeight.SemiBold)
            }
        },
    )
}

@Composable
private fun ChangePasswordDialog(vm: AppViewModel, onDismiss: () -> Unit) {
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var submitting by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!submitting) onDismiss() },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(26.dp),
        title = { Text("修改密码", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = oldPassword,
                    onValueChange = { oldPassword = it },
                    label = { Text("原密码") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("新密码（8~64 位，含字母和数字）") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("确认新密码") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                )
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !submitting,
                onClick = {
                    submitting = true
                    error = null
                    vm.changePassword(oldPassword, newPassword, confirmPassword) { ok, message ->
                        submitting = false
                        if (ok) onDismiss() else error = message
                    }
                },
            ) {
                Text(if (submitting) "提交中…" else "确认修改")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !submitting) { Text("取消") }
        },
    )
}

@Composable
private fun StatItem(label: String, value: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 6.dp),
    ) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MenuRow(icon: ImageVector, title: String, subtitle: String? = null, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
    }
}