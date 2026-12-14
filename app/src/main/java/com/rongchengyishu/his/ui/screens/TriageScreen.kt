package com.rongchengyishu.his.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.AppViewModel
import com.rongchengyishu.his.ui.components.BodyMap
import com.rongchengyishu.his.ui.components.BodyPart
import com.rongchengyishu.his.ui.components.Eyebrow
import com.rongchengyishu.his.ui.components.HisGroupTitle
import com.rongchengyishu.his.ui.components.HisPrimaryButton
import com.rongchengyishu.his.ui.components.HisUnderlineField
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.LineColor
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine

/**
 * 智能分诊 · 填写页。只负责收集症状与就诊人信息，
 * 结果统一跳转到 [TriageResultScreen] 独立页面展示。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TriageScreen(ui: AppUiState, vm: AppViewModel, onShowResult: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(ui.session?.user?.realName ?: "") }
    var age by rememberSaveable { mutableStateOf("28") }
    var gender by rememberSaveable { mutableStateOf("男") }
    var symptom by rememberSaveable { mutableStateOf("") }
    var partName by rememberSaveable { mutableStateOf<String?>(null) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    var localError by rememberSaveable { mutableStateOf<String?>(null) }
    val bodyPart = partName?.let { runCatching { BodyPart.valueOf(it) }.getOrNull() }

    // 请求回来（ui.triage 有值）且是本次提交，才跳结果页；避免返回本页时又被弹走
    LaunchedEffect(ui.triage, submitted) {
        if (submitted && ui.triage != null) {
            submitted = false
            onShowResult()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 14.dp),
    ) {
        Eyebrow("AI TRIAGE")
        Spacer(Modifier.height(10.dp))
        Text(
            "说说你怎么不舒服",
            style = MaterialTheme.typography.headlineMedium,
            color = Pine,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "描述症状后，系统会结合本地医疗分诊模型与规则给出建议科室，结果仅供参考。",
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
        )

        Spacer(Modifier.height(26.dp))
        HisGroupTitle("不适部位（可选）")
        Spacer(Modifier.height(16.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BodyMap(
                selected = bodyPart,
                onSelect = { part -> partName = if (bodyPart == part) null else part.name },
                width = 92.dp,
                height = 253.dp,
            )
            Spacer(Modifier.height(18.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BodyPart.entries.forEach { part ->
                    val selected = bodyPart == part
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (selected) Pine else Color.Transparent)
                            .border(
                                width = 1.dp,
                                color = if (selected) Pine else LineColor,
                                shape = RoundedCornerShape(999.dp),
                            )
                            .clickable { partName = if (selected) null else part.name }
                            .padding(horizontal = 18.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            part.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) Paper else Ink,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    }
                }
            }
            if (bodyPart != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "已选 ${bodyPart.label} · 再点一次可取消",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )
            }
        }

        Spacer(Modifier.height(26.dp))
        SymptomField(
            value = symptom,
            onValueChange = { symptom = it },
            label = if (bodyPart != null) "症状描述 · ${bodyPart.label}" else "症状描述",
            placeholder = bodyPart?.let { "例如：${it.hint}" } ?: "例如：持续发烧三天，伴有咳嗽和乏力",
        )
        localError?.let { message ->
            Spacer(Modifier.height(8.dp))
            Text(
                message,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Spacer(Modifier.height(14.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("发烧咳嗽三天", "胳膊起红疹很痒", "腹痛腹泻", "头晕失眠两周").forEach { preset ->
                PresetChip(text = preset, onClick = { symptom = preset })
            }
        }

        Spacer(Modifier.height(30.dp))
        HisGroupTitle("就诊人")
        Spacer(Modifier.height(10.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            HisUnderlineField(
                value = name,
                onValueChange = { name = it },
                label = "姓名",
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(20.dp))
            HisUnderlineField(
                value = age,
                onValueChange = { age = it.filter(Char::isDigit).take(3) },
                label = "年龄",
                modifier = Modifier.width(78.dp),
            )
        }

        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("男", "女").forEach { option ->
                val selected = gender == option
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (selected) Pine else Paper)
                        .border(
                            width = 1.dp,
                            color = if (selected) Pine else LineColor,
                            shape = RoundedCornerShape(999.dp),
                        )
                        .clickable { gender = option }
                        .padding(horizontal = 22.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        option,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) Paper else Ink,
                    )
                }
            }
        }

        Spacer(Modifier.height(30.dp))
        if (ui.busy) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Pine),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = Paper,
                )
            }
        } else {
            HisPrimaryButton(
                text = "开始智能分诊",
                onClick = {
                    if (symptom.isBlank()) {
                        localError = "先用一句话描述症状，例如「腹痛两天，伴腹泻」"
                        return@HisPrimaryButton
                    }
                    localError = null
                    submitted = true
                    val text = bodyPart?.let { "${it.label}：$symptom" } ?: symptom
                    vm.runTriage(name, gender, age, text)
                },
            )
        }

        if (ui.message != null && !ui.busy) {
            Spacer(Modifier.height(12.dp))
            Text(
                ui.message ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Spacer(Modifier.height(22.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(LineColor),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "免责声明：智能分诊仅提供就医参考，急危重症（胸痛、呼吸困难、意识障碍、大出血等）请立即拨打 120。",
            style = MaterialTheme.typography.labelSmall,
            color = Muted,
            modifier = Modifier.padding(end = 78.dp),
        )

        // 给小蓉悬浮球留出空间，避免压住底部内容
        Spacer(Modifier.height(104.dp))
    }
}

/** 多行症状输入：与注册页同款，无边框、只有一条下划线，聚焦时变松绿并加粗。 */
@Composable
private fun SymptomField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val floated = focused || value.isNotEmpty()
    val progress by animateFloatAsState(
        targetValue = if (floated) 1f else 0f,
        animationSpec = tween(durationMillis = 170),
        label = "symptomFloat",
    )
    val lineColor = if (focused) Pine else LineColor
    val labelColor = if (focused) Pine else Muted
    val lineWidth = if (focused) 2.dp else 1.dp
    val textTop = (6f + 20f * progress).dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                val stroke = lineWidth.toPx()
                drawLine(
                    color = lineColor,
                    start = Offset(0f, size.height - stroke / 2),
                    end = Offset(size.width, size.height - stroke / 2),
                    strokeWidth = stroke,
                )
            }
            .padding(bottom = 10.dp),
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = false,
            minLines = 4,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink),
            cursorBrush = SolidColor(Pine),
            interactionSource = interaction,
            decorationBox = { inner ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 96.dp),
                ) {
                    Text(
                        text = label,
                        color = labelColor,
                        fontSize = (16f - 4f * progress).sp,
                        modifier = Modifier.offset(y = (5f * (1f - progress)).dp),
                    )
                    Box(modifier = Modifier.fillMaxWidth().padding(top = textTop)) {
                        // 空态时标签本身就当占位文字，只有标签上浮后才显示示例提示，避免两层文字叠在一起
                        if (value.isEmpty() && floated) {
                            Text(
                                placeholder,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Muted.copy(alpha = 0.7f),
                            )
                        }
                        inner()
                    }
                }
            },
        )
    }
}

/** 预设症状小胶囊：描边、无底色，点击填入症状框。 */
@Composable
private fun PresetChip(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .border(1.dp, LineColor, RoundedCornerShape(999.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            color = Ink,
        )
    }
}
