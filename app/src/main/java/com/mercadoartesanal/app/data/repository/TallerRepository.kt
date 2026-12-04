package com.mercadoartesanal.app.data.repository

import com.mercadoartesanal.app.data.modelos.ActivoPeticion
import com.mercadoartesanal.app.data.modelos.OpcionEntregaCambios
import com.mercadoartesanal.app.data.modelos.OpcionEntregaNueva
import com.mercadoartesanal.app.data.modelos.ProductoPeticion
import com.mercadoartesanal.app.data.modelos.TallerPeticion
import com.mercadoartesanal.app.data.remote.ApiService
import com.mercadoartesanal.app.data.remote.llamarApi
import com.mercadoartesanal.app.data.remote.llamarApiSinCuerpo
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/** Panel del artesano: su taller, productos, fotos, entregas, ventas y consultas. Requiere sesión. */
class TallerRepository(private val api: ApiService) {

    // ---------- Taller ----------
    /** Si la cuenta todavía no tiene taller, la API responde 403. */
    suspend fun miTaller() = llamarApi { api.miTaller() }

    suspend fun crearTaller(datos: TallerPeticion) = llamarApi { api.crearTaller(datos) }

    suspend fun actualizarTaller(datos: TallerPeticion) = llamarApi { api.actualizarTaller(datos) }

    /** Sube la foto del taller (no lo regresa a revisión) */
    suspend fun subirFotoTaller(bytes: ByteArray, tipo: String) = llamarApi {
        api.subirFotoTaller(parteImagen("foto", bytes, tipo))
    }

    suspend fun eliminarFotoTaller() = llamarApiSinCuerpo { api.eliminarFotoTaller() }

    // ---------- Productos ----------
    suspend fun productos() = llamarApi { api.misProductos() }

    suspend fun producto(id: Long) = llamarApi { api.miProducto(id) }

    suspend fun crearProducto(datos: ProductoPeticion) = llamarApi { api.crearProducto(datos) }

    suspend fun actualizarProducto(id: Long, datos: ProductoPeticion) =
        llamarApi { api.actualizarProducto(id, datos) }

    suspend fun cambiarActivo(id: Long, activo: Boolean) =
        llamarApi { api.cambiarActivo(id, ActivoPeticion(activo)) }

    /** Borrado lógico: el producto deja de aparecer, pero los pedidos anteriores se conservan. */
    suspend fun eliminarProducto(id: Long) = llamarApiSinCuerpo { api.eliminarProducto(id) }

    // ---------- Fotos ----------
    suspend fun subirImagen(productoId: Long, bytes: ByteArray, tipo: String) = llamarApi {
        api.subirImagen(productoId, parteImagen("imagen", bytes, tipo))
    }

    suspend fun eliminarImagen(productoId: Long, imagenId: Long) =
        llamarApiSinCuerpo { api.eliminarImagen(productoId, imagenId) }

    suspend fun marcarPrincipal(productoId: Long, imagenId: Long) =
        llamarApi { api.marcarPrincipal(productoId, imagenId) }

    // ---------- Entregas ----------
    suspend fun opcionesEntrega() = llamarApi { api.misOpcionesEntrega() }

    suspend fun crearOpcion(datos: OpcionEntregaNueva) = llamarApi { api.crearOpcionEntrega(datos) }

    suspend fun actualizarOpcion(id: Long, datos: OpcionEntregaCambios) =
        llamarApi { api.actualizarOpcionEntrega(id, datos) }

    suspend fun eliminarOpcion(id: Long) = llamarApiSinCuerpo { api.eliminarOpcionEntrega(id) }

    // ---------- Ventas ----------
    suspend fun ventas(estado: String?) =
        llamarApi { api.ventas(if (estado == null) emptyMap() else mapOf("estado" to estado)) }

    /** estado: enviado | entregado | cancelado. guia y trackingUrl solo al pasar a "enviado". */
    suspend fun cambiarEstadoVenta(id: Long, estado: String, guia: String?, trackingUrl: String?) = llamarApi {
        val cuerpo = buildMap {
            put("estado", estado)
            guia?.takeIf { it.isNotBlank() }?.let { put("guia", it.trim()) }
            trackingUrl?.takeIf { it.isNotBlank() }?.let { put("tracking_url", it.trim()) }
        }
        api.cambiarEstadoVenta(id, cuerpo)
    }

    // ---------- Consultas ----------
    suspend fun consultas(productoId: Long?) = llamarApi {
        api.consultas(if (productoId == null) emptyMap() else mapOf("producto_id" to productoId.toString()))
    }

    /** Arma la foto como multipart/form-data en el campo que pide la API ("imagen" o "foto") */
    private fun parteImagen(campo: String, bytes: ByteArray, tipo: String): MultipartBody.Part {
        val extension = tipo.substringAfter("/").replace("jpeg", "jpg")
        return MultipartBody.Part.createFormData(
            name = campo,
            filename = "foto.$extension",
            body = bytes.toRequestBody(tipo.toMediaType()),
        )
    }
}