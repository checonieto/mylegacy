package app.rork.xoa18lsfhdwhqm45gr0ar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** The warm "heirloom book" palette, identical to the iOS app. */
object Palette {
    val cream = Color(0xFFFBF5EA)
    val parchment = Color(0xFFF0E4D0)
    val card = Color(0xFFFFFDF7)
    val border = Color(0xFFE8DBC2)
    val borderStrong = Color(0xFFD9C9AC)
    val chip = Color(0xFFF5EBD8)
    val walnut = Color(0xFF5C4332)
    val walnutLight = Color(0xFF7A5C42)
    val ink = Color(0xFF3D2F24)
    val gold = Color(0xFFC9A227)
    val goldDeep = Color(0xFF9A7B3F)
    val muted = Color(0xFFA89B88)
    val disabled = Color(0xFFC9BBA8)
    val disabledDeep = Color(0xFFB5A58F)
    val brick = Color(0xFFB54A32)
    val onDark = Color(0xFFFFF8EC)

    val walnutGradient = Brush.horizontalGradient(listOf(walnut, walnutLight))
    val goldGradient = Brush.horizontalGradient(listOf(gold, goldDeep))
}

val Serif = FontFamily.Serif

private val base = TextStyle(color = Palette.ink)

private val AppTypography = Typography(
    displaySmall = base.copy(fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 34.sp, lineHeight = 40.sp),
    headlineMedium = base.copy(fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp),
    headlineSmall = base.copy(fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 30.sp),
    titleLarge = base.copy(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = base.copy(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, lineHeight = 25.sp),
    bodyLarge = base.copy(fontSize = 19.sp, lineHeight = 28.sp),
    bodyMedium = base.copy(fontSize = 17.sp, lineHeight = 24.sp),
    bodySmall = base.copy(fontSize = 15.sp, lineHeight = 21.sp),
    labelLarge = base.copy(fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
    labelMedium = base.copy(fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
    labelSmall = base.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
)

private val Colors = lightColorScheme(
    primary = Palette.walnut,
    onPrimary = Palette.onDark,
    secondary = Palette.gold,
    onSecondary = Palette.ink,
    background = Palette.cream,
    onBackground = Palette.ink,
    surface = Palette.card,
    onSurface = Palette.ink,
    surfaceVariant = Palette.chip,
    onSurfaceVariant = Palette.walnutLight,
    surfaceContainerHigh = Palette.card,
    surfaceContainerHighest = Palette.card,
    outline = Palette.borderStrong,
    outlineVariant = Palette.border,
    error = Palette.brick,
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, typography = AppTypography, content = content)
}
