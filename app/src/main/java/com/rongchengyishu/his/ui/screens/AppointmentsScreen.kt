package com.rongchengyishu.his.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.EmptyState
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.Pill

@Composable
fun AppointmentsScreen(ui: AppUiState, vm: AppViewModel, onNavigate: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("我的预约", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "共 ${ui.appointments.size} 条挂号记录",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(onClick = { onNavigate("register") }, shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)) {
                    Text("去挂号")
                }
            }
        }

        if (ui.appointments.isEmpty()) {
            item {
                EmptyState("暂无预约记录", "去挂号预约，选择科室与医生")
            }
        }

        items(ui.appointments, key = { it.id }) { item ->
            HisCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${item.departmentName} · ${item.doctorName}${item.doctorTitle}",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${item.date} ${item.period}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            "排队号 ${item.queueNumber} · ¥${item.fee} · 单号 ${item.id}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Pill(
                        text = item.status,
                        positive = item.status == "已预约",
                    )
                }
                val canOperate = item.status == "已预约"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    if (canOperate) {
                        TextButton(onClick = { onNavigate("queue") }) { Text("查看候诊") }
                    }
                    if (canOperate) {
                        TextButton(
                            onClick = { vm.cancelAppointment(item.id) },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        ) { Text("取消预约") }
                    } else {
                        Text(
                            "已取消的预约不占用号源",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(8.dp),
                        )
                    }
                }
            }
        }

        item {
            Text(
                "温馨提示：请按预约时段提前 15 分钟到院签到；爽约 3 次将限制线上预约。",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}