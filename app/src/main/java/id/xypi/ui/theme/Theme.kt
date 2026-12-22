package id.xypi.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import id.xypi.data.FontSizeOption

// Semua peran Material3 dipetakan ke 4 token monokrom agar tidak ada warna bawaan yang bocor.
private fun monochromeScheme(
    bg: Color,
    ink: Color,
    muted: Color,
    line: Color,
    dark: Boolean,
): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = ink,
        onPrimary = bg,
        primaryContainer = line,
        onPrimaryContainer = ink,
        inversePrimary = bg,
        secondary = ink,
        onSecondary = bg,
        secondaryContainer = line,
        onSecondaryContainer = ink,
        tertiary = ink,
        onTertiary = bg,
        tertiaryContainer = line,
        onTertiaryContainer = ink,
        background = bg,
        onBackground = ink,
        surface = bg,
        onSurface = ink,
        surfaceVariant = bg,
        onSurfaceVariant = muted,
        surfaceTint = bg,
        inverseSurface = ink,
        inverseOnSurface = bg,
        error = ink,
        onError = bg,
        errorContainer = line,
        onErrorContainer = ink,
        outline = line,
        outlineVariant = line,
        surfaceBright = bg,
        surfaceContainer = bg,
        surfaceContainerHigh = bg,
        surfaceContainerHighest = bg,
        surfaceContainerLow = bg,
        surfaceContainerLowest = bg,
        surfaceDim = bg,
    )
}

private val LightColors = monochromeScheme(BgLight, InkLight, MutedLight, LineLight, dark = false)
private val DarkColors = monochromeScheme(BgDark, InkDark, MutedDark, LineDark, dark = true)

@Composable
fun XypiFontScaleProvider(
    option: FontSizeOption,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    CompositionLocalProvider(
        // Skala density agar dp dan sp ikut membesar: ikon, input, dan tinggi baris mengikuti Ukuran font.
        LocalDensity provides Density(
            density = density.density * option.factor,
            fontScale = density.fontScale,
        ),
        content = content,
    )
}

@Composable
fun XypiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = XypiTypography,
        content = content,
    )
}
