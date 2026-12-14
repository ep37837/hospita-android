package com.rongchengyishu.his.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rongchengyishu.his.R

/**
 * 分诊用人体部位，点击后用于补充症状定位。
 * hint 会作为症状输入框的示例提示，帮助用户把部位说清楚。
 */
enum class BodyPart(val label: String, val hint: String) {
    HEAD("头部", "头痛、眩晕、耳鸣、视物模糊"),
    CHEST("胸部", "胸闷、心悸、咳嗽、气短"),
    ABDOMEN("腹部", "腹痛、腹泻、恶心、反酸"),
    ARM("手臂", "皮疹、麻木、关节酸痛、外伤"),
    LEG("腿部", "膝痛、肿胀、行走无力、扭伤"),
}

/**
 * 3D 渲染人体图（drawable-nodpi/body_3d*.png，440×1211）。
 * 选中部位的高亮不是运行时画出来的，而是预先生成好的 5 张成品图：
 * 薄荷柔光按部位做了胶囊渐变，并且用人体遮罩裁过，所以光只落在身体上。
 * 运行时只切换 drawable，零额外绘制开销（早前用离屏合成 + DstIn 实时抠图会在这台模拟器上卡到 ANR）。
 */
@Composable
fun BodyMap(
    selected: BodyPart?,
    onSelect: (BodyPart) -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 92.dp,
    height: Dp = 253.dp,
) {
    val imageRes = when (selected) {
        BodyPart.HEAD -> R.drawable.body_3d_head
        BodyPart.CHEST -> R.drawable.body_3d_chest
        BodyPart.ABDOMEN -> R.drawable.body_3d_abdomen
        BodyPart.ARM -> R.drawable.body_3d_arm
        BodyPart.LEG -> R.drawable.body_3d_leg
        null -> R.drawable.body_3d
    }

    Box(
        modifier = modifier
            .size(width = width, height = height)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    hitTest(offset, size.width.toFloat(), size.height.toFloat())?.let(onSelect)
                }
            },
    ) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = "人体部位示意图",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds,
        )
    }
}

/** 命中判定：头 → 手臂 → 腿 → 躯干（躯干再按胸 / 腹切分），坐标按底图 440×1211 标定。 */
private fun hitTest(offset: Offset, w: Float, h: Float): BodyPart? {
    val x = offset.x / w
    val y = offset.y / h
    if (x in 0.34f..0.66f && y in 0.0f..0.175f) return BodyPart.HEAD
    if (y in 0.175f..0.610f && (x in 0.060f..0.245f || x in 0.755f..0.940f)) return BodyPart.ARM
    if (y in 0.570f..0.995f && x in 0.240f..0.760f) return BodyPart.LEG
    if (y in 0.150f..0.600f && x in 0.265f..0.735f) {
        return if (y < 0.360f) BodyPart.CHEST else BodyPart.ABDOMEN
    }
    return null
}
