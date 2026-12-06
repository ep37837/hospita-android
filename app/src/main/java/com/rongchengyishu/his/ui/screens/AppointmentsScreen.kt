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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.EmptyState
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamOnPine
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.LineColor
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.MintSoft
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Pine
import com.rongchengyishu.his.ui.theme.PineDeep
import com.rongchengyishu.his.ui.theme.PineSoft

@Composable
fun AppointmentsScreen(ui: AppUiState, vm: AppViewModel, onNavigate: (String) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("全部", "待就诊", "已完成", "已取消")
    val filtered = ui.appointments.filter {
        when (tab) {
            1 -> it.status == "已预约"
            2 -> it.status == "已完成"
            3 -> it.status == "已取消"
            else -> true
        }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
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
                            "共 ${ui.appointments.size} 条记录 · 近 12 个月",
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tabs.forEachIndexed { index, label ->
                    val selected = tab == index
                    val count = when (index) {
                        1 -> ui.appointments.count { it.status == "已预约" }
                        2 -> ui.appointments.count { it.status == "已完成" }
                        3 -> ui.appointments.count { it.status == "已取消" }
                        else -> ui.appointments.size
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (selected) Pine else MintSoft.copy(alpha = 0.45f))
                            .clickable { tab = index }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text(
                            "$label $count",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) CreamOnPine else PineSoft,
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item { EmptyState("暂无预约记录", "去挂号预约，选择科室与医生") }
        }

        items(filtered, key = { it.id }) { item ->
            val isToday = item.date.contains("今天")
            val dateLabel = monthDay(item.date.substringBefore("（"))
            HisCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // 日期块：固定宽高，避免「今天」撑高卡片
                    Column(
                        modifier = Modifier
                            .width(72.dp)
                            .height(96.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (item.status == "已取消") MaterialTheme.colorScheme.surfaceVariant else Pine,
                            )
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            dateLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (item.status == "已取消") Muted else CreamOnPine,
                            maxLines = 1,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            item.period,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 11.sp),
                            color = if (item.status == "已取消") Muted else CreamOnPine.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                        )
                        if (isToday) {
                            Spacer(Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Mint)
                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                            ) {
                                Text(
                                    "今天",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, lineHeight = 9.sp),
                                    color = PineDeep,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            item.departmentName,
                            style = MaterialTheme.typography.titleSmall,
                            color = Ink,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "${item.doctorName}${item.doctorTitle}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                "排队号 ${item.queueNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Muted,
                            )
                            Text(
                                "¥${item.fee}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Muted,
                            )
                        }
                    }
                    Pill(
                        text = item.status,
                        positive = item.status == "已预约",
                    )
                }
                val canOperate = item.status == "已预约"
                Spacer(Modifier.height(10.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(LineColor.copy(alpha = 0.5f)))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (canOperate) {
                        TextButton(onClick = { onNavigate("queue") }) {
                            Text("查看候诊", color = PineSoft, fontSize = 13.sp)
                        }
                        TextButton(onClick = { vm.cancelAppointment(item.id) }) {
                            Text("取消预约", color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                        }
                    } else {
                        Text(
                            if (item.status == "已取消") "已取消的预约不占用号源" else "就诊已完成，可查看报告",
                            style = MaterialTheme.typography.labelSmall,
                            color = Muted,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
            }
        }

        item {
            Text(
                "温馨提示：请按预约时段提前 15 分钟到院签到；爽约 3 次将限制线上预约。",
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
                textAlign = TextAlign.Start,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

/** "2026-12-07" / "12-07" → "12.07" */
private fun monthDay(date: String): String {
    val parts = date.split("-")
    return if (parts.size >= 3) "${parts[1]}.${parts[2]}" else date
}