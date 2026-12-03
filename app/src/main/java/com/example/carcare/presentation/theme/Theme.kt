package com.example.carcare.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// colors: light blue, mint and grey
// dark colors have at least 4.5:1 contrast with white text
val Blue = Color(0xFF3A73A0)
val BlueLight = Color(0xFFDCEBF7)
val Mint = Color(0xFF357F70)
val MintLight = Color(0xFFD8F1E8)
val Grey = Color(0xFF5F6B7A)
val GreyLight = Color(0xFFEEF1F4)
val Background = Color(0xFFF7F9FB)
val TextDark = Color(0xFF1F2933)
val Red = Color(0xFFB84A43)
val RedLight = Color(0xFFFBE4E2)

private val LightColors = lightColorScheme(
    primary = Blue,
    onPrimary = Color.White,
    primaryContainer = BlueLight,
    onPrimaryContainer = Color(0xFF16354D),
    secondary = Mint,
    onSecondary = Color.White,
    secondaryContainer = MintLight,
    onSecondaryContainer = Color(0xFF12372E),
    tertiary = Grey,
    onTertiary = Color.White,
    tertiaryContainer = GreyLight,
    onTertiaryContainer = TextDark,
    background = Background,
    onBackground = TextDark,
    surface = Color.White,
    onSurface = TextDark,
    surfaceVariant = GreyLight,
    onSurfaceVariant = Grey,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = GreyLight,
    surfaceContainerHighest = GreyLight,
    outline = Color(0xFFC5CCD3),
    outlineVariant = Color(0xFFE1E5EA),
    error = Red,
    onError = Color.White,
    errorContainer = RedLight,
    onErrorContainer = Color(0xFF5C1F1A)
)

// dark theme
private val DarkColors = darkColorScheme(
    primary = Color(0xFF9CC7EC),
    onPrimary = Color(0xFF0E3452),
    primaryContainer = Color(0xFF24496B),
    onPrimaryContainer = Color(0xFFD6E8F7),
    secondary = Color(0xFF8FD3C2),
    onSecondary = Color(0xFF0F3A31),
    secondaryContainer = Color(0xFF1F4D43),
    onSecondaryContainer = Color(0xFFD2F1E7),
    tertiary = Color(0xFFB4BFCC),
    onTertiary = Color(0xFF243040),
    tertiaryContainer = Color(0xFF2E3742),
    onTertiaryContainer = Color(0xFFE1E6EC),
    background = Color(0xFF121417),
    onBackground = Color(0xFFE3E6EA),
    surface = Color(0xFF1A1D21),
    onSurface = Color(0xFFE3E6EA),
    surfaceVariant = Color(0xFF262B31),
    onSurfaceVariant = Color(0xFFB0B8C2),
    surfaceContainerLowest = Color(0xFF1A1D21),
    surfaceContainerLow = Color(0xFF1A1D21),
    surfaceContainer = Color(0xFF1A1D21),
    surfaceContainerHigh = Color(0xFF262B31),
    surfaceContainerHighest = Color(0xFF262B31),
    outline = Color(0xFF4A525C),
    outlineVariant = Color(0xFF30363D),
    error = Color(0xFFF2A39C),
    onError = Color(0xFF5C1F1A),
    errorContainer = Color(0xFF6E2A25),
    onErrorContainer = Color(0xFFFBE4E2)
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val defaultTypography = Typography()

private val AppTypography = defaultTypography.copy(
    headlineSmall = defaultTypography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = defaultTypography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = defaultTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
)

// darkTheme comes from the settings (MainActivity)
@Composable
fun CarCareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = AppShapes,
        typography = AppTypography,
        content = content
    )
}
