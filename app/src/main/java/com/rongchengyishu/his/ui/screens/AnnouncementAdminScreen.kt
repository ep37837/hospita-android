package com.rongchengyishu.his.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.HisPrimaryButton
import com.rongchengyishu.his.ui.components.HisTopBar
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.theme.BrandRed
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.MintSoft
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Pine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 管理员：公告与通知发布。 */
@Composable
fun AnnouncementAdminScreen(ui: AppUiState, vm: AppViewModel, onBack: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("ALL") }
    var error by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    LaunchedEffect(ui.session?.user?.id) {
        vm.loadAnnouncements(targetRole = null)
    }

    Scaffold(
        containerColor = Cream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            HisTopBar(title = "公告与通知", onBack = onBack, windowInsets = WindowInsets(0, 0, 0, 0))
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column {
                    Eyebrow("ANNOUNCEMENTS")
                    Text("发布公告", style = MaterialTheme.typography.headlineSmall, color = Pine)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "公告会出现在目标角色的「消息中心」页顶部。",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                }
            }

            item {
                HisCard {
                    Text("接收对象", style = MaterialTheme.typography.labelMedium, color = Muted)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("ALL" to "全部", "PATIENT" to "患者", "DOCTOR" to "医生", "PHARMACIST" to "药房").forEach { (code, label) ->
                            FilterChip(
                                selected = target == code,
                                onClick = { target = code },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Pine,
                                    selectedLabelColor = MintSoft,
                                    labelColor = Muted,
                                ),
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("公告标题", style = MaterialTheme.typography.labelMedium) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        modifier = Modifier.fillMaxWidth().height(110.dp),
                        label = { Text("公告内容", style = MaterialTheme.typography.labelMedium) },
                        shape = RoundedCornerShape(14.dp),
                    )
                    if (error.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(error, style = MaterialTheme.typography.labelSmall, color = BrandRed)
                    }
                    Spacer(Modifier.height(10.dp))
                    HisPrimaryButton(
                        text = if (busy) "发布中…" else "发布公告",
                        enabled = !busy,
                        onClick = {
                            busy = true
                            error = ""
                            vm.publishAnnouncement(title, content, target) { ok, err ->
                                busy = false
                                if (ok) {
                                    title = ""
                                    content = ""
                                } else {
                                    error = err
                                }
                            }
                        },
                    )
                }
            }

            item {
                Text("已发布公告", style = MaterialTheme.typography.titleMedium, color = Ink)
            }

            if (ui.announcements.isEmpty()) {
                item {
                    HisCard {
                        Text("暂无公告。填写标题和内容后点击「发布公告」。", style = MaterialTheme.typography.bodySmall, color = Muted)
                    }
                }
            }

            items(ui.announcements, key = { it.id }) { item ->
                HisCard {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text(
                            item.title.orEmpty(),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleSmall,
                            color = Ink,
                        )
                        Pill(
                            text = when (item.targetRole) {
                                "PATIENT" -> "患者可见"
                                "DOCTOR" -> "医生可见"
                                "PHARMACIST" -> "药房可见"
                                else -> "全部可见"
                            },
                            containerColor = MintSoft,
                            contentColor = Pine,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(item.content.orEmpty(), style = MaterialTheme.typography.bodySmall, color = Muted)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        listOfNotNull(
                            item.createdByName?.takeIf { it.isNotBlank() }?.let { "发布人 $it" },
                            item.publishedAt?.let { formatTime(it) },
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
            }
        }
    }
}

private fun formatTime(epochMillis: Long): String =
    SimpleDateFormat("MM-dd HH:mm", Locale.CHINA).format(Date(epochMillis))