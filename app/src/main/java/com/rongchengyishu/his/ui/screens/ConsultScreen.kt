package com.rongchengyishu.his.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamOnPine
import com.rongchengyishu.his.ui.theme.LineColor
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.MintSoft
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine
import com.rongchengyishu.his.ui.theme.PineDeep
import com.rongchengyishu.his.ui.theme.PineSoft

@Composable
fun ConsultScreen(ui: AppUiState, vm: AppViewModel) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(ui.messages.size) {
        if (ui.messages.isNotEmpty()) listState.animateScrollToItem(ui.messages.size - 1)
    }

    Column(modifier = Modifier.fillMaxSize().background(Cream).imePadding()) {
        // 深绿医生卡
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(PineDeep, Pine))),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(MintSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("👩‍⚕️", style = MaterialTheme.typography.headlineSmall)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "在线问诊 · 全科门诊",
                        style = MaterialTheme.typography.titleMedium,
                        color = CreamOnPine,
                    )
                    Text(
                        "医生在线，通常 3 分钟内回复（演示）",
                        style = MaterialTheme.typography.labelSmall,
                        color = Mint,
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(CreamOnPine.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text("在线", style = MaterialTheme.typography.labelSmall, color = Mint)
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 18.dp, end = 18.dp, top = 16.dp, bottom = 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    "线上问诊仅提供健康咨询，急危重症请立即到院就诊或拨打 120。",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )
            }
            items(ui.messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.fromDoctor) Arrangement.Start else Arrangement.End,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(0.82f),
                        horizontalAlignment = if (msg.fromDoctor) Alignment.Start else Alignment.End,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 20.dp,
                                        topEnd = 20.dp,
                                        bottomStart = if (msg.fromDoctor) 6.dp else 20.dp,
                                        bottomEnd = if (msg.fromDoctor) 20.dp else 6.dp,
                                    )
                                )
                                .background(if (msg.fromDoctor) Paper else Pine)
                                .border(
                                    width = if (msg.fromDoctor) 1.dp else 0.dp,
                                    color = if (msg.fromDoctor) LineColor else Pine,
                                    shape = RoundedCornerShape(
                                        topStart = 20.dp,
                                        topEnd = 20.dp,
                                        bottomStart = if (msg.fromDoctor) 6.dp else 20.dp,
                                        bottomEnd = if (msg.fromDoctor) 20.dp else 6.dp,
                                    ),
                                )
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                        ) {
                            Text(
                                msg.text,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (msg.fromDoctor) PineDeep else CreamOnPine,
                            )
                        }
                        Text(
                            "${if (msg.fromDoctor) "医生" else "我"} · ${msg.time}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Muted,
                            modifier = Modifier.padding(top = 5.dp, start = 4.dp, end = 4.dp),
                        )
                    }
                }
            }
        }

        // 输入区
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Paper)
                .padding(bottom = 8.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(start = 14.dp, end = 14.dp, top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("头疼发烧怎么办", "抽血需要空腹吗", "复诊要带什么材料").forEach { preset ->
                    AssistChip(
                        onClick = { input = preset },
                        label = { Text(preset) },
                        colors = AssistChipDefaults.assistChipColors(
                            labelColor = PineSoft,
                            containerColor = MintSoft,
                        ),
                        border = null,
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("描述症状或咨询用药…", color = Muted) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    maxLines = 4,
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        vm.sendMessage(input)
                        input = ""
                    },
                    enabled = input.isNotBlank(),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(if (input.isNotBlank()) Pine else MintSoft),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = "发送",
                        tint = if (input.isNotBlank()) CreamOnPine else Pine,
                    )
                }
            }
        }
    }
}