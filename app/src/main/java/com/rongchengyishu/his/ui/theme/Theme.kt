package com.rongchengyishu.his.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/* 品牌色：青绿（医疗信任）+ 蓝（技术感）+ 暖橙（提示） */
val Teal700 = Color(0xFF0E7C66)
val Teal500 = Color(0xFF16A085)
val Teal100 = Color(0xFFD8F1EA)
val Blue700 = Color(0xFF1F6FB2)
val Blue100 = Color(0xFFDCEAF6)
val Amber600 = Color(0xFFC46A2F)
val Amber100 = Color(0xFFFBE8D8)
val Ink900 = Color(0xFF10231F)
val Ink700 = Color(0xFF33514B)
val Ink500 = Color(0xFF5B7671)
val Surface = Color(0xFFF7FAF9)
val CardWhite = Color(0xFFFFFFFF)

private val LightColors = lightColorScheme(
    primary = Teal700,
    onPrimary = Color.White,
    primaryContainer = Teal100,
    onPrimaryContainer = Teal700,
    secondary = Blue700,
    onSecondary = Color.White,
    secondaryContainer = Blue100,
    onSecondaryContainer = Blue700,
    tertiary = Amber600,
    onTertiary = Color.White,
    tertiaryContainer = Amber100,
    onTertiaryContainer = Amber600,
    background = Surface,
    onBackground = Ink900,
    surface = CardWhite,
    onSurface = Ink900,
    surfaceVariant = Color(0xFFEAF1EF),
    onSurfaceVariant = Ink700,
    outline = Color(0xFFBFCFCB),
    outlineVariant = Color(0xFFDDE7E4),
    error = Color(0xFFB3261E),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF6FD7C0),
    onPrimary = Color(0xFF06322A),
    primaryContainer = Color(0xFF0F4A3F),
    onPrimaryContainer = Color(0xFFA9EFDF),
    secondary = Color(0xFF9CC6EE),
    onSecondary = Color(0xFF0B2A44),
    tertiary = Color(0xFFF0B27C),
    onTertiary = Color(0xFF3A1D08),
    background = Color(0xFF0C1513),
    onBackground = Color(0xFFE4EFEC),
    surface = Color(0xFF13201D),
    onSurface = Color(0xFFE4EFEC),
    surfaceVariant = Color(0xFF22302C),
    onSurfaceVariant = Color(0xFFC2D3CE),
)

private val HisTypography = Typography(
    displaySmall = TextStyle(fontSize = 30.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 18.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 22.sp),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
)

@Composable
fun HisTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = HisTypography,
        content = content,
    )
}