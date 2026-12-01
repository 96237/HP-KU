package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

enum class OsFontOption(val label: String, val subtitle: String) {
  SPACE_GROTESK("Space Grotesk", "Geometris Modern"),
  PLUS_JAKARTA("Plus Jakarta Sans", "Bersih & Ergonomis"),
  JETBRAINS_MONO("JetBrains Mono", "Terminal & Teknis"),
  SYSTEM_DEFAULT("System Sans", "Bawaan Android")
}

val SpaceGroteskFontFamily = FontFamily(
  Font(R.font.space_grotesk, FontWeight.Normal),
  Font(R.font.space_grotesk, FontWeight.Medium),
  Font(R.font.space_grotesk, FontWeight.Bold)
)

val PlusJakartaFontFamily = FontFamily(
  Font(R.font.plus_jakarta_sans, FontWeight.Normal),
  Font(R.font.plus_jakarta_sans, FontWeight.Medium),
  Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val JetBrainsMonoFontFamily = FontFamily(
  Font(R.font.jetbrains_mono, FontWeight.Normal),
  Font(R.font.jetbrains_mono, FontWeight.Medium),
  Font(R.font.jetbrains_mono, FontWeight.Bold)
)

fun resolveFontFamily(option: OsFontOption): FontFamily = when (option) {
  OsFontOption.SPACE_GROTESK -> SpaceGroteskFontFamily
  OsFontOption.PLUS_JAKARTA -> PlusJakartaFontFamily
  OsFontOption.JETBRAINS_MONO -> JetBrainsMonoFontFamily
  OsFontOption.SYSTEM_DEFAULT -> FontFamily.SansSerif
}

fun buildOsTypography(option: OsFontOption, scale: Float = 1.0f): Typography {
  val family = resolveFontFamily(option)
  val s = scale.coerceIn(0.85f, 1.25f)
  return Typography(
    displayLarge = TextStyle(
      fontFamily = SpaceGroteskFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = (54f * s).sp,
      lineHeight = (60f * s).sp,
      letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
      fontFamily = family,
      fontWeight = FontWeight.Bold,
      fontSize = (24f * s).sp,
      lineHeight = (30f * s).sp
    ),
    titleLarge = TextStyle(
      fontFamily = family,
      fontWeight = FontWeight.SemiBold,
      fontSize = (20f * s).sp,
      lineHeight = (26f * s).sp
    ),
    titleMedium = TextStyle(
      fontFamily = family,
      fontWeight = FontWeight.SemiBold,
      fontSize = (16f * s).sp,
      lineHeight = (22f * s).sp
    ),
    bodyLarge = TextStyle(
      fontFamily = family,
      fontWeight = FontWeight.Normal,
      fontSize = (15f * s).sp,
      lineHeight = (22f * s).sp
    ),
    bodyMedium = TextStyle(
      fontFamily = family,
      fontWeight = FontWeight.Normal,
      fontSize = (13.5f * s).sp,
      lineHeight = (19f * s).sp
    ),
    labelLarge = TextStyle(
      fontFamily = family,
      fontWeight = FontWeight.SemiBold,
      fontSize = (13f * s).sp,
      lineHeight = (18f * s).sp
    ),
    labelSmall = TextStyle(
      fontFamily = family,
      fontWeight = FontWeight.Medium,
      fontSize = (11f * s).sp,
      lineHeight = (15f * s).sp
    )
  )
}

val Typography = buildOsTypography(OsFontOption.SPACE_GROTESK, 1.0f)
