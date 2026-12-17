package com.example.zarorvecinos.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Esquema claro: conserva la paleta original (verde #256C45 como primario y
 * verde grisáceo #526457 como secundario) y completa contenedores y superficies
 * con tonos de la misma gama verde.
 */
private val EsquemaClaro = lightColorScheme(
    primary = VerdePrincipal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC9EAD6),
    onPrimaryContainer = Color(0xFF0E3B25),
    secondary = VerdeSecundario,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE4DD),
    onSecondaryContainer = Color(0xFF1A211C),
    tertiary = Color(0xFF6BAF8B),
    onTertiary = Color(0xFF0C3521),
    tertiaryContainer = Color(0xFFD3EBDC),
    onTertiaryContainer = Color(0xFF0C3521),
    background = Color(0xFFF6FAF7),
    onBackground = Color(0xFF191C19),
    surface = Color(0xFFF6FAF7),
    onSurface = Color(0xFF191C19),
    surfaceVariant = Color(0xFFDDE5DE),
    onSurfaceVariant = Color(0xFF424943),
    surfaceContainerLowest = Color(0xFFFCFEFC),
    surfaceContainerLow = Color(0xFFEFF5F0),
    surfaceContainer = Color(0xFFE9F1EB),
    surfaceContainerHigh = Color(0xFFE4EDE6),
    surfaceContainerHighest = Color(0xFFDFE9E2),
    outline = Color(0xFF737B74),
    outlineVariant = Color(0xFFC3CBC4),
    inverseSurface = Color(0xFF2B302C),
    inverseOnSurface = Color(0xFFECF0EC),
    inversePrimary = VerdeOscuro,
    surfaceDim = Color(0xFFD7DBD7),
    surfaceBright = Color(0xFFFBFDFB)
)

/** Esquema oscuro: el mismo verde en sus variantes para fondos oscuros. */
private val EsquemaOscuro = darkColorScheme(
    primary = VerdeOscuro,
    onPrimary = Color(0xFF06391E),
    primaryContainer = Color(0xFF1E5238),
    onPrimaryContainer = Color(0xFFC9EAD6),
    secondary = Color(0xFFBAC9BC),
    onSecondary = Color(0xFF242E25),
    secondaryContainer = Color(0xFF3D4A3F),
    onSecondaryContainer = Color(0xFFDCE4DD),
    tertiary = Color(0xFF8FD0AB),
    onTertiary = Color(0xFF06391E),
    tertiaryContainer = Color(0xFF26573D),
    onTertiaryContainer = Color(0xFFCBEBD8),
    background = Color(0xFF111613),
    onBackground = Color(0xFFDEE3DE),
    surface = Color(0xFF111613),
    onSurface = Color(0xFFDEE3DE),
    surfaceVariant = Color(0xFF404A41),
    onSurfaceVariant = Color(0xFFC0C9C0),
    surfaceContainerLowest = Color(0xFF0C100E),
    surfaceContainerLow = Color(0xFF171D19),
    surfaceContainer = Color(0xFF1C221E),
    surfaceContainerHigh = Color(0xFF222924),
    surfaceContainerHighest = Color(0xFF272E29),
    outline = Color(0xFF899188),
    outlineVariant = Color(0xFF3C453D),
    inverseSurface = Color(0xFFDEE3DE),
    inverseOnSurface = Color(0xFF111613),
    inversePrimary = VerdePrincipal,
    surfaceDim = Color(0xFF0B0F0D),
    surfaceBright = Color(0xFF353B36)
)

/** Esquinas algo más suaves que el valor por defecto de Material 3. */
private val FormaZaror = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ZarorVecinosTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) EsquemaOscuro else EsquemaClaro
    MaterialTheme(colorScheme = colors, typography = ZarorTypography, shapes = FormaZaror, content = content)
}
