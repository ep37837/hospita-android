package com.rongchengyishu.his.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.BuildConfig
import com.rongchengyishu.his.data.demo.DemoRxStore
import com.rongchengyishu.his.data.demo.PatientCenterStore
import com.rongchengyishu.his.data.demo.RxRecord
import com.rongchengyishu.his.data.model.BillRecord
import com.rongchengyishu.his.data.model.FamilyMember
import com.rongchengyishu.his.data.model.MedicalReport
import com.rongchengyishu.his.data.model.MedVisitDto
import com.rongchengyishu.his.data.model.PatientProfile
import com.rongchengyishu.his.data.model.User
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.Badge
import com.rongchengyishu.his.ui.components.DividerLine
import com.rongchengyishu.his.ui.components.EmptyState
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.HisGhostButton
import com.rongchengyishu.his.ui.components.HisPrimaryButton
import com.rongchengyishu.his.ui.components.HisTopBar
import com.rongchengyishu.his.ui.components.InfoRow
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.components.SectionHeader
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamDeep
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.MintSoft
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine

/* =====================================================================
 * 患者中心：个人资料 / 就诊人管理 / 处方与就诊记录 / 检查报告 /
 * 费用与发票 / 患者设置 / 帮助与反馈 / 账号与安全
 * ===================================================================== */

private val AVATARS = listOf(
    "default" to "\uD83D\uDE42",
    "smile" to "\uD83D\uDE04",
    "female" to "\uD83D\uDC69",
    "male" to "\uD83D\uDC68",
    "elder" to "\uD83E\uDDD3",
    "child" to "\uD83E\uDDD2",
)

private val INSURANCES = listOf("城镇职工医保", "城乡居民医保", "自费")

private fun seedProfile(user: User?): PatientProfile {
    val saved = PatientCenterStore.profile
    // 姓名/手机/邮箱以登录会话（后端最新资料）为准，本地旧缓存只在会话缺字段时兜底，
    // 否则编辑页会显示上一版缓存的名字，保存后又把旧名字写回服务器。
    val name = user?.realName.orEmpty().ifBlank { saved.realName }.ifBlank { saved.nickname }
    return saved.copy(
        nickname = name,
        phone = user?.phoneNumber.orEmpty().ifBlank { saved.phone },
        email = user?.email.orEmpty().ifBlank { saved.email },
        realName = name,
        cardNo = saved.cardNo.ifBlank {
            user?.id?.let { "RC" + it.toString().padStart(8, '0') }.orEmpty()
        },
    )
}

/** 可选中的胶囊标签（Pill 本身不可点击）。 */
@Composable
private fun ChoicePill(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick),
    ) {
        Pill(
            text = text,
            containerColor = if (selected) Pine else CreamDeep,
            contentColor = if (selected) Paper else Muted,
        )
    }
}

@Composable
private fun CenterPage(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(Cream)) {
        HisTopBar(title = title, onBack = onBack)
        content()
    }
}

/* ------------------------------ 个人资料 ------------------------------ */

@Composable
fun EditProfileScreen(
    ui: AppUiState,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onSave: (PatientProfile) -> Unit = {},
) {
    val context = LocalContext.current
    val user = ui.session?.user
    val init = remember { seedProfile(user) }
    var nickname by remember { mutableStateOf(init.nickname) }
    var phone by remember { mutableStateOf(init.phone) }
    var email by remember { mutableStateOf(init.email) }
    var realName by remember { mutableStateOf(init.realName) }
    var cardNo by remember { mutableStateOf(init.cardNo) }
    var insurance by remember { mutableStateOf(init.insurance) }
    var avatarKey by remember { mutableStateOf(init.avatarKey) }

    CenterPage("个人资料", onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                HisCard {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier.size(78.dp).clip(CircleShape).background(MintSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                AVATARS.firstOrNull { it.first == avatarKey }?.second ?: AVATARS[0].second,
                                fontSize = 40.sp,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("选择头像", style = MaterialTheme.typography.labelSmall, color = Muted)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AVATARS.forEach { (key, emoji) ->
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(if (key == avatarKey) CreamDeep else MintSoft)
                                        .clickable { avatarKey = key },
                                    contentAlignment = Alignment.Center,
                                ) { Text(emoji, fontSize = 20.sp) }
                            }
                        }
                    }
                }
            }
            item {
                HisCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = nickname,
                            onValueChange = { nickname = it },
                            label = { Text("昵称") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it.filter { c -> c.isDigit() }.take(11) },
                            label = { Text("手机号") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("邮箱") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = realName,
                            onValueChange = { realName = it },
                            label = { Text("真实姓名（实名信息）") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = cardNo,
                            onValueChange = { cardNo = it },
                            label = { Text("就诊卡号") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text("医保状态", style = MaterialTheme.typography.labelMedium, color = Muted)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            INSURANCES.forEach { item ->
                                ChoicePill(item, item == insurance) { insurance = item }
                            }
                        }
                    }
                }
            }
            item {
                HisPrimaryButton(text = "保存资料") {
                    val next = init.copy(
                        nickname = nickname.trim(),
                        phone = phone.trim(),
                        email = email.trim(),
                        realName = realName.trim(),
                        cardNo = cardNo.trim(),
                        insurance = insurance,
                        avatarKey = avatarKey,
                    )
                    PatientCenterStore.updateProfile(next)
                    // 姓名 / 手机号 / 邮箱要写回后端账号，否则顶部卡片还显示登录时的旧姓名
                    onSave(next)
                    Toast.makeText(context, "资料已保存", Toast.LENGTH_SHORT).show()
                    onSaved()
                    onBack()
                }
            }
        }
    }
}

/* ------------------------------ 就诊人管理 ------------------------------ */

@Composable
fun FamilyMembersScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var editing by remember { mutableStateOf<FamilyMember?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    CenterPage("就诊人管理", onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    "为家里的老人、小孩建档后，挂号时可以直接选择他们作为就诊人。",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
            if (PatientCenterStore.family.isEmpty()) {
                item { EmptyState("还没有添加就诊人", "点击下方按钮为家人建档") }
            } else {
                items(PatientCenterStore.family, key = { it.id }) { member ->
                    HisCard {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(44.dp).clip(CircleShape).background(MintSoft),
                                    contentAlignment = Alignment.Center,
                                ) { Text(if (member.gender == "女") "\uD83D\uDC69" else "\uD83D\uDC68", fontSize = 20.sp) }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(member.name, style = MaterialTheme.typography.titleMedium, color = Ink)
                                        Spacer(Modifier.width(8.dp))
                                        Pill(text = member.relation)
                                        if (PatientCenterStore.selectedMemberId == member.id) {
                                            Spacer(Modifier.width(6.dp))
                                            Badge(text = "挂号默认", positive = true)
                                        }
                                    }
                                    Text(
                                        "${member.gender} · ${member.age} 岁 · ${member.insurance}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Muted,
                                    )
                                    if (member.idCard.isNotBlank()) {
                                        Text("身份证 ${maskIdCard(member.idCard)}", style = MaterialTheme.typography.labelSmall, color = Muted)
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                HisGhostButton(text = "设为默认") { PatientCenterStore.selectMember(member.id) }
                                HisGhostButton(text = "编辑") {
                                    editing = member
                                    showDialog = true
                                }
                                HisGhostButton(text = "删除") {
                                    PatientCenterStore.removeMember(member.id)
                                    Toast.makeText(context, "已删除", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                }
            }
            item {
                HisPrimaryButton(text = "添加就诊人") {
                    editing = null
                    showDialog = true
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "本人无需重复建档，默认以登录账号就诊。",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }

    if (showDialog) {
        MemberEditorDialog(initial = editing, onDismiss = { showDialog = false }) { member ->
            PatientCenterStore.saveMember(member)
            showDialog = false
            Toast.makeText(context, "已保存", Toast.LENGTH_SHORT).show()
        }
    }
}

private fun maskIdCard(id: String): String =
    if (id.length <= 8) id else id.take(4) + "**********" + id.takeLast(4)

@Composable
private fun MemberEditorDialog(initial: FamilyMember?, onDismiss: () -> Unit, onSave: (FamilyMember) -> Unit) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var relation by remember { mutableStateOf(initial?.relation ?: "父亲") }
    var gender by remember { mutableStateOf(initial?.gender ?: "男") }
    var age by remember { mutableStateOf((initial?.age ?: 0).toString()) }
    var idCard by remember { mutableStateOf(initial?.idCard.orEmpty()) }
    var phone by remember { mutableStateOf(initial?.phone.orEmpty()) }
    var insurance by remember { mutableStateOf(initial?.insurance ?: "城镇职工医保") }
    val relations = listOf("父亲", "母亲", "子女", "配偶", "其他")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper,
        shape = RoundedCornerShape(24.dp),
        title = { Text(if (initial == null) "添加就诊人" else "编辑就诊人", color = Ink) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.heightIn(max = 420.dp),
            ) {
                OutlinedTextField(name, { name = it }, label = { Text("姓名") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    relations.forEach { r -> ChoicePill(r, relation == r) { relation = r } }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    ChoicePill("男", gender == "男") { gender = "男" }
                    ChoicePill("女", gender == "女") { gender = "女" }
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("年龄") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }
                OutlinedTextField(idCard, { idCard = it }, label = { Text("身份证号") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(phone, { phone = it.filter { c -> c.isDigit() }.take(11) }, label = { Text("手机号") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ChoicePill("职工医保", insurance == "城镇职工医保") { insurance = "城镇职工医保" }
                    ChoicePill("居民医保", insurance == "城乡居民医保") { insurance = "城乡居民医保" }
                    ChoicePill("自费", insurance == "自费") { insurance = "自费" }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isBlank()) return@TextButton
                onSave(
                    (initial ?: FamilyMember()).copy(
                        name = name.trim(),
                        relation = relation,
                        gender = gender,
                        age = age.toIntOrNull() ?: 0,
                        idCard = idCard.trim(),
                        phone = phone.trim(),
                        insurance = insurance,
                    ),
                )
            }) { Text("保存", color = Pine, fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } },
    )
}

/* -------------------------- 我的处方 / 就诊记录 -------------------------- */

@Composable
fun RecordsScreen(ui: AppUiState, initialTab: Int = 0, onBack: () -> Unit) {
    val user = ui.session?.user
    var tab by remember { mutableStateOf(initialTab) }
    val isDemo = ui.config.demoMode || ui.session?.demo == true
    val records = if (isDemo) {
        DemoRxStore.records.filter {
            user != null && (it.patientUserId == user.id || it.patientName == user.realName)
        }
    } else {
        emptyList()
    }
    val visits = if (isDemo) {
        DemoRxStore.completedVisits
    } else {
        emptyList()
    }
    var detail by remember { mutableStateOf<RxRecord?>(null) }

    CenterPage("我的处方与就诊记录", onBack) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ChoicePill("处方 ${records.size}", tab == 0) { tab = 0 }
                ChoicePill("就诊记录 ${visits.size}", tab == 1) { tab = 1 }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (tab == 0) {
                    if (records.isEmpty()) item { EmptyState("还没有处方", "医生开方、药房配药后会显示在这里") }
                    items(records, key = { it.id }) { record ->
                        HisCard(modifier = Modifier.clickable { detail = record }) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(record.department.ifBlank { "门诊" }, style = MaterialTheme.typography.titleMedium, color = Ink)
                                    Spacer(Modifier.width(8.dp))
                                    Pill(text = record.status)
                                    Spacer(Modifier.weight(1f))
                                    Text(record.createdAt, style = MaterialTheme.typography.labelSmall, color = Muted)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text("接诊医生：${record.doctorName}", style = MaterialTheme.typography.bodySmall, color = Muted)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    record.drugs.joinToString("、") { it.substringBefore(" ").trim() }.ifBlank { "暂无药品明细" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Ink,
                                    maxLines = 2,
                                )
                                if (record.diagnosis.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text("诊断：${record.diagnosis}", style = MaterialTheme.typography.bodySmall, color = Muted)
                                }
                            }
                        }
                    }
                } else {
                    if (visits.isEmpty()) item { EmptyState("还没有就诊记录", "完成就诊后会生成记录") }
                    items(visits, key = { it.patientName + it.finishedAt }) { visit ->
                        HisCard {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("门诊", style = MaterialTheme.typography.titleMedium, color = Ink)
                                    Spacer(Modifier.weight(1f))
                                    Text(visit.finishedAt, style = MaterialTheme.typography.labelSmall, color = Muted)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text("${visit.patientName} · ${visit.gender} · ${visit.age} 岁", style = MaterialTheme.typography.bodySmall, color = Muted)
                                Text("接诊医生：${visit.doctorName}", style = MaterialTheme.typography.bodySmall, color = Muted)
                                if (visit.diagnosis.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text("诊断：${visit.diagnosis}", style = MaterialTheme.typography.bodyMedium, color = Ink)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    detail?.let { record ->
        AlertDialog(
            onDismissRequest = { detail = null },
            containerColor = Paper,
            shape = RoundedCornerShape(24.dp),
            title = { Text("处方明细", color = Ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.heightIn(max = 420.dp)) {
                    InfoRow("科室", record.department.ifBlank { "门诊" })
                    InfoRow("医生", record.doctorName)
                    InfoRow("时间", record.createdAt)
                    InfoRow("状态", record.status)
                    if (record.diagnosis.isNotBlank()) InfoRow("诊断", record.diagnosis)
                    HorizontalDivider(color = CreamDeep)
                    record.drugs.forEach { drug -> Text("· $drug", style = MaterialTheme.typography.bodyMedium, color = Ink) }
                }
            },
            confirmButton = { TextButton(onClick = { detail = null }) { Text("关闭", color = Pine) } },
        )
    }
}

/* ------------------------------ 检查检验报告 ------------------------------ */

@Composable
fun ReportsScreen(ui: AppUiState, onBack: () -> Unit) {
    var detail by remember { mutableStateOf<MedicalReport?>(null) }
    val isDemo = ui.config.demoMode || ui.session?.demo == true
    val reports = if (isDemo) PatientCenterStore.reports else emptyList()
    CenterPage("检查检验报告", onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!isDemo) {
                item { EmptyState("暂无检查检验报告", "接入院内 LIS/PACS 后，报告将在这里展示") }
                return@LazyColumn
            }
            item { Text("以下为演示报告数据，接入院内 LIS/PACS 后可替换为真实报告。", style = MaterialTheme.typography.labelSmall, color = Muted) }
            items(reports, key = { it.id }) { report ->
                HisCard(modifier = Modifier.clickable { detail = report }) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(report.title, style = MaterialTheme.typography.titleMedium, color = Ink, modifier = Modifier.weight(1f))
                            Pill(text = report.status, positive = report.status == "已出报告")
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("${report.category} · ${report.department} · ${report.doctorName}", style = MaterialTheme.typography.bodySmall, color = Muted)
                        Text(report.date, style = MaterialTheme.typography.labelSmall, color = Muted)
                        Spacer(Modifier.height(6.dp))
                        Text(report.summary, style = MaterialTheme.typography.bodyMedium, color = Ink, maxLines = 2)
                    }
                }
            }
        }
    }
    detail?.let { report ->
        AlertDialog(
            onDismissRequest = { detail = null },
            containerColor = Paper,
            shape = RoundedCornerShape(24.dp),
            title = { Text(report.title, color = Ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.heightIn(max = 460.dp)) {
                    InfoRow("报告类型", report.category)
                    InfoRow("出具科室", report.department)
                    InfoRow("报告医生", report.doctorName)
                    InfoRow("报告时间", report.date)
                    HorizontalDivider(color = CreamDeep)
                    Text("结果摘要", style = MaterialTheme.typography.labelMedium, color = Pine)
                    Text(report.summary, style = MaterialTheme.typography.bodySmall, color = Ink)
                    Spacer(Modifier.height(4.dp))
                    Text("检验明细", style = MaterialTheme.typography.labelMedium, color = Pine)
                    report.items.forEach { Text("· $it", style = MaterialTheme.typography.bodySmall, color = Ink) }
                }
            },
            confirmButton = { TextButton(onClick = { detail = null }) { Text("关闭", color = Pine) } },
        )
    }
}

/* ------------------------------ 费用与发票 ------------------------------ */

@Composable
fun BillingScreen(ui: AppUiState, onBack: () -> Unit) {
    val context = LocalContext.current
    val paid = remember { mutableStateMapOf<String, Boolean>() }
    var invoice by remember { mutableStateOf<BillRecord?>(null) }
    val isDemo = ui.config.demoMode || ui.session?.demo == true
    val bills = if (isDemo) PatientCenterStore.bills else emptyList()
    val unpaidTotal = bills.filter { it.status == "待缴费" && paid[it.id] != true }.sumOf { it.amount }

    CenterPage("费用与发票", onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                HisCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("待缴费", style = MaterialTheme.typography.labelMedium, color = Muted)
                            Text("¥ ${"%.2f".format(unpaidTotal)}", style = MaterialTheme.typography.headlineSmall, color = Pine, fontWeight = FontWeight.Bold)
                        }
                        if (unpaidTotal > 0) {
                            Box(modifier = Modifier.width(140.dp)) {
                                HisPrimaryButton(text = "去缴费") {
                                    bills.filter { it.status == "待缴费" && paid[it.id] != true }.forEach { paid[it.id] = true }
                                    Toast.makeText(context, "缴费成功，电子发票已生成", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                }
            }
            items(bills, key = { it.id }) { bill ->
                val isPaid = bill.status == "已缴费" || paid[bill.id] == true
                HisCard(modifier = Modifier.clickable { invoice = bill }) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(bill.title, style = MaterialTheme.typography.titleMedium, color = Ink, modifier = Modifier.weight(1f))
                            Pill(text = if (isPaid) "已缴费" else "待缴费", positive = isPaid)
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("¥ ${"%.2f".format(bill.amount)}", style = MaterialTheme.typography.titleMedium, color = Pine)
                            Spacer(Modifier.weight(1f))
                            Text("${bill.category} · ${bill.date}", style = MaterialTheme.typography.labelSmall, color = Muted)
                        }
                        if (isPaid) {
                            Spacer(Modifier.height(4.dp))
                            Text("电子发票：${bill.invoiceNo.ifBlank { "FP" + bill.id }}", style = MaterialTheme.typography.labelSmall, color = Muted)
                        }
                    }
                }
            }
        }
    }
    invoice?.let { bill ->
        val isPaid = bill.status == "已缴费" || paid[bill.id] == true
        AlertDialog(
            onDismissRequest = { invoice = null },
            containerColor = Paper,
            shape = RoundedCornerShape(24.dp),
            title = { Text(if (isPaid) "电子发票" else "缴费提醒", color = Ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoRow("项目", bill.title)
                    InfoRow("类别", bill.category)
                    InfoRow("金额", "¥ ${"%.2f".format(bill.amount)}")
                    InfoRow("日期", bill.date)
                    InfoRow("状态", if (isPaid) "已缴费" else "待缴费")
                    if (isPaid) InfoRow("发票号", bill.invoiceNo.ifBlank { "FP" + bill.id })
                }
            },
            confirmButton = { TextButton(onClick = { invoice = null }) { Text("关闭", color = Pine) } },
        )
    }
}

/* ------------------------------ 患者设置 ------------------------------ */

@Composable
fun PatientSettingsScreen(onBack: () -> Unit, onNavigate: (String) -> Unit) {
    val context = LocalContext.current
    val settings = PatientCenterStore.settings
    var article by remember { mutableStateOf<String?>(null) }
    var showAbout by remember { mutableStateOf(false) }
    var showClear by remember { mutableStateOf(false) }

    CenterPage("设置", onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { SectionHeader(title = "消息通知", eyebrow = "NOTIFICATIONS") }
            item {
                HisCard {
                    Column {
                        SwitchRow("用药提醒", "按处方时间提醒服药打卡", settings.medication) {
                            PatientCenterStore.updateSettings(settings.copy(medication = it))
                        }
                        DividerLine()
                        SwitchRow("医生回复提醒", "医生回复咨询时通知我", settings.consult) {
                            PatientCenterStore.updateSettings(settings.copy(consult = it))
                        }
                        DividerLine()
                        SwitchRow("就诊与系统通知", "挂号成功、叫号、停诊等通知", settings.system) {
                            PatientCenterStore.updateSettings(settings.copy(system = it))
                        }
                    }
                }
            }
            item { SectionHeader(title = "通用", eyebrow = "GENERAL") }
            item {
                HisCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
                    Column {
                        CenterRow("隐私政策") {
                            article = "我们仅在本机与院内系统中保存你的预约、就诊与用药数据，用于提供就医服务；不会向第三方出售或共享你的个人信息。你可以随时在「清除缓存」中删除本机业务数据。"
                        }
                        DividerLine()
                        CenterRow("服务协议") {
                            article = "本应用用于教学演示与院内就医流程展示。在线咨询不能替代线下诊疗；急危重症请直接拨打 120 或前往急诊科。"
                        }
                        DividerLine()
                        CenterRow("清除缓存", "仅清理本机业务数据") { showClear = true }
                        DividerLine()
                        CenterRow("连接与通用设置", "服务地址、演示模式") { onNavigate("settings") }
                        DividerLine()
                        CenterRow("关于与版本号", "v${BuildConfig.VERSION_NAME}") { showAbout = true }
                    }
                }
            }
        }
    }

    article?.let { text ->
        AlertDialog(
            onDismissRequest = { article = null },
            containerColor = Paper,
            shape = RoundedCornerShape(24.dp),
            title = { Text("隐私政策 / 服务协议", color = Ink) },
            text = { Text(text, style = MaterialTheme.typography.bodyMedium, color = Ink) },
            confirmButton = { TextButton(onClick = { article = null }) { Text("知道了", color = Pine) } },
        )
    }
    if (showClear) {
        AlertDialog(
            onDismissRequest = { showClear = false },
            containerColor = Paper,
            shape = RoundedCornerShape(24.dp),
            title = { Text("清除缓存", color = Ink) },
            text = { Text("将清除本机的预约、打卡、咨询与流转数据（账号、资料与家庭成员保留）。确定继续？", style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = {
                    showClear = false
                    PatientCenterStore.clearBusinessCache()
                    Toast.makeText(context, "缓存已清除", Toast.LENGTH_SHORT).show()
                }) { Text("清除", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showClear = false }) { Text("取消") } },
        )
    }
    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            containerColor = Paper,
            shape = RoundedCornerShape(24.dp),
            title = { Text("关于蓉城医家", color = Ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("蓉城医家 · 教学演示项目", style = MaterialTheme.typography.titleMedium, color = Ink)
                    Text("版本 v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodySmall, color = Muted)
                    Text("面向患者的智慧就医 App：挂号预约、候诊、用药打卡、在线咨询与智能分诊。", style = MaterialTheme.typography.bodySmall, color = Ink)
                }
            },
            confirmButton = { TextButton(onClick = { showAbout = false }) { Text("知道了", color = Pine) } },
        )
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Ink)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Muted)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun CenterRow(title: String, subtitle: String? = null, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Ink)
            if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Muted)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Muted)
    }
}

/* ------------------------------ 帮助与反馈 ------------------------------ */

private val FAQS = listOf(
    "怎么挂号？" to "首页点「预约挂号」→ 选择科室与医生 → 选择日期时段 → 确认挂号。挂号成功后会生成排队号，可在「候诊」页查看叫号进度。",
    "怎么用药打卡？" to "药房配药后，用药页会出现用药计划。到了服药时间，在计划卡片的对应时段点「打卡」即可，系统会记录服药时间。",
    "医生回复在哪里看？" to "消息中心（我的 → 消息中心）会显示医生的回复；如果医生还没回复，也可以直接进入会话查看。",
    "怎么取消预约？" to "在「预约」页找到待就诊的预约，点「取消预约」，挂号费会原路退回。",
    "家人怎么挂号？" to "我的 → 就诊人管理，为家人建档并设为默认；挂号时会以该就诊人信息登记。",
)

@Composable
fun HelpFeedbackScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf<Int?>(null) }
    var content by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    val feedbacks = PatientCenterStore.feedback

    CenterPage("帮助与反馈", onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { SectionHeader(title = "常见问题", eyebrow = "FAQ") }
            itemsIndexed(FAQS) { index, faq ->
                HisCard(modifier = Modifier.clickable { expanded = if (expanded == index) null else index }) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(faq.first, style = MaterialTheme.typography.titleSmall, color = Ink, modifier = Modifier.weight(1f))
                            Text(if (expanded == index) "−" else "+", style = MaterialTheme.typography.titleLarge, color = Pine)
                        }
                        if (expanded == index) {
                            Spacer(Modifier.height(6.dp))
                            Text(faq.second, style = MaterialTheme.typography.bodySmall, color = Muted)
                        }
                    }
                }
            }
            item { SectionHeader(title = "联系院方", eyebrow = "CONTACT") }
            item {
                HisCard {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        InfoRow("客服电话", "028-8888 1200（工作日 8:00–18:00）")
                        InfoRow("服务邮箱", "support@rongchengyishu.local")
                        InfoRow("现场咨询", "门诊一楼服务中心")
                    }
                }
            }
            item { SectionHeader(title = "意见反馈", eyebrow = "FEEDBACK") }
            item {
                HisCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = content,
                            onValueChange = { content = it },
                            label = { Text("遇到的问题或建议") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = contact,
                            onValueChange = { contact = it },
                            label = { Text("联系方式（选填）") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        HisPrimaryButton(text = "提交反馈") {
                            if (content.isBlank()) {
                                Toast.makeText(context, "请先填写反馈内容", Toast.LENGTH_SHORT).show()
                            } else {
                                PatientCenterStore.addFeedback(content.trim(), contact.trim())
                                content = ""
                                contact = ""
                                Toast.makeText(context, "反馈已提交，我们会尽快处理", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
            if (feedbacks.isNotEmpty()) {
                item { Text("我的反馈", style = MaterialTheme.typography.labelMedium, color = Muted) }
                items(feedbacks, key = { it.id }) { item ->
                    HisCard {
                        Column {
                            Row {
                                Text(item.content, style = MaterialTheme.typography.bodyMedium, color = Ink, modifier = Modifier.weight(1f))
                                Pill(text = item.status)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(item.time, style = MaterialTheme.typography.labelSmall, color = Muted)
                        }
                    }
                }
            }
        }
    }
}

/* ------------------------------ 账号与安全 ------------------------------ */

@Composable
fun AccountSecurityScreen(ui: AppUiState, vm: AppViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val user = ui.session?.user
    val profile = seedProfile(user)
    var showPassword by remember { mutableStateOf(false) }
    var editingField by remember { mutableStateOf<String?>(null) }
    var fieldValue by remember { mutableStateOf("") }
    var showVerify by remember { mutableStateOf(false) }
    var verifyName by remember { mutableStateOf(profile.realName) }
    var verifyId by remember { mutableStateOf("") }

    CenterPage("账号与安全", onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                HisCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("实名认证", style = MaterialTheme.typography.titleMedium, color = Ink)
                            Text(profile.realName.ifBlank { "未认证" }, style = MaterialTheme.typography.bodySmall, color = Muted)
                        }
                        if (profile.realName.isNotBlank()) {
                            Badge(text = "已认证", positive = true)
                        } else {
                            HisGhostButton(text = "去认证") { showVerify = true }
                        }
                    }
                }
            }
            item {
                HisCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
                    Column {
                        CenterRow("绑定手机号", profile.phone.ifBlank { "未绑定" }) {
                            editingField = "phone"
                            fieldValue = profile.phone
                        }
                        DividerLine()
                        CenterRow("绑定邮箱", profile.email.ifBlank { "未绑定" }) {
                            editingField = "email"
                            fieldValue = profile.email
                        }
                        DividerLine()
                        CenterRow("修改密码", "定期更换可提升账号安全") { showPassword = true }
                    }
                }
            }
            item {
                HisCard {
                    Column {
                        Text("登录设备", style = MaterialTheme.typography.titleSmall, color = Ink)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${android.os.Build.BRAND} ${android.os.Build.MODEL} · Android ${android.os.Build.VERSION.RELEASE}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                        Text("当前会话已通过令牌校验", style = MaterialTheme.typography.labelSmall, color = Muted)
                    }
                }
            }
            item {
                HisGhostButton(text = "退出登录") {
                    vm.logout()
                    onBack()
                }
            }
        }
    }

    if (showPassword) PatientChangePasswordDialog(vm) { showPassword = false }

    editingField?.let { field ->
        AlertDialog(
            onDismissRequest = { editingField = null },
            containerColor = Paper,
            shape = RoundedCornerShape(24.dp),
            title = { Text(if (field == "phone") "更换手机号" else "更换邮箱", color = Ink) },
            text = {
                OutlinedTextField(
                    value = fieldValue,
                    onValueChange = { fieldValue = it },
                    label = { Text(if (field == "phone") "新手机号" else "新邮箱") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val next = if (field == "phone") profile.copy(phone = fieldValue.trim())
                    else profile.copy(email = fieldValue.trim())
                    PatientCenterStore.updateProfile(next)
                    editingField = null
                    Toast.makeText(context, "已更新", Toast.LENGTH_SHORT).show()
                }) { Text("保存", color = Pine) }
            },
            dismissButton = { TextButton(onClick = { editingField = null }) { Text("取消") } },
        )
    }

    if (showVerify) {
        AlertDialog(
            onDismissRequest = { showVerify = false },
            containerColor = Paper,
            shape = RoundedCornerShape(24.dp),
            title = { Text("实名认证", color = Ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(verifyName, { verifyName = it }, label = { Text("真实姓名") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(verifyId, { verifyId = it }, label = { Text("身份证号") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (verifyName.isBlank() || verifyId.length < 15) {
                        Toast.makeText(context, "请填写真实姓名与有效身份证号", Toast.LENGTH_SHORT).show()
                    } else {
                        PatientCenterStore.updateProfile(profile.copy(realName = verifyName.trim()))
                        showVerify = false
                        Toast.makeText(context, "实名认证成功", Toast.LENGTH_SHORT).show()
                    }
                }) { Text("提交认证", color = Pine) }
            },
            dismissButton = { TextButton(onClick = { showVerify = false }) { Text("取消") } },
        )
    }
}

/* ------------------------------ 共用：修改密码 ------------------------------ */

@Composable
fun PatientChangePasswordDialog(vm: AppViewModel, onDismiss: () -> Unit) {
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var submitting by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!submitting) onDismiss() },
        containerColor = Paper,
        shape = RoundedCornerShape(24.dp),
        title = { Text("修改密码", color = Ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = oldPassword,
                    onValueChange = { oldPassword = it },
                    label = { Text("原密码") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("新密码（8~64 位，含字母和数字）") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("确认新密码") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !submitting,
                onClick = {
                    submitting = true
                    error = null
                    vm.changePassword(oldPassword, newPassword, confirmPassword) { ok, message ->
                        submitting = false
                        if (ok) onDismiss() else error = message
                    }
                },
            ) { Text(if (submitting) "提交中…" else "确认修改") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !submitting) { Text("取消") } },
    )
}