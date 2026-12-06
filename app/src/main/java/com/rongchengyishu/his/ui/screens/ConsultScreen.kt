package com.rongchengyishu.his.ui.screens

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.data.demo.ConsultMessage
import com.rongchengyishu.his.data.demo.ConsultStore
import com.rongchengyishu.his.data.demo.NotificationStore
import com.rongchengyishu.his.data.demo.ConsultThread
import com.rongchengyishu.his.data.demo.DemoData
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.HisGhostButton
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
 * 患者端在线咨询：先选科室与医生发起会话，再在会话里提问；医生端看到同一份会话并回复。
 */
@Composable
fun ConsultScreen(ui: AppUiState, vm: AppViewModel, initialThreadId: String? = null) {
    val user = ui.session?.user ?: return
    var activeId by remember(initialThreadId) { mutableStateOf(initialThreadId) }
    var picking by remember { mutableStateOf(false) }

    // 读取快照列表，消息变化时自动重组
    val threads = ConsultStore.threadsForPatient(user.id)
    val active = activeId?.let { id -> ConsultStore.threads.firstOrNull { it.id == id } }

    LaunchedEffect(active?.id) {
        if (active != null) {
            NotificationStore.markThreadRead(active.id, user.realName)
        }
    }

    when {
        active != null -> PatientChat(
            thread = active,
            onBack = { activeId = null },
            onSend = { text -> ConsultStore.send(active.id, "patient", text) },
        )

        picking -> ConsultPicker(
            onBack = { picking = false },
            onPick = { doctorId, doctorName, department ->
                val t = ConsultStore.ensureThread(user.id, user.realName, doctorId, doctorName, department)
                activeId = t.id
                picking = false
            },
        )

        else -> ConsultThreadList(
            threads = threads,
            onOpen = { activeId = it.id },
            onNew = { picking = true },
        )
    }
}

@Composable
private fun ConsultThreadList(
    threads: List<ConsultThread>,
    onOpen: (ConsultThread) -> Unit,
    onNew: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().background(Cream)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(PineDeep, Pine)))
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Column {
                Eyebrow("ONLINE CONSULT", color = MintSoft)
                Spacer(Modifier.height(6.dp))
                Text("向科室医生提问", color = CreamOnPine, fontSize = 22.sp, modifier = Modifier)
                Spacer(Modifier.height(4.dp))
                Text("选择科室与医生后开始咨询，医生会在工作台回复你", color = MintSoft, fontSize = 12.sp)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { HisPrimaryButton("发起新咨询", onClick = { onNew() }) }
            item {
                Text("我的咨询", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
            if (threads.isEmpty()) {
                item {
                    Text(
                        "还没有咨询记录，点击上方按钮选择科室与医生。",
                        color = Muted,
                        fontSize = 13.sp,
                    )
                }
            }
            items(threads, key = { it.id }) { t ->
                HisCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpen(t) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Mint),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(t.doctorName.take(1), color = Pine, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${t.doctorName} 医生 · ${t.department}", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(3.dp))
                            Text(
                                t.messages.lastOrNull()?.text ?: "开始描述你的症状",
                                color = Muted,
                                fontSize = 12.sp,
                                maxLines = 1,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(t.updatedAt, color = Muted, fontSize = 11.sp)
                            Spacer(Modifier.height(4.dp))
                            Pill("咨询", containerColor = MintSoft, contentColor = Pine)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsultPicker(
    onBack: () -> Unit,
    onPick: (doctorId: String, doctorName: String, department: String) -> Unit,
) {
    var deptId by remember { mutableStateOf(DemoData.departments.first().code) }
    val dept = DemoData.departments.firstOrNull { it.code == deptId }
    val doctors = DemoData.doctors.filter { it.departmentCode == deptId }

    Column(modifier = Modifier.fillMaxSize().background(Cream)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("← 返回", color = Pine, fontSize = 14.sp, modifier = Modifier.clickable { onBack() })
        }
        Text("选择科室", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(Modifier.height(8.dp))
        LazyRow(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(DemoData.departments, key = { it.code }) { d ->
                val selected = d.code == deptId
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) Pine else Paper)
                        .border(1.dp, LineColor, RoundedCornerShape(50))
                        .clickable { deptId = d.code }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    Text(d.name, color = if (selected) CreamOnPine else Ink, fontSize = 13.sp)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "选择 ${dept?.name ?: ""} 医生",
            color = Ink,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(doctors, key = { it.id }) { doc ->
                HisCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${doc.name}  ${doc.title}", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(4.dp))
                            Text(doc.intro, color = Muted, fontSize = 12.sp, maxLines = 2)
                        }
                        Spacer(Modifier.width(10.dp))
                        HisPrimaryButton("咨询", onClick = { onPick(doc.id, doc.name, dept?.name ?: "") }, modifier = Modifier.width(110.dp))
                    }
                }
            }
            if (doctors.isEmpty()) {
                item { Text("该科室暂无出诊医生，请选择其他科室。", color = Muted, fontSize = 13.sp) }
            }
        }
    }
}

@Composable
private fun PatientChat(thread: ConsultThread, onBack: () -> Unit, onSend: (String) -> Unit) {
    var input by remember(thread.id) { mutableStateOf("") }
    val listState = rememberLazyListState()
    LaunchedEffect(thread.messages.size) {
        if (thread.messages.isNotEmpty()) listState.animateScrollToItem(thread.messages.size - 1)
    }

    Column(modifier = Modifier.fillMaxSize().background(Cream).imePadding()) {
        ChatHeader(
            title = "${thread.doctorName} 医生 · ${thread.department}",
            subtitle = "在线问诊 · 医生在工作台回复",
            onBack = onBack,
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            state = listState,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Text("线上问诊仅提供健康咨询，急危重症请立即到院就诊或拨打 120。", color = Muted, fontSize = 11.sp)
            }
            items(thread.messages) { m -> MessageBubble(m, mine = m.from == "patient", otherLabel = "医生") }
        }
        ChatInput(input = input, onChange = { input = it }) {
            if (input.isNotBlank()) {
                onSend(input)
                input = ""
            }
        }
    }
}

/** 医生端咨询列表与回复界面。 */
@Composable
fun DoctorConsultScreen(ui: AppUiState) {
    val user = ui.session?.user ?: return
    var activeId by remember { mutableStateOf<String?>(null) }
    val threads = ConsultStore.threadsForDoctor(user.realName)
    val active = activeId?.let { id -> ConsultStore.threads.firstOrNull { it.id == id } }

    if (active != null) {
        var input by remember(active.id) { mutableStateOf("") }
        val listState = rememberLazyListState()
        LaunchedEffect(active.messages.size) {
            if (active.messages.isNotEmpty()) listState.animateScrollToItem(active.messages.size - 1)
        }
        Column(modifier = Modifier.fillMaxSize().background(Cream).imePadding()) {
            ChatHeader(
                title = "${active.patientName} · ${active.department}",
                subtitle = "患者在线咨询 · 以医生身份回复",
                onBack = { activeId = null },
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                state = listState,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(active.messages) { m -> MessageBubble(m, mine = m.from == "doctor", otherLabel = "患者") }
            }
            ChatInput(input = input, onChange = { input = it }) {
                val text = input.trim()
                if (text.isNotEmpty()) {
                    ConsultStore.send(active.id, "doctor", text)
                    NotificationStore.notifyConsultReply(active, text)
                    input = ""
                }
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize().background(Cream)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(PineDeep, Pine)))
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            ) {
                Column {
                    Eyebrow("CONSULT INBOX", color = MintSoft)
                    Spacer(Modifier.height(6.dp))
                    Text("患者咨询", color = CreamOnPine, fontSize = 22.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("患者在患者端选择你后，提问会出现在这里", color = MintSoft, fontSize = 12.sp)
                }
            }
            LazyColumn(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (threads.isEmpty()) {
                    item { Text("暂时没有患者咨询。", color = Muted, fontSize = 13.sp) }
                }
                items(threads, key = { it.id }) { t ->
                    HisCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { activeId = t.id }
                                .padding(14.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(t.patientName, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.width(8.dp))
                                Pill(t.department, containerColor = MintSoft, contentColor = Pine)
                                Spacer(Modifier.weight(1f))
                                Text(t.updatedAt, color = Muted, fontSize = 11.sp)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                (if (t.messages.lastOrNull()?.from == "patient") "患者：" else "我：") +
                                    (t.messages.lastOrNull()?.text ?: "等待患者提问"),
                                color = Muted,
                                fontSize = 12.sp,
                                maxLines = 2,
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Pill("${t.messages.size} 条消息", containerColor = Paper, contentColor = Muted)
                                if (t.messages.lastOrNull()?.from == "patient") {
                                    Pill("待回复", containerColor = Mint, contentColor = Pine)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatHeader(title: String, subtitle: String, onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(PineDeep, Pine)))
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .border(1.dp, MintSoft.copy(alpha = 0.5f), CircleShape)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center,
            ) {
                Text("←", color = CreamOnPine, fontSize = 16.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = CreamOnPine, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = MintSoft, fontSize = 11.sp)
            }
            Pill("在线", containerColor = MintSoft, contentColor = Pine)
        }
    }
}

@Composable
private fun MessageBubble(m: ConsultMessage, mine: Boolean, otherLabel: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start,
    ) {
        Column(horizontalAlignment = if (mine) Alignment.End else Alignment.Start, modifier = Modifier.fillMaxWidth(0.86f)) {
            Box(
                modifier = Modifier
                    .clip(
                        RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (mine) 16.dp else 4.dp,
                            bottomEnd = if (mine) 4.dp else 16.dp,
                        ),
                    )
                    .background(if (mine) Pine else Paper)
                    .border(if (mine) 0.dp else 1.dp, LineColor, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Text(m.text, color = if (mine) CreamOnPine else Ink, fontSize = 14.sp, lineHeight = 21.sp)
            }
            Spacer(Modifier.height(3.dp))
            Text("${if (mine) "我" else otherLabel} · ${m.time}", color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun ChatInput(input: String, onChange: (String) -> Unit, onSend: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Paper)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = input,
            onValueChange = onChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text("描述症状或咨询用药…", color = Muted, fontSize = 13.sp) },
            shape = RoundedCornerShape(50),
            maxLines = 3,
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Mint)
                .clickable { onSend() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "发送", tint = Pine)
        }
    }
}