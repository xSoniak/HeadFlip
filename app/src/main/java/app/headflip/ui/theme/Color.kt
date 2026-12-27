package app.headflip.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import app.headflip.domain.model.NeonTheme

val NeonBgDark = Color(0xFF07070F)
val NeonSurface = Color(0xFF101120)
val NeonSurfaceVariant = Color(0xFF191B33)
val NeonBorderSubtle = Color(0xFF2B2F55)

val NeonCyan = Color(0xFF00F0FF)
val NeonMagenta = Color(0xFFFF2E93)
val NeonViolet = Color(0xFF8B3DFF)
val NeonLime = Color(0xFF39FF14)
val NeonEmerald = Color(0xFF00E676)
val NeonAmber = Color(0xFFFFB800)
val NeonOrange = Color(0xFFFF6D00)
val NeonRed = Color(0xFFFF2A54)
val NeonIndigo = Color(0xFF4F46E5)
val NeonSky = Color(0xFF38BDF8)
val NeonMint = Color(0xFF00F5A0)
val NeonFuchsia = Color(0xFFE040FB)

val TextPrimary = Color(0xFFF8F9FF)
val TextSecondary = Color(0xFFB4B9D8)
val TextMuted = Color(0xFF7D84AD)

data class NeonDeckPalette(
    val start: Color,
    val end: Color,
    val accent: Color
) {
    fun cardGradient(): Brush = Brush.linearGradient(
        colors = listOf(start.copy(alpha = 0.28f), end.copy(alpha = 0.16f))
    )

    fun borderGradient(): Brush = Brush.linearGradient(
        colors = listOf(start, end)
    )

    fun fullGradient(): Brush = Brush.linearGradient(
        colors = listOf(start, end)
    )
}

fun NeonTheme.palette(): NeonDeckPalette = when (this) {
    NeonTheme.NEON_VIOLET -> NeonDeckPalette(NeonViolet, NeonMagenta, NeonMagenta)
    NeonTheme.NEON_CYAN -> NeonDeckPalette(Color(0xFF0066FF), NeonCyan, NeonCyan)
    NeonTheme.NEON_PINK -> NeonDeckPalette(NeonAmber, NeonMagenta, NeonMagenta)
    NeonTheme.NEON_LIME -> NeonDeckPalette(NeonEmerald, NeonLime, NeonLime)
    NeonTheme.NEON_ORANGE -> NeonDeckPalette(NeonOrange, Color(0xFFFF3D71), NeonAmber)
    NeonTheme.NEON_INDIGO -> NeonDeckPalette(NeonIndigo, NeonSky, NeonSky)
    NeonTheme.NEON_FUCHSIA -> NeonDeckPalette(NeonFuchsia, NeonViolet, NeonFuchsia)
    NeonTheme.NEON_MINT -> NeonDeckPalette(Color(0xFF00B4DB), NeonMint, NeonMint)
    NeonTheme.NEON_RED -> NeonDeckPalette(Color(0xFFD50032), NeonRed, NeonRed)
}
