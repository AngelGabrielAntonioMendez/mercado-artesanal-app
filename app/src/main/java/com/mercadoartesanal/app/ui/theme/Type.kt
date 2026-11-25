package com.mercadoartesanal.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mercadoartesanal.app.R

// Las mismas fuentes de la web: Bricolage Grotesque (títulos) y Onest (texto).
// Los archivos .ttf van en app/src/main/res/font/

val FuenteTitulos = FontFamily(
    Font(R.font.bricolage_grotesque_bold, FontWeight.Bold),
)

val FuenteTexto = FontFamily(
    Font(R.font.onest_regular, FontWeight.Normal),
    Font(R.font.onest_semibold, FontWeight.SemiBold),
)

private fun titulo(tamano: Int, alto: Int) = TextStyle(
    fontFamily = FuenteTitulos,
    fontWeight = FontWeight.Bold,
    fontSize = tamano.sp,
    lineHeight = alto.sp,
)

private fun texto(tamano: Int, alto: Int, peso: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = FuenteTexto,
    fontWeight = peso,
    fontSize = tamano.sp,
    lineHeight = alto.sp,
)

val Tipografia = Typography(
    // Títulos (h1, h2, h3 de la web)
    headlineLarge = titulo(30, 34),
    headlineMedium = titulo(24, 28),
    headlineSmall = titulo(22, 26),
    titleLarge = titulo(20, 24),
    titleMedium = titulo(17, 21),
    titleSmall = titulo(15, 19),

    // Texto normal
    bodyLarge = texto(16, 24),
    bodyMedium = texto(14, 20),
    bodySmall = texto(13, 18),

    // Botones y etiquetas
    labelLarge = texto(16, 20, FontWeight.SemiBold),
    labelMedium = texto(13, 16, FontWeight.SemiBold),
    labelSmall = texto(11, 14, FontWeight.SemiBold),
)