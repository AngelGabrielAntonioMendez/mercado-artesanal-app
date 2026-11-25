package com.mercadoartesanal.app.util

import java.text.NumberFormat
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val mexico: Locale = Locale.forLanguageTag("es-MX")

private val pesos: NumberFormat = NumberFormat.getCurrencyInstance(mexico).apply {
    minimumFractionDigits = 0
    maximumFractionDigits = 2
}

/** 1450.0 → "$1,450"   ·   99.5 → "$99.5" (igual que formatearPrecio de la web) */
fun formatearPrecio(valor: Double): String = pesos.format(valor)

private val formatoFecha = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy, HH:mm", mexico)

/** "2026-11-25T16:30:00.000Z" → "25 de noviembre de 2026, 10:30" (hora del teléfono) */
fun formatearFecha(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    return runCatching {
        OffsetDateTime.parse(iso).atZoneSameInstant(ZoneId.systemDefault()).format(formatoFecha)
    }.getOrDefault(iso)
}