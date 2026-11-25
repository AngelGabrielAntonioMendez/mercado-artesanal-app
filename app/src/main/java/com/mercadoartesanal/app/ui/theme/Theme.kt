package com.mercadoartesanal.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// La web solo tiene modo claro, así que la app también.
private val Colores = lightColorScheme(
    primary = Primario,
    onPrimary = SobrePrimario,
    primaryContainer = Suave,
    onPrimaryContainer = Texto,
    secondary = WhatsApp,
    onSecondary = SobreWhatsApp,
    secondaryContainer = EtiquetaFondo,
    onSecondaryContainer = EtiquetaTexto,
    background = Fondo,
    onBackground = Texto,
    surface = Superficie,
    onSurface = Texto,
    surfaceVariant = Suave,
    onSurfaceVariant = TextoSecundario,
    surfaceContainerLowest = Superficie,
    surfaceContainerLow = Superficie,
    surfaceContainer = Superficie,
    surfaceContainerHigh = Superficie,
    surfaceContainerHighest = Suave,
    outline = Linea,
    outlineVariant = Linea,
    error = Primario,
    onError = SobrePrimario,
    errorContainer = ErrorFondo,
    onErrorContainer = Primario,
)

// Radios de la web: 14 px controles, 18 px fotos
val Formas = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MercadoArtesanalTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Colores,
        typography = Tipografia,
        shapes = Formas,
        content = content,
    )
}