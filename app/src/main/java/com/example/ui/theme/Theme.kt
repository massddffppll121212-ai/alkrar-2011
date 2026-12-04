package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val FinalDecisionDarkColorScheme =
  darkColorScheme(
    primary = SovereignGold,
    onPrimary = OnGoldDark,
    primaryContainer = SovereignGoldContainer,
    onPrimaryContainer = SovereignGold,
    secondary = SouthSapphire,
    onSecondary = TextPrimary,
    secondaryContainer = SouthSapphireSoft,
    onSecondaryContainer = TextPrimary,
    tertiary = NorthEmerald,
    onTertiary = OnGoldDark,
    tertiaryContainer = NorthEmeraldSoft,
    onTertiaryContainer = TextPrimary,
    background = MidnightNavy,
    onBackground = TextPrimary,
    surface = SlateCard,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = TextSecondary,
    outline = SlateBorder,
    outlineVariant = SlateBorder,
    error = DangerCrimson,
    onError = TextPrimary,
  )

val FinalDecisionShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
  )

@Composable
fun FinalDecisionTheme(content: @Composable () -> Unit) {
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).apply {
          isAppearanceLightStatusBars = false
          isAppearanceLightNavigationBars = false
        }
      }
    }
  }

  MaterialTheme(
    colorScheme = FinalDecisionDarkColorScheme,
    typography = AppTypography,
    shapes = FinalDecisionShapes,
    content = content,
  )
}
