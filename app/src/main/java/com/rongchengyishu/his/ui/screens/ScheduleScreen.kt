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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.rongchengyishu.his.data.model.ScheduleSummaryDto
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.HisGhostButton
import com.rongchengyishu.his.ui.components.HisPrimaryButton
import com.rongchengyishu.his.ui.components.HisTopBar
import com.rongchengyishu.his.ui.components.LoadingBox
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.theme.BrandRed
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamDeep
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.MintSoft
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Pine
import java.time.LocalDate

/**
 * 管理员：排班与号源管理。
 * 按医生 + 日期查看 16 个半小时号源格，支持批量生成、启停与删除。
 */
@Composable
fun ScheduleScreen(ui: AppUiState, vm: AppViewModel, onBack: () -> Unit) {
    val staff = ui.staff
    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    var doctorId by remember { mutableStateOf<String?>(null) }
    var capacityText by remember { mutableStateOf("20") }
    var error by remember { mutableStateOf("") }
    var deleting by remember { mutableStateOf<ScheduleSummaryDto?>(null) }

    LaunchedEffect(ui.session?.user?.id) {
        vm.loadDirectoryDoctors()
        vm.loadSchedules(doctorId, date)
    }

    Scaffold(
        containerColor = Cream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            HisTopBar(
                title = "排班与号源",
                onBack = onBack,
                windowInsets = WindowInsets(0, 0, 0, 0),
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column {
                    Eyebrow("SCHEDULE & SLOTS")
                    Text("排班号源", style = MaterialTheme.typography.headlineSmall, color = Pine)
                    Text(
                        "每个号源格 30 分钟，固定 16 格（08:00–17:30，午休跳过）",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                }
            }

            item {
                Text("选择医生", style = MaterialTheme.typography.labelMedium, color = Muted)
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = doctorId == null,
                        onClick = {
                            doctorId = null
                            vm.loadSchedules(null, date)
                        },
                        label = { Text("全部医生") },
                        colors = scheduleChipColors(),
                    )
                    staff.doctorsDir.forEach { d ->
                        FilterChip(
                            selected = doctorId == d.doctorId,
                            onClick = {
                                doctorId = d.doctorId
                                vm.loadSchedules(d.doctorId, date)
                            },
                            label = { Text("${d.realName} · ${d.deptName.orEmpty()}") },
                            colors = scheduleChipColors(),
                        )
                    }
                }
            }

            item {
                HisCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ActionPill("前一天", primary = false) {
                            date = shiftDate(date, -1)
                            vm.loadSchedules(doctorId, date)
                        }
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(date, style = MaterialTheme.typography.titleMedium, color = Ink, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (date == LocalDate.now().toString()) "今天" else "共 ${staff.schedules.size} 个号源格",
                                style = MaterialTheme.typography.labelSmall,
                                color = Muted,
                            )
                        }
                        ActionPill("后一天", primary = false) {
                            date = shiftDate(date, 1)
                            vm.loadSchedules(doctorId, date)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("按天批量生成号源（已存在的格只更新容量与启用状态）", style = MaterialTheme.typography.labelMedium, color = Muted)
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = capacityText,
                            onValueChange = { capacityText = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            label = { Text("每格容量（1~200）", style = MaterialTheme.typography.labelSmall) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        ActionPill(
                            text = if (staff.schedulesLoading) "处理中…" else "批量生成",
                            primary = true,
                            enabled = !staff.schedulesLoading,
                            onClick = {
                                val cap = capacityText.trim().toIntOrNull()
                                if (doctorId.isNullOrBlank()) {
                                    error = "请先在上方选择医生"
                                } else if (cap == null || cap !in 1..200) {
                                    error = "每格容量需为 1~200 的整数"
                                } else {
                                    error = ""
                                    vm.generateSchedules(doctorId.orEmpty(), date, cap) { ok, err ->
                                        if (!ok) error = err
                                    }
                                }
                            },
                        )
                    }
                    if (error.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(error, style = MaterialTheme.typography.labelSmall, color = BrandRed)
                    }
                }
            }

            if (staff.schedulesLoading && staff.schedules.isEmpty()) {
                item { LoadingBox("正在加载号源日历…") }
            }
            if (!staff.schedulesLoading && staff.schedules.isEmpty()) {
                item {
                    HisCard {
                        Text(
                            "$date 暂无排班。选择医生后点击「批量生成」即可创建 16 个半小时号源格。",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                    }
                }
            }
            items(staff.schedules, key = { it.id }) { item ->
                HisCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${item.slotTime ?: item.slotLabel.orEmpty()} · ${item.doctorName.orEmpty()}（${item.deptName.orEmpty()}）",
                                style = MaterialTheme.typography.titleSmall,
                                color = Ink,
                            )
                            Text(
                                "已约 ${item.bookedCount}/${item.capacity} · 剩余 ${item.remaining} · ${item.periodLabel ?: item.period.orEmpty()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Muted,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Pill(
                                text = if (item.enabled) "已启用" else "已停用",
                                containerColor = if (item.enabled) MintSoft else CreamDeep,
                                contentColor = if (item.enabled) Pine else Muted,
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(
                                    checked = item.enabled,
                                    onCheckedChange = { vm.setScheduleEnabled(item, it) },
                                )
                                Text(
                                    "删除",
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { deleting = item }
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandRed,
                                )
                            }
                        }
                    }
                }
            }
            item {
                HisGhostButton(
                    text = "刷新当前日期号源",
                    onClick = { vm.loadSchedules(doctorId, date) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    deleting?.let { item ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("删除号源格？", fontWeight = FontWeight.SemiBold) },
            text = {
                Text("${item.doctorName.orEmpty()} ${item.workDate.orEmpty()} ${item.slotTime ?: item.slotLabel.orEmpty()}，已有挂号时后端会拒绝删除。")
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteSchedule(item)
                    deleting = null
                }) { Text("确认删除", color = BrandRed) }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) { Text("取消") }
            },
        )
    }
}

@Composable
private fun scheduleChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = Pine,
    selectedLabelColor = Mint,
    labelColor = Muted,
)

private fun shiftDate(date: String, days: Long): String =
    runCatching { LocalDate.parse(date).plusDays(days).toString() }.getOrDefault(LocalDate.now().toString())