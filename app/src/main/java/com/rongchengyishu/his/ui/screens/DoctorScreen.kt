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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.data.model.DoctorRegDto
import com.rongchengyishu.his.data.model.InventoryDrugDto
import com.rongchengyishu.his.data.model.MedicalRecordDto
import com.rongchengyishu.his.data.model.MedicationItemDto
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.HisGhostButton
import com.rongchengyishu.his.ui.components.HisPrimaryButton
import com.rongchengyishu.his.ui.theme.BrandAmber
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.LineSoft
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.MintSoft
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine

/** 医生工作台：真实接诊队列、签到、诊断开方、病历、排班与 AI 建议。 */
@Composable
fun DoctorScreen(
    ui: AppUiState,
    vm: AppViewModel,
    onNavigate: (String) -> Unit = {},
) {
    var statusFilter by remember { mutableStateOf<Int?>(null) }
    var editing by remember { mutableStateOf<DoctorRegDto?>(null) }
    var recordTarget by remember { mutableStateOf<Int?>(null) }
    val checkedInIds = remember { mutableStateListOf<Int>() }

    LaunchedEffect(ui.session?.user?.id, statusFilter) {
        vm.loadDoctorWorkbench(statusFilter)
    }

    val me = ui.session?.user
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Eyebrow("医生工作台")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    me?.realName?.takeIf { it.isNotBlank() } ?: "医生",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Ink,
                )
                Text(
                    "${me?.doctorId?.takeIf { it.isNotBlank() } ?: me?.loginCode.orEmpty()} · 今日接诊",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
            TextButton(onClick = { onNavigate("doctor-consult") }) {
                Text("在线咨询", color = Pine, fontWeight = FontWeight.SemiBold)
            }
        }

        if (ui.doctorSchedules.isNotEmpty()) {
            HisCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.EventAvailable, null, tint = Pine, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("我的排班", style = MaterialTheme.typography.titleMedium, color = Ink)
                }
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ui.doctorSchedules.take(6)) { row ->
                        Column(
                            Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (row.remaining > 0) MintSoft.copy(alpha = 0.5f) else Paper)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Text(row.workDate.takeLast(5), style = MaterialTheme.typography.labelMedium, color = Ink)
                            Text("${row.periodLabel} 余 ${row.remaining}", style = MaterialTheme.typography.labelSmall, color = Muted)
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterPill("全部", statusFilter == null) { statusFilter = null }
            FilterPill("待就诊", statusFilter == 1) { statusFilter = 1 }
            FilterPill("已看诊", statusFilter == 2) { statusFilter = 2 }
            FilterPill("已取药", statusFilter == 3) { statusFilter = 3 }
        }

        if (ui.doctorQueueLoading) {
            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Pine)
            }
        } else if (ui.doctorQueue.isEmpty()) {
            HisCard {
                Text("当前没有${if (statusFilter == 1) "待就诊" else ""}患者", style = MaterialTheme.typography.bodyMedium, color = Muted)
                Spacer(Modifier.height(4.dp))
                Text("患者挂号后会自动出现在这里", style = MaterialTheme.typography.bodySmall, color = Muted.copy(alpha = 0.7f))
            }
        } else {
            ui.doctorQueue.forEach { reg ->
                QueueCard(
                    reg = reg,
                    checkedIn = checkedInIds.contains(reg.id) || !reg.checkInAt.isNullOrBlank(),
                    onCheckIn = { vm.doctorCheckIn(reg.id) { checkedInIds.add(reg.id) } },
                    onOpen = { editing = reg },
                    onRecord = { recordTarget = reg.patientUserId },
                )
            }
        }
        Spacer(Modifier.height(18.dp))
    }

    editing?.let { reg ->
        PrescribeDialog(
            reg = reg,
            ui = ui,
            vm = vm,
            onDismiss = { editing = null },
        )
    }

    recordTarget?.let { patientUserId ->
        PatientRecordDialog(
            patientUserId = patientUserId,
            ui = ui,
            vm = vm,
            onDismiss = { recordTarget = null },
        )
    }

    LaunchedEffect(recordTarget) {
        if (recordTarget != null) vm.loadDoctorRecord(recordTarget!!)
    }
}

@Composable
private fun MiniChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) Pine else Paper)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Mint else Muted,
        )
    }
}

@Composable
private fun FilterPill(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) Pine else Paper)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 7.dp),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Mint else Muted,
        )
    }
}

@Composable
private fun QueueCard(
    reg: DoctorRegDto,
    checkedIn: Boolean,
    onCheckIn: () -> Unit,
    onOpen: () -> Unit,
    onRecord: () -> Unit,
) {
    HisCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(42.dp).clip(CircleShape).background(MintSoft),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    reg.realname.take(1).ifBlank { "患" },
                    style = MaterialTheme.typography.titleMedium,
                    color = Pine,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(reg.realname.ifBlank { "患者" }, style = MaterialTheme.typography.titleMedium, color = Ink)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${reg.gender.ifBlank { "未知" }} · ${reg.age?.let { "$it 岁" } ?: "年龄未知"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    "${reg.deptName} · ${reg.slotTime ?: "待安排"} · ${reg.visitStateLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!reg.diagnosis.isNullOrBlank()) {
                    Text("诊断：${reg.diagnosis}", style = MaterialTheme.typography.labelSmall, color = BrandAmber, maxLines = 1)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HisGhostButton("查看病历", Modifier.weight(1f), onRecord)
            val today = java.time.LocalDate.now().toString()
            if (reg.visitState == 1 && reg.registDate == today && !checkedIn) {
                HisGhostButton("签到", Modifier.weight(0.6f), onCheckIn)
            } else if (checkedIn) {
                Text(
                    "已签到 · 待诊",
                    style = MaterialTheme.typography.labelMedium,
                    color = Pine,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MintSoft)
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                )
            }
            if (reg.visitState == 1 && checkedIn) {
                Text(
                    reg.queueLabel ?: "排队中",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MintSoft)
                        .padding(horizontal = 8.dp, vertical = 9.dp),
                )
            }
            HisPrimaryButton(
                if (reg.visitState == 1) "接诊开方" else "查看接诊",
                Modifier.weight(1f),
                onClick = onOpen,
            )
        }
    }
}

/** 接诊开方：诊断 + 药品字典搜索 + 结构化用法 + AI 建议 + 病历。 */
@Composable
private fun PrescribeDialog(
    reg: DoctorRegDto,
    ui: AppUiState,
    vm: AppViewModel,
    onDismiss: () -> Unit,
) {
    var diagnosis by remember { mutableStateOf(reg.diagnosis.orEmpty()) }
    var keyword by remember { mutableStateOf("") }
    var recordOpen by remember { mutableStateOf(false) }
    val picked = remember { mutableStateListOf<MedicationItemDto>() }
    val symptom = remember { mutableStateOf("") }

    LaunchedEffect(Unit) { vm.searchDoctorDrugs("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper,
        title = {
            Column {
                Text("接诊 · ${reg.realname}", color = Ink, fontWeight = FontWeight.SemiBold)
                Text(
                    "${reg.deptName} · ${reg.slotTime ?: "待安排"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )
            }
        },
        text = {
            Column(
                Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HisGhostButton("查看病历", Modifier.weight(1f)) {
                        recordOpen = true
                        reg.patientUserId?.let { vm.loadDoctorRecord(it) }
                    }
                    HisGhostButton("AI 用药建议", Modifier.weight(1f)) {
                        vm.requestDoctorAdvice(
                            patientName = reg.realname,
                            gender = reg.gender,
                            age = reg.age?.toString().orEmpty(),
                            diagnosis = diagnosis,
                            symptom = symptom.value.ifBlank { "医生工作台接诊，未另行填写症状" },
                        )
                    }
                }

                OutlinedTextField(
                    value = diagnosis,
                    onValueChange = { diagnosis = it },
                    label = { Text("诊断结论") },
                    placeholder = { Text("如：上呼吸道感染") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors(),
                )

                if (ui.doctorAdviceLoading) {
                    Text("AI 正在生成用药建议…", style = MaterialTheme.typography.bodySmall, color = Muted)
                }
                ui.doctorAdvice?.let { advice ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MintSoft.copy(alpha = 0.45f))
                            .padding(10.dp),
                    ) {
                        Text(advice, style = MaterialTheme.typography.bodySmall, color = Pine)
                    }
                }

                if (picked.isNotEmpty()) {
                    Text("处方药品 · 用法用量", style = MaterialTheme.typography.labelLarge, color = Ink)
                    picked.forEachIndexed { index, item ->
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Cream)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(item.medicationName, style = MaterialTheme.typography.bodyMedium, color = Ink)
                                    Text(
                                        "${item.dosage} · ${item.frequencyLabel} · ${item.quantity} ${item.unit ?: ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Muted,
                                    )
                                }
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = "移除",
                                    tint = Muted,
                                    modifier = Modifier.size(17.dp).clickable { picked.removeAt(index) },
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("1片", "2片", "1粒", "1袋").forEach { d ->
                                    MiniChip(d, item.dosage == d) {
                                        picked[index] = item.copy(dosage = d)
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(
                                    Triple("QD", "每日1次", 1),
                                    Triple("BID", "每日2次", 2),
                                    Triple("TID", "每日3次", 3),
                                ).forEach { (code, label, perDay) ->
                                    MiniChip(label, item.frequencyCode == code) {
                                        picked[index] = item.copy(
                                            frequencyCode = code,
                                            frequencyLabel = label,
                                            frequencyPerDay = perDay,
                                            quantity = maxOf(item.quantity, perDay * 3),
                                            instructions = "$label · 连用 3 天",
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = keyword,
                        onValueChange = {
                            keyword = it
                            vm.searchDoctorDrugs(it)
                        },
                        placeholder = { Text("搜索药品，如 阿莫西林") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors(),
                    )
                }

                ui.doctorDrugs.take(8).forEach { drug ->
                    DrugRow(drug) {
                        if (picked.none { it.medicationInventoryId == drug.id }) {
                            picked.add(drug.toItem())
                        }
                    }
                }
                if (ui.doctorDrugs.isEmpty()) {
                    Text("无匹配药品", style = MaterialTheme.typography.bodySmall, color = Muted)
                }
            }
        },
        confirmButton = {
            HisPrimaryButton(
                if (ui.doctorSaving) "保存中…" else "保存接诊并开方",
                enabled = !ui.doctorSaving && diagnosis.isNotBlank(),
            ) {
                vm.saveDoctorVisit(reg.id, diagnosis.trim(), picked.toList()) { ok ->
                    if (ok) onDismiss()
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消", color = Muted) }
        },
    )

    if (recordOpen) {
        PatientRecordDialog(
            patientUserId = reg.patientUserId,
            ui = ui,
            vm = vm,
            onDismiss = { recordOpen = false },
        )
        LaunchedEffect(Unit) { reg.patientUserId?.let { vm.loadDoctorRecord(it) } }
    }
}

@Composable
private fun DrugRow(drug: InventoryDrugDto, onAdd: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (drug.stockQuantity > 0) Paper else Cream)
            .clickable(enabled = drug.stockQuantity > 0) { onAdd() }
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(drug.medicationName, style = MaterialTheme.typography.bodyMedium, color = Ink)
                if (drug.lowStock) {
                    Spacer(Modifier.width(6.dp))
                    Text("低库存", style = MaterialTheme.typography.labelSmall, color = BrandAmber)
                }
            }
            Text(
                listOf(drug.specification, "库存 ${drug.stockQuantity}", drug.usageNotes)
                    .filter { it.isNotBlank() }
                    .joinToString(" · "),
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text("¥${"%.2f".format(drug.unitPrice)}", style = MaterialTheme.typography.labelSmall, color = Muted)
        Spacer(Modifier.width(8.dp))
        Icon(Icons.Filled.Add, contentDescription = "添加", tint = Pine, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun PatientRecordDialog(
    patientUserId: Int?,
    ui: AppUiState,
    vm: AppViewModel,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper,
        title = { Text("患者病历", color = Ink, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                if (ui.doctorRecordLoading) {
                    Text("加载中…", color = Muted)
                }
                val record = ui.doctorRecord
                if (record == null) {
                    Text("暂无病历记录", color = Muted)
                } else {
                    record.patient?.let { p ->
                        Text(
                            "${p.name} · ${p.gender} · ${p.age?.let { "$it 岁" } ?: "年龄未知"}",
                            style = MaterialTheme.typography.titleSmall,
                            color = Ink,
                        )
                        if (p.allergyHistory.isNotBlank()) {
                            Text("过敏史：${p.allergyHistory}", style = MaterialTheme.typography.labelSmall, color = BrandAmber)
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                    val visits = record.visits.orEmpty()
                    if (visits.isEmpty()) {
                        Text("暂无历史就诊", style = MaterialTheme.typography.bodySmall, color = Muted)
                    }
                    visits.take(12).forEach { v ->
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Cream)
                                .padding(10.dp),
                        ) {
                            Text(
                                "${v.visitDate} · ${v.deptName} · ${v.doctorName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Ink,
                            )
                            if (v.chiefComplaint.isNotBlank()) {
                                Text("主诉：${v.chiefComplaint}", style = MaterialTheme.typography.labelSmall, color = Muted)
                            }
                            if (v.diagnosis.isNotBlank()) {
                                Text("诊断：${v.diagnosis}", style = MaterialTheme.typography.labelSmall, color = Pine)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("关闭", color = Pine) }
        },
    )
    LaunchedEffect(patientUserId) {
        if (patientUserId != null && ui.doctorRecord == null) vm.loadDoctorRecord(patientUserId)
    }
}

@Composable
private fun fieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = Paper,
    unfocusedContainerColor = Paper,
    focusedIndicatorColor = Pine,
    unfocusedIndicatorColor = LineSoft,
    cursorColor = Pine,
)

private fun InventoryDrugDto.toItem(): MedicationItemDto = MedicationItemDto(
    medicationInventoryId = id,
    medicationName = medicationName,
    dosage = "1 ${unit.ifBlank { "片" }}",
    quantity = 6,
    frequencyCode = "BID",
    frequencyLabel = "每日两次",
    frequencyPerDay = 2,
    instructions = usageNotes.takeIf { it.isNotBlank() },
    unit = unit,
    unitPrice = unitPrice,
)