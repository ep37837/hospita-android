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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.HisCard
import com.rongchengyishu.his.ui.components.Pill
import com.rongchengyishu.his.ui.components.SectionHeader
import kotlin.math.roundToInt

@Composable
fun TriageScreen(ui: AppUiState, vm: AppViewModel, onNavigate: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf(ui.session?.user?.realName ?: "") }
    var age by rememberSaveable { mutableStateOf("28") }
    var gender by rememberSaveable { mutableStateOf("男") }
    var symptom by rememberSaveable { mutableStateOf("") }

    val result = ui.triage

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        HisCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
            Text("智能分诊", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Spacer(Modifier.height(4.dp))
            Text(
                "描述症状后，系统会结合本地医疗分诊模型与规则给出建议科室；结果仅供参考，不替代医生面诊。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }

        OutlinedTextField(
            value = symptom,
            onValueChange = { symptom = it },
            label = { Text("症状描述") },
            placeholder = { Text("例如：持续发烧三天，伴有咳嗽和乏力") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
        )

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("发烧咳嗽三天了", "胳膊上起了红疹很痒", "最近总是腹痛腹泻", "头晕失眠两周").forEach { preset ->
                AssistChip(onClick = { symptom = preset }, label = { Text(preset) })
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("姓名") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = age,
                onValueChange = { age = it.filter { ch -> ch.isDigit() }.take(3) },
                label = { Text("年龄") },
                singleLine = true,
                modifier = Modifier.weight(0.6f),
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("男", "女").forEach { g ->
                FilterChip(
                    selected = gender == g,
                    onClick = { gender = g },
                    label = { Text(g) },
                )
            }
        }

        Button(
            onClick = { vm.runTriage(name, gender, age, symptom) },
            enabled = !ui.busy,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            if (ui.busy) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
            } else {
                Text("开始智能分诊")
            }
        }

        if (result != null) {
            SectionHeader("分诊结果", subtitle = "来源：${sourceLabel(result.source)}")
            HisCard(containerColor = MaterialTheme.colorScheme.surface) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🏥", style = MaterialTheme.typography.displaySmall)
                    Spacer(Modifier.size(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(result.departmentName, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "置信度 ${(result.confidence * 100).roundToInt()}%",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Pill(text = if (result.confidence >= 0.6) "建议挂此科" else "仅供参考", positive = result.confidence >= 0.6)
                }
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(result.confidence.coerceIn(0.0, 1.0).toFloat())
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(cleanAdvice(result.advice), style = MaterialTheme.typography.bodyMedium)

                val alternatives = result.alternatives.filter { it.second >= 0.05 }.take(3)
                if (alternatives.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text("其他可能科室", style = MaterialTheme.typography.labelLarge)
                    alternatives.forEach { (n, c) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(n, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${(c * 100).roundToInt()}%",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { onNavigate("register") },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text("去挂「${result.departmentName}」的号")
            }
        }

        Text(
            "免责声明：智能分诊仅提供就医参考，急危重症（胸痛、呼吸困难、意识障碍、大出血等）请立即拨打 120。",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun sourceLabel(source: String): String = when (source) {
    "local_model", "bert" -> "本地医疗分诊模型"
    "deepseek" -> "大模型辅助"
    "rule" -> "本地规则"
    "demo" -> "演示数据"
    else -> source
}

/** 后端建议文本带 [Primary]/[Secondary]/[Tertiary]/[Risk] 结构标记，展示前去掉标记并按行排版。 */
private fun cleanAdvice(raw: String): String {
    var text = raw
    listOf("[Primary]", "[Secondary]", "[Tertiary]", "[Risk]").forEach { marker ->
        text = text.replace(marker, "\n")
    }
    return text.lines().map { it.trim() }.filter { it.isNotEmpty() }.joinToString("\n")
}