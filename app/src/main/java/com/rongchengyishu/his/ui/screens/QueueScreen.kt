package com.rongchengyishu.his.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.data.model.QueueNode
import com.rongchengyishu.his.data.model.QueueTicket
import com.rongchengyishu.his.ui.AppUiState
import com.rongchengyishu.his.ui.theme.BrandRed
import com.rongchengyishu.his.ui.theme.Cream
import com.rongchengyishu.his.ui.theme.CreamDeep
import com.rongchengyishu.his.ui.theme.CreamOnPine
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.LineColor
import com.rongchengyishu.his.ui.theme.LineSoft
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine
import com.rongchengyishu.his.ui.theme.PineDeep
import com.rongchengyishu.his.ui.theme.PineSoft

/** 设计稿 --muted-2：比 Muted 更浅的辅助说明色。 */
private val Muted2 = Color(0xFF8A968E)

/**
 * 候诊叫号（设计稿 08-候诊叫号的内容卡片）：
 * 深松绿叫号卡 → 排队进度 → 就诊信息（取号凭证占位码）→ 候诊须知。
 * 标题栏、底部按钮与分诊台入口由外层导航框架负责，这里只画内容。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueScreen(ui: AppUiState, onRefresh: () -> Unit = {}) {
    val queue = ui.queue
    // 进入页面就拉一次：否则启动时的旧状态（或首次查询为空）会一直停在「暂无候诊号」，
    // 必须手动下拉才有数据。
    LaunchedEffect(Unit) { onRefresh() }
    PullToRefreshBox(
        isRefreshing = ui.queueRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Cream)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (queue == null || !queue.active || queue.demo) {
            PaperCard {
                Text(
                    "暂无进行中的候诊号",
                    fontFamily = FontFamily.Serif,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Pine,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "当前没有候诊中或已叫号的预约；已就诊、已过号或已取消的记录不会在这里展示。",
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = Muted,
                )
            }
            return@Column
        }
        CallHeroCard(queue)
        ProgressCard(queue)
        VisitInfoCard(queue)
        NoticeCard()
        Spacer(Modifier.height(4.dp))
    }
    }
}

/* ---------------- 1. 深松绿叫号卡 ---------------- */

@Composable
private fun CallHeroCard(q: QueueTicket) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF0C4232), Pine, PineDeep)))
            .border(1.dp, Mint.copy(alpha = 0.18f), shape),
    ) {
        // 右上角柔光装饰（对应设计稿 .card.pine::after）
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 40.dp, y = (-50).dp)
                .size(150.dp)
                .clip(RoundedCornerShape(75.dp))
                .background(Brush.radialGradient(listOf(Mint.copy(alpha = 0.20f), Color.Transparent))),
        )
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "当前叫号",
                        fontSize = 10.sp,
                        letterSpacing = 2.sp,
                        color = CreamOnPine.copy(alpha = 0.62f),
                    )
                    Spacer(Modifier.height(3.dp))
                    val called = q.currentCalled
                    if (called != null) {
                        Text(
                            text = called,
                            fontFamily = FontFamily.Serif,
                            fontSize = 36.sp,
                            lineHeight = 38.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.4.sp,
                            color = Mint,
                        )
                    } else {
                        Text(
                            text = "待叫号",
                            fontFamily = FontFamily.Serif,
                            fontSize = 30.sp,
                            lineHeight = 38.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.4.sp,
                            color = Mint,
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "我的号码 ${q.number}",
                        fontFamily = FontFamily.Serif,
                        fontSize = 17.sp,
                        letterSpacing = 0.4.sp,
                        color = CreamOnPine,
                    )
                    Spacer(Modifier.height(3.dp))
                    Row {
                        Text("前面还有 ", fontSize = 10.5.sp, color = CreamOnPine.copy(alpha = 0.6f))
                        Text(
                            "${q.ahead} 位",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Mint,
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(CreamOnPine.copy(alpha = 0.14f)))
            Spacer(Modifier.height(13.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(
                        "预计进入诊室",
                        fontSize = 9.5.sp,
                        letterSpacing = 1.sp,
                        color = CreamOnPine.copy(alpha = 0.55f),
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            q.estimatedAt,
                            fontFamily = FontFamily.Serif,
                            fontSize = 22.sp,
                            lineHeight = 26.sp,
                            letterSpacing = 0.4.sp,
                            color = CreamOnPine,
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            "约 ${q.estimateMinutes} 分钟",
                            fontSize = 10.5.sp,
                            color = CreamOnPine.copy(alpha = 0.6f),
                            modifier = Modifier.padding(bottom = 3.dp),
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    val doctor = listOf(q.doctorName, q.doctorTitle)
                        .filter { it.isNotBlank() }
                        .joinToString(" ")
                    Text(
                        listOf(q.departmentName, doctor).filter { it.isNotBlank() }.joinToString(" · "),
                        fontSize = 11.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = CreamOnPine,
                    )
                    val place = listOf(q.room, formatPeriod(q.period))
                        .filter { it.isNotBlank() }
                        .joinToString(" · ")
                    if (place.isNotBlank()) {
                        Text(
                            place,
                            fontSize = 11.sp,
                            lineHeight = 18.sp,
                            color = CreamOnPine.copy(alpha = 0.72f),
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Mint.copy(alpha = 0.16f))
                    .padding(horizontal = 9.dp, vertical = 4.dp),
            ) {
                Text(
                    "请保持手机畅通，过号需到分诊台重新排队",
                    fontSize = 10.sp,
                    letterSpacing = 0.2.sp,
                    color = Mint,
                )
            }
        }
    }
}

/** 09:30-10:00 → 09:30 — 10:00（设计稿用长破折号分隔起止）。 */
private fun formatPeriod(period: String): String =
    period.takeIf { it.contains("-") }?.replace("-", " — ") ?: period

/* ---------------- 2. 排队进度 ---------------- */

@Composable
private fun ProgressCard(q: QueueTicket) {
    val nodes = q.nodes.ifEmpty {
        listOf(
            QueueNode(
                label = q.number,
                status = if (q.currentCalled == q.number) "CALLED" else "WAITING",
                caption = if (q.ahead > 0) "还有 ${q.ahead} 位" else q.status,
                mine = true,
            ),
        )
    }
    PaperCard {
        CardHeader(title = "排队进度", trailing = "距离叫号约 ${q.estimateMinutes} 分钟")
        Spacer(Modifier.height(10.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(modifier = Modifier.fillMaxWidth().height(20.dp)) {
                val cell = size.width / nodes.size.coerceAtLeast(1)
                val y = size.height / 2f
                drawLine(
                    color = Pine.copy(alpha = 0.16f),
                    start = Offset(cell / 2f, y),
                    end = Offset(size.width - cell / 2f, y),
                    strokeWidth = 2.dp.toPx(),
                )
                val hotIndex = nodes.indexOfFirst { it.status == "CALLED" }
                if (hotIndex > 0) {
                    drawLine(
                        color = Pine.copy(alpha = 0.32f),
                        start = Offset(cell / 2f, y),
                        end = Offset(cell / 2f + cell * hotIndex, y),
                        strokeWidth = 2.dp.toPx(),
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                nodes.forEach { node ->
                    QueueNodeItem(node = node, showLeftLine = false, modifier = Modifier.weight(1f))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "叫号信息与大屏、短信同步；听到姓名请在 5 分钟内到诊室门口。",
            fontSize = 10.5.sp,
            lineHeight = 16.sp,
            color = Muted2,
        )
    }
}

@Composable
private fun QueueNodeItem(node: QueueNode, showLeftLine: Boolean, modifier: Modifier = Modifier) {
    val isHot = node.status == "CALLED"
    val isPass = node.status == "PASSED"
    val isMine = node.mine
    val labelColor = when {
        isHot -> BrandRed
        isMine -> Pine
        else -> Muted
    }
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.fillMaxWidth().height(20.dp)) {
            if (showLeftLine) {
                val lineColor = when {
                    isHot -> listOf(Pine.copy(alpha = 0.32f), BrandRed.copy(alpha = 0.45f))
                    isPass -> listOf(Pine.copy(alpha = 0.32f), Pine.copy(alpha = 0.32f))
                    else -> listOf(Pine.copy(alpha = 0.12f), Pine.copy(alpha = 0.12f))
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxWidth(1f)
                        .height(2.dp)
                        .background(Brush.horizontalGradient(lineColor)),
                )
            }
            when {
                isHot -> {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(20.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(BrandRed.copy(alpha = 0.14f)),
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(BrandRed),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(Modifier.size(4.dp).clip(RoundedCornerShape(2.dp)).background(Color.White))
                    }
                }
                isMine -> {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(14.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Mint)
                            .border(1.5.dp, PineSoft, RoundedCornerShape(7.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "我",
                            fontSize = 7.sp,
                            lineHeight = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Pine,
                        )
                    }
                }
                isPass -> {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(PineSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "✓",
                            fontSize = 7.sp,
                            lineHeight = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Mint,
                        )
                    }
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(CreamDeep)
                            .border(2.dp, Pine.copy(alpha = 0.18f), RoundedCornerShape(6.dp)),
                    )
                }
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            node.label,
            fontSize = 10.5.sp,
            fontWeight = if (isMine) FontWeight.SemiBold else FontWeight.Medium,
            color = labelColor,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(node.caption, fontSize = 9.5.sp, color = Muted2, maxLines = 1)
    }
}

/* ---------------- 3. 就诊信息（取号凭证占位码） ---------------- */

@Composable
private fun VisitInfoCard(q: QueueTicket) {
    PaperCard {
        CardHeader(title = "就诊信息", trailing = "到院报到凭证")
        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                KvRow("科 室", q.departmentName)
                DashedDivider()
                KvRow("医 生", listOf(q.doctorName, q.doctorTitle).filter { it.isNotBlank() }.joinToString(" · "))
                DashedDivider()
                KvRow("诊 室", q.room.ifBlank { "—" })
                DashedDivider()
                KvRow("就诊人", listOf(q.patientName, q.cardNumber).filter { it.isNotBlank() }.joinToString(" · "))
            }
            Spacer(Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(Color.White)
                        .border(1.dp, LineColor, RoundedCornerShape(9.dp))
                        .padding(6.dp),
                ) {
                    QrPlaceholder(Modifier.fillMaxSize())
                }
                Spacer(Modifier.height(5.dp))
                Text("取号凭证", fontSize = 8.5.sp, lineHeight = 12.sp, color = Muted2)
                Text("报到时出示", fontSize = 8.5.sp, lineHeight = 12.sp, color = Muted2)
            }
        }
    }
}

@Composable
private fun KvRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(label, fontSize = 11.5.sp, lineHeight = 17.sp, color = Muted2, modifier = Modifier.width(42.dp))
        Text(
            value,
            fontSize = 12.5.sp,
            lineHeight = 17.sp,
            fontWeight = FontWeight.Medium,
            color = Ink,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun DashedDivider() {
    Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
        drawLine(
            color = LineColor.copy(alpha = 0.55f),
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f),
        )
    }
}

/** 取号二维码占位图案：画成二维码外观（三个定位角 + 确定性点阵），不是真实可扫二维码。 */
@Composable
private fun QrPlaceholder(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val n = 21
        val cell = size.minDimension / n
        val offsetX = (size.width - cell * n) / 2f
        val offsetY = (size.height - cell * n) / 2f

        fun finderAt(x: Int, y: Int, ox: Int, oy: Int): Boolean? {
            if (x < ox || x >= ox + 7 || y < oy || y >= oy + 7) return null
            val dx = x - ox
            val dy = y - oy
            val ring = dx == 0 || dx == 6 || dy == 0 || dy == 6
            val core = dx in 2..4 && dy in 2..4
            return ring || core
        }

        fun inQuietZone(x: Int, y: Int): Boolean =
            (x < 8 && y < 8) || (x >= n - 8 && y < 8) || (x < 8 && y >= n - 8)

        for (y in 0 until n) {
            for (x in 0 until n) {
                val filled: Boolean = finderAt(x, y, 0, 0)
                    ?: finderAt(x, y, n - 7, 0)
                    ?: finderAt(x, y, 0, n - 7)
                    ?: (!inQuietZone(x, y) && ((x * 7 + y * 13 + x * y * 3) % 11) < 5)
                if (filled) {
                    drawRect(
                        color = Ink,
                        topLeft = Offset(offsetX + x * cell, offsetY + y * cell),
                        size = Size(cell, cell),
                    )
                }
            }
        }
    }
}

/* ---------------- 4. 候诊须知 ---------------- */

@Composable
private fun NoticeCard() {
    PaperCard {
        CardHeader(title = "候诊须知", trailing = "请留意")
        Spacer(Modifier.height(4.dp))
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            NoticeItem("听到姓名请在 5 分钟内到诊室门口，逾时视为过号。")
            NoticeItem("过号后需到分诊台重新排队，重新排队不保留原号序。", warn = true)
            NoticeItem("当前候诊人数较多，预计等待时间可能延后 5—10 分钟。")
        }
    }
}

@Composable
private fun NoticeItem(text: String, warn: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .padding(top = 7.dp)
                .size(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(if (warn) BrandRed else Pine.copy(alpha = 0.22f)),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            fontSize = 11.5.sp,
            lineHeight = 18.sp,
            color = if (warn) BrandRed else Muted,
        )
    }
}

/* ---------------- 通用小部件 ---------------- */

@Composable
private fun PaperCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Paper)
            .border(1.dp, LineSoft, RoundedCornerShape(16.dp))
            .padding(15.dp),
        content = content,
    )
}

@Composable
private fun CardHeader(title: String, trailing: String? = null) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(12.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(12.dp).clip(RoundedCornerShape(6.dp)).background(Mint.copy(alpha = 0.24f)))
            Box(Modifier.size(6.dp).clip(RoundedCornerShape(3.dp)).background(Mint))
        }
        Spacer(Modifier.width(8.dp))
        Text(
            title,
            fontFamily = FontFamily.Serif,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp,
            color = Pine,
        )
        if (trailing != null) {
            Spacer(Modifier.weight(1f))
            Text(trailing, fontSize = 10.5.sp, color = Muted2, maxLines = 1)
        }
    }
}