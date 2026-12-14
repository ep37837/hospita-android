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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.EmptyState
import com.rongchengyishu.his.ui.components.HisGhostButton
import com.rongchengyishu.his.ui.components.HisGroupTitle
import com.rongchengyishu.his.ui.components.HisPrimaryButton
import com.rongchengyishu.his.ui.theme.BrandAmber
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamDeep
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine
import kotlin.math.roundToInt

/**
 * 智能分诊 · 结果页。
 * 结构按「先给结论，再给依据，最后给动作」组织：
 * 一句话人话结论 → 科室与置信度 → 为什么这么判断 → 其他可能科室 → 接下来可以做什么。
 */
@Composable
fun TriageResultScreen(
    ui: AppUiState,
    onBack: () -> Unit,
    onRegister: () -> Unit,
) {
    val result = ui.triage

    if (result == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Cream)
                .padding(horizontal = 22.dp, vertical = 14.dp),
        ) {
            EmptyState("还没有分诊结果", "返回上一页描述症状后再试一次")
            Spacer(Modifier.height(20.dp))
            HisGhostButton(text = "返回重新分诊", onClick = onBack, modifier = Modifier.fillMaxWidth())
        }
        return
    }

    val percent = (result.confidence.coerceIn(0.0, 1.0) * 100).roundToInt()
    val confident = result.confidence >= 0.6
    val accent = if (confident) Pine else BrandAmber

    val paragraphs = cleanAdvice(result.advice)
    val firstLine = paragraphs.firstOrNull().orEmpty()
    val hasVerdict = firstLine.startsWith("初步判断：") && firstLine.length <= 46
    val headline = if (hasVerdict) {
        firstLine.removePrefix("初步判断：")
    } else {
        "根据你描述的症状，优先建议挂「${result.departmentName}」"
    }
    val details = (if (hasVerdict) paragraphs.drop(1) else paragraphs)
    val risk = details.firstOrNull { it.startsWith("风险提示：") }
    val body = details.filter { it != risk }
    val alternatives = result.alternatives.filter { it.second >= 0.05 }.take(3)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 14.dp),
    ) {
        Eyebrow("AI TRIAGE RESULT")
        Spacer(Modifier.height(12.dp))
        Text(
            headline,
            style = MaterialTheme.typography.headlineSmall,
            color = Pine,
        )

        Spacer(Modifier.height(20.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(CreamDeep),
        )
        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("建议就诊科室", style = MaterialTheme.typography.labelSmall, color = Muted, letterSpacing = 1.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    result.departmentName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Ink,
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (confident) Pine else BrandAmber)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
            ) {
                Text(
                    if (confident) "建议挂此科" else "仅供参考",
                    style = MaterialTheme.typography.labelSmall,
                    color = Paper,
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("置信度", style = MaterialTheme.typography.labelMedium, color = Muted, letterSpacing = 1.sp)
            Spacer(Modifier.weight(1f))
            Text(
                "$percent%",
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(CreamDeep),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(result.confidence.coerceIn(0.0, 1.0).toFloat())
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(accent),
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            if (confident) {
                "来源：${sourceLabel(result.source)}"
            } else {
                "来源：${sourceLabel(result.source)} · 症状描述还不够明确，建议面诊复核"
            },
            style = MaterialTheme.typography.labelSmall,
            color = if (confident) Muted else BrandAmber,
        )

        if (body.isNotEmpty()) {
            Spacer(Modifier.height(28.dp))
            HisGroupTitle("为什么这么判断")
            Spacer(Modifier.height(10.dp))
            body.forEach { paragraph ->
                Text(
                    adviceStyled(paragraph),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ink,
                )
                Spacer(Modifier.height(10.dp))
            }
        }

        if (alternatives.isNotEmpty()) {
            Spacer(Modifier.height(18.dp))
            HisGroupTitle("其他可能科室")
            Spacer(Modifier.height(4.dp))
            alternatives.forEachIndexed { index, (name, score) ->
                if (index > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(CreamDeep),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(name, style = MaterialTheme.typography.bodyMedium, color = Ink)
                    Text(
                        "${(score * 100).roundToInt()}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Muted,
                    )
                }
            }
        }

        if (risk != null) {
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CreamDeep)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Text(
                    "注意",
                    style = MaterialTheme.typography.labelSmall,
                    color = Paper,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(BrandAmber)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    risk.removePrefix("风险提示："),
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandAmber,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(30.dp))
        HisGroupTitle("接下来可以做什么")
        Spacer(Modifier.height(12.dp))
        HisPrimaryButton(
            text = "去挂「${result.departmentName}」的号",
            onClick = onRegister,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        HisGhostButton(
            text = "重新描述症状",
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(14.dp))
        Text(
            "结果仅供参考，不替代医生面诊；出现胸痛、呼吸困难、意识障碍、大出血等情况请立即拨打 120。",
            style = MaterialTheme.typography.labelSmall,
            color = Muted,
            modifier = Modifier.padding(end = 78.dp),
        )
        Spacer(Modifier.height(96.dp))
    }
}

private fun sourceLabel(source: String): String = when (source) {
    "local_model", "bert" -> "本地医疗分诊模型"
    "deepseek" -> "大模型辅助"
    "rule" -> "本地规则"
    "demo" -> "演示数据"
    else -> source
}

/** 后端建议文本带 [Primary]/[Secondary]/[Tertiary]/[Risk] 结构标记，展示前去掉标记并按行分段。 */
private fun cleanAdvice(raw: String): List<String> {
    var text = raw
    listOf("[Primary]", "[Secondary]", "[Tertiary]", "[Risk]").forEach { marker ->
        text = text.replace(marker, "\n")
    }
    return text.lines().map { it.trim() }.filter { it.isNotEmpty() }
}

/** 「建议：…」这类行把冒号前的标签加粗，便于扫读。 */
private fun adviceStyled(paragraph: String): AnnotatedString {
    val index = paragraph.indexOf('：').takeIf { it in 1..8 } ?: return AnnotatedString(paragraph)
    return buildAnnotatedString {
        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = Pine)) {
            append(paragraph.substring(0, index + 1))
        }
        append(paragraph.substring(index + 1))
    }
}
