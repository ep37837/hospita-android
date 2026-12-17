package com.rongchengyishu.his.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.R
import com.rongchengyishu.his.data.demo.XiaorongBrain
import com.rongchengyishu.his.ui.theme.CreamDeep
import com.rongchengyishu.his.ui.theme.Ink
import com.rongchengyishu.his.ui.theme.LineColor
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.MintSoft
import com.rongchengyishu.his.ui.theme.Muted
import com.rongchengyishu.his.ui.theme.Paper
import com.rongchengyishu.his.ui.theme.Pine
import com.rongchengyishu.his.ui.theme.PineDeep
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** 一条聊天消息。 */
private data class ChatMessage(
    val id: Int,
    val user: Boolean,
    val reply: XiaorongBrain.Reply,
)

private fun pageLabel(route: String?): String = when (route) {
    "home" -> "首页"
    "appointments" -> "我的预约"
    "medication" -> "用药打卡"
    "profile" -> "我的"
    "register" -> "挂号预约"
    "queue" -> "候诊查询"
    "consult", "consult/{threadId}" -> "在线咨询"
    "triage" -> "智能分诊"
    "notifications" -> "消息中心"
    "signup" -> "注册"
    "login" -> "登录"
    else -> "蓉城医家"
}

/**
 * 小蓉悬浮助手：可拖动的数字人入口 + 聊天面板。
 *
 * 只做界面与离线应答，不发起网络请求；面板里的页面卡片通过 onNavigate 跳到对应页面。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun XiaorongAssistant(
    visible: Boolean,
    currentRoute: String?,
    ctx: XiaorongBrain.Context,
    onNavigate: (String) -> Unit,
) {
    if (!visible) return

    val page = pageLabel(currentRoute)
    var open by remember { mutableStateOf(false) }
    // 首页分诊气泡被叉掉后本次停留首页不再显示；离开首页后重置，下次进入首页重新弹出。
    var triageHintClosed by remember { mutableStateOf(false) }
    LaunchedEffect(currentRoute, triageHintClosed) {
        if (currentRoute != "home") {
            triageHintClosed = false
        } else if (!triageHintClosed) {
            // 首页分诊气泡弹出 5 秒后自动消失
            delay(5_000)
            triageHintClosed = true
        }
    }
    var messages by remember {
        mutableStateOf(listOf(ChatMessage(0, false, XiaorongBrain.opening(ctx, page))))
    }
    var nextId by remember { mutableIntStateOf(1) }
    var input by remember { mutableStateOf("") }
    var typing by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    fun send(text: String) {
        val value = text.trim()
        if (value.isEmpty() || typing) return
        messages = messages + ChatMessage(nextId++, true, XiaorongBrain.Reply(value))
        pending = value
        typing = true
        input = ""
    }

    LaunchedEffect(typing) {
        if (typing) {
            delay(650)
            messages = messages + ChatMessage(nextId++, false, XiaorongBrain.reply(pending, ctx))
            typing = false
        }
    }

    // 打开面板时，如果还停留在开场白，按当前页面刷新一次
    LaunchedEffect(open, page, ctx.patientName) {
        if (open && messages.size == 1 && !typing) {
            messages = listOf(ChatMessage(0, false, XiaorongBrain.opening(ctx, page)))
        }
    }
    LaunchedEffect(messages.size, typing) {
        val count = messages.size + if (typing) 1 else 0
        if (count > 0) listState.animateScrollToItem(count - 1)
    }

    val density = LocalDensity.current
    // 悬浮入口可在屏幕内拖动；NaN 表示还没被拖动过，用默认右下角位置
    var hoverX by remember { mutableFloatStateOf(Float.NaN) }
    var hoverY by remember { mutableFloatStateOf(Float.NaN) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().imePadding()) {
        val itemW = with(density) { 64.dp.toPx() }
        val itemH = with(density) { 88.dp.toPx() }
        val containerW = constraints.maxWidth.toFloat()
        val containerH = constraints.maxHeight.toFloat()
        val topBound = WindowInsets.systemBars.getTop(density).toFloat()
        val maxX = (containerW - itemW).coerceAtLeast(0f)
        val maxY = (containerH - itemH).coerceAtLeast(topBound)
        val homeX = (containerW - with(density) { 18.dp.toPx() } - itemW).coerceIn(0f, maxX)
        val homeY = (containerH - with(density) { 96.dp.toPx() } - itemH).coerceIn(topBound, maxY)
        val posX = if (hoverX.isNaN()) homeX else hoverX.coerceIn(0f, maxX)
        val posY = if (hoverY.isNaN()) homeY else hoverY.coerceIn(topBound, maxY)

        // 数字人入口
        AnimatedVisibility(
            visible = !open,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset { IntOffset(posX.roundToInt(), posY.roundToInt()) },
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .pointerInput(containerW, containerH, topBound) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            val baseX = if (hoverX.isNaN()) homeX else hoverX
                            val baseY = if (hoverY.isNaN()) homeY else hoverY
                            hoverX = (baseX + drag.x).coerceIn(0f, maxX)
                            hoverY = (baseY + drag.y).coerceIn(topBound, maxY)
                        }
                    }
                    .clickable { open = true },
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .shadow(14.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Paper)
                        .border(2.dp, Mint, CircleShape),
                ) {
                    Image(
                        painter = painterResource(R.drawable.nurse_mascot),
                        contentDescription = "打开小蓉助手",
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize().padding(2.dp).clip(CircleShape).background(MintSoft),
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(3.dp)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(Pine)
                            .border(2.dp, Paper, CircleShape),
                    )
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    "小蓉",
                    fontSize = 10.sp,
                    color = Pine,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Paper.copy(alpha = 0.94f))
                        .padding(horizontal = 9.dp, vertical = 2.dp),
                )
            }
        }

        // 首页智能分诊气泡提示：每次进入首页、聊天面板未打开时在小蓉旁弹出，点击直达智能分诊页
        val showTriageHint = !open && currentRoute == "home" && !triageHintClosed
        AnimatedVisibility(
            visible = showTriageHint,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset {
                    val bubbleW = with(density) { 178.dp.toPx() }
                    val gap = with(density) { 8.dp.toPx() }
                    val preferLeft = posX - bubbleW - gap
                    val x = if (preferLeft >= gap) {
                        preferLeft
                    } else {
                        (posX + itemW + gap).coerceAtMost((containerW - bubbleW - gap).coerceAtLeast(gap))
                    }
                    val y = (posY - with(density) { 22.dp.toPx() })
                        .coerceAtLeast(topBound)
                        .coerceAtMost((containerH - with(density) { 96.dp.toPx() }).coerceAtLeast(topBound))
                    IntOffset(x.roundToInt(), y.roundToInt())
                },
        ) {
            Column(
                modifier = Modifier
                    .width(178.dp)
                    .shadow(8.dp, RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
                    .background(Paper)
                    .border(1.dp, Mint, RoundedCornerShape(18.dp))
                    .clickable { onNavigate("triage") }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "小蓉提示 · 智能分诊",
                        fontSize = 10.sp,
                        color = Pine,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "关闭提示",
                        tint = Muted,
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .clickable { triageHintClosed = true },
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    "哪里不舒服？点这里，我帮你推荐科室",
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    color = Ink,
                    fontWeight = FontWeight.Medium,
                )
            }
        }

        // 聊天面板
        AnimatedVisibility(
            visible = open,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(Modifier.fillMaxSize()) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.32f))
                        .clickable { open = false },
                )
                AnimatedVisibility(
                    visible = open,
                    enter = slideInVertically(initialOffsetY = { it }),
                    exit = slideOutVertically(targetOffsetY = { it }),
                    modifier = Modifier.align(Alignment.BottomCenter),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.86f)
                            .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                            .background(Paper),
                    ) {
                        ChatHeader(
                            page = page,
                            onNewChat = {
                                messages = listOf(ChatMessage(0, false, XiaorongBrain.opening(ctx, page)))
                                nextId = 1
                                typing = false
                                input = ""
                            },
                            onClose = { open = false },
                        )
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .background(Color(0xFFF6F8F5)),
                        ) {
                            LazyColumn(
                                state = listState,
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                    start = 14.dp, end = 14.dp, top = 14.dp, bottom = 14.dp,
                                ),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                itemsIndexed(messages, key = { _, m -> m.id }) { _, message ->
                                    ChatBubble(
                                        message = message,
                                        onChip = { send(it) },
                                        onNavigate = { route ->
                                            open = false
                                            onNavigate(route)
                                        },
                                    )
                                }
                                if (typing) {
                                    item(key = -1) { TypingRow() }
                                }
                            }
                        }
                        Composer(
                            value = input,
                            onValueChange = { input = it },
                            enabled = !typing,
                            onSend = { send(input) },
                        )
                        Text(
                            "内容由 AI 生成，仅供参考，请以医生诊断为准",
                            fontSize = 10.sp,
                            color = Muted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp, top = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatHeader(page: String, onNewChat: () -> Unit, onClose: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(Paper)
            .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 10.dp),
    ) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(MintSoft)) {
            Image(
                painter = painterResource(R.drawable.nurse_mascot),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("小蓉", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                Spacer(Modifier.width(6.dp))
                Text(
                    "AI 护理",
                    fontSize = 9.sp,
                    color = Pine,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MintSoft)
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                )
            }
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFF2FA36B)))
                Spacer(Modifier.width(5.dp))
                Text("正在结合「$page」回答", fontSize = 10.5.sp, color = Muted)
            }
        }
        IconButton(onClick = onNewChat) {
            Icon(Icons.Filled.Refresh, contentDescription = "新对话", tint = Muted, modifier = Modifier.size(19.dp))
        }
        IconButton(onClick = onClose) {
            Icon(Icons.Filled.Close, contentDescription = "收起", tint = Muted, modifier = Modifier.size(20.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChatBubble(
    message: ChatMessage,
    onChip: (String) -> Unit,
    onNavigate: (String) -> Unit,
) {
    val reply = message.reply
    if (message.user) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Text(
                reply.text,
                color = Paper,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                modifier = Modifier
                    .widthIn(max = 290.dp)
                    .clip(RoundedCornerShape(15.dp, 15.dp, 4.dp, 15.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF105742), PineDeep)))
                    .padding(horizontal = 13.dp, vertical = 9.dp),
            )
        }
    } else {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Box(Modifier.size(26.dp).clip(CircleShape).background(MintSoft)) {
                Image(
                    painter = painterResource(R.drawable.nurse_mascot),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    reply.text,
                    color = Ink,
                    fontSize = 12.6.sp,
                    lineHeight = 21.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp, 15.dp, 15.dp, 15.dp))
                        .background(Color.White)
                        .border(1.dp, LineColor, RoundedCornerShape(4.dp, 15.dp, 15.dp, 15.dp))
                        .padding(horizontal = 13.dp, vertical = 10.dp),
                )
                if (reply.chips.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        reply.chips.forEach { chip ->
                            Text(
                                chip,
                                fontSize = 11.sp,
                                color = Pine,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Paper)
                                    .border(1.dp, LineColor, RoundedCornerShape(50))
                                    .clickable { onChip(chip) }
                                    .padding(horizontal = 11.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
                if (reply.card != null) {
                    Spacer(Modifier.height(8.dp))
                    PageCard(reply.card, onClick = { onNavigate(reply.card.route) })
                }
            }
        }
    }
}

@Composable
private fun PageCard(card: XiaorongBrain.Card, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Paper)
            .border(1.dp, LineColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
    ) {
        Box(
            Modifier.size(32.dp).clip(RoundedCornerShape(9.dp)).background(MintSoft),
            contentAlignment = Alignment.Center,
        ) {
            Text(card.label.take(2), fontSize = 9.sp, color = Pine)
        }
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(card.title, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Spacer(Modifier.height(1.dp))
            Text(card.subtitle, fontSize = 10.sp, color = Muted)
        }
        Text("›", fontSize = 18.sp, color = Pine)
    }
}

@Composable
private fun TypingRow() {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(26.dp).clip(CircleShape).background(MintSoft)) {
            Image(
                painter = painterResource(R.drawable.nurse_mascot),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            "小蓉正在输入…",
            fontSize = 11.5.sp,
            color = Muted,
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp, 13.dp, 13.dp, 13.dp))
                .background(Color.White)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun Composer(
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    onSend: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(Paper)
            .padding(start = 12.dp, end = 10.dp, top = 8.dp, bottom = 6.dp),
    ) {
        Icon(
            Icons.Filled.Add,
            contentDescription = null,
            tint = Muted,
            modifier = Modifier.size(22.dp).padding(end = 2.dp),
        )
        Spacer(Modifier.width(4.dp))
        Box(
            Modifier
                .weight(1f)
                .height(46.dp)
                .clip(RoundedCornerShape(17.dp))
                .background(Color.White)
                .border(1.dp, LineColor, RoundedCornerShape(17.dp))
                .padding(horizontal = 13.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty()) {
                Text("就诊当天需要空腹吗？", fontSize = 12.5.sp, color = Muted)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Ink, fontSize = 13.sp),
                cursorBrush = SolidColor(Pine),
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.width(8.dp))
        FilledIconButton(
            onClick = onSend,
            enabled = enabled && value.isNotBlank(),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = Pine,
                contentColor = Paper,
                disabledContainerColor = CreamDeep,
                disabledContentColor = Muted,
            ),
            modifier = Modifier.size(44.dp),
        ) {
            Icon(Icons.Filled.Send, contentDescription = "发送", modifier = Modifier.size(19.dp))
        }
    }
}