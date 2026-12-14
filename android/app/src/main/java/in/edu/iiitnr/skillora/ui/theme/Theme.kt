package `in`.edu.iiitnr.skillora.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class SkilloraPalette(
    val isDark: Boolean,
    val bgPrimary: Color,
    val bgSecondary: Color,
    val bgTertiary: Color,
    val navbarBg: Color,
    val glassBg: Color,
    val glassBorder: Color,
    val glassHighlight: Color,
    val primary: Color,
    val primaryLight: Color,
    val secondary: Color,
    val btnGradientStart: Color,
    val btnGradientEnd: Color,
    val btnPrimaryText: Color,
    val btnSecondaryBg: Color,
    val btnSecondaryBorder: Color,
    val btnSecondaryText: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val borderSubtle: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val heroGradientColors: List<Color>,
    val logoTextColors: List<Color>,
    val avatarGradient: List<Color>
)

val MidnightGlowPalette = SkilloraPalette(
    isDark = true,
    bgPrimary = Color(0xFF020813),
    bgSecondary = Color(0xFF051527),
    bgTertiary = Color(0xFF0A2038),
    navbarBg = Color(0xE0020813),
    glassBg = Color(0xB8051527),
    glassBorder = Color(0x3800BFFF),
    glassHighlight = Color(0x18FFFFFF),
    primary = Color(0xFF00BFFF),
    primaryLight = Color(0xFF70DCFF),
    secondary = Color(0xFF008C8C),
    btnGradientStart = Color(0xFF008C8C),
    btnGradientEnd = Color(0xFF00BFFF),
    btnPrimaryText = Color(0xFF020B14),
    btnSecondaryBg = Color(0x1F00BFFF),
    btnSecondaryBorder = Color(0x7300BFFF),
    btnSecondaryText = Color(0xFF70DCFF),
    textPrimary = Color(0xFFF0F8FF),
    textSecondary = Color(0xFF8FAEC9),
    textTertiary = Color(0xFF527597),
    borderSubtle = Color(0xFF0E3153),
    success = Color(0xFF10B981),
    warning = Color(0xFFF59E0B),
    error = Color(0xFFEF4444),
    heroGradientColors = listOf(
        Color(0xFF00BFFF),
        Color(0xFF008C8C),
        Color(0xFF38CEFF),
        Color(0xFF00BFFF)
    ),
    logoTextColors = listOf(Color(0xFF70DCFF), Color(0xFF00A8A8)),
    avatarGradient = listOf(Color(0xFF008C8C), Color(0xFF00BFFF))
)

val LiquidGlassLightPalette = SkilloraPalette(
    isDark = false,
    bgPrimary = Color(0xFFEBEDF3),
    bgSecondary = Color(0xBFFFFFFF),
    bgTertiary = Color(0xE6FFFFFF),
    navbarBg = Color(0xD9FFFFFF),
    glassBg = Color(0xA6FFFFFF),
    glassBorder = Color(0xE0FFFFFF),
    glassHighlight = Color(0xFAFFFFFF),
    primary = Color(0xFF8257E5),
    primaryLight = Color(0xFF6C3EE8),
    secondary = Color(0xFF14B8A6),
    btnGradientStart = Color(0xFF935FF5),
    btnGradientEnd = Color(0xFF6C3EED),
    btnPrimaryText = Color.White,
    btnSecondaryBg = Color(0xE620B9C6),
    btnSecondaryBorder = Color(0x99FFFFFF),
    btnSecondaryText = Color.White,
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    textTertiary = Color(0xFF8292A8),
    borderSubtle = Color(0xCCD7DEEB),
    success = Color(0xFF059669),
    warning = Color(0xFFD97706),
    error = Color(0xFFDC2626),
    heroGradientColors = listOf(
        Color(0xFF7C3AED),
        Color(0xFF06B6D4),
        Color(0xFFEC4899),
        Color(0xFF7C3AED)
    ),
    logoTextColors = listOf(Color(0xFF7B57F5), Color(0xFF00BFFF)),
    avatarGradient = listOf(Color(0xFF7C3AED), Color(0xFF06B6D4))
)

val LocalSkilloraPalette = staticCompositionLocalOf { MidnightGlowPalette }

object SkilloraThemeTokens {
    val colors: SkilloraPalette
        @Composable get() = LocalSkilloraPalette.current
}

@Composable
fun SkilloraTheme(
    isDark: Boolean = true,
    content: @Composable () -> Unit
) {
    val palette = if (isDark) MidnightGlowPalette else LiquidGlassLightPalette
    val materialScheme = if (isDark) {
        darkColorScheme(
            primary = palette.primary,
            onPrimary = palette.btnPrimaryText,
            secondary = palette.secondary,
            background = palette.bgPrimary,
            onBackground = palette.textPrimary,
            surface = palette.bgSecondary,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.bgTertiary,
            onSurfaceVariant = palette.textSecondary,
            error = palette.error,
            outline = palette.glassBorder
        )
    } else {
        lightColorScheme(
            primary = palette.primary,
            onPrimary = palette.btnPrimaryText,
            secondary = palette.secondary,
            background = palette.bgPrimary,
            onBackground = palette.textPrimary,
            surface = palette.bgSecondary,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.bgTertiary,
            onSurfaceVariant = palette.textSecondary,
            error = palette.error,
            outline = palette.borderSubtle
        )
    }

    val typography = Typography(
        headlineLarge = TextStyle(
            fontWeight = FontWeight.Black,
            fontSize = 28.sp,
            letterSpacing = (-0.5).sp,
            color = palette.textPrimary
        ),
        headlineMedium = TextStyle(
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
            color = palette.textPrimary
        ),
        titleMedium = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = palette.textPrimary
        ),
        bodyMedium = TextStyle(
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            color = palette.textSecondary
        ),
        labelMedium = TextStyle(
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = palette.textPrimary
        )
    )

    CompositionLocalProvider(LocalSkilloraPalette provides palette) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = typography,
            content = content
        )
    }
}
