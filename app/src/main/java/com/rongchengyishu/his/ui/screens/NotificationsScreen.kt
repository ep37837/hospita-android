package com.rongchengyishu.his.ui.screens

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.data.chat.RealtimeChat
import com.rongchengyishu.his.data.demo.NotificationStore
import com.rongchengyishu.his.data.model.ConsultSessionDto
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.DoctorAvatar
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.doctorCodeByName
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.components.SectionHeader
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamOnPine
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.MintSoft
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine
import com.rongchengyishu.his.ui.theme.PineDeep

/**
 * 消息中心：直接读后端在线咨询的真实数据（会话列表 + 未读数），
 * 医生回复与患者追问都会在这里出现；点条目进入对应会话。
 */
@Composable
fun NotificationsScreen(
    ui: AppUiState,
    vm: AppViewModel,
    onOpenConsult: (String) -> Unit,
    onOpenMedication: () -> Unit,
) {
    val session = ui.session ?: return
    val user = session.user
    val isPatient = user.roleCode.equals("PATIENT", true)
    val appContext = LocalContext.current.applicationContext

    // 进页面即绑定实时通道并刷新一次，保证未读数与会话列表是最新的
    LaunchedEffect(user.id, ui.config.baseUrl) {
        RealtimeChat.bind(ui.config.baseUrl, session.token, user, appContext)
        RealtimeChat.refresh()
        vm.loadAnnouncements()
    }

    val remote = if (isPatient) {
        RealtimeChat.sessions.filter { it.patientUserId == user.id }
    } else {
        RealtimeChat.sessions.filter { it.doctorUserId == user.id }
    }
    val unreadSessions = remote.filter { isUnread(it, isPatient) }
    // 配药提醒暂时仍是本地演示数据，没有后端来源时不展示，避免和真实消息混在一起
    val localNotes = NotificationStore.forPatient(user.realName).filter { !it.read }
    // 页头只报这里真正列出来的条数，避免和下方列表对不上
    val unread = unreadSessions.size + localNotes.size

    // 历史咨询按「对方」归档：同一个医生/患者的多次会话只占一张卡片，像微信一样点进去翻
    var historyPerson by remember { mutableStateOf<String?>(null) }
    var historyQuery by remember { mutableStateOf("") }
    val historyGroups = remote
        .groupBy { counterpartOf(it, isPatient) }
        .map { (name, sessions) -> name to sessions.sortedByDescending { it.repliedAt ?: it.createdAt } }
        .sortedByDescending { it.second.first().repliedAt ?: it.second.first().createdAt }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.verticalGradient(listOf(PineDeep, Pine)))
                    .padding(18.dp),
            ) {
                Column {
                    Eyebrow("MESSAGE CENTER", color = MintSoft)
                    Spacer(Modifier.height(6.dp))
                    Text("消息中心", color = CreamOnPine, fontSize = 24.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (unread > 0) "有 $unread 条未读消息，医生回复会实时提醒你" else "医生回复与用药安排会在这里通知你",
                        color = CreamOnPine.copy(alpha = 0.72f),
                        fontSize = 12.sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (RealtimeChat.connected) Mint else Paper),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (RealtimeChat.connected) "消息实时同步中" else "实时通道连接中…",
                            color = MintSoft,
                            fontSize = 11.sp,
                        )
                    }
                }
            }
        }

        item { SectionHeader("消息通知", subtitle = "来自院方服务器的未读消息", eyebrow = "NOTIFICATIONS") }
        if (ui.announcements.isNotEmpty()) {
            item { SectionHeader("院方公告", subtitle = "管理员发布的最新通知", eyebrow = "ANNOUNCEMENTS") }
            items(ui.announcements, key = { "ann-" + it.id }) { ann ->
                HisCard {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                ann.title.orEmpty(),
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleSmall,
                                color = Ink,
                            )
                            Pill(text = if (ann.targetRole == "ALL") "全员" else "我的角色", containerColor = MintSoft, contentColor = Pine)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(ann.content.orEmpty(), style = MaterialTheme.typography.bodySmall, color = Muted)
                    }
                }
            }
        }
        if (unreadSessions.isEmpty() && localNotes.isEmpty()) {
            item {
                HisCard {
                    Text(
                        "暂时没有新消息。医生回复后，会在这里提醒你。",
                        color = Muted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }
        items(unreadSessions, key = { "unread-" + it.id }) { s ->
            HisCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            RealtimeChat.markRead(s.id)
                            onOpenConsult(s.id.toString())
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    if (isPatient) {
                        DoctorAvatar(
                            doctorId = doctorCodeByName(s.doctorName),
                            name = s.doctorName.ifBlank { "医生" },
                            size = 40.dp,
                            fontSize = 16.sp,
                        )
                    } else {
                        DoctorAvatar(
                            doctorId = null,
                            name = s.patientName.ifBlank { "患" },
                            size = 40.dp,
                            fontSize = 16.sp,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (isPatient) "医生回复 · ${s.doctorName.ifBlank { "医生" }}"
                                else "${s.patientName.ifBlank { "患者" }} 的追问",
                                color = Ink,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.width(8.dp))
                            Box(
                                Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Pine),
                            )
                            Spacer(Modifier.weight(1f))
                            Text(prettyTime(s.repliedAt ?: s.createdAt), color = Muted, fontSize = 11.sp)
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(previewOf(s, isPatient), color = Muted, fontSize = 12.sp, maxLines = 2)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Pill("在线咨询", containerColor = MintSoft, contentColor = Pine)
                            Pill("未读", containerColor = Paper, contentColor = Muted)
                        }
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Muted,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
        items(localNotes, key = { "note-" + it.id }) { n ->
            val isConsult = n.type == "CONSULT"
            HisCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            NotificationStore.markRead(n.id)
                            if (isConsult && n.threadId != null) onOpenConsult(n.threadId) else onOpenMedication()
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    if (isConsult) {
                        val doctorName = n.title.substringBefore("医生回复").trim()
                        DoctorAvatar(
                            doctorId = doctorCodeByName(doctorName),
                            name = doctorName.ifBlank { "医生" },
                            size = 40.dp,
                            fontSize = 16.sp,
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Paper),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("💊", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(n.title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.weight(1f))
                            Text(n.time, color = Muted, fontSize = 11.sp)
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(n.body, color = Muted, fontSize = 12.sp)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Pill(
                                if (isConsult) "医生回复" else "配药通知",
                                containerColor = MintSoft,
                                contentColor = Pine,
                            )
                            Pill("未读", containerColor = Paper, contentColor = Muted)
                        }
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Muted,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        item { SectionHeader("历史咨询", subtitle = "按对方归档，点⋯可查找往期会话", eyebrow = "CONSULT HISTORY") }
        if (remote.isEmpty()) {
            item {
                HisCard {
                    Text(
                        "还没有咨询记录，去首页「在线咨询」选择科室与医生提问吧。",
                        color = Muted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }
        items(historyGroups, key = { "thread-" + it.first }) { group ->
            val latest = group.second.first()
            HisCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            RealtimeChat.markRead(latest.id)
                            onOpenConsult(latest.id.toString())
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DoctorAvatar(
                        doctorId = if (isPatient) doctorCodeByName(group.first) else null,
                        name = group.first,
                        size = 40.dp,
                        fontSize = 16.sp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                group.first,
                                color = Ink,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.width(8.dp))
                            Pill(statusLabel(latest), containerColor = MintSoft, contentColor = Pine)
                            if (group.second.size > 1) {
                                Spacer(Modifier.width(6.dp))
                                Pill("${group.second.size} 次", containerColor = Paper, contentColor = Muted)
                            }
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(previewOf(latest, isPatient), color = Muted, fontSize = 12.sp, maxLines = 1)
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(prettyTime(latest.repliedAt ?: latest.createdAt), color = Muted, fontSize = 11.sp)
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    historyQuery = ""
                                    historyPerson = group.first
                                }
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text("⋯", color = Muted, fontSize = 20.sp)
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    Icons.Outlined.Notifications,
                    contentDescription = null,
                    tint = Muted,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text("消息来自院方服务器，与网页端同步", color = Muted, fontSize = 11.sp)
            }
        }
    }

    val person = historyPerson
    if (person != null) {
        val dialogSessions = remote
            .filter { counterpartOf(it, isPatient) == person }
            .sortedByDescending { it.repliedAt ?: it.createdAt }
            .filter { s ->
                historyQuery.isBlank() ||
                    previewOf(s, isPatient).contains(historyQuery, ignoreCase = true) ||
                    s.symptomSummary.contains(historyQuery, ignoreCase = true) ||
                    s.patientMessage.contains(historyQuery, ignoreCase = true)
            }
        AlertDialog(
            onDismissRequest = { historyPerson = null },
            title = { Text("与 $person 的历史咨询", fontSize = 16.sp) },
            text = {
                Column {
                    OutlinedTextField(
                        value = historyQuery,
                        onValueChange = { historyQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall,
                        placeholder = { Text("搜索症状或对话内容", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    if (dialogSessions.isEmpty()) {
                        Text("没有匹配的历史会话", color = Muted, fontSize = 12.sp)
                    } else {
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 320.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            items(dialogSessions, key = { "hist-" + it.id }) { s ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            historyPerson = null
                                            RealtimeChat.markRead(s.id)
                                            onOpenConsult(s.id.toString())
                                        }
                                        .padding(vertical = 8.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                prettyTime(s.repliedAt ?: s.createdAt),
                                                color = Ink,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Pill(statusLabel(s), containerColor = MintSoft, contentColor = Pine)
                                        }
                                        Spacer(Modifier.height(3.dp))
                                        Text(previewOf(s, isPatient), color = Muted, fontSize = 12.sp, maxLines = 2)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { historyPerson = null }) { Text("关闭") }
            },
        )
    }
}

/** 未读判定：患者看「医生回复时间晚于自己上次已读时间」，医生看「还有待回复的会话」。 */
private fun isUnread(s: ConsultSessionDto, isPatient: Boolean): Boolean = if (isPatient) {
    val doctorSentAt = lastDoctorSentAt(s)
    val replyAt = doctorSentAt ?: s.repliedAt ?: s.createdAt
    val hasReply = !s.doctorReply.isNullOrBlank() || doctorSentAt != null || s.status == "REPLIED"
    hasReply && replyAt > (s.patientReadAt ?: "")
} else {
    s.isOpen && s.status == "PENDING"
}

private fun lastDoctorSentAt(s: ConsultSessionDto): String? = RealtimeChat.items[s.id]
    ?.lastOrNull { it.senderRole.equals("doctor", true) }
    ?.sentAt
    ?.takeIf { it.isNotBlank() }

/** 摘要里的 doctorReply 有时为空，明细加载过就用明细里的最后一条医生回复。 */
private fun replyOf(s: ConsultSessionDto): String? =
    s.doctorReply?.takeIf { it.isNotBlank() } ?: RealtimeChat.lastDoctorReply(s.id)

private fun previewOf(s: ConsultSessionDto, isPatient: Boolean): String {
    val reply = replyOf(s)
    if (!reply.isNullOrBlank()) return if (isPatient) "医生：$reply" else "我：$reply"
    val last = RealtimeChat.lastItem(s.id)
    if (last != null && last.content.isNotBlank()) {
        val fromDoctor = last.senderRole.equals("doctor", true)
        return when {
            fromDoctor && isPatient -> "医生：${last.content}"
            fromDoctor -> "我：${last.content}"
            isPatient -> "我：${last.content}"
            else -> "患者：${last.content}"
        }
    }
    return when {
        s.patientMessage.isNotBlank() -> if (isPatient) "我：${s.patientMessage}" else "患者：${s.patientMessage}"
        s.symptomSummary.isNotBlank() -> s.symptomSummary
        else -> "暂无消息内容"
    }
}

private fun statusLabel(s: ConsultSessionDto): String = when {
    !s.isOpen -> "已结束"
    s.status == "PENDING" -> "待回复"
    replyOf(s).isNullOrBlank() -> "待回复"
    else -> "已回复"
}

/** 历史咨询归档用的「对方」名字：患者侧是医生，医生侧是患者。 */
private fun counterpartOf(s: ConsultSessionDto, isPatient: Boolean): String =
    if (isPatient) s.doctorName.ifBlank { "医生" } else s.patientName.ifBlank { "患者" }

/** 后端时间形如 2026-12-11T20:15:03，列表里只显示月-日 时:分。 */
private fun prettyTime(raw: String): String {
    if (raw.length < 16) return raw
    val date = raw.substring(5, 10)
    val clock = raw.substring(11, 16)
    return "$date $clock"
}
