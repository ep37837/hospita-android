package com.rongchengyishu.his.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.rongchengyishu.his.data.chat.RealtimeChat
import com.rongchengyishu.his.data.model.ConsultItemDto
import com.rongchengyishu.his.data.model.ConsultSessionDto
import com.rongchengyishu.his.data.model.DoctorOptionDto
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.doctorCodeByName
import com.rongchengyishu.his.ui.components.DoctorAvatar
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.HisPrimaryButton
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamOnPine
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.LineColor
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.MintSoft
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine
import com.rongchengyishu.his.ui.theme.PineDeep

/**
 * 患者端在线咨询（真实后端 + WebSocket 实时）。
 * 先选科室/医生发起会话，进入会话后双方消息即时到达。
 */
@Composable
fun RemoteConsultScreen(
    ui: AppUiState,
    vm: AppViewModel,
    initialThreadId: Int? = null,
    onCloseThread: () -> Unit = {},
) {
    val session = ui.session ?: return
    val user = session.user
    var activeId by remember(initialThreadId) { mutableStateOf(initialThreadId) }
    var showPicker by remember { mutableStateOf(false) }
    var pickerPhase by remember { mutableStateOf(0) }
    var pickerDept by remember { mutableStateOf<String?>(null) }
    var doctors by remember { mutableStateOf<List<DoctorOptionDto>>(emptyList()) }
    var pickerError by remember { mutableStateOf<String?>(null) }
    var actionError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(session.token, ui.config.baseUrl) {
        RealtimeChat.bind(ui.config.baseUrl, session.token, user)
    }

    val mine = RealtimeChat.sessions.filter { it.patientUserId == user.id }
    // 微信式归档：同一医生的多轮咨询合并成一张卡片，卡片取最新一次会话
    val groups: List<List<ConsultSessionDto>> = mine
        .groupBy { it.doctorUserId }
        .values
        .map { list ->
            list.sortedWith(
                compareByDescending<ConsultSessionDto> { it.createdAt }.thenByDescending { it.id },
            )
        }
        .sortedByDescending { it.first().createdAt }
    // ⋯ 弹窗当前展开的医生（null 为关闭）
    var historyDoctor by remember { mutableStateOf<Int?>(null) }
    val historySessions = historyDoctor?.let { did -> groups.firstOrNull { it.first().doctorUserId == did } }
    val active = activeId?.let { id -> RealtimeChat.sessions.firstOrNull { it.id == id } }

    if (active != null) {
        LaunchedEffect(active.id) {
            RealtimeChat.ensureItems(active.id)
            RealtimeChat.markRead(active.id)
        }
        ChatPane(
            title = "${active.doctorName} · 在线咨询",
            subtitle = "在线咨询 · 医生回复会实时到达",
            sessionId = active.id,
            items = RealtimeChat.items[active.id].orEmpty(),
            mineRole = "patient",
            otherLabel = active.doctorName.ifBlank { "医生" },
            onBack = { if (initialThreadId != null) onCloseThread() else activeId = null },
            onSend = { text -> RealtimeChat.sendMessage(active.id, text) },
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(Cream)) {
        Header(
            eyebrow = "ONLINE CONSULT",
            title = "在线咨询",
            subtitle = "选择医生后提问，医生回复会实时到达",
            connected = RealtimeChat.connected,
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                HisPrimaryButton(
                    text = if (mine.isEmpty()) "选择医生发起咨询" else "继续发起新咨询",
                    onClick = {
                        pickerError = null
                        pickerDept = null
                        pickerPhase = 0
                        showPicker = true
                        RealtimeChat.loadDoctors(
                            onLoaded = { list ->
                                doctors = list.filter { it.enabled && it.registrable }
                                    .distinctBy { it.userId }
                            },
                            onError = { pickerError = it },
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (actionError != null) {
                item {
                    Text(actionError!!, color = Color(0xFF9E3535), fontSize = 12.sp)
                }
            }
            if (mine.isEmpty()) {
                item {
                    HisCard(modifier = Modifier.fillMaxWidth()) {
                        Text("还没有咨询记录", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text("选择一位医生，描述你的不适，医生会在医生端实时收到。", color = Muted, fontSize = 12.sp)
                    }
                }
            }
            items(groups, key = { it.first().doctorUserId }) { thread ->
                val latest = thread.first()
                SessionCard(
                    title = latest.doctorName.ifBlank { "医生" },
                    dept = "在线咨询 · 共 ${thread.size} 次",
                    preview = latest.patientMessage,
                    reply = latest.doctorReply ?: RealtimeChat.lastDoctorReply(latest.id),
                    status = statusLabel(latest),
                    previewOwner = "我",
                    doctorAvatar = true,
                    onClick = {
                        actionError = null
                        activeId = latest.id
                        RealtimeChat.markRead(latest.id)
                    },
                    onMore = { historyDoctor = latest.doctorUserId },
                )
            }
        }
    }

    if (showPicker) {
        DoctorPickerDialog(
            phase = pickerPhase,
            dept = pickerDept,
            doctors = doctors,
            error = pickerError,
            onPickDept = { dept ->
                pickerDept = dept
                pickerPhase = 1
            },
            onPickDoctor = { doctor ->
                showPicker = false
                actionError = null
                RealtimeChat.createSession(doctor, "医生你好，我想咨询一下我的症状。") { id, error ->
                    if (id != null) {
                        activeId = id
                    } else if (error != null) {
                        actionError = error
                    }
                }
            },
            onDismiss = { showPicker = false },
        )
    }

    if (historySessions != null) {
        ConsultHistoryDialog(
            title = "${historySessions.first().doctorName.ifBlank { "医生" }} · 全部咨询（${historySessions.size}）",
            sessions = historySessions,
            previewOwner = "我",
            onOpen = { picked ->
                historyDoctor = null
                actionError = null
                activeId = picked.id
                RealtimeChat.markRead(picked.id)
            },
            onDismiss = { historyDoctor = null },
        )
    }
}

/** 医生端在线咨询（真实后端 + WebSocket 实时回复）。 */
@Composable
fun RemoteDoctorConsultScreen(ui: AppUiState, vm: AppViewModel) {
    val session = ui.session ?: return
    val user = session.user
    var activeId by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(session.token, ui.config.baseUrl) {
        RealtimeChat.bind(ui.config.baseUrl, session.token, user)
    }

    val all = RealtimeChat.sessions
    val active = activeId?.let { id -> all.firstOrNull { it.id == id } }
    // 微信式归档：同一患者的多轮咨询合并成一张卡片，卡片取最新一次会话
    val groups: List<List<ConsultSessionDto>> = all
        .groupBy { it.patientUserId }
        .values
        .map { list ->
            list.sortedWith(
                compareByDescending<ConsultSessionDto> { it.createdAt }.thenByDescending { it.id },
            )
        }
        .sortedByDescending { it.first().createdAt }
    // ⋯ 弹窗当前展开的患者（null 为关闭）
    var historyPatient by remember { mutableStateOf<Int?>(null) }
    val historySessions = historyPatient?.let { pid -> groups.firstOrNull { it.first().patientUserId == pid } }

    if (active != null) {
        LaunchedEffect(active.id) {
            RealtimeChat.ensureItems(active.id)
            RealtimeChat.markRead(active.id)
        }
        ChatPane(
            title = "${active.patientName} · 在线咨询",
            subtitle = "患者在线咨询 · 以医生身份回复",
            sessionId = active.id,
            items = RealtimeChat.items[active.id].orEmpty(),
            mineRole = "doctor",
            otherLabel = active.patientName.ifBlank { "患者" },
            onBack = { activeId = null },
            onSend = { text -> RealtimeChat.sendMessage(active.id, text) },
            quickReplies = listOf(
                "请问这种症状持续多久了？",
                "建议先到院做进一步检查。",
                "请按处方用药，如有不适及时联系。",
                "收到，我这边会持续关注你的情况。",
            ),
            onClose = {
                vm.closeConsultSession(active.id)
                activeId = null
            },
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(Cream)) {
        Header(
            eyebrow = "CONSULT INBOX",
            title = "患者咨询",
            subtitle = "患者发起提问后，对话会实时出现在这里",
            connected = RealtimeChat.connected,
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (all.isEmpty()) {
                item {
                    HisCard(modifier = Modifier.fillMaxWidth()) {
                        Text("暂无咨询", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text("患者选择你并发起咨询后，这里会立即出现。", color = Muted, fontSize = 12.sp)
                    }
                }
            }
            items(groups, key = { it.first().patientUserId }) { thread ->
                val latest = thread.first()
                SessionCard(
                    title = latest.patientName.ifBlank { "患者" },
                    dept = "在线咨询 · 共 ${thread.size} 次",
                    preview = latest.patientMessage,
                    reply = latest.doctorReply ?: RealtimeChat.lastDoctorReply(latest.id),
                    status = statusLabel(latest),
                    previewOwner = "患者",
                    onClick = {
                        activeId = latest.id
                        RealtimeChat.markRead(latest.id)
                    },
                    onMore = { historyPatient = latest.patientUserId },
                )
            }
        }
    }

    if (historySessions != null) {
        PatientHistoryDialog(
            patientName = historySessions.first().patientName.ifBlank { "患者" },
            sessions = historySessions,
            onOpen = { picked ->
                historyPatient = null
                activeId = picked.id
                RealtimeChat.markRead(picked.id)
            },
            onDismiss = { historyPatient = null },
        )
    }
}

/* ---------------- 通用组件 ---------------- */

private fun statusLabel(item: ConsultSessionDto): String = when {
    !item.isOpen -> "已结束"
    item.status == "PENDING" -> "待回复"
    (item.doctorReply ?: RealtimeChat.lastDoctorReply(item.id)).isNullOrBlank() -> "待回复"
    else -> "已回复"
}

@Composable
private fun Header(eyebrow: String, title: String, subtitle: String, connected: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(PineDeep, Pine)))
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Column {
            Eyebrow(eyebrow, color = MintSoft)
            Spacer(Modifier.height(6.dp))
            Text(title, color = CreamOnPine, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (connected) Mint else Color(0xFFFFC46B)),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    if (connected) "$subtitle · 实时连接中" else "$subtitle · 连接中…",
                    color = MintSoft,
                    fontSize = 11.sp,
                )
            }
        }
    }
}

@Composable
private fun SessionCard(
    title: String,
    dept: String,
    preview: String,
    reply: String?,
    status: String,
    onClick: () -> Unit,
    previewOwner: String = "我",
    doctorAvatar: Boolean = false,
    onMore: (() -> Unit)? = null,
) {
    HisCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (doctorAvatar) {
                DoctorAvatar(doctorId = doctorCodeByName(title), name = title, size = 40.dp)
            } else {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MintSoft),
                contentAlignment = Alignment.Center,
            ) {
                Text(title.take(1), color = Pine, fontWeight = FontWeight.SemiBold)
            }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(8.dp))
                    Pill(status, positive = status == "已回复" || status == "待回复")
                }
                Spacer(Modifier.height(3.dp))
                Text(dept, color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(4.dp))
                val showReply = !reply.isNullOrBlank()
                Text(
                    if (showReply) "医生：$reply" else "$previewOwner：$preview",
                    color = if (showReply) Pine else Muted,
                    fontSize = 12.sp,
                    maxLines = 1,
                )
            }
            if (onMore != null) {
                TextButton(
                    onClick = onMore,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                    modifier = Modifier.widthIn(min = 32.dp),
                ) {
                    Text("⋯", color = Muted, fontSize = 20.sp)
                }
            }
        }
    }
}

/** 医生端「⋯ 全部咨询」弹窗：以患者名作为标题。 */
@Composable
private fun PatientHistoryDialog(
    patientName: String,
    sessions: List<ConsultSessionDto>,
    onOpen: (ConsultSessionDto) -> Unit,
    onDismiss: () -> Unit,
) = ConsultHistoryDialog(
    title = "$patientName · 全部咨询（${sessions.size}）",
    sessions = sessions,
    onOpen = onOpen,
    onDismiss = onDismiss,
)

/** 通用「⋯ 全部咨询」弹窗：搜索并进入某位医生 / 患者的任意一次会话。 */
@Composable
private fun ConsultHistoryDialog(
    title: String,
    sessions: List<ConsultSessionDto>,
    onOpen: (ConsultSessionDto) -> Unit,
    onDismiss: () -> Unit,
    previewOwner: String = "患者",
) {
    var query by remember { mutableStateOf("") }
    val filtered = sessions.filter { item ->
        val q = query.trim()
        q.isEmpty() || listOf(
            item.patientMessage,
            item.doctorReply.orEmpty(),
            item.symptomSummary,
        ).any { it.contains(q, ignoreCase = true) }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Cream,
        shape = RoundedCornerShape(20.dp),
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("关闭", color = Pine, fontSize = 13.sp)
            }
        },
        title = {
            Text(
                title,
                color = Ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("搜索咨询内容", color = Muted, fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier.height(320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(filtered, key = { it.id }) { item ->
                        val reply = item.doctorReply ?: RealtimeChat.lastDoctorReply(item.id)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Paper)
                                .border(1.dp, LineColor, RoundedCornerShape(12.dp))
                                .clickable { onOpen(item) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Pill(statusLabel(item), positive = statusLabel(item) != "已结束")
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        item.createdAt.take(10),
                                        color = Muted,
                                        fontSize = 10.sp,
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    if (!reply.isNullOrBlank()) "医生：$reply" else "$previewOwner：${item.patientMessage}",
                                    color = if (!reply.isNullOrBlank()) Pine else Ink,
                                    fontSize = 12.sp,
                                    maxLines = 2,
                                )
                            }
                        }
                    }
                    if (filtered.isEmpty()) {
                        item {
                            Text("没有匹配的咨询", color = Muted, fontSize = 12.sp)
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun ChatPane(
    title: String,
    subtitle: String,
    sessionId: Int,
    items: List<ConsultItemDto>,
    mineRole: String,
    otherLabel: String,
    onBack: () -> Unit,
    onSend: (String) -> Unit,
    quickReplies: List<String> = emptyList(),
    onClose: (() -> Unit)? = null,
) {
    var input by remember(sessionId) { mutableStateOf("") }
    val listState = rememberLazyListState()
    LaunchedEffect(items.size) {
        if (items.isNotEmpty()) listState.animateScrollToItem(items.size - 1)
    }
    // 停留在会话页时，新消息直接显示在页内，不再弹通知；离开后恢复提醒
    DisposableEffect(sessionId) {
        RealtimeChat.enterSession(sessionId)
        onDispose { RealtimeChat.leaveSession(sessionId) }
    }
    Column(modifier = Modifier.fillMaxSize().background(Cream).imePadding()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(PineDeep, Pine)))
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "‹",
                color = CreamOnPine,
                fontSize = 26.sp,
                modifier = Modifier.clickable(onClick = onBack).padding(horizontal = 6.dp),
            )
            Spacer(Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = CreamOnPine, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = MintSoft, fontSize = 11.sp)
            }
            if (onClose != null) {
                Text(
                    "结束",
                    color = CreamOnPine,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, CreamOnPine.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .clickable(onClick = onClose)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            state = listState,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(items, key = { it.id }) { item ->
                MessageBubble(
                    text = item.content,
                    mine = item.senderRole.equals(mineRole, true),
                    otherLabel = otherLabel,
                    time = item.sentAt.take(16).replace('T', ' ').takeLast(5),
                )
            }
        }
        if (quickReplies.isNotEmpty()) {
            LazyRow(
                modifier = Modifier.fillMaxWidth().background(Paper),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(quickReplies) { q ->
                    Text(
                        q,
                        color = Pine,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(MintSoft)
                            .clickable { onSend(q) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Paper)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("输入消息…", color = Muted, fontSize = 13.sp) },
                shape = RoundedCornerShape(22.dp),
                maxLines = 3,
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = {
                    val text = input.trim()
                    if (text.isNotEmpty()) {
                        onSend(text)
                        input = ""
                    }
                },
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Pine),
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "发送", tint = CreamOnPine)
            }
        }
    }
}

@Composable
private fun MessageBubble(text: String, mine: Boolean, otherLabel: String, time: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (mine) Alignment.End else Alignment.Start,
    ) {
        Text(
            if (mine) "我" else otherLabel,
            color = Muted,
            fontSize = 10.sp,
            modifier = Modifier.padding(bottom = 2.dp, start = 4.dp, end = 4.dp),
        )
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (mine) MintSoft else Paper)
                .border(1.dp, LineColor, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp),
        ) {
            Column {
                Text(text, color = Ink, fontSize = 13.sp)
                Spacer(Modifier.height(3.dp))
                Text(time, color = Muted, fontSize = 9.sp, modifier = Modifier.align(Alignment.End))
            }
        }
    }
}

@Composable
private fun DoctorPickerDialog(
    phase: Int,
    dept: String?,
    doctors: List<DoctorOptionDto>,
    error: String?,
    onPickDept: (String) -> Unit,
    onPickDoctor: (DoctorOptionDto) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        HisCard(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (phase == 0) "选择科室" else (dept ?: "选择医生"),
                        color = Ink,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        if (phase == 0) "先选科室，再选医生" else "选择一位医生发起咨询",
                        color = Muted,
                        fontSize = 11.sp,
                    )
                }
                Text("关闭", color = Muted, fontSize = 12.sp, modifier = Modifier.clickable(onClick = onDismiss))
            }
            Spacer(Modifier.height(10.dp))
            if (error != null) {
                Text(error, color = Color(0xFF9E3535), fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
            }
            val depts = doctors.map { it.deptName }.filter { it.isNotBlank() }.distinct().sorted()
            if (phase == 0) {
                LazyColumn(modifier = Modifier.height(300.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(depts) { item ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Paper)
                                .border(1.dp, LineColor, RoundedCornerShape(12.dp))
                                .clickable { onPickDept(item) }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                        ) {
                            Text(item, color = Ink, fontSize = 14.sp)
                        }
                    }
                    if (depts.isEmpty()) {
                        item { Text("暂无可用医生", color = Muted, fontSize = 12.sp) }
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.height(320.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(doctors.filter { it.deptName == dept }, key = { it.userId }) { doctor ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Paper)
                                .border(1.dp, LineColor, RoundedCornerShape(12.dp))
                                .clickable { onPickDoctor(doctor) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(doctor.realName, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.width(8.dp))
                                    Pill(doctor.title.ifBlank { doctor.registLevel }, positive = true)
                                }
                                Spacer(Modifier.height(2.dp))
                                Text("${doctor.deptName} · ${doctor.doctorId}", color = Muted, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}