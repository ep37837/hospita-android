package com.rongchengyishu.his.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface

/**
 * 后端图形验证码是 SVG（`image/svg+xml`），Android 的 BitmapFactory 解不了，
 * 这里用一个只认验证码所需图元（rect / line / circle / text）的极简渲染器画成位图。
 *
 * 之所以不引第三方 SVG 库：验证码图元固定，几十行足够，且不必新增依赖。
 */
object SvgCaptcha {

    private val elementRegex = Regex(
        "<(rect|line|circle|text)\\b([^>]*?)(?:/>|>(.*?)</text>)",
        setOf(RegexOption.DOT_MATCHES_ALL),
    )
    private val attrRegex = Regex("([\\w:-]+)\\s*=\\s*\"([^\"]*)\"")
    private val sizeRegex = Regex("\\b(width|height)\\s*=\\s*\"(\\d+)\"")

    /** 是否像一段 SVG 文本。 */
    fun looksLikeSvg(text: String): Boolean = text.trimStart().startsWith("<svg", ignoreCase = true)

    /** 渲染成位图；解析失败返回 null。 */
    fun render(svg: String, scale: Float = 3f): Bitmap? {
        val size = parseSize(svg) ?: return null
        val width = (size.first * scale).toInt().coerceAtLeast(1)
        val height = (size.second * scale).toInt().coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.scale(scale, scale)

        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        var painted = false
        for (match in elementRegex.findAll(svg)) {
            val tag = match.groupValues[1]
            val attrs = parseAttrs(match.groupValues[2].trim().trimEnd('/'))
            val content = match.groupValues[3]
            when (tag) {
                "rect" -> {
                    fill.color = attrs.color("fill") ?: Color.WHITE
                    val x = attrs.number("x", 0f)
                    val y = attrs.number("y", 0f)
                    val w = attrs.number("width", size.first.toFloat())
                    val h = attrs.number("height", size.second.toFloat())
                    canvas.drawRect(x, y, x + w, y + h, fill)
                    painted = true
                }
                "line" -> {
                    stroke.color = attrs.color("stroke") ?: Color.LTGRAY
                    stroke.strokeWidth = attrs.number("stroke-width", 1f).coerceAtLeast(1f)
                    canvas.drawLine(
                        attrs.number("x1", 0f), attrs.number("y1", 0f),
                        attrs.number("x2", 0f), attrs.number("y2", 0f),
                        stroke,
                    )
                    painted = true
                }
                "circle" -> {
                    fill.color = attrs.color("fill") ?: Color.LTGRAY
                    canvas.drawCircle(
                        attrs.number("cx", 0f),
                        attrs.number("cy", 0f),
                        attrs.number("r", 1f),
                        fill,
                    )
                    painted = true
                }
                "text" -> {
                    val raw = content.trim()
                    if (raw.isEmpty()) continue
                    text.color = attrs.color("fill") ?: Color.BLACK
                    text.textSize = attrs.number("font-size", 20f)
                    if (!attrs["font-weight"].isNullOrBlank() && attrs["font-weight"] != "normal") {
                        text.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    }
                    val x = attrs.number("x", 0f)
                    val y = attrs.number("y", 0f)
                    val angle = attrs.rotation()
                    canvas.save()
                    if (angle != 0f) canvas.rotate(angle, x, y)
                    // SVG 的 y 是文字基线，Canvas.drawText 同样按基线对齐
                    canvas.drawText(raw, x, y, text)
                    canvas.restore()
                    painted = true
                }
            }
        }
        return if (painted) bitmap else null
    }

    private fun parseSize(svg: String): Pair<Float, Float>? {
        val found = sizeRegex.findAll(svg.substring(0, minOf(svg.length, 200)))
            .associate { it.groupValues[1] to it.groupValues[2].toFloat() }
        val w = found["width"] ?: return null
        val h = found["height"] ?: return null
        if (w <= 0f || h <= 0f) return null
        return w to h
    }

    private fun parseAttrs(raw: String): Map<String, String> =
        attrRegex.findAll(raw).associate { it.groupValues[1].lowercase() to it.groupValues[2] }

    private fun Map<String, String>.number(key: String, fallback: Float): Float =
        this[key]?.toFloatOrNull() ?: fallback

    private fun Map<String, String>.color(key: String): Int? =
        this[key]?.let { runCatching { Color.parseColor(it.trim()) }.getOrNull() }

    /** `transform="rotate(-12 24 28)"`，只处理验证码用到的 rotate。 */
    private fun Map<String, String>.rotation(): Float {
        val raw = this["transform"] ?: return 0f
        val rotate = Regex("rotate\\(\\s*(-?[\\d.]+)").find(raw) ?: return 0f
        return rotate.groupValues[1].toFloatOrNull() ?: 0f
    }
}
