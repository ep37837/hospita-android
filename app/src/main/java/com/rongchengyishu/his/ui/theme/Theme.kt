package com.rongchengyishu.his.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/*
 * 视觉语言：取自 design/ 下的 Web 设计稿（蓉城医家）
 *  松墨绿（pine）为品牌主色，米纸底色（cream/paper），薄荷绿点缀（mint），
 *  标题用宋体衬线，正文用无衬线，细线分隔，大圆角纸片卡片。
 */
val Pine = Color(0xFF0A3A2C)
val PineDeep = Color(0xFF062A21)
val PineSoft = Color(0xFF14503E)
val Cream = Color(0xFFF4EFE4)
val Paper = Color(0xFFFFFCF5)
val CreamDeep = Color(0xFFEAE4D6)
val Mint = Color(0xFF86EFBF)
val MintSoft = Color(0xFFC9F5DD)
val Ink = Color(0xFF12241E)
val Muted = Color(0xFF5D6B62)
val LineColor = Color(0x290A3A2C)
val LineSoft = Color(0x140A3A2C)
val BrandRed = Color(0xFF9E3535)
val BrandAmber = Color(0xFF9A6B1E)
val CreamOnPine = Color(0xFFFBF7EA)

private val LightColors = lightColorScheme(
    primary = Pine,
    onPrimary = CreamOnPine,
    primaryContainer = MintSoft,
    onPrimaryContainer = PineDeep,
    secondary = PineSoft,
    onSecondary = CreamOnPine,
    secondaryContainer = CreamDeep,
    onSecondaryContainer = PineDeep,
    tertiary = BrandAmber,
    onTertiary = CreamOnPine,
    tertiaryContainer = Color(0xFFF3E3C8),
    onTertiaryContainer = Color(0xFF5B3F0E),
    background = Cream,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = CreamDeep,
    onSurfaceVariant = Muted,
    outline = Color(0xFFC3CBBD),
    outlineVariant = LineColor,
    error = BrandRed,
    onError = CreamOnPine,
)

/** 设计稿的宋体标题栈；Android 上用系统 serif（思源宋体 CJK）。 */
val SerifFamily: FontFamily = FontFamily.Serif
val SansFamily: FontFamily = FontFamily.SansSerif

private val HisTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = SerifFamily, fontSize = 34.sp, lineHeight = 42.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = SerifFamily, fontSize = 28.sp, lineHeight = 36.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = SerifFamily, fontSize = 23.sp, lineHeight = 32.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = 0.3.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = SerifFamily, fontSize = 20.sp, lineHeight = 28.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = 0.3.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = SerifFamily, fontSize = 17.sp, lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = 0.2.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = SansFamily, fontSize = 14.sp, lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = TextStyle(fontFamily = SansFamily, fontSize = 15.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = SansFamily, fontSize = 13.5.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontFamily = SansFamily, fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(
        fontFamily = SansFamily, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium,
    ),
    labelMedium = TextStyle(
        fontFamily = SansFamily, fontSize = 12.sp, lineHeight = 16.sp,
        fontWeight = FontWeight.Medium, letterSpacing = 0.04.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = SansFamily, fontSize = 10.5.sp, lineHeight = 14.sp,
        fontWeight = FontWeight.Medium, letterSpacing = 0.16.sp,
    ),
)

private val HisShapes = Shapes(
    extraSmall = RoundedCornerShape(8),
    small = RoundedCornerShape(12),
    medium = RoundedCornerShape(18),
    large = RoundedCornerShape(26),
    extraLarge = RoundedCornerShape(34),
)

@Composable
fun HisTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = true
                isAppearanceLightNavigationBars = true
            }
        }
    }
    MaterialTheme(
        colorScheme = LightColors,
        typography = HisTypography,
        shapes = HisShapes,
        content = content,
    )
}