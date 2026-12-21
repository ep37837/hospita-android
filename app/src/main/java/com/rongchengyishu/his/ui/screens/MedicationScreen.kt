package com.rongchengyishu.his.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.R
import com.rongchengyishu.his.data.HisRepository
import com.rongchengyishu.his.data.local.CheckInDbHelper
import com.rongchengyishu.his.ui.theme.LineSoft
import com.rongchengyishu.his.data.demo.DemoRxStore
import com.rongchengyishu.his.data.demo.RxRecord
import com.rongchengyishu.his.data.model.MedicationPlan
import com.rongchengyishu.his.data.notify.MedicationReminder
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.HisPrimaryButton
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamOnPine
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.MintSoft
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine
import com.rongchengyishu.his.ui.theme.PineDeep
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.LocalDate
import kotlin.math.roundToInt

/**
 * 患者端用药页：完全由「就诊流转」驱动。
 * 未挂号 → 提示先挂号；已挂号未接诊 → 提示前往科室；医生已开方未配药 → 提示去药房取药；
 * 只有药房「已配药」后才显示用药计划与打卡。
 */
@Composable
fun MedicationScreen(ui: AppUiState, vm: AppViewModel, onNavigate: (String) -> Unit) {
    val today = LocalDate.now().toString()
    val fromServer = ui.medicationFromServer
    // 后端在线模式：ui.plans / ui.checkIns 已是 HIS- 前缀的真实计划与今日打卡；本地演示沿用 DemoRxStore 流转
    val serverPlans = if (fromServer) ui.plans else emptyList()
    val todayChecks = ui.checkIns.filter { it.date == today }
    val myCase = ui.session?.user?.let { DemoRxStore.recordForPatient(it.id) }
    val plans: List<MedicationPlan> = if (fromServer) serverPlans else when {
        myCase == null -> emptyList()
        myCase.status == "已配药" -> myCase.drugs.distinct().mapIndexed { index, drug ->
            MedicationPlan(
                id = "RX-${myCase.id}-$index",
                name = drug.substringBefore(" ").trim(),
                dosage = "按处方剂量",
                timesPerDay = if (drug.contains("布洛芬")) 2 else 3,
                remark = myCase.diagnosis.ifBlank { "药房已配药，请按医嘱服用" },
            )
        }
        else -> emptyList()
    }
    val totalSlots = plans.sumOf { it.todaySlots }.coerceAtLeast(1)
    val doneCount = todayChecks.count { c -> plans.any { it.id == c.planId } }
    val percent = (doneCount * 100f / totalSlots).coerceIn(0f, 100f)

    val context = LocalContext.current
    LaunchedEffect(plans) {
        if (plans.isNotEmpty()) MedicationReminder.schedule(context, plans)
    }

    // 本地打卡记录（课程实验）：SQLiteOpenHelper 独立于服务端保存一份流水，
    // 每次进入页面或打卡成功后重新统计并刷新显示。
    val localUserId = ui.session?.user?.id?.toString()
    val checkInDb = remember { CheckInDbHelper.get(context) }
    DisposableEffect(checkInDb) {
        onDispose { checkInDb.close() }
    }
    var localCheckInTick by remember { mutableIntStateOf(0) }
    val localCheckInCount = remember(localUserId, localCheckInTick) {
        localUserId?.let { checkInDb.countByUser(it) } ?: 0
    }

    // 打卡要按用药时刻解锁，倒计时需要随当前时间走动
    var clock by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000)
            clock = LocalDateTime.now()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream),
        contentPadding = PaddingValues(
            start = 18.dp, end = 18.dp, top = 26.dp, bottom = 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Eyebrow("MEDICATION")
            Spacer(Modifier.height(8.dp))
            Text(
                "用药打卡",
                style = MaterialTheme.typography.displaySmall,
                color = PineDeep,
            )
            Text(
                when {
                    fromServer -> "今日已完成 $doneCount / $totalSlots 次，按医嘱坚持服药。"
                    myCase == null -> "还没有就诊记录，挂号就诊后这里会出现用药计划。"
                    myCase.status == "已挂号" -> "已挂号，等待 ${myCase.department} 医生接诊。"
                    myCase.status == "待配药" -> "处方已开好，请先去药房取药，配药后按医嘱服药。"
                    else -> "今日已完成 $doneCount / $totalSlots 次，按医嘱坚持服药。"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = Muted,
            )
        }

        val localCase = myCase
        when {
            localCase == null && !fromServer -> {
                item {
                    StatusPrompt(
                        title = "请先挂号",
                        body = "挂号后由医生接诊、开方，药房配药完成后，这里才会显示你的用药计划。",
                        actionText = "去挂号",
                        onAction = { onNavigate("register") },
                    )
                }
            }
            localCase != null && !fromServer && localCase.status == "已挂号" -> {
                item {
                    StatusPrompt(
                        title = "请先前往${localCase.department}接诊",
                        body = "你的挂号已生效，医生 ${localCase.doctorName} 正在出诊。请先前往「${localCase.department}」完成接诊，医生开方后药房才能配药。",
                        actionText = "查看候诊",
                        onAction = { onNavigate("queue") },
                    )
                }
            }
            localCase != null && !fromServer && localCase.status == "待配药" -> {
                item {
                    StatusPrompt(
                        title = "请前往药房取药",
                        body = "医生 ${localCase.doctorName} 已为你开好处方，药房配药完成后，用药计划会自动出现在这里。",
                        actionText = "查看我的预约",
                        onAction = { onNavigate("appointments") },
                    )
                }
                item {
                    PrescriptionDetail(localCase, dispensed = false)
                }
            }
            else -> {
                item {
                    HisCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${percent.roundToInt()}%",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = Pine,
                                )
                                Text(
                                    "今日依从率",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Muted,
                                )
                                Spacer(Modifier.height(12.dp))
                                LinearProgressIndicator(
                                    progress = { percent / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = Pine,
                                    trackColor = MintSoft,
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    if (percent >= 100f) "太棒了，今日用药全部完成。" else "还有 ${totalSlots - doneCount} 次待服用，记得打卡。",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Muted,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "本地打卡记录 $localCheckInCount 次",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Pine,
                                )
                            }
                        }
                    }
                }
                if (!fromServer && localCase != null) {
                    item {
                        PrescriptionDetail(localCase, dispensed = true)
                    }
                }
                items(plans, key = { it.id }) { plan ->
                    val checkedSlots = todayChecks
                        .filter { it.planId == plan.id }
                        .map { it.slot }
                        .toSet()
                    val done = checkedSlots.size
                    // 今日应服剂次：当天开方只算开方之后的剂次（与服务端口径一致）
                    val slots = plan.todaySlots.coerceAtLeast(1)
                    // 下一次可打卡的次数；之前的次数必须全部完成
                    val nextIndex = (0 until slots).firstOrNull { it !in checkedSlots }
                    val lastChecked = checkedSlots.maxOrNull()
                    // 用药时刻与间隔：下一次只能到点后打卡，且距上次打卡至少间隔「一次用药时间」
                    val slotTimes = MedicationReminder.slotsFor(plan.timesPerDay)
                    val nextSlotAt = nextIndex?.let { slotTimes.getOrNull(it) }
                    val intervalMinutes = 24 * 60 / plan.timesPerDay.coerceAtLeast(1)
                    val lastCheckAt = todayChecks
                        .filter { it.planId == plan.id }
                        .mapNotNull { r -> r.at?.let { runCatching { LocalTime.parse(it) }.getOrNull() } }
                        .maxOrNull()
                    val intervalUnlock = lastCheckAt?.plusMinutes(intervalMinutes.toLong())
                    // 后端真实计划以「每日剂次上限」为约束（服务端一天最多 N 次），不再卡具体时刻，
                    // 患者按实际服药先后逐次打卡即可；本地演示仍叠加到点与间隔解锁
                    val serverPlan = plan.id.startsWith(HisRepository.HIS_PLAN_PREFIX)
                    val unlockAt = if (serverPlan) null
                        else listOfNotNull(nextSlotAt, intervalUnlock).maxOrNull()
                    val unlockDateTime = unlockAt?.let { LocalDateTime.of(clock.toLocalDate(), it) }
                    val unlocked = nextIndex != null &&
                        (unlockDateTime == null || !clock.isBefore(unlockDateTime))
                    HisCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            DrugIcon(plan.name)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(plan.name, style = MaterialTheme.typography.titleMedium, color = PineDeep)
                                Text(
                                    plan.dosage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Muted,
                                )
                            }
                            Pill(
                                text = if (done >= slots) "已完成" else "进行中",
                                positive = done >= slots,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(slots) { index ->
                                val checked = index in checkedSlots
                                // 只能点「下一次」；已完成的次数只能从最后一次往回撤销
                                val enabled = (index == nextIndex && unlocked) || (checked && index == lastChecked)
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (checked) Pine else Paper)
                                        // 未解锁的次数也可以点，会由数据层拒绝并提示「请先完成第 N 次」
                                        .clickable(enabled = enabled) {
                                            if (!checked) {
                                                // 打卡成功后同步写入本地 SQLite 流水（课程实验要求）
                                                localUserId?.let { uid ->
                                                    checkInDb.insert(uid, plan.id, today, index)
                                                    localCheckInTick++
                                                }
                                            }
                                            vm.toggleCheckIn(plan.id, index)
                                        }
                                        .alpha(if (enabled || checked) 1f else 0.45f)
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(if (checked) Mint else MintSoft),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (checked) {
                                            Icon(
                                                Icons.Filled.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(11.dp),
                                                tint = PineDeep,
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        "第 ${index + 1} 次",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (checked) CreamOnPine else Muted,
                                    )
                                }
                            }
                        }
                        if (nextIndex != null) {
                            Spacer(Modifier.height(8.dp))
                            if (unlocked) {
                                Text(
                                    "⏰ 到点啦，可以打卡第 ${nextIndex + 1} 次。",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Pine,
                                )
                            } else if (unlockDateTime != null) {
                                val remain = Duration.between(clock, unlockDateTime).toMinutes().coerceAtLeast(0)
                                Text(
                                    "⏰ 下次用药 ${unlockDateTime.format(DateTimeFormatter.ofPattern("HH:mm"))}，" +
                                        "还有 ${remain / 60} 小时 ${remain % 60} 分可打卡。",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Muted,
                                )
                            }
                        }
                        if (plan.remark.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "医嘱：${plan.remark}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Muted,
                            )
                        }
                    }
                }
                }
        }
    }
}

/** 药品缩略图：按药品名固定映射到 5 张药品素材（与网页端 medArtKey 规则一致，同名药始终同图）。 */
@Composable
private fun DrugIcon(name: String) {
    Image(
        painter = painterResource(drugArtRes(name)),
        contentDescription = name,
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .size(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .border(1.dp, LineSoft, RoundedCornerShape(14.dp)),
    )
}

private fun drugArtRes(name: String): Int {
    val key = when {
        Regex("布洛芬|芬必得").containsMatchIn(name) ->
            if (Regex("胶囊|胶丸").containsMatchIn(name)) "capsule-amber" else "tablet-oval"
        name.contains("阿莫西林") ->
            if (Regex("胶囊|胶丸").containsMatchIn(name)) "capsule-blue" else "tablet-white"
        name.contains("阿司匹林") || name.contains("拜阿司匹灵") -> "tablet-white"
        name.contains("肠溶片") || name.contains("肠溶胶囊") -> "tablet-white"
        Regex("胶囊|软胶囊|胶丸").containsMatchIn(name) ->
            if (medHash(name) % 2L == 1L) "capsule-blue" else "capsule-amber"
        Regex("片|丸|锭").containsMatchIn(name) ->
            listOf("tablet-white", "tablet-oval", "tablet-round")[(medHash(name) % 3L).toInt()]
        else -> "tablet-oval"
    }
    return when (key) {
        "capsule-amber" -> R.drawable.med_capsule_amber
        "capsule-blue" -> R.drawable.med_capsule_blue
        "tablet-white" -> R.drawable.med_tablet_white
        "tablet-round" -> R.drawable.med_tablet_round
        else -> R.drawable.med_tablet_oval
    }
}

private fun medHash(value: String): Long {
    var hash = 0
    for (c in value) hash = hash * 31 + c.code
    return hash.toLong() and 0xFFFFFFFFL
}

@Composable
private fun StatusPrompt(
    title: String,
    body: String,
    actionText: String,
    onAction: () -> Unit,
) {
    HisCard(containerColor = Paper) {
        Column {
            Eyebrow("MEDICATION")
            Text(title, style = MaterialTheme.typography.headlineSmall, color = PineDeep)
            Spacer(Modifier.height(8.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium, color = Muted)
            Spacer(Modifier.height(16.dp))
            HisPrimaryButton(text = actionText, onClick = onAction)
        }
    }
}

/** 处方详情：药房出药前只展示「药方内容」，出药后才带「已配药」状态。 */
@Composable
private fun PrescriptionDetail(case: RxRecord, dispensed: Boolean) {
    HisCard(containerColor = Paper) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("我的处方", style = MaterialTheme.typography.titleMedium, color = Ink)
                    Text(
                        "${case.department} · ${case.doctorName} 医生 · 开方 ${case.createdAt}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
                Pill(
                    text = if (dispensed) "已配药" else "待配药",
                    positive = dispensed,
                )
            }
            Spacer(Modifier.height(10.dp))
            case.drugs.forEach { drug ->
                Text("· $drug", style = MaterialTheme.typography.bodySmall, color = Ink)
                Spacer(Modifier.height(4.dp))
            }
            if (case.diagnosis.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text("诊断 / 医嘱：${case.diagnosis}", style = MaterialTheme.typography.labelSmall, color = Muted)
            }
            if (dispensed) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "药房配药完成：${case.dispensedAt ?: ""}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Pine,
                )
            }
        }
    }
}