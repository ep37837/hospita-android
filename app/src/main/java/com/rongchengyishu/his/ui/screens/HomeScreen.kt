package com.rongchengyishu.his.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.R
import com.rongchengyishu.his.data.demo.NotificationStore
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.components.SectionHeader
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamDeep
import com.rongchengyishu.his.ui.theme.CreamOnPine
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.LineColor
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.MintSoft
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine
import com.rongchengyishu.his.ui.theme.PineDeep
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
    val patientName = session?.user?.realName.orEmpty()
    val unread = if (isStaff) 0 else NotificationStore.unreadCount(patientName)
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // 松绿品牌头
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                    .background(Brush.verticalGradient(listOf(PineDeep, Pine))),
            ) {
                Column(modifier = Modifier.statusBarsPadding().padding(start = 22.dp, end = 22.dp, top = 16.dp, bottom = 26.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(R.drawable.emblem),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(17.dp))
                                    .background(CreamOnPine),
                            )
                            Spacer(Modifier.width(9.dp))
                            Text(
                                "蓉城医家",
                                style = MaterialTheme.typography.titleMedium,
                                color = CreamOnPine,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.10f))
                                .padding(horizontal = 11.dp, vertical = 6.dp),
                        ) {
                            Text(
                                if (ui.online) "● 在线" else "● 离线",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (ui.online) Mint else CreamOnPine.copy(alpha = 0.8f),
                            )
                        }
                        if (!isStaff) {
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.10f))
                                    .clickable { onNavigate("notifications") },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Outlined.Notifications,
                                    contentDescription = "消息中心",
                                    tint = CreamOnPine,
                                    modifier = Modifier.size(20.dp),
                                )
                                if (unread > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = (-7).dp, y = 7.dp)
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(Mint),
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(22.dp))
                    Text(
                        "${greeting}，${session?.user?.realName ?: "朋友"}",
                        style = MaterialTheme.typography.displaySmall,
                        color = CreamOnPine,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "${session?.user?.roleLabel ?: "患者"} · ${if (isStaff) "医护工作台" else "今天也要照顾好自己"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CreamOnPine.copy(alpha = 0.7f),
                    )
                }
            }
        }

        // AI 分诊
        item {
            Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.linearGradient(listOf(PineDeep, Pine.copy(alpha = 0.94f)))),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Eyebrow("AI 智能分诊", color = Mint)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "说说哪里不舒服",
                            style = MaterialTheme.typography.headlineSmall,
                            color = CreamOnPine,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "根据症状推荐科室与医生，减少挂错科、重复排队。",
                            style = MaterialTheme.typography.bodySmall,
                            color = CreamOnPine.copy(alpha = 0.72f),
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Mint)
                                .clickable { onNavigate("triage") }
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "开始分诊",
                                style = MaterialTheme.typography.titleSmall,
                                color = PineDeep,
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = PineDeep,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        if (!isStaff) {
            item {
                Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                    HisCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigate("notifications") }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(MintSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("🔔", style = MaterialTheme.typography.titleMedium)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "消息中心",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Ink,
                                    )
                                    if (unread > 0) {
                                        Spacer(Modifier.width(8.dp))
                                        Pill("$unread 条未读", containerColor = Pine, contentColor = Mint)
                                    }
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    if (unread > 0) "医生回复、配药完成的最新提醒" else "医生回复与配药提醒 / 历史咨询记录",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Muted,
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Muted,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }

        if (isStaff) {
            item {
                Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                    SectionHeader("工作台", subtitle = "医护与运营入口", eyebrow = "WORKSPACE")
                }
            }
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (roleCode.equals("DOCTOR", true)) {
                        WorkEntry("🩺", "医生工作台", "候诊队列 / 患者", Modifier.weight(1f)) { onNavigate("doctor") }
                    } else {
                        WorkEntry("📊", "运营看板", "挂号量 / 打卡率", Modifier.weight(1f)) { onNavigate("stats") }
                    }
                    WorkEntry("⚙️", "连接设置", "后端地址 / 演示开关", Modifier.weight(1f)) { onNavigate("settings") }
                }
            }
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                SectionHeader("常用服务", subtitle = if (isStaff) "常用功能入口" else "患者端核心就医流程", eyebrow = "SERVICES")
            }
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ServiceCard(
                        image = R.drawable.card_registration,
                        title = "挂号预约",
                        subtitle = "选科室 · 选医生",
                        modifier = Modifier.weight(1f),
                    ) { onNavigate("register") }
                    ServiceCard(
                        image = R.drawable.card_guide,
                        title = "候诊查询",
                        subtitle = "实时排队进度",
                        modifier = Modifier.weight(1f),
                    ) { onNavigate("queue") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ServiceCard(
                        image = R.drawable.card_navigation,
                        title = "用药提醒",
                        subtitle = "打卡不漏服",
                        modifier = Modifier.weight(1f),
                    ) { onNavigate("medication") }
                    ServiceCard(
                        image = R.drawable.card_notice,
                        title = "在线咨询",
                        subtitle = "图文问诊",
                        modifier = Modifier.weight(1f),
                    ) { onNavigate("consult") }
                }
            }
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                SectionHeader("热门科室", subtitle = "点击直达挂号", eyebrow = "DEPARTMENTS")
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(ui.departments) { dept ->
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Paper)
                            .clickable { onNavigate("register") }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(dept.emoji, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(4.dp))
                        Text(dept.name, style = MaterialTheme.typography.labelMedium, color = Ink)
                    }
                }
            }
        }

        val next = ui.appointments.firstOrNull { it.status == "已预约" }
        item {
            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                SectionHeader(
                    title = if (next == null) "还没有预约" else "最近预约",
                    subtitle = if (next == null) "去挂号预约，体验完整流程" else "请提前 15 分钟到院签到",
                    eyebrow = "NEXT VISIT",
                    trailing = {
                        Text(
                            "全部",
                            style = MaterialTheme.typography.labelLarge,
                            color = Pine,
                            modifier = Modifier.clickable { onNavigate("appointments") },
                        )
                    },
                )
            }
        }

        item {
            Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                if (next == null) {
                    HisCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(21.dp))
                                    .background(CreamDeep),
                                contentAlignment = Alignment.Center,
                            ) { Text("🩺") }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("选择科室与医生，在线预约挂号", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "支持按日期/时段选号，实时显示余号",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Muted,
                                )
                            }
                        }
                    }
                } else {
                    val cleanDate = next.date.substringBefore("（")
                    val isToday = next.date.contains("今天")
                    HisCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(62.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Pine)
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        cleanDate.takeLast(2),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = CreamOnPine,
                                    )
                                    Text(
                                        if (isToday) "今天" else next.period,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CreamOnPine.copy(alpha = 0.8f),
                                    )
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${next.departmentName} · ${next.doctorName}",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    "$cleanDate · ${next.period} · 排队号 ${next.queueNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Muted,
                                )
                            }
                            Pill(text = next.status)
                        }
                    }
                }
            }
        }

        item {
            Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(MintSoft.copy(alpha = 0.5f))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("💡", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "就诊小贴士：随身携带就诊卡，按叫号顺序就诊。",
                            style = MaterialTheme.typography.bodySmall,
                            color = Pine,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceCard(
    image: Int,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Paper)
            .clickable(onClick = onClick),
    ) {
        Image(
            painter = painterResource(image),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp),
            contentScale = ContentScale.Crop,
        )
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Ink)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Muted)
        }
    }
}

@Composable
private fun WorkEntry(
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
            Text(title, style = MaterialTheme.typography.titleSmall, color = Ink)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Muted)
        }
    }
}