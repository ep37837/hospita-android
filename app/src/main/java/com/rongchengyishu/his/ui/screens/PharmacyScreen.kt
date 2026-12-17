package com.rongchengyishu.his.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.rongchengyishu.his.data.model.InventoryItemDto
import com.rongchengyishu.his.data.model.RegistrationRecordDto
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.HisGhostButton
import com.rongchengyishu.his.ui.components.HisPrimaryButton
import com.rongchengyishu.his.ui.components.HisSegmentedTabs
import com.rongchengyishu.his.ui.components.HisSoftChip
import com.rongchengyishu.his.ui.components.LoadingBox
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.components.StatTile
import com.rongchengyishu.his.ui.theme.BrandRed
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamDeep
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.MintSoft
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine

/**
 * 药房端工作台：配药（待发药/已发药列表、处方明细、确认发药）、
 * 库存（低库存筛选、入库/盘点/退库调整）、用药冲突字典。
 * 数据全部来自后端真实接口。
 */
@Composable
fun PharmacyScreen(ui: AppUiState, vm: AppViewModel) {
    val staff = ui.staff
    val stats = staff.pharmacyStats
    var tab by remember { mutableStateOf(0) }
    var keyword by remember { mutableStateOf("") }
    var adjusting by remember { mutableStateOf<InventoryItemDto?>(null) }
    var editing by remember { mutableStateOf<InventoryItemDto?>(null) }

    LaunchedEffect(ui.session?.user?.id) {
        vm.loadPharmacyHome()
        vm.loadInventory()
        vm.loadConflicts()
    }

    Box(modifier = Modifier.fillMaxSize().background(Cream)) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column {
                    Eyebrow("PHARMACY WORKBENCH")
                    Text("药房工作台", style = MaterialTheme.typography.headlineSmall, color = Pine)
                    Text(
                        "${ui.session?.user?.realName ?: "药师"} · 配药与药品库存管理",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HisCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                        StatTile("待发药", "${stats?.pendingDispense ?: 0}", "张")
                    }
                    HisCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                        StatTile("今日已发", "${stats?.dispensedToday ?: 0}", "张", accent = Pine)
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HisCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                        StatTile("低库存", "${stats?.lowStockCount ?: 0}", "种", accent = if ((stats?.lowStockCount ?: 0) > 0) BrandRed else Pine)
                    }
                    HisCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                        StatTile("本月已发", "${stats?.dispensedThisMonth ?: 0}", "张", accent = Pine)
                    }
                }
            }
            item {
                HisSegmentedTabs(
                    options = listOf("配药", "库存", "用药冲突"),
                    selectedIndex = tab,
                    onSelect = { tab = it },
                )
            }

            when (tab) {
                0 -> {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf<Pair<Int?, String>>(2 to "待发药", 3 to "已发药", null to "全部").forEach { (status, label) ->
                                HisSoftChip(
                                    label = label,
                                    selected = staff.regStatus == status,
                                    onClick = { vm.loadStaffRegistrations(status, keyword) },
                                )
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0 to "全部时间", 1 to "今天", 7 to "近 7 天").forEach { (days, label) ->
                                FilterChip(
                                    selected = staff.regRangeDays == days,
                                    onClick = { vm.loadStaffRegistrations(staff.regStatus, keyword, days) },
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
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = keyword,
                                onValueChange = { keyword = it },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                placeholder = { Text("患者姓名 / 卡号 / 诊断", style = MaterialTheme.typography.bodySmall) },
                                shape = RoundedCornerShape(16.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            HisGhostButton(text = "查询", onClick = { vm.loadStaffRegistrations(staff.regStatus, keyword) })
                        }
                    }
                    if (staff.regsLoading && staff.regs.isEmpty()) {
                        item { LoadingBox("正在加载处方列表…") }
                    }
                    if (!staff.regsLoading && staff.regs.isEmpty()) {
                        item {
                            HisCard {
                                Text(
                                    "当前筛选条件下没有处方。医生接诊保存后，处方会自动进入「待发药」。",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Muted,
                                )
                            }
                        }
                    }
                    items(staff.regs, key = { it.id }) { record ->
                        PharmacyRecordCard(
                            record = record,
                            onOpen = { vm.openPrescription(record) },
                            onReturn = { vm.returnDispense(record) },
                            busy = ui.busy,
                        )
                    }
                    if (staff.regs.size.toLong() < staff.regsTotal) {
                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                HisGhostButton(
                                    text = if (staff.regsLoading) "加载中…" else "加载更多（共 ${staff.regsTotal} 条）",
                                    onClick = { if (!staff.regsLoading) vm.loadMoreStaffRegistrations() },
                                )
                            }
                        }
                    }
                }
                1 -> {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HisSoftChip(
                                label = "全部 ${staff.inventoryTotal}",
                                selected = !staff.inventoryLowOnly,
                                onClick = { vm.loadInventory(false) },
                            )
                            HisSoftChip(
                                label = "只看低库存",
                                selected = staff.inventoryLowOnly,
                                onClick = { vm.loadInventory(true) },
                            )
                        }
                    }
                    if (staff.loading && staff.inventory.isEmpty()) {
                        item { LoadingBox("正在加载药品库存…") }
                    }
                    if (!staff.loading && staff.inventory.isEmpty()) {
                        item {
                            HisCard {
                                Text("没有符合条件的药品库存记录。", style = MaterialTheme.typography.bodySmall, color = Muted)
                            }
                        }
                    }
                    items(staff.inventory, key = { it.id }) { inv ->
                        InventoryCard(inv, onAdjust = { adjusting = inv }, onEdit = { editing = inv })
                    }
                }
                else -> {
                    item {
                        HisGhostButton(text = "刷新冲突字典", onClick = { vm.loadConflicts() })
                    }
                    if (staff.conflicts.isEmpty()) {
                        item {
                            HisCard {
                                Text("暂无用药冲突字典数据。", style = MaterialTheme.typography.bodySmall, color = Muted)
                            }
                        }
                    }
                    items(staff.conflicts, key = { it.id }) { conflict ->
                        val high = conflict.severity.equals("HIGH", true)
                        HisCard {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "${conflict.leftMedicationName.orEmpty()} × ${conflict.rightMedicationName.orEmpty()}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Ink,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Pill(
                                        text = if (high) "高风险 · 禁止联用" else "中风险 · 谨慎使用",
                                        containerColor = if (high) BrandRed.copy(alpha = 0.12f) else MintSoft,
                                        contentColor = if (high) BrandRed else Pine,
                                    )
                                }
                                if (!conflict.guidance.isNullOrBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(conflict.guidance, style = MaterialTheme.typography.bodySmall, color = Muted)
                                }
                            }
                        }
                    }
                }
            }
        }

        staff.prescriptionRecord?.let { record ->
            PrescriptionOverlay(ui, vm, record)
        }
        adjusting?.let { inv ->
            AdjustInventoryOverlay(vm, inv) { adjusting = null }
        }
        editing?.let { inv ->
            EditCatalogOverlay(vm, inv) { editing = null }
        }
    }
}

@Composable
private fun PharmacyRecordCard(
    record: RegistrationRecordDto,
    onOpen: () -> Unit,
    onReturn: () -> Unit,
    busy: Boolean,
) {
    val pending = record.visitState == 2
    HisCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen)) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(record.realname.orEmpty(), style = MaterialTheme.typography.titleMedium, color = Ink)
                        Spacer(Modifier.width(8.dp))
                        val meta = listOfNotNull(record.gender, record.age?.let { "$it 岁" }).joinToString(" · ")
                        if (meta.isNotBlank()) {
                            Text(meta, style = MaterialTheme.typography.labelSmall, color = Muted)
                        }
                    }
                    Text(
                        "${record.registDate.orEmpty()} · ${record.deptName.orEmpty()} · 开方医生 ${record.doctorName.orEmpty()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
                Pill(
                    text = record.visitStateLabel ?: if (pending) "已看诊" else "已取药",
                    containerColor = if (pending) Pine.copy(alpha = 0.1f) else CreamDeep,
                    contentColor = if (pending) Pine else Muted,
                )
            }
            if (!record.diagnosis.isNullOrBlank()) {
                Spacer(Modifier.height(6.dp))
                Text("诊断：${record.diagnosis}", style = MaterialTheme.typography.bodySmall, color = Ink)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                if (record.hasPrescription) "处方 ${record.prescriptionItemCount} 项 · 药费 ¥${"%.2f".format(record.prescriptionTotal)}"
                else "无目录内处方明细 · 药费 ¥${"%.2f".format(record.drugPrice ?: 0.0)}",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            if (record.visitState == 3) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "已发药 ${record.dispensedAt.orEmpty()} · 发药人 ${record.dispensedByName.orEmpty().ifBlank { "-" }}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionPill(
                    text = if (pending) "核对处方并发药" else "查看处方明细",
                    primary = pending,
                    enabled = !busy,
                    onClick = onOpen,
                )
                if (!pending && record.visitState == 3) {
                    ActionPill(
                        text = "退药",
                        primary = false,
                        enabled = !busy,
                        onClick = onReturn,
                    )
                }
            }
        }
    }
}

@Composable
private fun PrescriptionOverlay(ui: AppUiState, vm: AppViewModel, record: RegistrationRecordDto) {
    val staff = ui.staff
    val detail = staff.prescription
    val pending = record.visitState == 2
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink.copy(alpha = 0.45f))
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        HisCard(containerColor = Paper) {
            Column(
                modifier = Modifier
                    .heightIn(max = 620.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Eyebrow("PRESCRIPTION REVIEW")
                Text(
                    "处方核对 · ${record.realname.orEmpty()}",
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink,
                )
                Text(
                    listOfNotNull(record.gender, record.age?.let { "$it 岁" }, record.deptName, record.doctorName, record.visitStateLabel)
                        .joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
                Spacer(Modifier.height(10.dp))
                if (staff.prescriptionLoading) {
                    LoadingBox("正在读取处方明细…")
                } else if (detail == null) {
                    Text("未读取到处方明细。", style = MaterialTheme.typography.bodySmall, color = Muted)
                } else if (detail.items.isNullOrEmpty()) {
                    Text(
                        "该挂号单没有目录内处方明细，确认发药不会扣减库存。",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                } else {
                    detail.items.forEach { line ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Cream)
                                .padding(10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "${line.medicationName.orEmpty()} ${line.specification.orEmpty()}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Ink,
                                    modifier = Modifier.weight(1f),
                                )
                                if (line.manualEntry) {
                                    Pill(text = "手录", containerColor = CreamDeep, contentColor = Muted)
                                }
                            }
                            Text(
                                "${line.dosage.orEmpty()} · ${line.frequency.orEmpty()} · ${line.route.orEmpty().ifBlank { "口服" }} · × ${line.quantity ?: 0}${line.unit.orEmpty()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                            )
                            if (!line.instructions.isNullOrBlank()) {
                                Text("用法：${line.instructions}", style = MaterialTheme.typography.labelSmall, color = Muted)
                            }
                            Text(
                                "¥${"%.2f".format(line.unitPrice ?: 0.0)} × ${line.quantity ?: 0} = ¥${"%.2f".format(line.amount ?: 0.0)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Pine,
                            )
                        }
                    }
                    Text(
                        "药费合计 ¥${"%.2f".format(detail.totalAmount)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = Pine,
                    )
                }
                if (!record.diagnosis.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text("诊断：${record.diagnosis}", style = MaterialTheme.typography.bodySmall, color = Ink)
                }
                Spacer(Modifier.height(12.dp))
                if (pending) {
                    HisPrimaryButton(
                        text = if (ui.busy) "发药处理中…" else "确认发药并扣减库存",
                        enabled = !ui.busy && !staff.prescriptionLoading,
                        onClick = { vm.dispenseRegistration(record) },
                    )
                } else {
                    Text(
                        "该记录当前状态为「${record.visitStateLabel.orEmpty()}」，仅「已看诊」状态可发药。",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
                Spacer(Modifier.height(8.dp))
                HisGhostButton(text = "关闭", onClick = { vm.closePrescription() }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun InventoryCard(inv: InventoryItemDto, onAdjust: () -> Unit, onEdit: () -> Unit) {
    HisCard {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "${inv.medicationName} ${inv.specification.orEmpty()}",
                        style = MaterialTheme.typography.titleSmall,
                        color = Ink,
                    )
                    Text(
                        "编码 ${inv.medicationCode.orEmpty().ifBlank { "-" }} · 单价 ¥${"%.2f".format(inv.unitPrice ?: 0.0)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
                Pill(
                    text = if (inv.lowStock) "低库存" else "库存充足",
                    containerColor = if (inv.lowStock) BrandRed.copy(alpha = 0.12f) else MintSoft,
                    contentColor = if (inv.lowStock) BrandRed else Pine,
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "当前库存 ${inv.stockQuantity} ${inv.unit.orEmpty()} · 安全库存 ${inv.safeStock}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (inv.lowStock) BrandRed else Ink,
                    modifier = Modifier.weight(1f),
                )
                ActionPill("编辑", primary = false, onClick = onEdit)
                Spacer(Modifier.width(8.dp))
                ActionPill("调整库存", primary = false, onClick = onAdjust)
            }
        }
    }
}

@Composable
private fun AdjustInventoryOverlay(vm: AppViewModel, inv: InventoryItemDto, onClose: () -> Unit) {
    var adjustType by remember { mutableStateOf("INBOUND") }
    var deltaText by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink.copy(alpha = 0.45f))
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        HisCard(containerColor = Paper) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Eyebrow("STOCK ADJUST")
                Text("调整库存 · ${inv.medicationName}", style = MaterialTheme.typography.titleLarge, color = Ink)
                Text(
                    "当前库存 ${inv.stockQuantity} ${inv.unit.orEmpty()} · 安全库存 ${inv.safeStock}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("INBOUND" to "入库", "ADJUST" to "盘点", "RETURN" to "退库").forEach { (code, label) ->
                        HisSoftChip(
                            label = label,
                            selected = adjustType == code,
                            onClick = { adjustType = code },
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = deltaText,
                    onValueChange = { deltaText = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("数量变化（正数增加、负数减少）", style = MaterialTheme.typography.labelSmall) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("原因（选填，用于留痕）", style = MaterialTheme.typography.labelSmall) },
                    shape = RoundedCornerShape(14.dp),
                )
                if (error.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(error, style = MaterialTheme.typography.labelSmall, color = BrandRed)
                }
                Spacer(Modifier.height(14.dp))
                HisPrimaryButton(
                    text = if (busy) "提交中…" else "确认调整",
                    enabled = !busy,
                    onClick = {
                        val delta = deltaText.trim().toIntOrNull()
                        if (delta == null || delta == 0) {
                            error = "请输入非零整数数量"
                        } else {
                            busy = true
                            error = ""
                            vm.adjustInventory(inv.id, delta, adjustType, reason) { ok, err ->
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
private fun EditCatalogOverlay(vm: AppViewModel, inv: InventoryItemDto, onClose: () -> Unit) {
    var name by remember { mutableStateOf(inv.medicationName) }
    var spec by remember { mutableStateOf(inv.specification.orEmpty()) }
    var price by remember { mutableStateOf((inv.unitPrice ?: 0.0).toString()) }
    var safe by remember { mutableStateOf(inv.safeStock.toString()) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink.copy(alpha = 0.45f))
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        HisCard(containerColor = Paper) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Eyebrow("MEDICATION CATALOG")
                Text("药品字典 · ${inv.medicationName}", style = MaterialTheme.typography.titleLarge, color = Ink)
                Text("编码 ${inv.medicationCode.orEmpty().ifBlank { "-" }} · 单位 ${inv.unit.orEmpty()}（单位不可改）", style = MaterialTheme.typography.bodySmall, color = Muted)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("药品名称", style = MaterialTheme.typography.labelSmall) },
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = spec,
                    onValueChange = { spec = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("规格（如 0.5g×24 片）", style = MaterialTheme.typography.labelSmall) },
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("单价（元）", style = MaterialTheme.typography.labelSmall) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = safe,
                    onValueChange = { safe = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("安全库存预警值", style = MaterialTheme.typography.labelSmall) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                )
                if (error.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(error, style = MaterialTheme.typography.labelSmall, color = BrandRed)
                }
                Spacer(Modifier.height(14.dp))
                HisPrimaryButton(
                    text = if (busy) "保存中…" else "保存药品信息",
                    enabled = !busy,
                    onClick = {
                        val p = price.trim().toDoubleOrNull()
                        val s = safe.trim().toIntOrNull()
                        if (name.trim().isEmpty()) {
                            error = "药品名称不能为空"
                        } else if (p == null || p < 0) {
                            error = "请输入正确的单价"
                        } else if (s == null || s < 0) {
                            error = "请输入正确的安全库存"
                        } else {
                            busy = true
                            error = ""
                            vm.updateMedicationCatalog(inv, name, spec, p, s) { ok, err ->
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
