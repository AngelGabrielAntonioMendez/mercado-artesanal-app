package com.mercadoartesanal.app.data.remote

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.mercadoartesanal.app.data.modelos.ErrorApi
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

/**
 * Lo que regresa cualquier llamada a la API: o salió bien (Exito) o hay un mensaje para el usuario (Error).
 * Así los ViewModels nunca tienen que hacer try/catch.
 */
sealed interface Resultado<out T> {
    data class Exito<T>(val datos: T) : Resultado<T>

    data class Error(
        val mensaje: String,
        val codigo: Int? = null,                   // código HTTP (400, 401, 409…) o null si no hubo respuesta
        val detalles: List<String> = emptyList(),  // errores de validación que manda la API
    ) : Resultado<Nothing> {
        /** Mensaje + detalles en un solo texto, listo para mostrarse. */
        val textoCompleto: String
            get() = if (detalles.isEmpty()) mensaje else mensaje + "\n• " + detalles.joinToString("\n• ")
    }
}

private val gson = Gson()

private fun aTextos(detalles: JsonElement?): List<String> = when {
    detalles == null || detalles.isJsonNull -> emptyList()
    detalles.isJsonArray -> detalles.asJsonArray.map { if (it.isJsonPrimitive) it.asString else it.toString() }
    detalles.isJsonPrimitive -> listOf(detalles.asString)
    else -> listOf(detalles.toString())
}

/** Ejecuta una llamada de Retrofit y la convierte en [Resultado]. */
suspend fun <T> llamarApi(llamada: suspend () -> Response<T>): Resultado<T> = try {
    val respuesta = llamada()
    val cuerpo = respuesta.body()
    if (respuesta.isSuccessful && cuerpo != null) {
        Resultado.Exito(cuerpo)
    } else {
        // La API manda { error, detalles } (ver error.middleware.js de la API)
        val error = runCatching {
            gson.fromJson(respuesta.errorBody()?.string(), ErrorApi::class.java)
        }.getOrNull()
        Resultado.Error(
            mensaje = error?.error ?: "Error del servidor (${respuesta.code()})",
            codigo = respuesta.code(),
            detalles = aTextos(error?.detalles) + listOfNotNull(error?.detalle),
        )
    }
} catch (e: CancellationException) {
    throw e // la pantalla se cerró: no es un error
} catch (e: IOException) {
    Resultado.Error("No se pudo conectar con el servidor. Revisa tu conexión.")
} catch (e: Exception) {
    Resultado.Error("Ocurrió un error inesperado: ${e.message}")
}

/** Para rutas que responden 204 sin contenido (eliminar): solo importa si salió bien. */
suspend fun llamarApiSinCuerpo(llamada: suspend () -> Response<Unit>): Resultado<Unit> =
    llamarApi {
        val respuesta = llamada()
        if (respuesta.isSuccessful) Response.success(Unit) else respuesta
    }