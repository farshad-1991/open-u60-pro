package com.openu60.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Design tokens extracted directly from the Figma file
 * (https://www.figma.com/design/8Tq3dOrgvys6ItUUiXNCAt), frame "02 · نمای کلی" (node 1:162,
 * light) and its "FA · نمای کلی · شب آبی" night variant (node 1:883, dark). Token names mirror
 * the Figma variable names (e.g. surface/hero -> surfaceHero) so future screens can be matched
 * back to the design easily.
 *
 * Warning/Danger tones are not present in either Figma variant (no error states were mocked),
 * so they are hand-picked to fit the same palette rather than lifted from the design.
 */
data class AppColorTokens(
    val backgroundCanvas: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textAccent: Color,
    val surfaceHero: Color,
    val textHeroAccent: Color,
    val textOnHero: Color,
    val textOnAction: Color,
    val chartHistory: Color,
    val chartHighlight: Color,
    val chartCaption: Color,
    val surfaceCard: Color,
    val surfaceAccent: Color,
    val borderSubtle: Color,
    val successSurface: Color,
    val successHeading: Color,
    val successText: Color,
    val warningSurface: Color,
    val warningHeading: Color,
    val warningText: Color,
    val dangerSurface: Color,
    val dangerHeading: Color,
    val dangerText: Color,
)

val LightAppColorTokens = AppColorTokens(
    backgroundCanvas = Color(0xFFF4F6FA),
    textPrimary = Color(0xFF14243A),
    textSecondary = Color(0xFF57677C),
    textAccent = Color(0xFF245BEB),
    surfaceHero = Color(0xFF132B48),
    textHeroAccent = Color(0xFF7EEAD4),
    textOnHero = Color(0xFFD3DFEE),
    textOnAction = Color(0xFFFFFFFF),
    chartHistory = Color(0xFF3A6482),
    chartHighlight = Color(0xFF66E3C2),
    chartCaption = Color(0xFFB6CDE0),
    surfaceCard = Color(0xFFFFFFFF),
    surfaceAccent = Color(0xFFE9EFFF),
    borderSubtle = Color(0xFFDFE5EF),
    successSurface = Color(0xFFE8F3F0),
    successHeading = Color(0xFF116453),
    successText = Color(0xFF275C53),
    warningSurface = Color(0xFFFFF3E0),
    warningHeading = Color(0xFFE65100),
    warningText = Color(0xFF8A4B00),
    dangerSurface = Color(0xFFFBE9E7),
    dangerHeading = Color(0xFFB3261E),
    dangerText = Color(0xFF8C1D18),
)

val DarkAppColorTokens = AppColorTokens(
    backgroundCanvas = Color(0xFF0C1422),
    textPrimary = Color(0xFFEDF3FF),
    textSecondary = Color(0xFFB3C2D8),
    textAccent = Color(0xFFA6C2FF),
    surfaceHero = Color(0xFF10263F),
    textHeroAccent = Color(0xFF7EEAD4),
    textOnHero = Color(0xFFD3DFEE),
    textOnAction = Color(0xFFFFFFFF),
    chartHistory = Color(0xFF4C7FA4),
    chartHighlight = Color(0xFF66E3C2),
    chartCaption = Color(0xFFB6CDE0),
    surfaceCard = Color(0xFF152237),
    surfaceAccent = Color(0xFF20375B),
    borderSubtle = Color(0xFF30415B),
    successSurface = Color(0xFF123A35),
    successHeading = Color(0xFF83E7C8),
    successText = Color(0xFFB2D9CF),
    warningSurface = Color(0xFF3A2B12),
    warningHeading = Color(0xFFFFB74D),
    warningText = Color(0xFFFFD9A8),
    dangerSurface = Color(0xFF3A1A17),
    dangerHeading = Color(0xFFFF8A80),
    dangerText = Color(0xFFFFCDD2),
)
