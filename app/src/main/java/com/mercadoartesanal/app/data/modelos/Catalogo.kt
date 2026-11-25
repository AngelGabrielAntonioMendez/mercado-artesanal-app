package com.mercadoartesanal.app.data.modelos

import com.google.gson.annotations.SerializedName

/** modo_venta "fijo": se compra en la app. "tratar": el precio se platica por WhatsApp. */
object ModoVenta {
    const val FIJO = "fijo"
    const val TRATAR = "tratar"
}

/** Las 8 regiones de Oaxaca (las mismas que acepta la API en ?region=) */
val REGIONES = listOf(
    "Cañada", "Costa", "Istmo", "Mixteca",
    "Papaloapan", "Sierra Norte", "Sierra Sur", "Valles Centrales",
)

data class CategoriaCorta(
    val slug: String,
    val nombre: String,
)

data class ProductorCorto(
    val id: Long,
    @SerializedName("nombre_taller") val nombreTaller: String,
)

data class ComunidadCorta(
    val id: Long,
    val nombre: String,
    val region: String,
    val municipio: String?,
)

/** Cada producto de GET /productos (la tarjeta del catálogo) */
data class ProductoTarjeta(
    val id: Long,
    val nombre: String,
    val slug: String,
    val precio: Double,
    @SerializedName("modo_venta") val modoVenta: String,
    val stock: Int?,
    val imagen: String?,
    val categoria: CategoriaCorta,
    val productor: ProductorCorto,
    val comunidad: ComunidadCorta,
)

/** Respuesta paginada de GET /productos */
data class PaginaProductos(
    val pagina: Int,
    val limite: Int,
    val total: Int,
    @SerializedName("total_paginas") val totalPaginas: Int,
    val productos: List<ProductoTarjeta>,
)

data class ImagenProducto(
    val id: Long,
    val url: String,
    val orden: Int?,
    @SerializedName("es_principal") val esPrincipal: Boolean,
)

data class Medidas(
    val alto: Double?,
    val ancho: Double?,
    val largo: Double?,
)

data class ProductorDetalle(
    val id: Long,
    @SerializedName("nombre_taller") val nombreTaller: String,
    val artesano: String?,
    val biografia: String?,
    @SerializedName("foto_url") val fotoUrl: String?,
    val whatsapp: String?,
)

/** GET /productos/{slug} */
data class ProductoDetalle(
    val id: Long,
    val nombre: String,
    val slug: String,
    val descripcion: String?,
    @SerializedName("modo_venta") val modoVenta: String,
    val precio: Double,
    val stock: Int?,
    val material: String?,
    val tecnica: String?,
    @SerializedName("peso_g") val pesoG: Int?,
    @SerializedName("medidas_cm") val medidasCm: Medidas?,
    val imagenes: List<ImagenProducto>?,
    val categoria: CategoriaCorta,
    val productor: ProductorDetalle,
    val comunidad: ComunidadCorta,
)

/** GET /categorias */
data class Categoria(
    val id: Long,
    val nombre: String,
    val slug: String,
    val descripcion: String?,
    @SerializedName("total_productos") val totalProductos: Int?,
)

/** GET /comunidades */
data class Comunidad(
    val id: Long,
    val nombre: String,
    val municipio: String,
    val region: String,
)

/** GET /productores/{id} (perfil público de un taller) */
data class Taller(
    val id: Long,
    @SerializedName("nombre_taller") val nombreTaller: String,
    val artesano: String?,
    val biografia: String?,
    @SerializedName("foto_url") val fotoUrl: String?,
    val whatsapp: String?,
    val comunidad: ComunidadCorta,
    @SerializedName("total_productos") val totalProductos: Int?,
)

/** Desde qué botón se pidió el contacto por WhatsApp */
object OrigenConsulta {
    const val BOTON_TRATAR = "boton_tratar"   // botón verde de productos "a tratar"
    const val LINK_DUDAS = "link_dudas"       // link "¿Dudas?" de productos de precio fijo
}

/** POST /consultas: la API guarda la consulta y regresa el link de WhatsApp */
data class ConsultaPeticion(
    @SerializedName("producto_id") val productoId: Long,
    val origen: String,
    val canal: String = "app",
)

data class ConsultaRespuesta(
    val id: Long,
    @SerializedName("whatsapp_url") val whatsappUrl: String,
)

/**
 * Filtros de GET /productos. Se convierten a parámetros de la URL con [aQuery].
 * orden: recientes | precio_asc | precio_desc
 */
data class FiltrosProductos(
    val q: String? = null,
    val categoria: String? = null,   // slug de la categoría
    val region: String? = null,
    val comunidad: Long? = null,
    val productor: Long? = null,
    val modo: String? = null,        // fijo | tratar
    val orden: String = "recientes",
    val pagina: Int = 1,
    val limite: Int = 12,
) {
    /** true si el usuario cambió algo (sin contar la página) */
    val hayFiltros: Boolean
        get() = !q.isNullOrBlank() || categoria != null || region != null ||
                comunidad != null || modo != null || orden != "recientes"

    fun aQuery(): Map<String, String> = buildMap {
        q?.takeIf { it.isNotBlank() }?.let { put("q", it.trim()) }
        categoria?.let { put("categoria", it) }
        region?.let { put("region", it) }
        comunidad?.let { put("comunidad", it.toString()) }
        productor?.let { put("productor", it.toString()) }
        modo?.let { put("modo", it) }
        put("orden", orden)
        put("pagina", pagina.toString())
        put("limite", limite.toString())
    }
}