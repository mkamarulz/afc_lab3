package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val KioskLightColorScheme = lightColorScheme(
  primary = PyGold,
  onPrimary = RailInk,
  primaryContainer = PyGoldSoft,
  onPrimaryContainer = RailInk,
  secondary = RailInk,
  onSecondary = KioskSurface,
  secondaryContainer = KioskSurfaceSubtle,
  onSecondaryContainer = TextPrimary,
  tertiary = TransitEmerald,
  onTertiary = KioskSurface,
  tertiaryContainer = TransitEmeraldSoft,
  onTertiaryContainer = TransitEmerald,
  error = TransitCrimson,
  onError = KioskSurface,
  errorContainer = TransitCrimsonSoft,
  onErrorContainer = TransitCrimson,
  background = KioskCanvas,
  onBackground = TextPrimary,
  surface = KioskSurface,
  onSurface = TextPrimary,
  surfaceVariant = KioskSurfaceSubtle,
  onSurfaceVariant = TextSecondary,
  outline = KioskDivider,
  outlineVariant = KioskDivider,
)

private val KioskShapes = Shapes(
  extraSmall = RoundedCornerShape(6.dp),
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(18.dp),
  extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun PyTicketMachineTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = KioskLightColorScheme,
    typography = KioskTypography,
    shapes = KioskShapes,
    content = content,
  )
}
