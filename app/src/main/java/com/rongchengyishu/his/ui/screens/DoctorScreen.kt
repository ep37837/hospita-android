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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.components.DividerLine
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.InfoRow
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.components.SectionHeader
import com.rongchengyishu.his.ui.components.StatTile
import com.rongchengyishu.his.ui.theme.Cream
import androidx.compose.foundation.background

private data class WaitingPatient(
    val name: String,
    val gender: String,
    val age: Int,
    val symptom: String,
    val status: String,
    val risk: String,
)

private val waitingPatients = listOf(
    WaitingPatient("刘敏", "女", 34, "持续发热 3 天，伴咳嗽", "已签到", "普通"),
    WaitingPatient("王强", "男", 52, "胸闷 2 小时，既往高血压", "待签到", "优先"),
    WaitingPatient("陈雨", "女", 7, "手臂红疹、瘙痒", "已签到", "普通"),
    WaitingPatient("赵磊", "男", 28, "右膝扭伤，肿胀", "诊中", "普通"),
)


@Composable
fun DoctorScreen(ui: AppUiState, onNavigate: (String) -> Unit) {
    val doctor = ui.doctors.firstOrNull { it.id == ui.session?.user?.doctorId }
        ?: ui.doctors.firstOrNull { it.id == "K001" }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Cream),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            HisCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("👨‍⚕️", style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${doctor?.name ?: "医生"}${doctor?.title ?: ""}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            "${doctor?.intro ?: ""}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Pill(text = "出诊中")
                }
            }
        }

        item {
            HisCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    StatTile("今日号源", "18", "个")
                    StatTile("已接诊", "11", "人")
                    StatTile("候诊中", "4", "人", accent = MaterialTheme.colorScheme.tertiary)
                }
            }
        }

        item {
            Text("候诊队列", style = MaterialTheme.typography.titleMedium)
            Text(
                "按签到顺序与风险等级排序，优先接诊高风险患者",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        items(waitingPatients) { patient ->
            HisCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(patient.name.take(1), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(patient.name, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "${patient.gender} · ${patient.age} 岁",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            patient.symptom,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Pill(text = patient.status, positive = patient.status == "已签到")
                        if (patient.risk == "优先") {
                            Spacer(Modifier.height(4.dp))
                            Pill(
                                text = "优先",
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                    }
                }
            }
        }

        item {
            HisCard {
                Text("今日工作概览", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                InfoRow("门诊时段", "上午 08:30–12:00")
                DividerLine()
                InfoRow("平均接诊时长", "8 分钟")
                DividerLine()
                InfoRow("待处理会诊", "2 条")
                DividerLine()
                InfoRow("患者满意度", "98.2%")
            }
        }

        item {
            Text(
                "点击「我的 → 连接设置」可切换后端地址；当前为${if (ui.session?.demo == true) "演示数据" else "在线数据"}模式。",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
