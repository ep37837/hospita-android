package com.rongchengyishu.his.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.HisGhostButton
import com.rongchengyishu.his.ui.components.InfoRow
import com.rongchengyishu.his.ui.components.LoadingBox
import com.rongchengyishu.his.ui.components.SectionHeader
import com.rongchengyishu.his.ui.components.StatTile
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamDeep
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Pine

/**
 * 管理员：运营统计。
 * 数据来自后端 /api/v1/stats 下的 overview / analytics / workbench / hourly / pharmacy。
 */
@Composable
fun StatsScreen(ui: AppUiState, vm: AppViewModel) {
    val staff = ui.staff
    val ov = staff.overview
    val an = staff.analytics
    val hourly = staff.hourly
    val wb = staff.workbench
    val ph = staff.pharmacyStats

    LaunchedEffect(ui.session?.user?.id) {
        vm.loadAdminStats()
        vm.loadAdminHome()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                Eyebrow("OPERATION ANALYTICS")
                Text("运营统计", style = MaterialTheme.typography.headlineSmall, color = Pine)
                Text(
                    "区间 ${ov?.rangeLabel ?: "-"}（${ov?.from ?: "-"} ~ ${ov?.to ?: "-"}） · 数据来自后端统计接口",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("month" to "本月", "30d" to "近30天").forEach { (range, label) ->
                    FilterChip(
                        selected = staff.statsRange == range,
                        onClick = { vm.loadAdminStats(range = range, days = staff.statsDays) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Pine,
                            selectedLabelColor = Mint,
                            labelColor = Muted,
                        ),
                    )
                }
                listOf(7, 14, 30).forEach { days ->
                    FilterChip(
                        selected = staff.statsDays == days,
                        onClick = { vm.loadAdminStats(range = staff.statsRange, days = days) },
                        label = { Text("趋势 $days 天") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Pine,
                            selectedLabelColor = Mint,
                            labelColor = Muted,
                        ),
                    )
                }
            }
        }

        if (staff.statsLoading && ov == null) {
            item { LoadingBox("正在加载运营统计…") }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HisCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                    StatTile("门诊人次", "${ov?.outpatientCount ?: 0}", "人次")
                }
                HisCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                    StatTile("日均人次", "%.1f".format(ov?.dailyAverage ?: 0.0), "人次", accent = Pine)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HisCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                    StatTile("号源利用率", "%.1f".format(ov?.slotUtilizationPercent ?: 0.0), "%", accent = Pine)
                }
                HisCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                    StatTile("退号率", "%.1f".format(ov?.cancelRatePercent ?: 0.0), "%", accent = Pine)
                }
            }
        }
        item {
            HisCard {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatTile("平均候诊", "${ov?.avgWaitMinutes ?: 0}", "分钟", accent = Pine)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        StatTile("最大候诊", "${ov?.maxWaitMinutes ?: 0}", "分钟", accent = Pine)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "最长候诊科室：${ov?.maxWaitDept ?: "-"} · 环比 ${"%+.1f".format(ov?.momDeltaPercent ?: 0.0)}% · 号源 ${ov?.slotBooked ?: 0}/${ov?.slotCapacity ?: 0}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )
            }
        }

        item {
            SectionHeader("今日运行工作台", subtitle = "数据日期 ${wb?.date ?: "今日"}")
        }
        item {
            HisCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatTile("挂号", "${wb?.registrations ?: 0}", "", accent = Pine)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        StatTile("已接诊", "${wb?.diagnosed ?: 0}", "", accent = Pine)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        StatTile("已发药", "${wb?.dispensed ?: 0}", "", accent = Pine)
                    }
                }
                Spacer(Modifier.height(6.dp))
                InfoRow("今日总收入", "¥${"%.2f".format(wb?.totalRevenue ?: 0.0)}")
                InfoRow("挂号费 / 药品费 / 其他", "¥${"%.2f".format(wb?.registFeeRevenue ?: 0.0)} / ¥${"%.2f".format(wb?.drugRevenue ?: 0.0)} / ¥${"%.2f".format(wb?.otherRevenue ?: 0.0)}")
                InfoRow("签到率", "%.1f".format(wb?.checkInRatePercent ?: 0.0) + "%（${wb?.checkInCount ?: 0} 人次）")
                InfoRow("待办任务", "${wb?.pendingTasks ?: 0} 项（待接诊 ${wb?.pendingVisits ?: 0} / 待发药 ${wb?.pendingDispense ?: 0} / 待回复 ${wb?.pendingMessages ?: 0}）")
            }
        }

        item {
            SectionHeader(
                "门诊趋势",
                subtitle = if (an?.peak != null) "峰值 ${an.peak.date} · ${an.peak.count} 人次 · 周均 ${"%.1f".format(an.weeklyAverage)} 人次" else "近 ${staff.statsDays} 天",
            )
        }
        item {
            HisCard {
                val trend = an?.trend.orEmpty()
                if (trend.isEmpty()) {
                    Text("暂无趋势数据", style = MaterialTheme.typography.bodySmall, color = Muted)
                } else {
                    val maxCount = (trend.maxOfOrNull { it.count } ?: 1L).coerceAtLeast(1L)
                    Row(
                        modifier = Modifier.fillMaxWidth().height(168.dp).horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(if (trend.size > 16) 10.dp else 4.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        trend.forEach { point ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.width(if (trend.size > 16) 28.dp else 20.dp),
                            ) {
                                Text("${point.count}", style = MaterialTheme.typography.labelSmall, color = Pine)
                                Spacer(Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .width(if (trend.size > 16) 14.dp else 10.dp)
                                        .height(((110.0 * point.count / maxCount).toInt()).coerceAtLeast(4).dp)
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(Pine),
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    if (trend.size > 8) point.date.orEmpty().takeLast(2) + "日"
                                    else "${point.date.orEmpty().takeLast(5)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Muted,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "单位：人次，按日期升序，缺数日期补 0；爽约率 ${"%.1f".format(an?.noShowRatePercent ?: 0.0)}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
            }
        }

        item {
            SectionHeader("科室分布", subtitle = "与趋势同区间")
        }
        item {
            HisCard {
                val depts = an?.departments.orEmpty()
                if (depts.isEmpty()) {
                    Text("暂无科室数据", style = MaterialTheme.typography.bodySmall, color = Muted)
                } else {
                    depts.forEach { d ->
                        RatioRow(d.deptName.orEmpty(), d.count, d.percent)
                    }
                }
            }
        }

        item {
            SectionHeader("医生接诊 TOP5", subtitle = "按接诊人次排序")
        }
        item {
            HisCard {
                val docs = an?.doctors.orEmpty()
                if (docs.isEmpty()) {
                    Text("暂无医生数据", style = MaterialTheme.typography.bodySmall, color = Muted)
                } else {
                    docs.forEachIndexed { index, d ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${index + 1}",
                                style = MaterialTheme.typography.titleSmall,
                                color = Pine,
                                modifier = Modifier.width(22.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(d.doctorName.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = Ink)
                                Text(d.deptName.orEmpty(), style = MaterialTheme.typography.labelSmall, color = Muted)
                            }
                            Text(
                                "${d.count} 人次 · ${"%.1f".format(d.percent)}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = Muted,
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionHeader("挂号渠道构成", subtitle = "合计 ${an?.channelTotal ?: 0} 人次")
        }
        item {
            HisCard {
                val channels = an?.channels.orEmpty()
                if (channels.isEmpty()) {
                    Text("暂无渠道数据", style = MaterialTheme.typography.bodySmall, color = Muted)
                } else {
                    channels.forEach { c ->
                        RatioRow(c.label ?: c.channel.orEmpty(), c.count, c.percent)
                    }
                }
            }
        }

        item {
            SectionHeader(
                "分时段门诊量",
                subtitle = hourly?.let { "峰值 ${it.peakHour}:00 · ${it.peakCount} 人次 · 时均 ${"%.1f".format(it.averagePerHour)}" } ?: "08:00–18:00",
            )
        }
        item {
            HisCard {
                val points = hourly?.points.orEmpty()
                if (points.isEmpty()) {
                    Text("暂无分时段数据", style = MaterialTheme.typography.bodySmall, color = Muted)
                } else {
                    val maxPoint = (points.maxOfOrNull { it.count } ?: 1L).coerceAtLeast(1L)
                    Row(
                        modifier = Modifier.fillMaxWidth().height(150.dp).horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        points.forEach { p ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.width(40.dp),
                            ) {
                                Text("${p.count}", style = MaterialTheme.typography.labelSmall, color = Pine)
                                Spacer(Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .width(16.dp)
                                        .height(((100.0 * p.count / maxPoint).toInt()).coerceAtLeast(4).dp)
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(Pine.copy(alpha = 0.85f)),
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "${p.hour}:00",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Muted,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "日期 ${hourly?.date ?: "-"} · 合计 ${hourly?.total ?: 0} 人次",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
            }
        }

        item {
            SectionHeader("药房运行指标")
        }
        item {
            HisCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatTile("待发药", "${ph?.pendingDispense ?: 0}", "", accent = Pine)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        StatTile("今日已发", "${ph?.dispensedToday ?: 0}", "", accent = Pine)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        StatTile("低库存", "${ph?.lowStockCount ?: 0}", "", accent = Pine)
                    }
                }
                Spacer(Modifier.height(6.dp))
                InfoRow("本月已发处方", "${ph?.dispensedThisMonth ?: 0} 张")
                InfoRow("处方明细数", "${ph?.prescriptionItemCount ?: 0} 条")
                InfoRow("药品收入", "¥${"%.2f".format(ph?.drugRevenue ?: 0.0)}")
            }
        }

        item {
            HisGhostButton(
                text = if (staff.statsLoading) "刷新中…" else "刷新统计数据",
                onClick = { vm.loadAdminStats(staff.statsRange, staff.statsDays) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun RatioRow(label: String, count: Long, percent: Double) {
    val ratio = (percent / 100.0).coerceIn(0.0, 1.0).toFloat()
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = Ink,
            modifier = Modifier.width(88.dp),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(CreamDeep),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio.coerceAtLeast(if (count > 0) 0.02f else 0f))
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Pine),
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            "$count · ${"%.1f".format(percent)}%",
            style = MaterialTheme.typography.labelSmall,
            color = Muted,
            modifier = Modifier.width(78.dp),
        )
    }
}