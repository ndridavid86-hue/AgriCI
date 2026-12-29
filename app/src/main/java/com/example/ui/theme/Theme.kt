package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val PlanteurLightColorScheme = lightColorScheme(
  primary = ForestGreen,
  onPrimary = Color.White,
  primaryContainer = SageContainer,
  onPrimaryContainer = OnSageContainer,
  secondary = TerracottaOrange,
  onSecondary = Color.White,
  secondaryContainer = ApricotContainer,
  onSecondaryContainer = OnApricotContainer,
  tertiary = CocoaBrown,
  onTertiary = Color.White,
  tertiaryContainer = LinenContainer,
  onTertiaryContainer = OnLinenContainer,
  background = WarmWhiteBg,
  onBackground = InkCharcoal,
  surface = PureWhite,
  onSurface = InkCharcoal,
  surfaceVariant = SoftCreamSurface,
  onSurfaceVariant = InkMuted,
  outline = HairlineBorder,
  outlineVariant = HairlineBorder.copy(alpha = 0.65f),
  error = AlertRed,
  onError = Color.White,
  errorContainer = AlertRedContainer,
  onErrorContainer = AlertRed,
)

val PlanteurShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PlanteurConnectTheme(content: @Composable () -> Unit) {
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = true
      }
    }
  }

  MaterialTheme(
    colorScheme = PlanteurLightColorScheme,
    typography = AppTypography,
    shapes = PlanteurShapes,
    content = content,
  )
}
