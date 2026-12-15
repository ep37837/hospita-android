package com.rongchengyishu.his.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Pine

/**
 * 登录 / 注册页底部的协议勾选行：
 * 左侧方形勾选框，右侧整段文字「已阅读并同意《服务协议》与《隐私政策》，实名信息仅用于院内建档。」，
 * 书名号内两段是带下划线的深绿链接。整段是一段连续文本，窄屏换行不会把标点挤到行首。
 */
@Composable
fun HisAgreementRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onOpenTerms: () -> Unit,
    onOpenPrivacy: () -> Unit,
    modifier: Modifier = Modifier,
    suffix: String = "，实名信息仅用于院内建档。",
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(if (checked) Pine else Color.Transparent)
                .border(
                    width = 1.2.dp,
                    color = if (checked) Pine else Muted.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(5.dp),
                )
                .clickable { onCheckedChange(!checked) },
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Canvas(modifier = Modifier.size(10.dp)) {
                    val w = size.width
                    val h = size.height
                    val stroke = 1.6.dp.toPx()
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.05f, h * 0.52f),
                        end = Offset(w * 0.38f, h * 0.86f),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.38f, h * 0.86f),
                        end = Offset(w * 0.95f, h * 0.14f),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
        Spacer(Modifier.width(8.dp))

        val linkStyles = TextLinkStyles(
            style = SpanStyle(
                color = Pine,
                fontWeight = FontWeight.Medium,
                textDecoration = TextDecoration.Underline,
            ),
        )
        val annotated = buildAnnotatedString {
            append("已阅读并同意")
            withLink(
                LinkAnnotation.Clickable(
                    tag = "terms",
                    styles = linkStyles,
                    linkInteractionListener = { onOpenTerms() },
                ),
            ) { append("《服务协议》") }
            append(" 与 ")
            withLink(
                LinkAnnotation.Clickable(
                    tag = "privacy",
                    styles = linkStyles,
                    linkInteractionListener = { onOpenPrivacy() },
                ),
            ) { append("《隐私政策》") }
            append(suffix)
        }
        Text(
            text = annotated,
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            lineHeight = 18.sp,
        )
    }
}