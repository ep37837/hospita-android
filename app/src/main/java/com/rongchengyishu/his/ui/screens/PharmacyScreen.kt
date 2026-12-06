package com.rongchengyishu.his.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rongchengyishu.his.data.demo.DemoRxStore
import com.rongchengyishu.his.data.demo.NotificationStore
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.HisPrimaryButton
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Pine

/**
 * 药房端：以「配药」为主。
 * 只有医生已开方（处方进入待配药）的记录才显示「配药」按钮；
 * 配药完成后，患者端才会出现用药计划。
 */
@Composable
fun PharmacyScreen(ui: AppUiState) {
    var filter by remember { mutableStateOf("待配药") }
    val records = DemoRxStore.records
        .filter { filter == "全部" || it.status == filter }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                Eyebrow("PHARMACY DISPENSING")
                Text("药房配药", style = MaterialTheme.typography.headlineSmall, color = Pine)
                Text(
                    "共 ${records.size} 张处方 · 待配药 ${DemoRxStore.records.count { it.status == "待配药" }} 张",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("待配药", "已配药", "全部").forEach { label ->
                    FilterChip(
                        selected = filter == label,
                        onClick = { filter = label },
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
        items(records, key = { it.id }) { rx ->
            HisCard {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Pine.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("💊", style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(rx.patientName, style = MaterialTheme.typography.titleMedium, color = Ink)
                                Spacer(Modifier.width(8.dp))
                                Text("${rx.gender} · ${rx.age} 岁", style = MaterialTheme.typography.labelSmall, color = Muted)
                            }
                            Text(rx.symptom, style = MaterialTheme.typography.bodySmall, color = Muted)
                            Text("开方医生 ${rx.doctorName} · ${rx.createdAt}", style = MaterialTheme.typography.labelSmall, color = Muted)
                        }
                        Pill(text = rx.status, positive = rx.status == "已配药")
                    }
                    Spacer(Modifier.height(10.dp))
                    rx.drugs.forEach {
                        Text("· $it", style = MaterialTheme.typography.bodySmall, color = Ink)
                    }
                    if (rx.status == "待配药") {
                        Spacer(Modifier.height(12.dp))
                        HisPrimaryButton(
                            text = "核对处方并配药",
                            onClick = {
                                DemoRxStore.dispense(rx.id)
                                NotificationStore.notifyDispensed(rx)
                            },
                        )
                    } else {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "已配药 ${rx.dispensedAt ?: ""} · 患者端已生成用药计划",
                            style = MaterialTheme.typography.labelSmall,
                            color = Muted,
                        )
                    }
                }
            }
        }
        item {
            Text(
                "医生开方后处方才会出现在这里；未开方的患者无法配药。",
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
            )
        }
    }
}