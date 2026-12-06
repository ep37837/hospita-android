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
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.data.demo.DemoRxStore
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.HisGhostButton
import com.rongchengyishu.his.ui.components.HisPrimaryButton
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine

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

/**
 * 医生端：只做「接诊 + 开方」。
 * 看病相关功能全部留在患者端，这里不出现挂号、咨询、用药打卡等入口。
 */
@Composable
fun DoctorScreen(ui: AppUiState, onNavigate: (String) -> Unit) {
    val sessionUser = ui.session?.user
    val doctor = ui.doctors.firstOrNull { it.id == sessionUser?.doctorId }
    val doctorName = sessionUser?.realName?.takeIf { it.isNotBlank() } ?: doctor?.name ?: "医生"
    val doctorTitle = doctor?.title ?: "医生"
    var prescribing by remember { mutableStateOf<WaitingPatient?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(Cream)) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column {
                    Eyebrow("DOCTOR WORKBENCH")
                    Text(
                        "接诊候诊",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Pine,
                    )
                    Text(
                        "${doctorName} · ${doctorTitle} · 今日已接诊 11 人",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                }
            }
            item {
                HisCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Pine.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("👨‍⚕️", fontSize = 22.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(doctorName, style = MaterialTheme.typography.titleMedium, color = Ink)
                            Text(
                                "候诊 ${waitingPatients.count { it.status != "诊中" }} 人 · 优先 1 人",
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                            )
                        }
                        Pill(text = "出诊中", positive = true)
                    }
                }
            }
            item {
                Text("候诊队列", style = MaterialTheme.typography.titleMedium, color = Ink)
            }
            items(waitingPatients) { patient ->
                val rx = DemoRxStore.records.firstOrNull { it.patientName == patient.name }
                HisCard {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Pine.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(patient.name.take(1), fontWeight = FontWeight.Bold, color = Pine)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(patient.name, style = MaterialTheme.typography.titleMedium, color = Ink)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "${patient.gender} · ${patient.age} 岁",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Muted,
                                    )
                                }
                                Text(patient.symptom, style = MaterialTheme.typography.bodySmall, color = Muted)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Pill(text = patient.status, positive = patient.status == "已签到")
                                if (patient.risk == "优先") {
                                    Spacer(Modifier.height(4.dp))
                                    Pill(text = "优先", containerColor = MaterialTheme.colorScheme.tertiaryContainer, contentColor = MaterialTheme.colorScheme.tertiary)
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        if (rx != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Pill(text = butlerStatus(rx.status), containerColor = Pine.copy(alpha = 0.08f), contentColor = Pine)
                                Spacer(Modifier.width(8.dp))
                                Text("处方 ${rx.drugs.size} 项 · ${rx.status}", style = MaterialTheme.typography.labelSmall, color = Muted)
                            }
                        } else {
                            HisPrimaryButton(text = "接诊并开方", onClick = { prescribing = patient })
                        }
                    }
                }
            }
            item {
                Text(
                    "开方后处方进入药房「待配药」，药房配药完成患者端才会出现用药计划。",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )
            }
        }

        prescribing?.let { patient ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Ink.copy(alpha = 0.45f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                HisCard(containerColor = Paper) {
                    Column {
                        Eyebrow("PRESCRIPTION")
                        Text("为 ${patient.name} 开方", style = MaterialTheme.typography.titleLarge, color = Ink)
                        Spacer(Modifier.height(8.dp))
                        Text(patient.symptom, style = MaterialTheme.typography.bodySmall, color = Muted)
                        Spacer(Modifier.height(16.dp))
                        Text("常用处方（演示）", style = MaterialTheme.typography.labelMedium, color = Muted)
                        Spacer(Modifier.height(8.dp))
                        listOf("布洛芬缓释胶囊 0.3g × 12 粒", "阿莫西林胶囊 0.5g × 18 粒").forEach {
                            Text("· $it", style = MaterialTheme.typography.bodySmall, color = Ink)
                        }
                        Spacer(Modifier.height(16.dp))
                        HisPrimaryButton(text = "确认开方，送药房配药", onClick = {
                            DemoRxStore.prescribe(
                                patientName = patient.name,
                                gender = patient.gender,
                                age = patient.age,
                                symptom = patient.symptom,
                                doctorName = doctorName,
                                drugs = listOf("布洛芬缓释胶囊 0.3g × 12 粒", "阿莫西林胶囊 0.5g × 18 粒"),
                            )
                            prescribing = null
                        })
                        Spacer(Modifier.height(8.dp))
                        HisGhostButton(text = "取消", onClick = { prescribing = null })
                    }
                }
            }
        }
    }
}

private fun butlerStatus(status: String): String = if (status == "已配药") "已配药" else "待药房配药"