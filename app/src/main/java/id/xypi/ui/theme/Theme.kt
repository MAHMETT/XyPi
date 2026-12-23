package id.xypi.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import id.xypi.data.FontSizeOption

// Peran Material3 dipetakan ke token gelap iOS; gelap saja sesuai keputusan pemilik 23 Des 2026.
private val DarkColors = darkColorScheme(
    primary = Primary,
    onPrimary = Ink,
    primaryContainer = Card,
    onPrimaryContainer = Ink,
    inversePrimary = Primary,
    secondary = Secondary,
    onSecondary = Bg,
    secondaryContainer = Card,
    onSecondaryContainer = Ink,
    tertiary = Link,
    onTertiary = Bg,
    tertiaryContainer = Card,
    onTertiaryContainer = Ink,
    background = Bg,
    onBackground = Ink,
    surface = Card,
    onSurface = Ink,
    surfaceVariant = Card,
    onSurfaceVariant = Secondary,
    surfaceTint = Card,
    inverseSurface = Ink,
    inverseOnSurface = Bg,
    error = Error,
    onError = Bg,
    errorContainer = Card,
    onErrorContainer = Error,
    outline = SwitchOff,
    outlineVariant = Separator,
    surfaceBright = Card,
    surfaceContainer = Card,
    surfaceContainerHigh = Card,
    surfaceContainerHighest = Card,
    surfaceContainerLow = Card,
    surfaceContainerLowest = Bg,
    surfaceDim = Bg,
)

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
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = XypiTypography,
        content = content,
    )
}
