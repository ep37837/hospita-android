package com.rongchengyishu.his.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.components.DividerLine
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.InfoRow
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamOnPine
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.MintSoft
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Pine
import com.rongchengyishu.his.ui.theme.PineDeep

@Composable
fun QueueScreen(ui: AppUiState) {
    val queue = ui.queue
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Cream)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(30.dp))
                .background(Brush.verticalGradient(listOf(PineDeep, Pine))),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Eyebrow("NOW SERVING", color = Mint)
                Spacer(Modifier.height(10.dp))
                Text(
                    queue?.number ?: "--",
                    style = MaterialTheme.typography.displaySmall,
                    fontSize = 76.sp,
                    lineHeight = 84.sp,
                    color = CreamOnPine,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "${queue?.departmentName ?: "—"} · ${queue?.doctorName ?: "—"}医生",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CreamOnPine.copy(alpha = 0.85f),
                )
                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(ColorAlpha)
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Mint),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            queue?.status ?: "未候诊",
                            style = MaterialTheme.typography.labelMedium,
                            color = CreamOnPine,
                        )
                    }
                }
            }
        }

        HisCard {
            Column {
                Text("候诊进度", style = MaterialTheme.typography.titleMedium, color = Ink)
                Spacer(Modifier.height(10.dp))
                InfoRow("前方等待", "${queue?.ahead ?: 0} 人")
                DividerLine()
                InfoRow("预计等待", "${queue?.estimateMinutes ?: 0} 分钟")
                DividerLine()
                InfoRow("签到状态", if (ui.appointments.any { it.status == "已预约" }) "已同步" else "未挂号")
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MintSoft.copy(alpha = 0.55f))
                .padding(18.dp),
        ) {
            Column {
                Text("候诊小贴士", style = MaterialTheme.typography.titleMedium, color = Pine)
                Spacer(Modifier.height(8.dp))
                listOf(
                    "请保持手机畅通，叫号后 5 分钟内到诊室。",
                    "过号可到护士站重新签到，无需重新挂号。",
                    "复诊请携带既往检查报告。",
                ).forEach {
                    Text(
                        "· $it",
                        style = MaterialTheme.typography.bodySmall,
                        color = Pine,
                        modifier = Modifier.padding(vertical = 2.dp),
                    )
                }
            }
        }

        if (ui.appointments.any { it.status == "已预约" }) {
            Text("我的排队号", style = MaterialTheme.typography.titleMedium, color = Ink)
            ui.appointments.filter { it.status == "已预约" }.forEach { a ->
                HisCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                "${a.departmentName} · ${a.doctorName}",
                                style = MaterialTheme.typography.titleSmall,
                                color = Ink,
                            )
                            Text(
                                "${a.date.substringBefore("（")} ${a.period}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                            )
                        }
                        Pill(text = a.queueNumber)
                    }
                }
            }
        }
    }
}

private val ColorAlpha = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.12f)
