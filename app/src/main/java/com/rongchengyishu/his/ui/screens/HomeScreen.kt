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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.IconBubble
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.components.SectionHeader
import java.time.LocalTime

@Composable
fun HomeScreen(ui: AppUiState, onNavigate: (String) -> Unit) {
    val session = ui.session
    val roleCode = session?.user?.roleCode.orEmpty()
    val isStaff = roleCode.equals("DOCTOR", true) || roleCode.equals("ADMIN", true) || roleCode.equals("PHARMACIST", true)
    val greeting = when (LocalTime.now().hour) {
        in 5..11 -> "早上好"
        in 12..13 -> "中午好"
        in 14..17 -> "下午好"
        else -> "晚上好"
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("$greeting，${session?.user?.realName ?: "朋友"}", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "${session?.user?.roleLabel ?: "患者"} · 蓉城医枢智慧医院",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface) {
                    Text(
                        if (ui.online) "● 在线" else "● 演示",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (ui.online) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                    )
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF0E7C66), Color(0xFF1F9E86)))),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Pill(
                        text = "AI + 本地模型",
                        containerColor = Color.White.copy(alpha = 0.18f),
                        contentColor = Color.White,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("说说哪里不舒服", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(
                        "智能分诊将根据症状推荐科室与医生，\n减少挂错科、重复排队。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f),
                    )
                    Spacer(Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .clickable { onNavigate("triage") },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("开始分诊", style = MaterialTheme.typography.titleMedium, color = Color(0xFF0E7C66))
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF0E7C66))
                        }
                    }
                }
            }
        }

        if (isStaff) {
            item { SectionHeader("工作台", subtitle = "医护与运营入口") }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (roleCode.equals("DOCTOR", true)) {
                        RoleEntry("🩺", "医生工作台", "候诊队列 / 患者", Modifier.weight(1f)) { onNavigate("doctor") }
                    } else {
                        RoleEntry("📊", "运营看板", "挂号量 / 打卡率", Modifier.weight(1f)) { onNavigate("stats") }
                    }
                    RoleEntry("⚙️", "连接设置", "后端地址 / 演示开关", Modifier.weight(1f)) { onNavigate("settings") }
                }
            }
        }

        item {
            SectionHeader("常用服务", subtitle = if (isStaff) "常用功能入口" else "患者端核心就医流程")
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickAction("📅", "挂号预约", "选科室选医生", modifier = Modifier.weight(1f)) { onNavigate("register") }
                    QuickAction("🎟️", "候诊查询", "实时排队进度", modifier = Modifier.weight(1f)) { onNavigate("queue") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickAction("💊", "用药提醒", "打卡不漏服", modifier = Modifier.weight(1f)) { onNavigate("medication") }
                    QuickAction("💬", "在线咨询", "图文问诊", modifier = Modifier.weight(1f)) { onNavigate("consult") }
                }
            }
        }

        item {
            SectionHeader("热门科室", subtitle = "点击直达挂号")
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(ui.departments) { dept ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.clickable { onNavigate("register") },
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(dept.emoji, style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(4.dp))
                            Text(dept.name, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        val next = ui.appointments.firstOrNull { it.status == "已预约" }
        item {
            SectionHeader(
                title = if (next == null) "还没有预约" else "最近预约",
                subtitle = if (next == null) "去挂号预约，体验完整流程" else "请提前 15 分钟到院签到",
                trailing = {
                    Text(
                        "全部",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { onNavigate("appointments") },
                    )
                },
            )
        }

        item {
            if (next == null) {
                HisCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble("🩺")
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("选择科室与医生，在线预约挂号", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "支持按日期/时段选号，实时显示余号",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                HisCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                "${next.departmentName} · ${next.doctorName}${next.doctorTitle}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                "${next.date} ${next.period} · 排队号 ${next.queueNumber}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        Pill(text = next.status)
                    }
                }
            }
        }

        }
}

@Composable
private fun QuickAction(
    emoji: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    HisCard(modifier = modifier) {
        Column(modifier = Modifier.clickable(onClick = onClick)) {
            IconBubble(emoji)
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RoleEntry(
    emoji: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    HisCard(modifier = modifier) {
        Column(modifier = Modifier.clickable(onClick = onClick)) {
            Text(emoji, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}