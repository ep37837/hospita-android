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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.data.demo.PatientCenterStore
import com.rongchengyishu.his.data.model.Doctor
import com.rongchengyishu.his.data.model.SlotCell
import com.rongchengyishu.his.data.model.SlotState
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.DoctorAvatar
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.IconBubble
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamDeep
import com.rongchengyishu.his.ui.theme.CreamOnPine
import com.rongchengyishu.his.ui.theme.LineColor
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine
import com.rongchengyishu.his.ui.theme.PineDeep
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** 摘要卡底色，与设计稿一致（#FBF7EB）。 */
private val CreamCard = Color(0xFFFBF7EB)

private val MONTH_DAY = DateTimeFormatter.ofPattern("MM-dd")
private val WEEK_LABELS = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")

@Composable
fun RegistrationScreen(
    ui: AppUiState,
    vm: AppViewModel,
    initialDept: String? = null,
    onNavigate: (String) -> Unit,
) {
    // 从首页「热门科室」进入时直接落到对应科室的医生列表
    LaunchedEffect(initialDept) {
        if (!initialDept.isNullOrBlank()) vm.selectDepartment(initialDept)
    }
    val dept = ui.departments.firstOrNull { it.code == ui.selectedDeptCode }
    val doctor = ui.doctors.firstOrNull { it.id == ui.selectedDoctorId }
    val member = PatientCenterStore.selectedMember
    var showVisitorPicker by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(Cream)) {
        StepBar(
            steps = listOf("选科室", "选医生", "选时段"),
            current = when {
                doctor != null -> 2
                dept != null -> 1
                else -> 0
            },
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (dept == null) {
                item { SectionTitle("请选择就诊科室") }
                items(ui.departments) { d ->
                    HisCard(modifier = Modifier.clickable { vm.selectDepartment(d.code) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBubble(d.emoji)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(d.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    d.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text("›", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.outline)
                        }
                    }
                }
            } else if (doctor == null) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SectionTitle("${dept.name} · 选择医生")
                        Text(
                            "重选科室",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { vm.backToDepartments() },
                        )
                    }
                }
                items(ui.doctors) { doc ->
                    HisCard(modifier = Modifier.clickable { vm.selectDoctor(doc.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            DoctorAvatar(doctorId = doc.id, name = doc.name)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(doc.name, style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.width(8.dp))
                                    Pill(text = doc.title)
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    doc.intro,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "评分 ${doc.rating} · 挂号费 ¥${doc.fee}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                )
                            }
                        }
                    }
                }
            } else {
                // 选时段：按设计稿「日期条 → 上午 / 下午网格 → 摘要卡 → 确认预约」
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "选择就诊日期",
                            style = MaterialTheme.typography.titleLarge,
                            color = PineDeep,
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
                        )
                        Text(
                            "换医生",
                            style = MaterialTheme.typography.labelLarge,
                            color = Pine,
                            modifier = Modifier.clickable { vm.backToDoctors() },
                        )
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ui.slotDates) { date ->
                            DateChip(
                                date = date,
                                selected = date == ui.selectedDate,
                                onClick = { vm.selectDate(date) },
                            )
                        }
                    }
                }

                val slots = ui.daySlots
                if (slots == null) {
                    item {
                        Text(
                            if (ui.slotsLoading) "正在读取号源…" else "暂无号源，换个日期或换位医生",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Muted,
                            modifier = Modifier.padding(vertical = 24.dp),
                        )
                    }
                } else {
                    if (slots.morning.isNotEmpty()) {
                        item { SlotGroupTitle("上午") }
                        item { SlotRow(slots.morning, ui.selectedSlot?.time, vm::selectSlot) }
                    }
                    if (slots.afternoon.isNotEmpty()) {
                        item { SlotGroupTitle("下午") }
                        item { SlotRow(slots.afternoon, ui.selectedSlot?.time, vm::selectSlot) }
                    }
                    if (slots.slots.none { it.available }) {
                        item {
                            val allNotScheduled = slots.slots.all { it.state == SlotState.NOT_SCHEDULED }
                            Text(
                                if (allNotScheduled) "当天医生未排班，建议换个日期或联系管理员排班"
                                else "当天可约号源已用完（约满或已过时间），建议换个日期",
                                style = MaterialTheme.typography.labelMedium,
                                color = Muted,
                            )
                        }
                    }
                    item {
                        VisitorRow(
                            label = member?.let { "${it.name}（${it.relation}）" } ?: "本人",
                            onClick = { showVisitorPicker = true },
                        )
                    }
                    item {
                        BookingSummary(
                            deptName = dept.name,
                            doctor = doctor,
                            date = ui.selectedDate,
                            slot = ui.selectedSlot,
                            patient = member?.name ?: "本人",
                        )
                    }
                    item {
                        Button(
                            onClick = {
                                vm.book()
                                onNavigate("appointments")
                            },
                            enabled = ui.selectedSlot != null && !ui.busy,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = Pine,
                                contentColor = CreamOnPine,
                            ),
                        ) {
                            Text("确认预约", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }
            }
        }
    }

    if (showVisitorPicker) {
        AlertDialog(
            onDismissRequest = { showVisitorPicker = false },
            containerColor = Paper,
            shape = RoundedCornerShape(24.dp),
            title = { Text("选择就诊人", color = PineDeep) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    VisitorOption("本人（${ui.session?.user?.realName ?: "当前账号"}）", member == null) {
                        PatientCenterStore.selectMember(null)
                        showVisitorPicker = false
                    }
                    PatientCenterStore.family.forEach { person ->
                        VisitorOption(
                            "${person.name}（${person.relation}）· ${person.gender} · ${person.age} 岁",
                            member?.id == person.id,
                        ) {
                            PatientCenterStore.selectMember(person.id)
                            showVisitorPicker = false
                        }
                    }
                    if (PatientCenterStore.family.isEmpty()) {
                        Text(
                            "还没有添加就诊人，可到「我的 → 就诊人管理」为家人建档。",
                            style = MaterialTheme.typography.labelSmall,
                            color = Muted,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showVisitorPicker = false }) { Text("关闭", color = Pine) }
            },
        )
    }
}

@Composable
private fun VisitorRow(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Paper)
            .border(1.dp, LineColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("就诊人", style = MaterialTheme.typography.bodyMedium, color = Muted)
        Spacer(Modifier.weight(1f))
        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = PineDeep)
        Spacer(Modifier.width(6.dp))
        Text("›", style = MaterialTheme.typography.titleMedium, color = Muted)
    }
}

@Composable
private fun VisitorOption(text: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) CreamDeep else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = PineDeep, modifier = Modifier.weight(1f))
        if (selected) Text("✓", style = MaterialTheme.typography.titleMedium, color = Pine)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        color = PineDeep,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
    )
}

/** 日期胶囊：今天 / 明天 / 周X + MM-dd，选中为松绿实心。 */
@Composable
private fun DateChip(date: String, selected: Boolean, onClick: () -> Unit) {
    val day = runCatching { LocalDate.parse(date) }.getOrNull()
    val today = LocalDate.now()
    val label = when {
        day == null -> ""
        day == today -> "今天"
        day == today.plusDays(1) -> "明天"
        else -> WEEK_LABELS.getOrElse(day.dayOfWeek.value - 1) { "" }
    }
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Pine else Paper)
            .border(1.dp, if (selected) Pine else LineColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) CreamOnPine.copy(alpha = 0.75f) else Muted,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            day?.format(MONTH_DAY) ?: date,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) CreamOnPine else PineDeep,
        )
    }
}

@Composable
private fun SlotGroupTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = PineDeep,
        modifier = Modifier.padding(top = 6.dp),
    )
}

/** 一行横滑的时段格：屏幕内约露出 4 格，其余靠左右滑动。 */
@Composable
private fun SlotRow(cells: List<SlotCell>, selectedTime: String?, onPick: (SlotCell) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(cells) { cell ->
            SlotCellView(
                cell = cell,
                selected = cell.time == selectedTime,
                onPick = { onPick(cell) },
            )
        }
    }
}

@Composable
private fun SlotCellView(
    cell: SlotCell,
    selected: Boolean,
    onPick: () -> Unit,
) {
    val background = when {
        selected -> Pine
        cell.available -> Paper
        else -> CreamDeep.copy(alpha = 0.45f)
    }
    val content = when {
        selected -> CreamOnPine
        cell.available -> PineDeep
        else -> Muted.copy(alpha = 0.55f)
    }
    val edge = when {
        selected -> Pine
        cell.available -> LineColor
        else -> LineColor.copy(alpha = 0.35f)
    }
    // 余号：可约显示剩余数；没排班 / 已过时间 / 号约满分开写，别让患者以为医生号被抢光。
    val remainText = when (cell.state) {
        SlotState.AVAILABLE -> "余 ${cell.remaining}"
        SlotState.PAST -> "已过"
        SlotState.NOT_SCHEDULED -> "未排班"
        SlotState.FULL -> "已满"
    }
    val remainColor = when {
        selected -> CreamOnPine.copy(alpha = 0.85f)
        cell.available -> Pine
        else -> Muted.copy(alpha = 0.6f)
    }
    Column(
        modifier = Modifier
            .width(85.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .border(1.dp, edge, RoundedCornerShape(12.dp))
            .then(if (cell.available) Modifier.clickable(onClick = onPick) else Modifier)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // 主文字直接给时间区间，避免「08:00」和「08:00-08:30」两行读起来重复。
        Text(
            cell.label,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = content,
            maxLines = 1,
            lineHeight = 16.sp,
        )
        Spacer(Modifier.height(1.dp))
        Text(
            remainText,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            color = remainColor,
            maxLines = 1,
            lineHeight = 14.sp,
        )
    }
}

/** 预约摘要：科室 / 医生 / 时间 / 院区，对应设计稿的米色卡。 */
@Composable
private fun BookingSummary(deptName: String, doctor: Doctor, date: String?, slot: SlotCell?, patient: String) {
    val timeText = if (date != null && slot != null) {
        val md = runCatching { LocalDate.parse(date).format(MONTH_DAY) }.getOrDefault(date)
        "$md ${slot.period} ${slot.time}"
    } else {
        "待选择"
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CreamCard)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        SummaryRow("科室", deptName, muted = false)
        SummaryRow("医生", "${doctor.name} · ${doctor.title}", muted = false)
        SummaryRow("就诊人", patient, muted = false)
        SummaryRow("时间", timeText, muted = slot == null)
        SummaryRow("院区", "本部 · 3F-302", muted = false)
    }
}

@Composable
private fun SummaryRow(label: String, value: String, muted: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Muted)
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (muted) FontWeight.Normal else FontWeight.SemiBold,
            color = if (muted) Muted else PineDeep,
        )
    }
}

@Composable
private fun StepBar(steps: List<String>, current: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Paper)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        steps.forEachIndexed { index, label ->
            val done = index < current
            val active = index == current
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                done -> MaterialTheme.colorScheme.primary
                                active -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (done) "✓" else "${index + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            done -> MaterialTheme.colorScheme.onPrimary
                            active -> MaterialTheme.colorScheme.onPrimaryContainer
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (index < steps.lastIndex) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(2.dp)
                        .background(if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                )
            }
        }
    }
}