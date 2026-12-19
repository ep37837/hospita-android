package com.rongchengyishu.his.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.data.model.Appointment
import com.rongchengyishu.his.data.model.isWaiting
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.EmptyState
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.theme.BrandRed
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamOnPine
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine
import com.rongchengyishu.his.ui.theme.SansFamily
import com.rongchengyishu.his.ui.theme.SerifFamily
import java.time.LocalDate

private val Muted2 = Color(0xFF8A968E)
private val RedSoft = Color(0xFFF3E3E0)
private val HairLine = Color(0x1F0A3A2C) // var(--line) rgba(10,58,44,.12)
private val HairLine2 = Color(0x330A3A2C) // var(--line-2) rgba(10,58,44,.20)
private val OnPineBtn = Color(0xFFF8F4E8)

/** 判断「待就诊」预约是否已过就诊时间：日期早于今天，或今天且时段/时间已过。 */
private fun isPastAppointment(appt: Appointment, now: java.time.LocalDateTime): Boolean {
    val date = runCatching { java.time.LocalDate.parse(appt.date) }.getOrNull() ?: return false
    val today = now.toLocalDate()
    if (date.isBefore(today)) return true
    if (date.isAfter(today)) return false
    val slot = appt.slotTime.takeIf { it.isNotBlank() }
    if (slot != null) {
        val t = runCatching { java.time.LocalTime.parse(slot) }.getOrNull() ?: return false
        return t.isBefore(now.toLocalTime())
    }
    return when (appt.period) {
        "上午" -> now.toLocalTime().isAfter(java.time.LocalTime.of(12, 0))
        "下午" -> now.toLocalTime().isAfter(java.time.LocalTime.of(18, 0))
        else -> false
    }
}

@Composable
fun AppointmentsScreen(ui: AppUiState, vm: AppViewModel, onNavigate: (String) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    val now = remember { java.time.LocalDateTime.now() }
    val decorated = ui.appointments.map { appt ->
        if (appt.isWaiting && isPastAppointment(appt, now)) appt.copy(status = "已过期") else appt
    }
    val all = decorated.filter { it.isWaiting }.sortedBy { it.date + it.slotTime } +
        decorated.filterNot { it.isWaiting }.sortedByDescending { it.date + it.slotTime }
    val tabs = listOf(
        "全部" to all.size,
        "待就诊" to all.count { it.isWaiting },
        "已完成" to all.count { it.status == "已完成" },
        "已取消" to all.count { it.status == "已取消" },
    )
    val filtered = all.filter {
        when (tab) {
            1 -> it.isWaiting
            2 -> it.status == "已完成"
            3 -> it.status == "已取消"
            else -> true
        }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column {
                Eyebrow("MY APPOINTMENTS")
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column {
                        Text("我的预约", style = MaterialTheme.typography.headlineMedium, color = Ink)
                        Text(
                            "共 ${all.size} 条记录 · 近 12 个月",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Pine)
                            .clickable { onNavigate("register") }
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                    ) {
                        Text("+ 新建预约", style = MaterialTheme.typography.labelMedium, color = CreamOnPine)
                    }
                }
            }
        }

        item {
            AppointmentsTabs(tabs = tabs, selected = tab, onSelect = { tab = it })
        }

        if (filtered.isEmpty()) {
            item { EmptyState("暂无预约记录", "去挂号预约，选择科室与医生") }
        }

        items(filtered, key = { it.id }) { item ->
            val canCheckIn = item.isWaiting && item.id.all { it.isDigit() } && isTodayDate(item.date)
            AppointmentCard(
                item = item,
                onOpenQueue = { onNavigate("queue") },
                onCancel = { vm.cancelAppointment(item.id) },
                onRebook = { onNavigate("register") },
                onCheckIn = if (canCheckIn && !item.checkedIn) ({ vm.checkInAppointment(item.id) }) else null,
            )
        }

        item {
            Text(
                "仅显示近 12 个月的记录",
                fontSize = 10.sp,
                color = Muted2,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
            )
        }
    }
}

/** 下划线式筛选：全部 / 待就诊 / 已完成 / 已取消（带计数）。 */
@Composable
private fun AppointmentsTabs(
    tabs: List<Pair<String, Int>>,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
        // 底部 1px 分隔线（先画，选中的 2dp 下划线盖在其上）
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(1.dp)
                .background(HairLine),
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            tabs.forEachIndexed { index, (label, count) ->
                val on = index == selected
                val tint = if (on) Pine else Muted2
                Column(
                    modifier = Modifier
                        .width(IntrinsicSize.Max)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelect(index) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            label,
                            fontSize = 12.sp,
                            color = tint,
                            fontWeight = if (on) FontWeight.Medium else FontWeight.Normal,
                        )
                        Text(
                            "$count",
                            fontSize = 10.sp,
                            color = tint,
                            modifier = Modifier.padding(start = 2.dp),
                        )
                    }
                    Spacer(Modifier.height(9.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(if (on) Pine else Color.Transparent, RoundedCornerShape(2.dp)),
                    )
                }
            }
        }
    }
}

/** 预约卡片（设计稿 .ac）：状态角标 + 左侧日期块 + 右侧科室/医生/就诊信息/操作。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppointmentCard(
    item: Appointment,
    onOpenQueue: () -> Unit,
    onCancel: () -> Unit,
    onRebook: () -> Unit,
    onCheckIn: (() -> Unit)? = null,
) {
    val waiting = item.isWaiting
    val cancelled = item.status == "已取消"
    val expired = item.status == "已过期"
    val dimmed = !waiting // 已完成 / 已取消 / 已过期：淡底、无阴影、日期与标题转灰
    val shape = RoundedCornerShape(16.dp)
    val parts = remember(item.date) { parseAppointmentDate(item.date.orEmpty()) }
    val timeText = remember(item.slotTime, item.period) {
        item.slotTime.orEmpty().takeIf { it.isNotBlank() }
            ?: Regex("\\d{2}:\\d{2}").find(item.period.orEmpty())?.value.orEmpty()
    }

    // 长按上下文菜单：查看详情 / 取消预约 / 复制取号码
    var menuOpen by remember { mutableStateOf(false) }
    var showDetail by remember { mutableStateOf(false) }
    var showCancelConfirm by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    val (tagText, tagBg, tagColor) = when {
        waiting && item.checkedIn -> Triple("已签到", Mint.copy(alpha = 0.26f), Pine)
        waiting -> Triple("待就诊", Mint.copy(alpha = 0.26f), Pine)
        cancelled -> Triple("已取消", RedSoft, BrandRed)
        expired -> Triple("已过期", Pine.copy(alpha = 0.06f), Muted)
        else -> Triple("已完成", Pine.copy(alpha = 0.06f), Muted)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (dimmed) Modifier
                else Modifier.shadow(
                    elevation = 10.dp,
                    shape = shape,
                    ambientColor = Pine.copy(alpha = 0.08f),
                    spotColor = Pine.copy(alpha = 0.12f),
                ),
            )
            .clip(shape)
            .background(if (dimmed) Paper.copy(alpha = 0.62f) else Paper)
            .border(1.dp, HairLine, shape)
            // 长按唤起上下文菜单；单击保持原行为（卡片本身无点击动作）
            .combinedClickable(
                onClick = {},
                onLongClick = { menuOpen = true },
            ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(13.dp),
        ) {
            // 左侧日期块：日号 / 月份 / 周几 + 就诊时刻
            Column(
                modifier = Modifier.width(58.dp).padding(end = 10.dp).align(Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    parts.day,
                    fontFamily = SerifFamily,
                    fontSize = 24.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (dimmed) Muted else Pine,
                )
                Spacer(Modifier.height(3.dp))
                Text("${parts.month} 月", fontSize = 9.sp, color = Muted2, letterSpacing = 0.4.sp)
                if (parts.weekday.isNotBlank() || timeText.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        listOf(parts.weekday, timeText).filter { it.isNotBlank() }.joinToString("\n"),
                        fontSize = 9.5.sp,
                        lineHeight = 13.sp,
                        color = Muted,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            Box(
                modifier = Modifier.width(1.dp).fillMaxHeight().background(HairLine),
            )
            Spacer(Modifier.width(12.dp))

            // 右侧主信息
            Column(modifier = Modifier.weight(1f)) {
                val doctorLine = listOf(item.doctorName.orEmpty(), item.doctorTitle.orEmpty())
                    .filter { it.isNotBlank() }
                    .joinToString(" · ")
                Text(
                    buildAnnotatedString {
                        append(item.departmentName.orEmpty())
                        if (doctorLine.isNotBlank()) {
                            withStyle(SpanStyle(fontFamily = SansFamily, fontSize = 10.5.sp, color = Muted)) {
                                append("  $doctorLine")
                            }
                        }
                    },
                    fontFamily = SerifFamily,
                    fontSize = 14.5.sp,
                    lineHeight = 20.sp,
                    color = if (dimmed) Muted else Pine,
                    modifier = Modifier.padding(end = 44.dp),
                )
                Spacer(Modifier.height(4.dp))
                // 第 1 行：就诊人 · 诊室
                val person = if (item.self || item.patientName.orEmpty().isBlank()) "本人" else item.patientName.orEmpty()
                Text(
                    listOf("就诊人 $person", item.room.orEmpty().takeIf { it.isNotBlank() }.orEmpty())
                        .filter { it.isNotBlank() }
                        .joinToString(" · "),
                    fontSize = 10.5.sp,
                    lineHeight = 16.sp,
                    color = Muted2,
                )
                // 第 2 行：随状态变化
                when {
                    waiting -> {
                        val queue = item.queueNumber.orEmpty().takeIf { it.isNotBlank() && it != "--" }
                        Text(
                            buildAnnotatedString {
                                append("取号码 ")
                                withStyle(SpanStyle(color = Muted, fontWeight = FontWeight.Medium)) {
                                    append(queue ?: "待取号")
                                }
                                if (item.fee > 0) {
                                    withStyle(SpanStyle(color = Muted, fontWeight = FontWeight.Medium)) {
                                        append(" · ¥${item.fee}")
                                    }
                                }
                            },
                            fontSize = 10.5.sp,
                            lineHeight = 16.sp,
                            color = Muted2,
                        )
                    }
                    cancelled -> {
                        val cancelAt = item.cancelTime.orEmpty()
                        val text = when {
                            cancelAt.isNotBlank() && item.refund > 0 ->
                                "$cancelAt 取消 · ¥${item.refund} 已退回"
                            cancelAt.isNotBlank() ->
                                "$cancelAt 取消 · 未产生退费"
                            else -> "已取消的预约不占用号源"
                        }
                        Text(text, fontSize = 10.5.sp, lineHeight = 16.sp, color = Muted2)
                    }
                    expired -> {
                        Text("已过期 · 未就诊", fontSize = 10.5.sp, lineHeight = 16.sp, color = Muted2)
                    }
                    else -> {
                        val extra = buildList {
                            if (item.reportCount > 0) add("报告 ${item.reportCount} 份")
                            if (item.prescriptionCount > 0) add("处方 ${item.prescriptionCount} 种")
                        }.joinToString(" · ")
                        Text(
                            if (extra.isBlank()) "已完成" else extra,
                            fontSize = 10.5.sp,
                            lineHeight = 16.sp,
                            color = Muted2,
                        )
                    }
                }

                // 操作行：只保留有真实落点的按钮
                when {
                    waiting -> {
                        Row(
                            modifier = Modifier.padding(top = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                        ) {
                            if (onCheckIn != null) {
                                ActionButton("签到", primary = false, onClick = onCheckIn)
                            }
                            ActionButton("查看凭证", primary = true, onClick = onOpenQueue)
                            LinkAction("取消预约", Muted2, onCancel)
                        }
                    }
                    cancelled -> {
                        Row(
                            modifier = Modifier.padding(top = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                        ) {
                            ActionButton("再次预约", primary = false, onClick = onRebook)
                        }
                    }
                }
            }
        }

        // 右上角状态角标
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 11.dp, end = 11.dp)
                .height(19.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(tagBg)
                .padding(horizontal = 7.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(tagText, fontSize = 9.sp, lineHeight = 9.sp, color = tagColor)
        }

        // 长按菜单贴住卡片右上角展开
        DropdownMenu(
            expanded = menuOpen,
            onDismissRequest = { menuOpen = false },
            containerColor = Paper,
        ) {
            DropdownMenuItem(
                text = { Text("查看详情", fontSize = 13.sp, color = Ink) },
                onClick = {
                    menuOpen = false
                    showDetail = true
                },
            )
            if (waiting) {
                DropdownMenuItem(
                    text = { Text("取消预约", fontSize = 13.sp, color = BrandRed) },
                    onClick = {
                        menuOpen = false
                        showCancelConfirm = true
                    },
                )
            }
            DropdownMenuItem(
                text = { Text("复制取号码", fontSize = 13.sp, color = Ink) },
                onClick = {
                    menuOpen = false
                    val code = item.queueNumber.orEmpty()
                        .takeIf { it.isNotBlank() && it != "--" } ?: "待取号"
                    clipboard.setText(AnnotatedString(code))
                    android.widget.Toast.makeText(context, "取号码已复制：$code", android.widget.Toast.LENGTH_SHORT).show()
                },
            )
        }
    }

    // 「查看详情」信息弹窗
    if (showDetail) {
        AlertDialog(
            onDismissRequest = { showDetail = false },
            containerColor = Paper,
            shape = RoundedCornerShape(22.dp),
            title = { Text("预约详情", style = MaterialTheme.typography.titleLarge, color = Ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    DetailLine("单号", item.id)
                    DetailLine("科室", item.departmentName.orEmpty().ifBlank { "-" })
                    DetailLine(
                        "医生",
                        listOf(item.doctorName.orEmpty(), item.doctorTitle.orEmpty())
                            .filter { it.isNotBlank() }
                            .joinToString(" · ")
                            .ifBlank { "-" },
                    )
                    DetailLine(
                        "时间",
                        listOf(item.date.orEmpty(), timeText.ifBlank { item.period.orEmpty() })
                            .filter { it.isNotBlank() }
                            .joinToString(" "),
                    )
                    DetailLine("状态", item.status)
                }
            },
            confirmButton = {
                TextButton(onClick = { showDetail = false }) {
                    Text("关闭", color = Pine, fontWeight = FontWeight.SemiBold)
                }
            },
        )
    }

    // 「取消预约」二次确认
    if (showCancelConfirm) {
        AlertDialog(
            onDismissRequest = { showCancelConfirm = false },
            containerColor = Paper,
            shape = RoundedCornerShape(22.dp),
            title = { Text("取消预约", style = MaterialTheme.typography.titleLarge, color = Ink) },
            text = {
                Text(
                    "确定取消「${item.departmentName.orEmpty()} ${item.date.orEmpty()}」的预约吗？取消后号源将被释放。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ink,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelConfirm = false
                        onCancel()
                    },
                ) {
                    Text("确认取消", color = BrandRed, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelConfirm = false }) {
                    Text("再想想", color = Muted)
                }
            },
        )
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(verticalAlignment = Alignment.Top) {
        Text(
            label,
            fontSize = 11.sp,
            color = Muted,
            modifier = Modifier.width(40.dp),
        )
        Text(
            value,
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            color = Ink,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ActionButton(text: String, primary: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .height(30.dp)
            .clip(shape)
            .background(if (primary) Pine else Paper.copy(alpha = 0.9f))
            .border(1.dp, if (primary) Pine else HairLine2, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            fontSize = 11.sp,
            letterSpacing = 0.2.sp,
            fontWeight = if (primary) FontWeight.Medium else FontWeight.Normal,
            color = if (primary) OnPineBtn else Pine,
        )
    }
}

@Composable
private fun LinkAction(text: String, color: Color, onClick: () -> Unit) {
    Text(
        text,
        fontSize = 10.5.sp,
        color = color,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 6.dp, horizontal = 1.dp),
    )
}

private data class DateParts(val day: String, val month: String, val weekday: String)

/** "2026-11-25" → 25 / 11 / 周三；非标准格式（旧本地数据）尽量兜底。 */
private fun parseAppointmentDate(date: String): DateParts {
    val raw = date.substringBefore("（").trim()
    runCatching {
        val d = LocalDate.parse(raw.take(10))
        return DateParts(
            day = "%02d".format(d.dayOfMonth),
            month = d.monthValue.toString(),
            weekday = when (d.dayOfWeek.value) {
                1 -> "周一"
                2 -> "周二"
                3 -> "周三"
                4 -> "周四"
                5 -> "周五"
                6 -> "周六"
                else -> "周日"
            },
        )
    }
    val parts = raw.split("-", ".", "/").filter { it.isNotBlank() }
    return when {
        parts.size >= 3 -> DateParts(parts[2].take(2).padStart(2, '0'), parts[1].trimStart('0'), "")
        parts.size == 2 -> DateParts(parts[1].take(2).padStart(2, '0'), parts[0].trimStart('0'), "")
        else -> DateParts("--", "--", "")
    }
}

/** 预约日期是否是今天（支持 ISO 与「M月d日」两种展示格式）。 */
private fun isTodayDate(date: String?): Boolean {
    if (date.isNullOrBlank()) return false
    val today = java.time.LocalDate.now()
    val text = date.trim()
    if (text.length >= 10 && text[4] == '-') return text.take(10) == today.toString()
    val month = Regex("(\\d{1,2})月").find(text)?.groupValues?.get(1)?.toIntOrNull()
    val day = Regex("月(\\d{1,2})日").find(text)?.groupValues?.get(1)?.toIntOrNull()
    return month == today.monthValue && day == today.dayOfMonth
}