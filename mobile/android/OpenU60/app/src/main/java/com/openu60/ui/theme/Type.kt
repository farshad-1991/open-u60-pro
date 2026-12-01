package com.openu60.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.openu60.R

/**
 * Fonts extracted from the Figma file: body/Persian copy uses Cairo, Latin/numeric runs
 * (clock, brand code, Mbps values, RSRP/SINR) use Inter. Both are bundled as static Regular
 * +Bold instances (see app/licenses/OFL-*.txt for attribution) so the app does not depend on
 * the system font falling back correctly for Arabic-script glyphs.
 */
val CairoFontFamily = FontFamily(
    Font(R.font.cairo_regular, FontWeight.Normal),
    Font(R.font.cairo_bold, FontWeight.Bold),
)

val InterFontFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_bold, FontWeight.Bold),
)

/**
 * Material3 type scale, re-based on Cairo so every screen (not just Dashboard) renders Persian
 * text with the correct font by default. Individual Dashboard text runs that use Inter in the
 * Figma file (numbers, clock, brand code) set `fontFamily = InterFontFamily` explicitly — see
 * [AppTextStyles].
 */
val AppTypography = Typography().let { base ->
    Typography(
        displayLarge = base.displayLarge.copy(fontFamily = CairoFontFamily),
        displayMedium = base.displayMedium.copy(fontFamily = CairoFontFamily),
        displaySmall = base.displaySmall.copy(fontFamily = CairoFontFamily),
        headlineLarge = base.headlineLarge.copy(fontFamily = CairoFontFamily),
        headlineMedium = base.headlineMedium.copy(fontFamily = CairoFontFamily),
        headlineSmall = base.headlineSmall.copy(fontFamily = CairoFontFamily),
        titleLarge = base.titleLarge.copy(fontFamily = CairoFontFamily),
        titleMedium = base.titleMedium.copy(fontFamily = CairoFontFamily),
        titleSmall = base.titleSmall.copy(fontFamily = CairoFontFamily),
        bodyLarge = base.bodyLarge.copy(fontFamily = CairoFontFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = CairoFontFamily),
        bodySmall = base.bodySmall.copy(fontFamily = CairoFontFamily),
        labelLarge = base.labelLarge.copy(fontFamily = CairoFontFamily),
        labelMedium = base.labelMedium.copy(fontFamily = CairoFontFamily),
        labelSmall = base.labelSmall.copy(fontFamily = CairoFontFamily),
    )
}

/**
 * Exact per-element text styles lifted from the Figma Dashboard frame (both the light "02 ·
 * نمای کلی" and dark "FA · نمای کلی · شب آبی" variants use the same sizes/weights/fonts — only
 * colors differ between the two, which come from [AppColorTokens] instead).
 */
object AppTextStyles {
    val brandAccent = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    val brandSecondary = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp)
    val headerTitle = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 27.sp)
    val headerSubtitle = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Normal, fontSize = 13.sp)

    val heroNetworkType = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    val heroProvider = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp)
    val heroHeadline = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 23.sp)
    val heroUploadValue = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp)
    val heroDownloadValue = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 36.sp)
    val heroMetricLabel = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Normal, fontSize = 11.sp)
    val heroChartCaption = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Normal, fontSize = 11.sp)

    val metricValue = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 23.sp)
    val metricLabel = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp)

    val tunnelManageLink = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    val tunnelTitle = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp)
    val tunnelSubtitle = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    val tunnelDescription = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Normal, fontSize = 13.sp)
    val tunnelButton = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)

    val wifiTitle = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp)
    val wifiLine = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp)
    val wifiCaption = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp)

    val signalHeading = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    val signalDetail = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)

    val footerCaption = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Normal, fontSize = 11.sp)

    val bottomNavLabel = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp)
    val bottomNavLabelSelected = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)

    val alertBanner = TextStyle(fontFamily = CairoFontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp)
}
