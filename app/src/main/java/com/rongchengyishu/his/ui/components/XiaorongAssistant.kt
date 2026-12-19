package com.rongchengyishu.his.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import kotlinx.coroutines.launch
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
 * 回复优先走本地规则（预约、排队、用药、分诊等）；规则未命中时调用 [askAi]
 * 请求后端 AI（DeepSeek），后端不可用时回落到本地兜底文案。
 * 面板里的页面卡片通过 onNavigate 跳到对应页面。
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun XiaorongAssistant(
    visible: Boolean,
    currentRoute: String?,
    ctx: XiaorongBrain.Context,
    onNavigate: (String) -> Unit,
    askAi: suspend (String) -> String? = { null },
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
            val question = pending
            val local = XiaorongBrain.replyLocal(question, ctx)
            val reply = if (local != null) {
                delay(650)
                local
            } else {
                val aiText = try {
                    askAi(question)
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    null
                }?.takeIf { it.isNotBlank() }
                if (aiText != null) {
                    XiaorongBrain.Reply(aiText, chips = listOf("我的预约", "智能分诊"))
                } else {
                    delay(650)
                    XiaorongBrain.reply(question, ctx)
                }
            }
            messages = messages + ChatMessage(nextId++, false, reply)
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
    // 悬浮入口的坐标；NaN 表示还没按容器尺寸初始化，首帧用默认贴边位置兜底
    val dragX = remember { Animatable(Float.NaN) }
    val dragY = remember { Animatable(Float.NaN) }
    var hiddenByLongPress by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    BoxWithConstraints(modifier = Modifier.fillMaxSize().imePadding()) {
        val elementW = with(density) { 46.dp.toPx() }
        val elementH = with(density) { 70.dp.toPx() }
        // 距左右边缘多少 dp 以内松手才吸附
        val edgeSnap = with(density) { 32.dp.toPx() }
        // 离开边缘多少 dp 后，探头形象完全切换成完整站立形象
        val fullFigureDistance = with(density) { 56.dp.toPx() }
        val containerW = constraints.maxWidth.toFloat()
        val containerH = constraints.maxHeight.toFloat()
        val topBound = WindowInsets.systemBars.getTop(density).toFloat()
        val maxX = (containerW - elementW).coerceAtLeast(0f)
        val maxY = (containerH - elementH).coerceAtLeast(topBound)
        val homeY = (containerH - with(density) { 116.dp.toPx() } - elementH).coerceIn(topBound, maxY)
        val dockLeft = XiaorongPrefs.side == "left"
        val defaultX = if (dockLeft) 0f else maxX

        // 首次拿到容器尺寸后落到默认的侧边位置
        LaunchedEffect(containerW, containerH) {
            if (containerW > 0f && dragX.value.isNaN()) {
                dragX.snapTo(if (dockLeft) 0f else maxX)
                dragY.snapTo(homeY)
            }
        }

        // 拖动时可在整个屏幕内跟手，坐标限制在状态栏与屏幕边界内
        val posX = if (dragX.value.isNaN()) defaultX else dragX.value.coerceIn(0f, maxX)
        val posY = if (dragY.value.isNaN()) homeY else dragY.value.coerceIn(topBound, maxY)
        // 贴边时显示扒边探头，拖到屏幕中间时交叉淡入完整形象
        val edgeDistance = minOf(posX, maxX - posX)
        val progress = (edgeDistance / fullFigureDistance).coerceIn(0f, 1f)

        // 小蓉入口：可在全屏范围内拖动，靠近左右边缘松手时自动吸附
        AnimatedVisibility(
            visible = !open && !hiddenByLongPress,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset { IntOffset(posX.roundToInt(), posY.roundToInt()) },
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp, 70.dp)
                    .pointerInput(containerW, containerH, topBound, maxX, maxY, edgeSnap) {
                        detectDragGestures(
                            onDrag = { change, drag ->
                                change.consume()
                                scope.launch {
                                    val baseX = if (dragX.value.isNaN()) defaultX else dragX.value
                                    val baseY = if (dragY.value.isNaN()) homeY else dragY.value
                                    dragX.snapTo((baseX + drag.x).coerceIn(0f, maxX))
                                    dragY.snapTo((baseY + drag.y).coerceIn(topBound, maxY))
                                }
                            },
                            onDragEnd = {
                                // 只有靠近左右边缘时才吸附，否则停在松手位置；纵向保持不动
                                val targetX = when {
                                    dragX.value <= edgeSnap -> 0f
                                    maxX - dragX.value <= edgeSnap -> maxX
                                    else -> null
                                }
                                if (targetX != null) {
                                    val wantLeft = targetX == 0f
                                    scope.launch {
                                        dragX.animateTo(targetX, tween(220))
                                        // 吸附到位后再同步左右朝向，避免滑动途中突然翻面
                                        if ((XiaorongPrefs.side == "left") != wantLeft) {
                                            XiaorongPrefs.setSide(
                                                context,
                                                if (wantLeft) "left" else "right",
                                            )
                                        }
                                    }
                                }
                            },
                            onDragCancel = {},
                        )
                    }
                    .combinedClickable(
                        onClick = { open = true },
                        onLongClick = { menuOpen = true },
                    ),
            ) {
                // 贴边时：探头扒住边框的小蓉
                Image(
                    painter = painterResource(R.drawable.xiaorong_peek),
                    contentDescription = "小蓉助手，可拖动",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = 1f - progress
                            if (dockLeft) scaleX = -1f
                        },
                )
                // 离开边缘时：完整站立形象
                Image(
                    painter = painterResource(R.drawable.nurse_mascot),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = progress },
                )
                // 长按菜单：切换左右侧、暂时收起、永久关闭
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = Paper,
                ) {
                    DropdownMenuItem(
                        text = { Text(if (dockLeft) "换到右侧边框" else "换到左侧边框") },
                        onClick = {
                            menuOpen = false
                            val toLeft = !dockLeft
                            XiaorongPrefs.setSide(context, if (toLeft) "left" else "right")
                            scope.launch {
                                dragX.animateTo(if (toLeft) 0f else maxX, tween(240))
                            }
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("暂时收起") },
                        onClick = {
                            menuOpen = false
                            hiddenByLongPress = true
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("不再显示小蓉") },
                        onClick = {
                            menuOpen = false
                            XiaorongPrefs.setHidden(context, true)
                        },
                    )
                }
            }
        }

        // 首页智能分诊气泡提示：每次进入首页、聊天面板未打开时在小蓉旁弹出，点击直达智能分诊页
        val showTriageHint = !open && !hiddenByLongPress && currentRoute == "home" && !triageHintClosed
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
                        (posX + elementW + gap).coerceAtMost((containerW - bubbleW - gap).coerceAtLeast(gap))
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