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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.components.StatTile
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Pine

/**
 * 管理员端：只做管理工作（用户与角色、运营统计、接口清单、演示数据、连接设置），
 * 不出现挂号/接诊/配药等业务操作。
 */
@Composable
fun AdminScreen(ui: AppUiState, vm: AppViewModel, onNavigate: (String) -> Unit) {
    val stats = ui.stats
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Cream),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                Eyebrow("ADMINISTRATION")
                Text("管理工作台", style = MaterialTheme.typography.headlineSmall, color = Pine)
                Text(
                    "${ui.session?.user?.realName ?: "管理员"} · 系统运营与配置",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HisCard(modifier = Modifier.weight(1f)) {
                    StatTile("今日挂号", "${stats?.todayRegistrations ?: 0}", "人次")
                }
                HisCard(modifier = Modifier.weight(1f)) {
                    StatTile("今日就诊", "${stats?.todayVisits ?: 0}", "人次", accent = Pine)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HisCard(modifier = Modifier.weight(1f)) {
                    StatTile("待处理会诊", "${stats?.pendingConsults ?: 0}", "条", accent = MaterialTheme.colorScheme.tertiary)
                }
                HisCard(modifier = Modifier.weight(1f)) {
                    StatTile("签到率", "${stats?.checkInRate ?: 0}%", "")
                }
            }
        }
        item { Text("管理功能", style = MaterialTheme.typography.titleMedium, color = Ink) }
        item {
            AdminAction("👥", "用户与角色", "查看在册用户、角色与权限分配") {
                onNavigate("stats")
            }
        }
        item {
            AdminAction("📊", "运营统计", "全院门诊量、接诊趋势与药房发药统计") {
                onNavigate("stats")
            }
        }
        item {
            AdminAction("🧾", "接口清单", "后端对外接口与健康状态") {
                onNavigate("api-doc")
            }
        }
        item {
            AdminAction("🧹", "演示数据重置", "恢复预约、用药、消息等演示数据") {
                vm.resetData()
            }
        }
        item {
            AdminAction("⚙️", "连接设置", "后端地址、演示模式与登录状态") {
                onNavigate("settings")
            }
        }
        item {
            Text(
                "管理员不参与看病流程；挂号、接诊、配药分别由患者端、医生端、药房端完成。",
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
            )
        }
    }
}

@Composable
private fun AdminAction(emoji: String, title: String, subtitle: String, onClick: () -> Unit) {
    HisCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Pine.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(emoji, fontSize = 20.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = Ink, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Muted)
            }
            Pill(text = "进入", containerColor = Mint.copy(alpha = 0.35f), contentColor = Pine)
        }
    }
}