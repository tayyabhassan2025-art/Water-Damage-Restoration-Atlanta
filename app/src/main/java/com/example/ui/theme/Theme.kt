package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class BrandStatusColors(
  val urgentCall: Color,
  val onUrgentCall: Color,
  val urgentBanner: Color,
  val onUrgentBanner: Color,
  val activeEmerald: Color,
  val activeEmeraldContainer: Color,
  val onActiveEmeraldContainer: Color,
  val warningAmber: Color,
  val warningAmberContainer: Color,
  val onWarningAmberContainer: Color,
  val heroNavy: Color,
  val heroNavyAccent: Color,
)

val LocalBrandStatusColors = staticCompositionLocalOf {
  BrandStatusColors(
    urgentCall = RescueCrimson,
    onUrgentCall = PureWhite,
    urgentBanner = RescueCrimsonLight,
    onUrgentBanner = OnRescueCrimsonLight,
    activeEmerald = DispatchEmerald,
    activeEmeraldContainer = DispatchEmeraldContainer,
    onActiveEmeraldContainer = OnDispatchEmeraldContainer,
    warningAmber = SafetyAmber,
    warningAmberContainer = SafetyAmberContainer,
    onWarningAmberContainer = OnSafetyAmberContainer,
    heroNavy = MidnightNavy,
    heroNavyAccent = ElevatedSlate,
  )
}

private val LightColorScheme =
  lightColorScheme(
    primary = HydroCyanDark,
    onPrimary = PureWhite,
    primaryContainer = HydroCyanContainer,
    onPrimaryContainer = OnHydroCyanContainer,
    secondary = MidnightNavy,
    onSecondary = PureWhite,
    secondaryContainer = SoftIceContainer,
    onSecondaryContainer = MidnightNavy,
    tertiary = RescueCrimson,
    onTertiary = PureWhite,
    tertiaryContainer = RescueCrimsonLight,
    onTertiaryContainer = OnRescueCrimsonLight,
    background = IceSurface,
    onBackground = SlateInk,
    surface = PureWhite,
    onSurface = SlateInk,
    surfaceVariant = SoftIceContainer,
    onSurfaceVariant = MutedSlateInk,
    outline = SubtleBorderLight,
    error = RescueCrimsonDark,
    onError = PureWhite,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = HydroCyan,
    onPrimary = MidnightNavy,
    primaryContainer = DeepSlate,
    onPrimaryContainer = HydroCyanContainer,
    secondary = SoftIceContainer,
    onSecondary = MidnightNavy,
    secondaryContainer = ElevatedSlate,
    onSecondaryContainer = LightInk,
    tertiary = RescueCrimson,
    onTertiary = PureWhite,
    tertiaryContainer = RescueCrimsonDark,
    onTertiaryContainer = PureWhite,
    background = MidnightNavy,
    onBackground = LightInk,
    surface = DeepSlate,
    onSurface = LightInk,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = MutedLightInk,
    outline = SubtleBorderDark,
    error = RescueCrimson,
    onError = PureWhite,
  )

val AppShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun WaterRestoreTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val brandStatusColors =
    if (darkTheme) {
      BrandStatusColors(
        urgentCall = RescueCrimson,
        onUrgentCall = PureWhite,
        urgentBanner = RescueCrimsonDark,
        onUrgentBanner = PureWhite,
        activeEmerald = DispatchEmerald,
        activeEmeraldContainer = Color(0xFF064E3B),
        onActiveEmeraldContainer = Color(0xFFD1FAE5),
        warningAmber = SafetyAmber,
        warningAmberContainer = Color(0xFF451A03),
        onWarningAmberContainer = Color(0xFFFEF3C7),
        heroNavy = MidnightNavy,
        heroNavyAccent = ElevatedSlate,
      )
    } else {
      BrandStatusColors(
        urgentCall = RescueCrimson,
        onUrgentCall = PureWhite,
        urgentBanner = RescueCrimsonLight,
        onUrgentBanner = OnRescueCrimsonLight,
        activeEmerald = DispatchEmerald,
        activeEmeraldContainer = DispatchEmeraldContainer,
        onActiveEmeraldContainer = OnDispatchEmeraldContainer,
        warningAmber = SafetyAmber,
        warningAmberContainer = SafetyAmberContainer,
        onWarningAmberContainer = OnSafetyAmberContainer,
        heroNavy = MidnightNavy,
        heroNavyAccent = ElevatedSlate,
      )
    }

  CompositionLocalProvider(LocalBrandStatusColors provides brandStatusColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = AppShapes,
      content = content,
    )
  }
}
