package com.rongchengyishu.his.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.data.model.DiagnosisItemRequestDto
import com.rongchengyishu.his.data.model.DiagnosisSaveRequestDto
import com.rongchengyishu.his.data.model.InventoryItemDto
import com.rongchengyishu.his.data.model.MedicationConflictWarningDto
import com.rongchengyishu.his.data.model.MedicationItemRequestDto
import com.rongchengyishu.his.data.model.QueueItemDto
import com.rongchengyishu.his.data.model.RegistrationRecordDto
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.DoctorAvatar
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.HisGhostButton
import com.rongchengyishu.his.ui.components.HisPrimaryButton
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
import java.math.BigDecimal
import java.math.RoundingMode

private data class RxDraft(
    val inventoryId: Int,
    val name: String,
    val spec: String?,
    val unit: String?,
    val unitPrice: Double,
    val quantity: Int = 1,
    val dosage: String = "1片/次",
    val frequencyCode: String = "TID",
    val frequencyLabel: String = "每日三次",
    val frequencyPerDay: Int = 3,
    val instructions: String = "饭后服用",
    val route: String = "口服",
    val days: Int = 3,
)

/**
 * 医生端工作台：候诊叫号 + 接诊记录。
 * 数据全部来自后端真实接口（队列、挂号、结构化诊断、处方明细、AI 用药建议）。
 */
@Composable
fun DoctorScreen(ui: AppUiState, vm: AppViewModel, onNavigate: (String) -> Unit) {
    val user = ui.session?.user
    val doctorId = user?.doctorId?.takeIf { it.isNotBlank() }.orEmpty()
    val doctor = ui.doctors.firstOrNull { it.id == doctorId }
    val doctorName = user?.realName?.takeIf { it.isNotBlank() } ?: doctor?.name ?: "医生"
    val deptName = ui.departments.firstOrNull { it.code == doctor?.departmentCode }?.name?.takeIf { it.isNotBlank() }
        ?: doctor?.departmentCode?.takeIf { it.isNotBlank() }
        ?: "门诊"
    val staff = ui.staff
    var tab by remember { mutableStateOf(0) }
    var keyword by remember { mutableStateOf("") }
    var showSchedules by remember { mutableStateOf(false) }

    LaunchedEffect(user?.id) {
        if (doctorId.isNotBlank()) vm.loadDoctorHome(doctorId)
        if (ui.staff.inventory.isEmpty()) vm.loadInventory()
    }

    Box(modifier = Modifier.fillMaxSize().background(Cream)) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column {
                    Eyebrow("DOCTOR WORKBENCH")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("医生工作台", style = MaterialTheme.typography.headlineSmall, color = Pine, modifier = Modifier.weight(1f))
                        Text(
                            "我的排班",
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(MintSoft)
                                .clickable { showSchedules = true; vm.loadMySchedules() }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Pine,
                        )
                    }
                    val shownDept = staff.regs.firstOrNull { it.doctorId == doctorId && !it.deptName.isNullOrBlank() }?.deptName ?: deptName
                    Text(
                        "$doctorName · $shownDept · ${doctor?.title ?: "医师"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                }
            }

            item {
                HisCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DoctorAvatar(
                            doctorId = doctorId.ifBlank { null },
                            name = doctorName,
                            size = 46.dp,
                            fontSize = 20.sp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(doctorName, style = MaterialTheme.typography.titleMedium, color = Ink)
                            val board = staff.queueBoard
                            Text(
                                "今日候诊 ${board?.waitingCount ?: 0} · 已叫号 ${board?.calledCount ?: 0} · 已接诊 ${board?.servedCount ?: 0}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                            )
                        }
                        Pill(text = "工号 ${doctorId.ifBlank { "-" }}", containerColor = Mint.copy(alpha = 0.3f), contentColor = Pine)
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = tab == 0,
                        onClick = { tab = 0 },
                        label = { Text("候诊叫号") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Pine,
                            selectedLabelColor = Mint,
                            labelColor = Muted,
                        ),
                    )
                    FilterChip(
                        selected = tab == 1,
                        onClick = { tab = 1 },
                        label = { Text("接诊记录 ${staff.regsTotal}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Pine,
                            selectedLabelColor = Mint,
                            labelColor = Muted,
                        ),
                    )
                }
            }

            if (tab == 0) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HisCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                            StatTile("候诊", "${staff.queueBoard?.waitingCount ?: 0}", "人")
                        }
                        HisCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                            StatTile("已叫号", "${staff.queueBoard?.calledCount ?: 0}", "人", accent = Pine)
                        }
                        HisCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                            StatTile("过号", "${staff.queueBoard?.passedCount ?: 0}", "人", accent = Muted)
                        }
                    }
                }
                if (staff.queueLoading) {
                    item { LoadingBox("正在加载候诊队列…") }
                }
                val allItems = staff.queueBoard?.items.orEmpty()
                val called = allItems.firstOrNull { it.status == "CALLED" }
                if (called != null) {
                    item {
                        HisCard(containerColor = Pine) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("当前叫号", style = MaterialTheme.typography.labelSmall, color = MintSoft)
                                    Text(
                                        "${called.queueLabel ?: "#${called.queueNo}"} · ${called.patientName.orEmpty()}",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Paper,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        if (called.calledAt.isNullOrBlank()) "已进入诊室" else "叫号时间 ${called.calledAt}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MintSoft,
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ActionPill("重呼", primary = true, lightOnDark = true, enabled = !staff.actionBusy) {
                                        vm.queueCall(called.registId)
                                    }
                                    ActionPill("过号", primary = false, lightOnDark = true, enabled = !staff.actionBusy) {
                                        vm.queuePass(called.registId)
                                    }
                                }
                            }
                        }
                    }
                }
                val list = allItems.filter { it.status != "SERVED" }
                if (!staff.queueLoading && list.isEmpty()) {
                    item {
                        HisCard {
                            Text(
                                if (doctorId.isBlank()) "当前账号未绑定医生工号，无法加载候诊队列。"
                                else "今日暂无候诊患者。患者在患者端挂号并签到后，会按号序出现在这里。",
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                            )
                        }
                    }
                }
                items(list, key = { it.queueId ?: it.registId }) { q ->
                    QueueRow(q, busy = staff.actionBusy, onCall = { vm.queueCall(q.registId) }, onPass = { vm.queuePass(q.registId) }, onHold = { vm.queueHold(q.registId) })
                }
                if (allItems.any { it.status == "SERVED" }) {
                    item {
                        Text(
                            "已就诊：${allItems.count { it.status == "SERVED" }} 人（已完成接诊的号不再显示在队列中）",
                            style = MaterialTheme.typography.labelSmall,
                            color = Muted,
                        )
                    }
                }
                item {
                    HisGhostButton(text = "刷新队列", onClick = { if (doctorId.isNotBlank()) vm.loadQueue(doctorId) })
                }
            } else {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf<Pair<Int?, String>>(null to "全部", 1 to "待就诊", 2 to "已看诊", 3 to "已取药").forEach { (status, label) ->
                            FilterChip(
                                selected = staff.regStatus == status,
                                onClick = { vm.loadStaffRegistrations(status, keyword) },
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
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = keyword,
                            onValueChange = { keyword = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            placeholder = { Text("姓名 / 就诊卡号 / 诊断", style = MaterialTheme.typography.bodySmall) },
                            shape = RoundedCornerShape(16.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        HisGhostButton(text = "查询", onClick = { vm.loadStaffRegistrations(staff.regStatus, keyword) })
                    }
                }
                if (staff.regsLoading && staff.regs.isEmpty()) {
                    item { LoadingBox("正在加载接诊记录…") }
                }
                if (!staff.regsLoading && staff.regs.isEmpty()) {
                    item {
                        HisCard {
                            Text("没有符合条件的接诊记录。", style = MaterialTheme.typography.bodySmall, color = Muted)
                        }
                    }
                }
                items(staff.regs, key = { it.id }) { record ->
                    VisitRecordCard(record) { vm.openVisit(record) }
                }
                if (staff.regs.size.toLong() < staff.regsTotal) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            HisGhostButton(
                                text = if (staff.regsLoading) "加载中…" else "加载更多（共 ${staff.regsTotal} 条）",
                                onClick = { if (!staff.regsLoading) vm.loadMoreStaffRegistrations() },
                            )
                        }
                    }
                }
                item {
                    Text(
                        "接诊仅支持「待就诊」记录；接诊保存后处方进入药房待发药，药房发药后患者端生成用药计划。",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
            }
        }

        staff.visitRecord?.let { record ->
            VisitEditorOverlay(ui, vm, record)
        }

        if (showSchedules) {
            AlertDialog(
                onDismissRequest = { showSchedules = false },
                title = { Text("我的排班") },
                text = {
                    Column(modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                        if (ui.mySchedulesLoading) {
                            Text("加载中…", style = MaterialTheme.typography.bodySmall, color = Muted)
                        } else if (ui.mySchedules.isEmpty()) {
                            Text("近 3 周暂无排班", style = MaterialTheme.typography.bodySmall, color = Muted)
                        } else {
                            ui.mySchedules
                                .groupBy { it.workDate to it.periodLabel.ifBlank { it.slotLabel } }
                                .forEach { (key, rows) ->
                                    val remain = rows.sumOf { it.remaining }
                                    val cap = rows.sumOf { it.capacity }
                                    Text(
                                        "${key.first} · ${key.second} · 余号 $remain/$cap",
                                        modifier = Modifier.padding(vertical = 2.dp),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (remain > 0) Ink else Muted,
                                    )
                                }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showSchedules = false }) { Text("关闭") } },
            )
        }
    }
}

@Composable
private fun QueueRow(q: QueueItemDto, busy: Boolean, onCall: () -> Unit, onPass: () -> Unit, onHold: () -> Unit) {
    val isPassed = q.status == "PASSED"
    HisCard(containerColor = if (isPassed) Cream else Paper) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        q.queueLabel ?: "#${q.queueNo ?: "-"}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Pine,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(q.patientName.orEmpty(), style = MaterialTheme.typography.titleMedium, color = Ink)
                    Spacer(Modifier.width(8.dp))
                    Pill(
                        text = q.statusLabel ?: q.status.orEmpty(),
                        containerColor = if (isPassed) CreamDeep else MintSoft,
                        contentColor = if (isPassed) Muted else Pine,
                    )
                }
                val sub = buildString {
                    if (q.waitedMinutes != null) append("候诊 ${q.waitedMinutes} 分钟")
                    if (!q.calledAt.isNullOrBlank()) append(" · 叫号于 ${q.calledAt}")
                }
                if (sub.isNotBlank()) {
                    Text(sub, style = MaterialTheme.typography.labelSmall, color = Muted)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                when (q.status) {
                    "WAITING" -> {
                        ActionPill("叫号", primary = true, enabled = !busy, onClick = onCall)
                        ActionPill("过号", primary = false, enabled = !busy, onClick = onPass)
                    }
                    "CALLED" -> {
                        ActionPill("重呼", primary = true, enabled = !busy, onClick = onCall)
                        ActionPill("过号", primary = false, enabled = !busy, onClick = onPass)
                    }
                    "PASSED" -> ActionPill("恢复候诊", primary = true, enabled = !busy, onClick = onHold)
                    else -> Unit
                }
            }
        }
    }
}

@Composable
private fun VisitRecordCard(record: RegistrationRecordDto, onClick: () -> Unit) {
    HisCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(record.realname.orEmpty(), style = MaterialTheme.typography.titleMedium, color = Ink)
                    Spacer(Modifier.width(8.dp))
                    val meta = listOfNotNull(
                        record.gender,
                        record.age?.let { "$it 岁" },
                    ).joinToString(" · ")
                    if (meta.isNotBlank()) {
                        Text(meta, style = MaterialTheme.typography.labelSmall, color = Muted)
                    }
                }
                Text(
                    buildString {
                        append(record.registDate.orEmpty())
                        if (!record.slotTime.isNullOrBlank()) append(" ${record.slotTime}")
                        if (!record.deptName.isNullOrBlank()) append(" · ${record.deptName}")
                        if (!record.queueLabel.isNullOrBlank()) append(" · ${record.queueLabel}")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )
                if (!record.diagnosis.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "诊断：${record.diagnosis}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Ink,
                    )
                }
                if (record.hasPrescription) {
                    Text(
                        "处方 ${record.prescriptionItemCount} 项 · 药费 ¥${"%.2f".format(record.prescriptionTotal)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Pill(
                    text = record.visitStateLabel ?: "未知状态",
                    containerColor = when (record.visitState) {
                        1 -> Pine.copy(alpha = 0.1f)
                        2 -> MintSoft
                        else -> CreamDeep
                    },
                    contentColor = if (record.visitState == 3) Muted else Pine,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    if (record.visitState == 1) "接诊开方 ›" else "查看 ›",
                    style = MaterialTheme.typography.labelMedium,
                    color = Pine,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun VisitEditorOverlay(ui: AppUiState, vm: AppViewModel, record: RegistrationRecordDto) {
    val staff = ui.staff
    val editable = record.visitState == 1
    var warnings by remember(record.id) { mutableStateOf<List<MedicationConflictWarningDto>>(emptyList()) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink.copy(alpha = 0.45f))
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        HisCard(containerColor = Paper, contentPadding = PaddingValues(18.dp)) {
            Column(
                modifier = Modifier
                    .heightIn(max = 640.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Eyebrow(if (editable) "CONSULTATION" else "VISIT RECORD")
                Text(
                    if (editable) "接诊开方 · ${record.realname.orEmpty()}" else "诊疗记录 · ${record.realname.orEmpty()}",
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink,
                )
                Text(
                    listOfNotNull(
                        record.gender,
                        record.age?.let { "$it 岁" },
                        record.registDate,
                        record.deptName,
                        record.queueLabel,
                        record.visitStateLabel,
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
                Spacer(Modifier.height(10.dp))

                if (staff.visitLoading) {
                    LoadingBox("正在读取诊疗数据…")
                }

                if (!editable) {
                    val diagText = record.diagnosis.orEmpty().ifBlank {
                        staff.visitDiagnoses.joinToString("、") { it.diagnosisName.orEmpty() }
                    }
                    Text("诊断", style = MaterialTheme.typography.labelMedium, color = Muted)
                    Text(diagText.ifBlank { "未填写诊断" }, style = MaterialTheme.typography.bodyMedium, color = Ink)
                    Spacer(Modifier.height(8.dp))
                    Text("处方明细", style = MaterialTheme.typography.labelMedium, color = Muted)
                    val lines = staff.visitPrescription?.items.orEmpty()
                    if (lines.isEmpty()) {
                        Text("本次就诊未开具目录内处方明细。", style = MaterialTheme.typography.bodySmall, color = Muted)
                    } else {
                        lines.forEach { line ->
                            Text(
                                "· ${line.medicationName.orEmpty()} ${line.specification.orEmpty()} × ${line.quantity ?: 0}${line.unit.orEmpty()} · ${line.frequency.orEmpty()} · ¥${"%.2f".format(line.amount ?: 0.0)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Ink,
                            )
                        }
                        Text(
                            "合计 ¥${"%.2f".format(staff.visitPrescription?.totalAmount ?: 0.0)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = Pine,
                        )
                    }
                    if (!record.prescription.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text("医嘱：${record.prescription}", style = MaterialTheme.typography.bodySmall, color = Ink)
                    }
                    Spacer(Modifier.height(14.dp))
                    HisGhostButton(text = "关闭", onClick = { vm.closeVisit() }, modifier = Modifier.fillMaxWidth())
                    return@Column
                }

                var diagnosis by remember(record.id) { mutableStateOf(record.diagnosis.orEmpty()) }
                var prescriptionNote by remember(record.id) { mutableStateOf("") }
                var chief by remember(record.id) { mutableStateOf("") }
                var present by remember(record.id) { mutableStateOf("") }
                var past by remember(record.id) { mutableStateOf("") }
                var allergy by remember(record.id) { mutableStateOf("") }
                var physical by remember(record.id) { mutableStateOf("") }
                var purchaseType by remember(record.id) { mutableStateOf(0) }
                var errorMsg by remember(record.id) { mutableStateOf("") }
                val drafts = remember(record.id) { mutableStateListOf<RxDraft>() }

                DoctorField("诊断（必填）", diagnosis) { diagnosis = it }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HisGhostButton(
                        text = if (ui.doctorRecordLoading) "读取病历…" else "查看历史病历",
                        onClick = { record.patientUserId?.let { vm.loadPatientRecord(it) } },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                DoctorField("主诉", chief) { chief = it }
                DoctorField("现病史", present) { present = it }
                DoctorField("既往史", past) { past = it }
                DoctorField("过敏史", allergy) { allergy = it }
                DoctorField("体格检查", physical) { physical = it }
                DoctorField("医嘱 / 处方说明", prescriptionNote) { prescriptionNote = it }

                Spacer(Modifier.height(6.dp))
                Text("取药方式", style = MaterialTheme.typography.labelMedium, color = Muted)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "院内取药", 1 to "院外自购").forEach { (code, label) ->
                        FilterChip(
                            selected = purchaseType == code,
                            onClick = { purchaseType = code },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Pine,
                                selectedLabelColor = Mint,
                                labelColor = Muted,
                            ),
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text("处方药品（点击下方目录添加）", style = MaterialTheme.typography.labelMedium, color = Muted)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    staff.inventory.filter { it.stockQuantity > 0 }.forEach { inv ->
                        val added = drafts.any { it.inventoryId == inv.id }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (added) MintSoft else CreamDeep)
                                .clickable(enabled = !added) { drafts.add(inv.toDraft()) }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                "${if (added) "✓ " else "+ "}${inv.medicationName}（库存 ${inv.stockQuantity}）",
                                style = MaterialTheme.typography.labelSmall,
                                color = Ink,
                            )
                        }
                    }
                    if (staff.inventory.isEmpty()) {
                        Text("暂无药品目录数据（可稍后返回重试）", style = MaterialTheme.typography.labelSmall, color = Muted)
                    }
                }

                if (drafts.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    drafts.forEachIndexed { index, draft ->
                        val item = draft
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Cream)
                                .padding(10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${item.name} ${item.spec.orEmpty()}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Ink,
                                    )
                                    Text(
                                        "¥${"%.2f".format(item.unitPrice)} / ${item.unit.orEmpty().ifBlank { "单位" }}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Muted,
                                    )
                                }
                                ActionPill("−", primary = false) {
                                    if (item.quantity <= 1) drafts.removeAt(index)
                                    else drafts[index] = item.copy(quantity = item.quantity - 1)
                                }
                                Spacer(Modifier.width(4.dp))
                                Text("${item.quantity}", style = MaterialTheme.typography.titleSmall, color = Ink)
                                Spacer(Modifier.width(4.dp))
                                ActionPill("+", primary = false) {
                                    drafts[index] = item.copy(quantity = (item.quantity + 1).coerceAtMost(999))
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "移除",
                                    modifier = Modifier.clickable { drafts.removeAt(index) },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandRed,
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf(
                                    "QD" to ("每日一次" to 1),
                                    "BID" to ("每日两次" to 2),
                                    "TID" to ("每日三次" to 3),
                                    "HS" to ("睡前一次" to 1),
                                ).forEach { (code, pair) ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (item.frequencyCode == code) Pine else Paper)
                                            .clickable {
                                                drafts[index] = item.copy(
                                                    frequencyCode = code,
                                                    frequencyLabel = pair.first,
                                                    frequencyPerDay = pair.second,
                                                )
                                            }
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                    ) {
                                        Text(
                                            code,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (item.frequencyCode == code) Mint else Muted,
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text("疗程", style = MaterialTheme.typography.labelSmall, color = Muted)
                                listOf(3, 5, 7).forEach { d ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (item.days == d) Pine else Paper)
                                            .clickable { drafts[index] = item.copy(days = d) }
                                            .padding(horizontal = 10.dp, vertical = 4.dp),
                                    ) {
                                        Text(
                                            "${d}天",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (item.days == d) Mint else Muted,
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                OutlinedTextField(
                                    value = item.dosage,
                                    onValueChange = { v -> drafts[index] = item.copy(dosage = v) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    label = { Text("剂量", style = MaterialTheme.typography.labelSmall) },
                                    textStyle = MaterialTheme.typography.bodySmall,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                OutlinedTextField(
                                    value = item.instructions,
                                    onValueChange = { v -> drafts[index] = item.copy(instructions = v) },
                                    modifier = Modifier.weight(1.3f),
                                    singleLine = true,
                                    label = { Text("用法说明", style = MaterialTheme.typography.labelSmall) },
                                    textStyle = MaterialTheme.typography.bodySmall,
                                    shape = RoundedCornerShape(12.dp),
                                )
                            }
                        }
                    }
                    val total = drafts.fold(BigDecimal.ZERO) { acc, d ->
                        acc.add(BigDecimal.valueOf(d.unitPrice).multiply(BigDecimal.valueOf(d.quantity.toLong())))
                    }.setScale(2, RoundingMode.HALF_UP)
                    Text(
                        "药费合计 ¥${total.toPlainString()}（与处方明细自动保持一致）",
                        style = MaterialTheme.typography.titleSmall,
                        color = Pine,
                    )
                }

                Spacer(Modifier.height(10.dp))
                HisGhostButton(
                    text = if (staff.aiAdviceLoading) "AI 正在生成…" else "AI 用药建议",
                    onClick = {
                        if (!staff.aiAdviceLoading) {
                            vm.requestDoctorAiAdvice(
                                record = record,
                                diagnosis = diagnosis.ifBlank { record.diagnosis.orEmpty() },
                                symptomSummary = listOf(chief, present, diagnosis).filter { it.isNotBlank() }.joinToString("；")
                                    .ifBlank { record.diagnosis.orEmpty().ifBlank { "门诊就诊，需用药建议" } },
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (staff.aiAdviceLoading) {
                    LoadingBox("AI 正在分析…")
                }
                val advice = staff.aiAdvice
                if (advice != null && !staff.aiAdviceLoading) {
                    Spacer(Modifier.height(8.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Cream)
                            .padding(10.dp),
                    ) {
                        Text("AI 用药建议（仅供参考）", style = MaterialTheme.typography.labelMedium, color = Pine)
                        val text = advice.rawContent?.takeIf { it.isNotBlank() }
                            ?: listOfNotNull(advice.primary, advice.secondary, advice.risk)
                                .filter { it.isNotBlank() }.joinToString("\n")
                        Text(text.ifBlank { "暂无建议内容" }, style = MaterialTheme.typography.bodySmall, color = Ink)
                    }
                }

                if (errorMsg.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(errorMsg, style = MaterialTheme.typography.labelSmall, color = BrandRed)
                }
                Spacer(Modifier.height(14.dp))
                HisPrimaryButton(
                    text = if (staff.actionBusy) "保存中…" else "保存接诊并提交处方",
                    enabled = !staff.actionBusy,
                    onClick = {
                        if (diagnosis.isBlank()) {
                            errorMsg = "请先填写诊断"
                        } else {
                            errorMsg = ""
                            val items = drafts.map { d ->
                                MedicationItemRequestDto(
                                    medicationInventoryId = d.inventoryId,
                                    medicationName = d.name,
                                    dosage = d.dosage.ifBlank { "1片/次" },
                                    quantity = d.quantity,
                                    frequencyCode = d.frequencyCode,
                                    frequencyLabel = d.frequencyLabel,
                                    frequencyPerDay = d.frequencyPerDay,
                                    instructions = listOf("共${d.days}天", d.instructions).filter { it.isNotBlank() }.joinToString("；").ifBlank { null },
                                    unit = d.unit,
                                    unitPrice = d.unitPrice,
                                    route = d.route,
                                )
                            }
                            val total = drafts.fold(BigDecimal.ZERO) { acc, d ->
                                acc.add(BigDecimal.valueOf(d.unitPrice).multiply(BigDecimal.valueOf(d.quantity.toLong())))
                            }.setScale(2, RoundingMode.HALF_UP).toDouble()
                            vm.saveDiagnosis(
                                recordId = record.id,
                                body = DiagnosisSaveRequestDto(
                                    diagnosis = diagnosis.trim().take(500),
                                    prescription = prescriptionNote.trim().takeIf { it.isNotBlank() },
                                    drugPrice = total,
                                    purchaseType = purchaseType,
                                    medicationItems = items,
                                    diagnoses = listOf(DiagnosisItemRequestDto(diagnosisName = diagnosis.trim().take(120), primary = true)),
                                    chiefComplaint = chief.trim().takeIf { it.isNotBlank() },
                                    presentIllness = present.trim().takeIf { it.isNotBlank() },
                                    pastHistory = past.trim().takeIf { it.isNotBlank() },
                                    allergyHistory = allergy.trim().takeIf { it.isNotBlank() },
                                    physicalExam = physical.trim().takeIf { it.isNotBlank() },
                                ),
                            ) { ok, err, ws ->
                                if (ok) {
                                    if (ws.isNotEmpty()) warnings = ws else vm.closeVisit()
                                } else errorMsg = err
                            }
                        }
                    },
                )
                Spacer(Modifier.height(8.dp))
                HisGhostButton(text = "取消", onClick = { vm.closeVisit() }, modifier = Modifier.fillMaxWidth())
            }
        }

        val recordData = ui.doctorRecord
        if (ui.doctorRecordLoading) {
            LoadingBox("正在读取病历…")
        }
        if (recordData != null) {
            AlertDialog(
                onDismissRequest = { vm.clearPatientRecord() },
                title = { Text("历史病历 · ${recordData.patient?.name.orEmpty()}") },
                text = {
                    Column(
                        modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    ) {
                        Text(
                            listOfNotNull(
                                recordData.patient?.gender?.takeIf { it.isNotBlank() },
                                recordData.patient?.age?.let { "$it 岁" },
                                recordData.patient?.allergyHistory?.takeIf { it.isNotBlank() }?.let { "过敏史：$it" },
                            ).joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                        val visits = recordData.visits.orEmpty()
                        if (visits.isEmpty()) {
                            Text("暂无历史就诊记录", style = MaterialTheme.typography.bodySmall, color = Muted)
                        }
                        visits.forEach { v ->
                            Spacer(Modifier.height(8.dp))
                            Text("${v.visitDate} · ${v.deptName} · ${v.doctorName}", style = MaterialTheme.typography.titleSmall, color = Ink)
                            if (v.chiefComplaint.isNotBlank()) Text("主诉：${v.chiefComplaint}", style = MaterialTheme.typography.bodySmall, color = Ink)
                            if (v.diagnosis.isNotBlank()) Text("诊断：${v.diagnosis}", style = MaterialTheme.typography.bodySmall, color = Ink)
                            if (v.prescription.isNotBlank()) Text("处方：${v.prescription}", style = MaterialTheme.typography.bodySmall, color = Muted)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { vm.clearPatientRecord() }) { Text("关闭") }
                },
            )
        }

        if (warnings.isNotEmpty()) {
            AlertDialog(
                onDismissRequest = { warnings = emptyList(); vm.closeVisit() },
                title = { Text("用药冲突提示") },
                text = {
                    Column {
                        warnings.forEach { w ->
                            val level = when (w.severity?.uppercase()) {
                                "HIGH", "SEVERE" -> "严重"
                                "MEDIUM" -> "中度"
                                else -> "提示"
                            }
                            Text(
                                "· [$level] ${w.leftMedicationName.orEmpty()} × ${w.rightMedicationName.orEmpty()}：${w.guidance.orEmpty()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Ink,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("接诊已保存，请核对上述用药冲突后再发药。", style = MaterialTheme.typography.bodySmall, color = Muted)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { warnings = emptyList(); vm.closeVisit() }) { Text("知道了") }
                },
            )
        }
    }
}

private fun InventoryItemDto.toDraft(): RxDraft = RxDraft(
    inventoryId = id,
    name = medicationName,
    spec = specification,
    unit = unit,
    unitPrice = unitPrice ?: 0.0,
)

@Composable
private fun DoctorField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        textStyle = MaterialTheme.typography.bodySmall,
        shape = RoundedCornerShape(14.dp),
    )
}

@Composable
fun ActionPill(
    text: String,
    primary: Boolean,
    enabled: Boolean = true,
    lightOnDark: Boolean = false,
    onClick: () -> Unit,
) {
    val bg = when {
        lightOnDark && primary -> Mint
        lightOnDark -> Color.Transparent
        primary -> Pine
        else -> CreamDeep
    }
    val fg = when {
        !enabled -> Muted
        lightOnDark && primary -> Pine
        lightOnDark -> Paper
        primary -> Mint
        else -> Ink
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelMedium, color = fg, fontWeight = FontWeight.SemiBold)
    }
}