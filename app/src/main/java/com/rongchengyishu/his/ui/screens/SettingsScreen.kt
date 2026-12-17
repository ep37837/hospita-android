package com.rongchengyishu.his.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.rongchengyishu.his.data.remote.ApiFactory
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.DividerLine
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.InfoRow
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.components.XiaorongPrefs

@Composable
fun SettingsScreen(ui: AppUiState, vm: AppViewModel) {
    var baseUrl by rememberSaveable(ui.config.baseUrl) { mutableStateOf(ui.config.baseUrl) }
    var demoMode by rememberSaveable(ui.config.demoMode) { mutableStateOf(ui.config.demoMode) }
    // 非白名单域名的明文 HTTP 会被 Android 网络安全策略拦截，保存前必须让用户看到原因。
    val urlWarning = ApiFactory.cleartextWarning(baseUrl)
    val blockedByCleartext = !demoMode && urlWarning != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        HisCard {
            Text("后端连接", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "模拟器请使用 10.0.2.2 映射宿主；真机建议先执行 adb reverse tcp:8080 tcp:8080，" +
                    "再填写 http://127.0.0.1:8080；也可填写 HTTPS 域名。仅 10.0.2.2、127.0.0.1、localhost 允许明文 HTTP。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = baseUrl,
                onValueChange = { baseUrl = it },
                label = { Text("服务地址") },
                singleLine = true,
                isError = urlWarning != null,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            )
            if (urlWarning != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    urlWarning,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("演示模式", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "开启后不请求网络，全部使用内置数据",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = demoMode, onCheckedChange = { demoMode = it })
            }
            Spacer(Modifier.height(12.dp))
            val context = LocalContext.current
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("显示小蓉助手", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "攀附在屏幕侧边的小蓉，长按可切换左右侧或暂时收起",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = !XiaorongPrefs.hidden,
                    onCheckedChange = { XiaorongPrefs.setHidden(context, !it) },
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { vm.saveConnection(baseUrl, demoMode) },
                    enabled = !blockedByCleartext,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                ) { Text(if (blockedByCleartext) "请先修正地址" else "保存并检测") }
                TextButton(onClick = { vm.refresh() }) { Text("刷新数据") }
            }
        }

        HisCard {
            Text("连接状态", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            InfoRow("后端健康检查", if (ui.online) "在线" else "离线 / 未启动")
            DividerLine()
            InfoRow("当前模式", if (ui.config.demoMode) "演示模式" else "在线模式")
            DividerLine()
            InfoRow("登录账号", ui.session?.user?.loginCode ?: "-")
            DividerLine()
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("会话类型", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Pill(text = if (ui.session?.demo == true) "本地演示" else "后端令牌")
            }
        }

        HisCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
            Column {
                Text("演示指引", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Spacer(Modifier.height(6.dp))
                listOf(
                    "1. 登录页保持「演示模式」→ 使用患者 H001 / 123456。",
                    "2. 首页「智能分诊」输入症状，查看推荐科室与置信度。",
                    "3. 挂号预约 → 选科室 → 选医生 → 选时段 → 确认。",
                    "4. 用药提醒中点选打卡，返回看依从率变化。",
                    "5. 在线咨询输入「发烧」，体验自动回复。",
                ).forEach {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(vertical = 2.dp),
                    )
                }
            }
        }

        Text(
            "接口约定见 app 源码 docs/BACKEND_API.md（78 个 REST 端点 + 统一 Result 信封 code=0000）。",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}