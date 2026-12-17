package com.rongchengyishu.his.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.ui.theme.CreamDeep
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.LineColor
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Pine

/**
 * 极简下划线输入框：不画边框，只在底部留一条细线。
 * 未输入且未聚焦时，标签居中充当占位；聚焦或有内容时标签缩小上移，
 * 线条同时由 1dp 浅线变为 2dp 松绿（出错时变红）。
 */
@Composable
fun HisUnderlineField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    trailing: (@Composable () -> Unit)? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    showLine: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val floated = focused || value.isNotEmpty()
    val progress by animateFloatAsState(
        targetValue = if (floated) 1f else 0f,
        animationSpec = tween(durationMillis = 170),
        label = "float",
    )

    val errorColor = MaterialTheme.colorScheme.error
    val lineColor = when {
        isError -> errorColor
        focused -> Pine
        else -> LineColor
    }
    val labelColor = when {
        isError -> errorColor
        focused -> Pine
        else -> Muted
    }
    val lineWidth = if (focused || isError) 2.dp else 1.dp

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (showLine) {
                        Modifier.drawBehind {
                            val stroke = lineWidth.toPx()
                            drawLine(
                                color = lineColor,
                                start = Offset(0f, size.height - stroke / 2),
                                end = Offset(size.width, size.height - stroke / 2),
                                strokeWidth = stroke,
                            )
                        }
                    } else {
                        Modifier
                    },
                ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(54.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink),
                    cursorBrush = SolidColor(if (isError) errorColor else Pine),
                    visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
                    interactionSource = interaction,
                    decorationBox = { inner ->
                        Box(modifier = Modifier.fillMaxWidth().height(54.dp)) {
                            Text(
                                text = label,
                                color = labelColor,
                                fontSize = (16f - 4f * progress).sp,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .offset(y = (16f * (1f - progress)).dp),
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp, end = 4.dp),
                            ) {
                                inner()
                            }
                        }
                    },
                )
                trailing?.let {
                    Box(modifier = Modifier.padding(start = 8.dp, bottom = 10.dp)) { it() }
                }
            }
        }
        if (supportingText != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = supportingText,
                style = MaterialTheme.typography.labelSmall,
                color = if (isError) errorColor else Muted,
            )
        }
    }
}

/**
 * 多行版下划线输入框。视觉参数与 [HisUnderlineField] 完全一致：
 * 标签同样是 16sp → 12sp、上移 16dp，正文起始高度也对齐到单行框的第一行，
 * 所以症状描述框和姓名 / 年龄看起来是同一条基线上的同一族控件。
 */
@Composable
fun HisUnderlineTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    minLines: Int = 1,
    maxLines: Int = 5,
    isError: Boolean = false,
    supportingText: String? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val floated = focused || value.isNotEmpty()
    val progress by animateFloatAsState(
        targetValue = if (floated) 1f else 0f,
        animationSpec = tween(durationMillis = 170),
        label = "floatArea",
    )
    // 行高跟随实际内容：文字写了几行就占几行，底线始终贴着最后一行，
    // 不会因为预留多行空白而在文字和线之间留一大段空隙。
    var measuredLines by remember { mutableIntStateOf(1) }
    val focusRequester = remember { FocusRequester() }

    val errorColor = MaterialTheme.colorScheme.error
    val lineColor = when {
        isError -> errorColor
        focused -> Pine
        else -> LineColor
    }
    val labelColor = when {
        isError -> errorColor
        focused -> Pine
        else -> Muted
    }
    val lineWidth = if (focused || isError) 2.dp else 1.dp

    // 与单行框对齐的三个常量：正文从 22dp 开始（单行框 54dp - 底 8dp - 行高 24dp）
    val textTop = 22.dp
    val lineHeight = 24.dp
    val bottomGap = 8.dp
    val shownLines = measuredLines.coerceIn(minLines, maxLines)
    val targetHeight = textTop + lineHeight * shownLines + bottomGap
    val fieldHeight by animateDpAsState(
        targetValue = targetHeight,
        animationSpec = tween(durationMillis = 160),
        label = "areaHeight",
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = fieldHeight)
                .drawBehind {
                    val stroke = lineWidth.toPx()
                    drawLine(
                        color = lineColor,
                        start = Offset(0f, size.height - stroke / 2),
                        end = Offset(size.width, size.height - stroke / 2),
                        strokeWidth = stroke,
                    )
                }
                .padding(bottom = bottomGap)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { focusRequester.requestFocus() },
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                singleLine = false,
                minLines = 1,
                maxLines = maxLines,
                onTextLayout = { result ->
                    val lines = result.lineCount.coerceAtLeast(1)
                    if (lines != measuredLines) measuredLines = lines
                },
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink),
                cursorBrush = SolidColor(if (isError) errorColor else Pine),
                interactionSource = interaction,
                decorationBox = { inner ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = fieldHeight - bottomGap),
                    ) {
                        Text(
                            text = label,
                            color = labelColor,
                            fontSize = (16f - 4f * progress).sp,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .offset(y = (16f * (1f - progress)).dp),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = textTop),
                        ) {
                            // 标签上浮后才显示示例，避免两层文字叠在一起
                            if (value.isEmpty() && floated && placeholder != null) {
                                Text(
                                    text = placeholder,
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
        if (supportingText != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = supportingText,
                style = MaterialTheme.typography.labelSmall,
                color = if (isError) errorColor else Muted,
            )
        }
    }
}

/** 与下划线输入框同款的分组标题：墨绿小圆点 + 细字标题。 */
@Composable
fun HisGroupTitle(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .background(Pine, CircleShape),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = Muted,
            letterSpacing = 1.sp,
        )
    }
}

/** 段与段之间的细分隔线（米色实线，比字段下划线更轻）。 */
@Composable
fun HisHairline(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(CreamDeep),
    )
}

/** 行内小链接，用于「获取验证码」「显示 / 隐藏」。 */
@Composable
fun HisTextLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Pine,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.5.sp,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 4.dp, vertical = 6.dp),
    )
}
