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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.rongchengyishu.his.data.demo.RxRecord
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.HisGhostButton
import com.rongchengyishu.his.ui.components.HisPrimaryButton
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.theme.BrandRed
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamDeep
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine

/**
 * 医生端：只做「接诊 + 开方」。
 * 候诊队列来自患者挂号写入的「已挂号」记录；开方后进入药房待配药队列。
 */
@Composable
fun DoctorScreen(ui: AppUiState, onNavigate: (String) -> Unit) {
    val sessionUser = ui.session?.user
    val doctor = ui.doctors.firstOrNull { it.id == sessionUser?.doctorId }
    val doctorName = sessionUser?.realName?.takeIf { it.isNotBlank() } ?: doctor?.name ?: "医生"
    val doctorTitle = doctor?.title ?: "医生"
    var prescribing by remember { mutableStateOf<RxRecord?>(null) }
    var tab by remember { mutableStateOf(0) }
    val pending = DemoRxStore.waitingFor(doctorName)
    // 只统计当前医生自己的接诊记录，新医生未接诊时不应出现任何“已完成”数据。
    val completedRecords = DemoRxStore.records.filter { it.status != "已挂号" && it.doctorName == doctorName }
    val completedVisits = DemoRxStore.completedVisits.filter { it.doctorName == doctorName }
    val completedCount = completedRecords.size + completedVisits.size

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
                        "${doctorName} · ${doctorTitle} · 今日已完成 ${completedCount} 人",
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
                                "候诊 ${pending.size} 人 · 已完成 ${completedCount} 人",
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                            )
                        }
                        Pill(text = "出诊中", positive = true)
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = tab == 0,
                        onClick = { tab = 0 },
                        label = { Text("候诊队列 ${pending.size}") },
                    )
                    FilterChip(
                        selected = tab == 1,
                        onClick = { tab = 1 },
                        label = { Text("今日已完成 ${completedCount}") },
                    )
                }
            }
            if (tab == 0) {
                item {
                    Text("候诊队列", style = MaterialTheme.typography.titleMedium, color = Ink)
                }
                if (pending.isEmpty()) {
                    item {
                        HisCard {
                            Text(
                                "当前没有候诊患者。患者在患者端挂号后，会自动出现在这里。",
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                            )
                        }
                    }
                }
                items(pending, key = { it.id }) { rx ->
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
                                    Text(rx.patientName.take(1), fontWeight = FontWeight.Bold, color = Pine)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(rx.patientName, style = MaterialTheme.typography.titleMedium, color = Ink)
                                        Spacer(Modifier.width(8.dp))
                                        if (rx.age > 0) {
                                            Text(
                                                "${rx.gender} · ${rx.age} 岁",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Muted,
                                            )
                                        }
                                    }
                                    Text(
                                        if (rx.symptom.isNotBlank()) rx.symptom else "新预约 · ${rx.department}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Muted,
                                    )
                                }
                                Pill(text = "待接诊", containerColor = Pine.copy(alpha = 0.08f), contentColor = Pine)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "挂号 ${rx.createdAt} · ${rx.department} · ${rx.doctorName} 医生",
                                style = MaterialTheme.typography.labelSmall,
                                color = Muted,
                            )
                            Spacer(Modifier.height(12.dp))
                            HisPrimaryButton(text = "接诊并开方", onClick = { prescribing = rx })
                        }
                    }
                }
                item {
                    Text(
                        "开方后患者进入「今日已完成」，处方同时进入药房「待配药」；药房配药完成后，患者端才会出现用药计划。",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
            } else {
                item {
                    Text("今日已完成出诊", style = MaterialTheme.typography.titleMedium, color = Ink)
                }
                if (completedRecords.isEmpty() && completedVisits.isEmpty()) {
                    item {
                        HisCard {
                            Text("今天还没有完成的接诊。", style = MaterialTheme.typography.bodySmall, color = Muted)
                        }
                    }
                }
                items(completedRecords, key = { it.id }) { rx ->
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
                                    Text(rx.patientName.take(1), fontWeight = FontWeight.Bold, color = Pine)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(rx.patientName, style = MaterialTheme.typography.titleMedium, color = Ink)
                                        Spacer(Modifier.width(8.dp))
                                        if (rx.age > 0) {
                                            Text(
                                                "${rx.gender} · ${rx.age} 岁",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Muted,
                                            )
                                        }
                                    }
                                    Text(
                                        if (rx.symptom.isNotBlank()) rx.symptom else "门诊接诊",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Muted,
                                    )
                                }
                                Text("完成于 ${rx.createdAt.takeLast(5)}", style = MaterialTheme.typography.labelSmall, color = Muted)
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Pill(
                                    text = if (rx.status == "已配药") "已配药" else "待药房配药",
                                    containerColor = Pine.copy(alpha = 0.08f),
                                    contentColor = Pine,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "${rx.diagnosis.ifBlank { "门诊接诊 · 已开方" }} · 处方 ${rx.drugs.size} 项",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Ink,
                                )
                            }
                        }
                    }
                }
                items(completedVisits) { visit ->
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
                                    Text(visit.patientName.take(1), fontWeight = FontWeight.Bold, color = Pine)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(visit.patientName, style = MaterialTheme.typography.titleMedium, color = Ink)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            "${visit.gender} · ${visit.age} 岁",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Muted,
                                        )
                                    }
                                    Text(visit.symptom, style = MaterialTheme.typography.bodySmall, color = Muted)
                                }
                                Text("完成于 ${visit.finishedAt}", style = MaterialTheme.typography.labelSmall, color = Muted)
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Pill(text = "已完成", containerColor = Pine.copy(alpha = 0.08f), contentColor = Pine)
                                Spacer(Modifier.width(8.dp))
                                Text(visit.diagnosis, style = MaterialTheme.typography.labelSmall, color = Ink)
                            }
                        }
                    }
                }
                item {
                    Text(
                        "统计口径：仅显示今天已完成接诊的患者，按完成时间倒序；开方后自动归入此列表。",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
            }
        }

        prescribing?.let { patient ->
            val drugs = remember(patient.id) {
                mutableStateListOf<String>()
            }
            var newDrug by remember(patient.id) { mutableStateOf("") }
            var diagnosis by remember(patient.id) { mutableStateOf("门诊接诊 · 已开方") }
            var needDrug by remember(patient.id) { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Ink.copy(alpha = 0.45f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                HisCard(containerColor = Paper) {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 560.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        Eyebrow("PRESCRIPTION")
                        Text("为 ${patient.patientName} 开方", style = MaterialTheme.typography.titleLarge, color = Ink)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (patient.age > 0) "${patient.gender} · ${patient.age} 岁 · ${patient.symptom}" else (patient.symptom.ifBlank { patient.department }),
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                        Spacer(Modifier.height(14.dp))
                        Text("处方内容（可自定义）", style = MaterialTheme.typography.labelMedium, color = Muted)
                        Spacer(Modifier.height(6.dp))
                        if (drugs.isEmpty()) {
                            Text("还没有药品，请在下方添加。", style = MaterialTheme.typography.bodySmall, color = Muted)
                        }
                        drugs.forEachIndexed { index, drug ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("· $drug", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = Ink)
                                Text(
                                    "删除",
                                    modifier = Modifier.clickable { drugs.removeAt(index) },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Muted,
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = newDrug,
                                onValueChange = { newDrug = it },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                placeholder = { Text("如：头孢克肟 0.1g × 6 粒", style = MaterialTheme.typography.bodySmall) },
                            )
                            Spacer(Modifier.width(8.dp))
                            HisGhostButton(text = "添加", onClick = {
                                if (newDrug.isNotBlank()) {
                                    drugs.add(newDrug.trim())
                                    newDrug = ""
                                }
                            })
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(
                                "阿莫西林" to "阿莫西林胶囊 0.5g × 18 粒",
                                "布洛芬" to "布洛芬缓释胶囊 0.3g × 12 粒",
                                "氯雷他定" to "氯雷他定片 10mg × 6 片",
                                "蒙脱石散" to "蒙脱石散 3g × 10 袋",
                                "奥美拉唑" to "奥美拉唑肠溶胶囊 20mg × 14 粒",
                            ).forEach { (label, full) ->
                                Box(
                                    modifier = Modifier
                                        .clickable { if (full !in drugs) drugs.add(full) }
                                        .background(CreamDeep, RoundedCornerShape(50))
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                ) {
                                    Text("+ $label", style = MaterialTheme.typography.labelSmall, color = Ink)
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        OutlinedTextField(
                            value = diagnosis,
                            onValueChange = { diagnosis = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("诊断 / 医嘱") },
                            textStyle = MaterialTheme.typography.bodySmall,
                        )
                        Spacer(Modifier.height(16.dp))
                        if (needDrug && drugs.isEmpty()) {
                            Text(
                                "请先添加至少一种药品，再确认开方。",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandRed,
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                        HisPrimaryButton(text = "确认开方，送药房配药", onClick = {
                            if (drugs.isEmpty()) {
                                needDrug = true
                            } else {
                                needDrug = false
                                DemoRxStore.prescribe(
                                    recordId = patient.id,
                                    drugs = drugs.toList(),
                                    diagnosis = diagnosis.ifBlank { "门诊接诊 · 已开方" },
                                )
                                prescribing = null
                            }
                        })
                        Spacer(Modifier.height(8.dp))
                        HisGhostButton(text = "取消", onClick = { prescribing = null })
                    }
                }
            }
        }
    }
}