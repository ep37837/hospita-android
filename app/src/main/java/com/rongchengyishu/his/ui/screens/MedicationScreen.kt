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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.IconBubble
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamOnPine
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.MintSoft
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine
import com.rongchengyishu.his.ui.theme.PineDeep
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun MedicationScreen(ui: AppUiState, vm: AppViewModel) {
    val today = LocalDate.now().toString()
    val todayChecks = ui.checkIns.filter { it.date == today }
    val totalSlots = ui.plans.sumOf { it.timesPerDay }.coerceAtLeast(1)
    val doneCount = todayChecks.size
    val percent = (doneCount * 100f / totalSlots).coerceIn(0f, 100f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 18.dp, end = 18.dp, top = 26.dp, bottom = 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Eyebrow("MEDICATION")
            Spacer(Modifier.height(8.dp))
            Text(
                "用药打卡",
                style = MaterialTheme.typography.displaySmall,
                color = PineDeep,
            )
            Text(
                "今日已完成 $doneCount / $totalSlots 次，按医嘱坚持服药。",
                style = MaterialTheme.typography.bodyMedium,
                color = Muted,
            )
        }

        item {
            HisCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${percent.roundToInt()}%",
                            style = MaterialTheme.typography.displayMedium,
                            color = Pine,
                        )
                        Text(
                            "今日依从率",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Muted,
                        )
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { percent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = Pine,
                            trackColor = MintSoft,
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            if (percent >= 100f) "太棒了，今日用药全部完成。" else "还有 ${totalSlots - doneCount} 次待服用，记得打卡。",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(Pine, PineDeep))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("💊", style = MaterialTheme.typography.headlineSmall)
                    }
                }
            }
        }

        items(ui.plans, key = { it.id }) { plan ->
            val done = todayChecks.count { it.planId == plan.id }
            HisCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBubble("💊", tint = MintSoft)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(plan.name, style = MaterialTheme.typography.titleMedium, color = PineDeep)
                        Text(
                            plan.dosage,
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                    }
                    Pill(
                        text = if (done >= plan.timesPerDay) "已完成" else "进行中",
                        positive = done >= plan.timesPerDay,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(plan.timesPerDay) { index ->
                        val checked = todayChecks.any { it.planId == plan.id && it.slot == index }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (checked) Pine else Paper)
                                .clickable { vm.toggleCheckIn(plan.id, index) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(if (checked) Mint else MintSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (checked) {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(11.dp),
                                        tint = PineDeep,
                                    )
                                }
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "第 ${index + 1} 次",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (checked) CreamOnPine else Muted,
                            )
                        }
                    }
                }
                if (plan.remark.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "医嘱：${plan.remark}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
            }
        }

        item {
            HisCard(containerColor = MintSoft) {
                Text("为什么会漏服？", style = MaterialTheme.typography.titleMedium, color = PineDeep)
                Spacer(Modifier.height(6.dp))
                Text(
                    "App 会在 8:00–21:00 每 6 小时检查一次计划；建议同时开启系统通知权限，避免提醒被拦截。",
                    style = MaterialTheme.typography.bodySmall,
                    color = Pine,
                )
            }
        }
    }
}