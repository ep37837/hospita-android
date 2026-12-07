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
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.rongchengyishu.his.ui.components.DoctorAvatar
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

@Composable
fun RegistrationScreen(
    ui: AppUiState,
    vm: AppViewModel,
    initialDept: String? = null,
    onNavigate: (String) -> Unit,
) {
    // 从首页「热门科室」进入时直接落到对应科室的医生列表
    LaunchedEffect(initialDept) {
        if (!initialDept.isNullOrBlank()) vm.selectDepartment(initialDept)
    }
    val dept = ui.departments.firstOrNull { it.code == ui.selectedDeptCode }
    val doctor = ui.doctors.firstOrNull { it.id == ui.selectedDoctorId }
    val slot = ui.slots.firstOrNull { it.id == ui.selectedSlotId }

    Column(modifier = Modifier.fillMaxSize().background(Cream)) {
        StepBar(
            steps = listOf("选科室", "选医生", "选时段"),
            current = when {
                doctor != null -> 2
                dept != null -> 1
                else -> 0
            },
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (dept == null) {
                item { SectionTitle("请选择就诊科室") }
                items(ui.departments) { d ->
                    HisCard(modifier = Modifier.clickable { vm.selectDepartment(d.code) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBubble(d.emoji)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(d.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    d.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text("›", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.outline)
                        }
                    }
                }
            } else if (doctor == null) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SectionTitle("${dept.name} · 选择医生")
                        Text(
                            "重选科室",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { vm.backToDepartments() },
                        )
                    }
                }
                items(ui.doctors) { doc ->
                    HisCard(modifier = Modifier.clickable { vm.selectDoctor(doc.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            DoctorAvatar(doctorId = doc.id, name = doc.name)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(doc.name, style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.width(8.dp))
                                    Pill(text = doc.title)
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    doc.intro,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "评分 ${doc.rating} · 挂号费 ¥${doc.fee}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                )
                            }
                        }
                    }
                }
            } else {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SectionTitle("${doctor.name}${doctor.title} · 选择时段")
                        Text(
                            "换医生",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { vm.backToDoctors() },
                        )
                    }
                }
                items(ui.slots) { s ->
                    val selected = s.id == ui.selectedSlotId
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) Pine else Paper,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { vm.selectSlot(s.id) },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    s.date,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) CreamOnPine else PineDeep,
                                )
                                Text(
                                    s.period,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (selected) CreamOnPine.copy(alpha = 0.7f) else Muted,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Pill(text = "余 ${s.remaining}", positive = s.remaining > 0)
                                if (selected) {
                                    Spacer(Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(if (selected) Mint else MintSoft),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = PineDeep, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (slot != null && doctor != null) {
            Surface(shadowElevation = 8.dp, color = Paper) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${doctor.name} · ${slot.date} ${slot.period}", style = MaterialTheme.typography.titleMedium, color = PineDeep)
                        Text(
                            "挂号费 ¥${doctor.fee}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Pine,
                        )
                    }
                    Button(
                        onClick = {
                            vm.book()
                            onNavigate("appointments")
                        },
                        enabled = !ui.busy,
                        shape = RoundedCornerShape(999.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Pine,
                            contentColor = CreamOnPine,
                        ),
                    ) {
                        Text("确认预约", modifier = Modifier.padding(horizontal = 6.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        color = PineDeep,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
    )
}

@Composable
private fun StepBar(steps: List<String>, current: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Paper)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        steps.forEachIndexed { index, label ->
            val done = index < current
            val active = index == current
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                done -> MaterialTheme.colorScheme.primary
                                active -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (done) "✓" else "${index + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            done -> MaterialTheme.colorScheme.onPrimary
                            active -> MaterialTheme.colorScheme.onPrimaryContainer
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (index < steps.lastIndex) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(2.dp)
                        .background(if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                )
            }
        }
    }
}
