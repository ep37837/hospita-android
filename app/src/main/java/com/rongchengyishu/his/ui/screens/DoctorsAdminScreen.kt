package com.rongchengyishu.his.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.rongchengyishu.his.data.model.DoctorDirItemDto
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.HisGhostButton
import com.rongchengyishu.his.ui.components.HisPrimaryButton
import com.rongchengyishu.his.ui.components.HisTopBar
import com.rongchengyishu.his.ui.components.LoadingBox
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.theme.BrandRed
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamDeep
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.MintSoft
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine

/**
 * 管理员：科室与医生管理。
 * 展示医生目录，支持维护职称 / 科室 / 号别 / 挂号费，并可停用或启用账号。
 */
@Composable
fun DoctorsAdminScreen(ui: AppUiState, vm: AppViewModel, onBack: () -> Unit) {
    val staff = ui.staff
    var dept by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf<DoctorDirItemDto?>(null) }

    LaunchedEffect(ui.session?.user?.id) {
        vm.loadAdminDoctors()
    }

    val doctors = staff.doctorsDir.filter { dept == null || it.deptName == dept }
    val depts = staff.doctorsDir.mapNotNull { it.deptName }.distinct().sorted()

    Scaffold(
        containerColor = Cream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            HisTopBar(title = "科室与医生", onBack = onBack, windowInsets = WindowInsets(0, 0, 0, 0))
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column {
                    Eyebrow("DEPARTMENTS & DOCTORS")
                    Text("科室与医生", style = MaterialTheme.typography.headlineSmall, color = Pine)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "共 ${staff.doctorsDir.size} 位医生 · ${depts.size} 个科室。可修改职称、所属科室、号别与挂号费。",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = dept == null,
                        onClick = { dept = null },
                        label = { Text("全部科室") },
                        colors = doctorChipColors(),
                    )
                    depts.forEach { d ->
                        FilterChip(
                            selected = dept == d,
                            onClick = { dept = d },
                            label = { Text(d) },
                            colors = doctorChipColors(),
                        )
                    }
                }
            }

            if (staff.doctorsDir.isEmpty()) {
                item { LoadingBox("正在加载医生目录…") }
            }

            items(doctors, key = { it.doctorId.orEmpty() }) { doctor ->
                HisCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    doctor.realName.orEmpty().ifBlank { doctor.doctorId.orEmpty() },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Ink,
                                )
                                Spacer(Modifier.width(8.dp))
                                Pill(text = doctor.title.orEmpty().ifBlank { "医师" })
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                listOfNotNull(
                                    doctor.deptName?.takeIf { it.isNotBlank() },
                                    doctor.registLevel?.takeIf { it.isNotBlank() },
                                    doctor.registFee?.let { "挂号费 ¥${"%.2f".format(it)}" },
                                    doctor.doctorId?.takeIf { it.isNotBlank() }?.let { "工号 $it" },
                                ).joinToString(" · "),
                                style = MaterialTheme.typography.labelSmall,
                                color = Muted,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Pill(
                                text = if (doctor.enabled == false) "已停用" else "可挂号",
                                containerColor = if (doctor.enabled == false) CreamDeep else MintSoft,
                                contentColor = if (doctor.enabled == false) Muted else Pine,
                            )
                            Spacer(Modifier.height(6.dp))
                            ActionPill("编辑", primary = false) { editing = doctor }
                            val userId = doctor.userId
                            if (userId != null) {
                                Spacer(Modifier.height(4.dp))
                                ActionPill(
                                    text = if (doctor.enabled == false) "启用" else "停用",
                                    primary = false,
                                ) {
                                    vm.updateUserStatus(userId, if (doctor.enabled == false) "ACTIVE" else "REJECTED")
                                    vm.loadAdminDoctors()
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editing?.let { doctor ->
        DoctorEditOverlay(doctor, vm, onClose = { editing = null })
    }
}

@Composable
private fun DoctorEditOverlay(
    doctor: DoctorDirItemDto,
    vm: AppViewModel,
    onClose: () -> Unit,
) {
    var title by remember(doctor.doctorId) { mutableStateOf(doctor.title.orEmpty()) }
    var dept by remember(doctor.doctorId) { mutableStateOf(doctor.deptName.orEmpty()) }
    var level by remember(doctor.doctorId) { mutableStateOf(doctor.registLevel.orEmpty()) }
    var fee by remember(doctor.doctorId) { mutableStateOf(doctor.registFee?.toString() ?: "0") }
    var error by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize().background(Ink.copy(alpha = 0.45f)).padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        HisCard(containerColor = Paper) {
            Column(modifier = Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState())) {
                Eyebrow("EDIT DOCTOR")
                Text(
                    "编辑医生 · ${doctor.realName.orEmpty()}",
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink,
                )
                Text(
                    "工号 ${doctor.doctorId.orEmpty()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
                Spacer(Modifier.height(10.dp))
                DoctorField("职称（如：主任医师 / 主治医师）", title) { title = it }
                DoctorField("所属科室", dept) { dept = it }
                DoctorField("号别（普通号 / 专家号）", level) { level = it }
                DoctorField("挂号费（元）", fee, KeyboardType.Decimal) { fee = it }
                if (error.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(error, style = MaterialTheme.typography.labelSmall, color = BrandRed)
                }
                Spacer(Modifier.height(12.dp))
                HisPrimaryButton(
                    text = if (busy) "保存中…" else "保存修改",
                    enabled = !busy,
                    onClick = {
                        val feeValue = fee.trim().toDoubleOrNull()
                        if (feeValue == null || feeValue < 0) {
                            error = "挂号费需为不小于 0 的数字"
                        } else {
                            busy = true
                            error = ""
                            vm.updateDoctorProfile(
                                doctorId = doctor.doctorId.orEmpty(),
                                title = title,
                                deptName = dept,
                                registLevel = level,
                                registFee = feeValue,
                            ) { ok, err ->
                                busy = false
                                if (ok) onClose() else error = err
                            }
                        }
                    },
                )
                Spacer(Modifier.height(8.dp))
                HisGhostButton(text = "取消", onClick = onClose, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun doctorChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = Pine,
    selectedLabelColor = MintSoft,
    labelColor = Muted,
)

@Composable
private fun DoctorField(
    label: String,
    value: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
    )
}