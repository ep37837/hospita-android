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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.HisGhostButton
import com.rongchengyishu.his.ui.components.InfoRow
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.components.StatTile
import com.rongchengyishu.his.ui.theme.BrandRed
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Pine

/**
 * 管理员端：运行总览 + 管理功能入口（用户与角色、排班号源、角色权限、运营统计）。
 * 不出现挂号/接诊/配药等业务操作。
 */
@Composable
fun AdminScreen(ui: AppUiState, vm: AppViewModel, onNavigate: (String) -> Unit) {
    val staff = ui.staff
    val wb = staff.workbench
    val accounts = staff.accountStats

    LaunchedEffect(ui.session?.user?.id) {
        vm.loadAdminHome()
        vm.loadUsersSummary()
    }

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
                HisCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                    StatTile("今日挂号", "${wb?.registrations ?: 0}", "人次")
                }
                HisCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                    StatTile("在院候诊", "${wb?.waiting ?: 0}", "人次", accent = Pine)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HisCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                    StatTile("已接诊", "${wb?.diagnosed ?: 0}", "人次", accent = Pine)
                }
                HisCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                    StatTile("已发药", "${wb?.dispensed ?: 0}", "人次", accent = Pine)
                }
            }
        }

        item {
            HisCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("今日收入", style = MaterialTheme.typography.labelSmall, color = Muted)
                        Text(
                            "¥${"%.2f".format(wb?.totalRevenue ?: 0.0)}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Pine,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "签到率 ${"%.1f".format(wb?.checkInRatePercent ?: 0.0)}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = Ink,
                        )
                        Text(
                            "已签到 ${wb?.checkInCount ?: 0} 人次",
                            style = MaterialTheme.typography.labelSmall,
                            color = Muted,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                InfoRow("挂号费", "¥${"%.2f".format(wb?.registFeeRevenue ?: 0.0)}")
                InfoRow("药品费", "¥${"%.2f".format(wb?.drugRevenue ?: 0.0)}")
                InfoRow("其他收入", "¥${"%.2f".format(wb?.otherRevenue ?: 0.0)}")
            }
        }

        item {
            HisCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatTile("待接诊", "${wb?.pendingVisits ?: 0}", "", accent = if ((wb?.pendingVisits ?: 0) > 0) BrandRed else Pine)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        StatTile("待发药", "${wb?.pendingDispense ?: 0}", "", accent = if ((wb?.pendingDispense ?: 0) > 0) BrandRed else Pine)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        StatTile("待回复留言", "${wb?.pendingMessages ?: 0}", "", accent = if ((wb?.pendingMessages ?: 0) > 0) BrandRed else Pine)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "数据日期 ${wb?.date ?: "今日"} · 待办合计 ${wb?.pendingTasks ?: 0} 项",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )
            }
        }

        item {
            HisCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("在册账号", style = MaterialTheme.typography.titleSmall, color = Ink)
                        Text(
                            "共 ${accounts?.total ?: 0} 个 · 启用 ${accounts?.enabled ?: 0} · 本月新增 ${accounts?.newThisMonth ?: 0}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                    }
                    Pill(
                        text = "启用率 ${"%.1f".format(accounts?.enabledRatePercent ?: 0.0)}%",
                        containerColor = Mint.copy(alpha = 0.3f),
                        contentColor = Pine,
                    )
                }
            }
        }

        item { Text("管理功能", style = MaterialTheme.typography.titleMedium, color = Ink) }
        item {
            AdminAction(Icons.Rounded.Groups, "用户与角色", "在册用户、角色调整、账号启停与开通职工账号") {
                onNavigate("staff")
            }
        }
        item {
            AdminAction(Icons.Rounded.CalendarMonth, "排班与号源", "按医生与日期维护 16 个半小时号源格") {
                onNavigate("schedule")
            }
        }
        item {
            AdminAction(Icons.Rounded.AdminPanelSettings, "角色权限", "配置四个内置角色的权限点（保存后该角色需重新登录）") {
                onNavigate("permissions")
            }
        }
        item {
            AdminAction(Icons.Rounded.LocalHospital, "科室与医生", "维护医生所属科室、职称、号别与挂号费，支持停用账号") {
                onNavigate("doctors_admin")
            }
        }
        item {
            AdminAction(Icons.Rounded.Campaign, "公告与通知", "向患者 / 医生 / 药房发布公告，出现在对方消息中心") {
                onNavigate("announcements_admin")
            }
        }
        item {
            AdminAction(Icons.Rounded.QueryStats, "运营统计", "全院门诊量、接诊趋势、科室分布与药房统计") {
                onNavigate("stats")
            }
        }

        item {
            HisGhostButton(
                text = if (ui.busy) "刷新中…" else "刷新工作台数据",
                onClick = {
                    vm.loadAdminHome()
                    vm.loadUsersSummary()
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        }
}

@Composable
private fun AdminAction(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    HisCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Pine),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(23.dp),
                )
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