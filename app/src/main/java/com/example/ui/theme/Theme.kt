package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AccentTheme(val label: String, val previewColor: Color) {
  CYAN_ELECTRIC("Cyan Electric", CyanPrimaryDark),
  EMERALD_MATRIX("Emerald Matrix", EmeraldPrimaryDark),
  AMBER_GOLD("Amber Gold", AmberPrimaryDark),
  CRIMSON_PULSE("Crimson Pulse", CrimsonPrimaryDark),
  VIOLET_NEON("Violet Neon", VioletPrimaryDark),
  TITANIUM_MONO("Titanium Mono", TitaniumSecondary)
}

private fun buildColorScheme(darkTheme: Boolean, accent: AccentTheme): ColorScheme {
  val (primaryDark, primaryLight, secondary) = when (accent) {
    AccentTheme.CYAN_ELECTRIC -> Triple(CyanPrimaryDark, CyanPrimaryLight, CyanSecondary)
    AccentTheme.EMERALD_MATRIX -> Triple(EmeraldPrimaryDark, EmeraldPrimaryLight, EmeraldSecondary)
    AccentTheme.AMBER_GOLD -> Triple(AmberPrimaryDark, AmberPrimaryLight, AmberSecondary)
    AccentTheme.CRIMSON_PULSE -> Triple(CrimsonPrimaryDark, CrimsonPrimaryLight, CrimsonSecondary)
    AccentTheme.VIOLET_NEON -> Triple(VioletPrimaryDark, VioletPrimaryLight, VioletSecondary)
    AccentTheme.TITANIUM_MONO -> Triple(TitaniumPrimaryDark, TitaniumPrimaryLight, TitaniumSecondary)
  }

  return if (darkTheme) {
    darkColorScheme(
      primary = primaryDark,
      onPrimary = Color(0xFF06101B),
      primaryContainer = primaryDark.copy(alpha = 0.22f),
      onPrimaryContainer = primaryDark,
      secondary = secondary,
      onSecondary = Color(0xFF06101B),
      secondaryContainer = ObsidianSurfaceVariant,
      onSecondaryContainer = Color(0xFFE2E8F0),
      tertiary = SecurityVerified,
      background = ObsidianBg,
      onBackground = Color(0xFFF1F5F9),
      surface = ObsidianSurface,
      onSurface = Color(0xFFF1F5F9),
      surfaceVariant = ObsidianSurfaceVariant,
      onSurfaceVariant = Color(0xFF94A3B8),
      outline = Color(0xFF334155),
      error = SecurityCritical,
      onError = Color.White
    )
  } else {
    lightColorScheme(
      primary = primaryLight,
      onPrimary = Color.White,
      primaryContainer = primaryLight.copy(alpha = 0.14f),
      onPrimaryContainer = primaryLight,
      secondary = secondary,
      onSecondary = Color(0xFF0F172A),
      secondaryContainer = AlabasterSurfaceVariant,
      onSecondaryContainer = Color(0xFF1E293B),
      tertiary = SecurityVerified,
      background = AlabasterBg,
      onBackground = Color(0xFF0F172A),
      surface = AlabasterSurface,
      onSurface = Color(0xFF0F172A),
      surfaceVariant = AlabasterSurfaceVariant,
      onSurfaceVariant = Color(0xFF475569),
      outline = Color(0xFFCBD5E1),
      error = SecurityCritical,
      onError = Color.White
    )
  }
}

@Composable
fun AetherOsTheme(
  darkTheme: Boolean = true,
  accentTheme: AccentTheme = AccentTheme.CYAN_ELECTRIC,
  fontOption: OsFontOption = OsFontOption.SPACE_GROTESK,
  cornerRadiusDp: Float = 18f,
  uiScale: Float = 1.0f,
  content: @Composable () -> Unit
) {
  val colorScheme = buildColorScheme(darkTheme = darkTheme, accent = accentTheme)
  val typography = buildOsTypography(option = fontOption, scale = uiScale)
  val r = cornerRadiusDp.coerceIn(6f, 28f)
  val shapes = Shapes(
    extraSmall = RoundedCornerShape((r * 0.45f).dp),
    small = RoundedCornerShape((r * 0.65f).dp),
    medium = RoundedCornerShape(r.dp),
    large = RoundedCornerShape((r * 1.25f).coerceAtMost(32f).dp),
    extraLarge = RoundedCornerShape((r * 1.5f).coerceAtMost(36f).dp)
  )

  MaterialTheme(
    colorScheme = colorScheme,
    typography = typography,
    shapes = shapes,
    content = content
  )
}
