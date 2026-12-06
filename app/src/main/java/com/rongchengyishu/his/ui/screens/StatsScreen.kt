package com.rongchengyishu.his.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.SectionHeader
import com.rongchengyishu.his.ui.components.StatTile
import com.rongchengyishu.his.ui.theme.Cream
import androidx.compose.foundation.background


@Composable
fun StatsScreen(ui: AppUiState) {
    val stats = ui.stats
    val trend = stats?.weeklyTrend ?: emptyList()
    val max = (trend.maxOrNull() ?: 1).coerceAtLeast(1)
    val days = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Cream),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text("运营看板", style = MaterialTheme.typography.headlineSmall)
            Text(
                "数据来源：${if (ui.online) "后端统计接口" else "本地演示数据"}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HisCard(modifier = Modifier.weight(1f)) {
                    StatTile("今日挂号", "${stats?.todayRegistrations ?: 0}", "人次")
                }
                HisCard(modifier = Modifier.weight(1f)) {
                    StatTile("今日就诊", "${stats?.todayVisits ?: 0}", "人次", accent = MaterialTheme.colorScheme.secondary)
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HisCard(modifier = Modifier.weight(1f)) {
                    StatTile("待处理会诊", "${stats?.pendingConsults ?: 0}", "条", accent = MaterialTheme.colorScheme.tertiary)
                }
                HisCard(modifier = Modifier.weight(1f)) {
                    StatTile("用药打卡率", "${stats?.checkInRate ?: 0}", "%", accent = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item { SectionHeader("近 7 日挂号趋势", subtitle = "单位：人次") }

        item {
            HisCard {
                if (trend.isEmpty()) {
                    Text("暂无数据", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        trend.forEachIndexed { index, value ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    "$value",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(22.dp)
                                        .height((140 * value / max).coerceAtLeast(6).dp)
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                                            )
                                        ),
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    days.getOrElse(index) { "" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            HisCard {
                Text("科室负荷", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(12.dp))
                listOf("内科" to 0.86f, "外科" to 0.61f, "儿科" to 0.74f, "皮肤科" to 0.42f).forEach { (name, ratio) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(64.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(ratio)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(
                                        if (ratio > 0.8f) MaterialTheme.colorScheme.tertiary
                                        else MaterialTheme.colorScheme.primary
                                    ),
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "${(ratio * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
