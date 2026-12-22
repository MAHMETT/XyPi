package id.xypi.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import id.xypi.R

// Font-family XML variabel; bobot 300/400/600 lewat variasi 'wght'.
internal val Atkinson = FontFamily(
    Font(R.font.atkinson_hyperlegible_next_family, FontWeight.Light),
    Font(R.font.atkinson_hyperlegible_next_family, FontWeight.Normal),
    Font(R.font.atkinson_hyperlegible_next_family, FontWeight.SemiBold),
)

private val Defaults = Typography()

private fun TextStyle.atkinson(weight: FontWeight = FontWeight.Normal) =
    copy(fontFamily = Atkinson, fontWeight = weight)

internal val XypiTypography = Typography(
    // clock 64/68 sp 300, angka tabular
    displayLarge = TextStyle(
        fontFamily = Atkinson,
        fontWeight = FontWeight.Light,
        fontSize = 64.sp,
        lineHeight = 68.sp,
        fontFeatureSettings = "tnum",
    ),
    displayMedium = Defaults.displayMedium.atkinson(),
    displaySmall = Defaults.displaySmall.atkinson(),
    headlineLarge = Defaults.headlineLarge.atkinson(),
    headlineMedium = Defaults.headlineMedium.atkinson(),
    // app 24/32 sp 400
    headlineSmall = TextStyle(
        fontFamily = Atkinson,
        fontWeight = FontWeight.Normal,
        fontSize = 24.sp,
        lineHeight = 32.sp,
    ),
    // title 22/28 sp 600
    titleLarge = TextStyle(
        fontFamily = Atkinson,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = Defaults.titleMedium.atkinson(),
    titleSmall = Defaults.titleSmall.atkinson(),
    // body 16/24 sp 400
    bodyLarge = TextStyle(
        fontFamily = Atkinson,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    // meta 14/20 sp 400
    bodyMedium = TextStyle(
        fontFamily = Atkinson,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = Defaults.bodySmall.atkinson(),
    labelLarge = Defaults.labelLarge.atkinson(),
    // rail kompak 10/14 sp 600
    labelMedium = TextStyle(
        fontFamily = Atkinson,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    ),
    // rail 12/16 sp 600
    labelSmall = TextStyle(
        fontFamily = Atkinson,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
)
