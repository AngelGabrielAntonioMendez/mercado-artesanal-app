package com.mercadoartesanal.app.util

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Foto elegida de la galería, lista para subir a la API. */
class ImagenElegida(val bytes: ByteArray, val tipo: String)

/** Lee la foto que eligió el usuario (fuera del hilo principal para no congelar la app). */
suspend fun leerImagen(context: Context, uri: Uri): ImagenElegida? = withContext(Dispatchers.IO) {
    runCatching {
        val tipo = context.contentResolver.getType(uri) ?: "image/jpeg"
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        bytes?.let { ImagenElegida(it, tipo) }
    }.getOrNull()
}