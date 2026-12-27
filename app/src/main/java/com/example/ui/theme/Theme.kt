package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val UrbanGolaLightColorScheme = lightColorScheme(
    primary = CrimsonPrimary,
    onPrimary = PureWhite,
    primaryContainer = CrimsonSoft,
    onPrimaryContainer = CrimsonDeep,
    secondary = GoldAccent,
    onSecondary = PureWhite,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = CharcoalInk,
    tertiary = EmeraldSuccess,
    onTertiary = PureWhite,
    tertiaryContainer = EmeraldSoft,
    onTertiaryContainer = EmeraldSuccess,
    background = WarmIvory,
    onBackground = CharcoalInk,
    surface = PureWhite,
    onSurface = CharcoalInk,
    surfaceVariant = SoftPaper,
    onSurfaceVariant = SlateMuted,
    outline = BorderBlush,
    outlineVariant = BorderBlush,
    error = CrimsonBright,
    onError = PureWhite,
    errorContainer = CrimsonTint,
    onErrorContainer = CrimsonDeep,
)

private val UrbanGolaDarkColorScheme = darkColorScheme(
    primary = DarkCrimsonPrimary,
    onPrimary = DarkBackground,
    primaryContainer = DarkCrimsonContainer,
    onPrimaryContainer = DarkTextPrimary,
    secondary = GoldAccent,
    onSecondary = DarkBackground,
    secondaryContainer = DarkSurfaceHigh,
    onSecondaryContainer = GoldAccent,
    tertiary = EmeraldSuccess,
    onTertiary = PureWhite,
    tertiaryContainer = DarkSurfaceHigh,
    onTertiaryContainer = DarkTextPrimary,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkTextMuted,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = DarkCrimsonPrimary,
    onError = DarkBackground,
    errorContainer = DarkCrimsonContainer,
    onErrorContainer = DarkTextPrimary,
)

val UrbanGolaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun UrbanGolaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) UrbanGolaDarkColorScheme else UrbanGolaLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = UrbanGolaTypography,
        shapes = UrbanGolaShapes,
        content = content,
    )
}
