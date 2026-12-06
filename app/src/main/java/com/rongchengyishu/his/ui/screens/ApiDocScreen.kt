package com.rongchengyishu.his.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.theme.Cream
import androidx.compose.foundation.background

private data class EndpointGroup(val name: String, val endpoints: List<String>)

private val groups = listOf(
    EndpointGroup("认证 AuthController", listOf(
        "POST /api/v1/auth/login 账号密码登录",
        "POST /api/v1/auth/refresh 刷新令牌",
        "POST /api/v1/auth/logout 退出登录",
        "GET  /api/v1/auth/me 当前用户",
    )),
    EndpointGroup("科室 / 医生", listOf(
        "GET  /api/v1/departments 科室列表",
        "GET  /api/v1/doctors?departmentCode= 医生列表",
        "GET  /api/v1/schedules?doctorId= 排班与余号",
    )),
    EndpointGroup("挂号 / 就诊", listOf(
        "POST /api/v1/registrations 挂号下单",
        "GET  /api/v1/registrations/mine 我的挂号",
        "POST /api/v1/registrations/{id}/cancel 取消",
        "GET  /api/v1/queue/{departmentCode} 候诊队列",
    )),
    EndpointGroup("用药 / 随访", listOf(
        "GET  /api/v1/medication-plans 用药计划",
        "POST /api/v1/medication-checkins 用药打卡",
        "GET  /api/v1/follow-ups 随访任务",
    )),
    EndpointGroup("在线咨询 / AI 分诊", listOf(
        "GET  /api/v1/consults/mine 我的会话",
        "POST /api/v1/consults/{id}/messages 发送消息",
        "POST /api/v1/ai/patient-advice 智能分诊建议",
    )),
    EndpointGroup("统计 / 管理", listOf(
        "GET  /api/v1/stats/overview 运营概览",
        "GET  /api/v1/stats/departments 科室负荷",
        "GET  /api/v1/admin/users 用户管理",
    )),
)


@Composable
fun ApiDocScreen() {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Cream),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("后端接口清单", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(4.dp))
            Text(
                "统一响应信封 { code, message, data, timestamp }，成功码 0000；完整 78 个端点见 docs/BACKEND_API.md。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(groups) { group ->
            HisCard {
                Column {
                    Text(group.name, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    group.endpoints.forEachIndexed { index, line ->
                        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Text(
                            line,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                        )
                    }
                }
            }
        }
        item {
            HisCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                Column {
                    Pill(text = "离线可用", positive = true)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "未连接后端时，登录、分诊、挂号、用药打卡、咨询均走本地演示数据，保证课堂演示不依赖网络。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }
    }
}
