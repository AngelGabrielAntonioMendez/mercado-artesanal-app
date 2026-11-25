package com.mercadoartesanal.app.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri

/**
 * Abre un enlace fuera de la app: WhatsApp (wa.me), Mercado Pago o el rastreo de un envío.
 * Android decide con qué app abrirlo (WhatsApp, Chrome, etc.).
 */
fun abrirEnlace(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No hay una app para abrir este enlace", Toast.LENGTH_SHORT).show()
    }
}