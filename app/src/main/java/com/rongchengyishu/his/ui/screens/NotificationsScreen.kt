package com.rongchengyishu.his.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.data.demo.ConsultStore
import com.rongchengyishu.his.data.demo.NotificationStore
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.components.SectionHeader
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamOnPine
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.LineColor
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.MintSoft
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine
import com.rongchengyishu.his.ui.theme.PineDeep

/**
 * 患者端消息中心：医生回复、药房配药完成的通知，以及历史咨询入口。
 */
@Composable
fun NotificationsScreen(
    ui: AppUiState,
    onOpenConsult: (String) -> Unit,
    onOpenMedication: () -> Unit,
) {
    val user = ui.session?.user ?: return
    val name = user.realName
    val notes = NotificationStore.forPatient(name)
    val unread = notes.count { !it.read }
    val threads = ConsultStore.threadsForPatient(user.id)

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.verticalGradient(listOf(PineDeep, Pine)))
                    .padding(18.dp),
            ) {
                Column {
                    Eyebrow("MESSAGE CENTER", color = MintSoft)
                    Spacer(Modifier.height(6.dp))
                    Text("消息中心", color = CreamOnPine, fontSize = 24.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (unread > 0) "有 $unread 条未读消息，医生回复与配药进度都在这里" else "医生回复与药房配药会在这里通知你",
                        color = CreamOnPine.copy(alpha = 0.72f),
                        fontSize = 12.sp,
                    )
                }
            }
        }

        item { SectionHeader("消息通知", subtitle = "医生回复 · 配药完成", eyebrow = "NOTIFICATIONS") }
        if (notes.isEmpty()) {
            item {
                HisCard {
                    Text(
                        "暂时没有新消息。医生回复或药房配药后，会在这里提醒你。",
                        color = Muted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }
        items(notes, key = { it.id }) { n ->
            val isConsult = n.type == "CONSULT"
            HisCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            NotificationStore.markRead(n.id)
                            if (isConsult && n.threadId != null) onOpenConsult(n.threadId) else onOpenMedication()
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isConsult) MintSoft else Paper),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(if (isConsult) "💬" else "💊", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(n.title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            if (!n.read) {
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(Pine),
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            Text(n.time, color = Muted, fontSize = 11.sp)
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(n.body, color = Muted, fontSize = 12.sp)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Pill(
                                if (isConsult) "医生回复" else "配药通知",
                                containerColor = MintSoft,
                                contentColor = Pine,
                            )
                            Pill(if (n.read) "已读" else "未读", containerColor = Paper, contentColor = Muted)
                        }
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

        item { SectionHeader("历史咨询", subtitle = "与医生的往期对话", eyebrow = "CONSULT HISTORY") }
        if (threads.isEmpty()) {
            item {
                HisCard {
                    Text(
                        "还没有咨询记录，去首页「在线咨询」选择科室与医生提问吧。",
                        color = Muted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }
        items(threads, key = { "thread-" + it.id }) { t ->
            HisCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenConsult(t.id) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MintSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("🩺", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(t.doctorName, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.width(8.dp))
                            Pill(t.department, containerColor = MintSoft, contentColor = Pine)
                            Spacer(Modifier.weight(1f))
                            Text(t.updatedAt, color = Muted, fontSize = 11.sp)
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(
                            (if (t.messages.lastOrNull()?.from == "doctor") "医生：" else "我：") +
                                (t.messages.lastOrNull()?.text ?: "尚未发送消息"),
                            color = Muted,
                            fontSize = 12.sp,
                            maxLines = 1,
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

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    Icons.Outlined.Notifications,
                    contentDescription = null,
                    tint = Muted,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text("消息保存在本机，重启 App 后仍可查看", color = Muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun ThinDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(LineColor))
}