package com.mercadoartesanal.app.data.modelos

import com.google.gson.annotations.SerializedName

// Modelos del panel del artesano (/api/mi-taller/*), igual que src/modules/artesano/tipos.ts de la web.

/** Estado de aprobación del taller (lo decide el administrador). */
object EstadoVerificacion {
    const val PENDIENTE = "pendiente"
    const val APROBADO = "aprobado"
    const val RECHAZADO = "rechazado"

    fun etiqueta(estado: String?): String = when (estado) {
        PENDIENTE -> "Pendiente de aprobación"
        APROBADO -> "Aprobado"
        RECHAZADO -> "Rechazado"
        else -> estado.orEmpty()
    }

    /** Mientras no esté aprobado, solo se pueden preparar productos y entregas (igual que la web). */
    const val AVISO_EN_REVISION =
        "Tu taller está en revisión. Tus productos no aparecerán en el catálogo hasta que sea aprobado."

    fun mensaje(estado: String?): String = when (estado) {
        PENDIENTE -> "Tu taller está pendiente de aprobación. Puedes preparar tus productos y entregas, " +
                "pero aún no salen en el catálogo público."
        APROBADO -> "Tu taller está aprobado y tus productos activos son visibles en el catálogo público."
        RECHAZADO -> "Tu solicitud fue rechazada. Al editar y guardar los datos de tu taller volverá a " +
                "revisión para ser evaluado nuevamente."
        else -> ""
    }
}

/** GET /mi-taller, POST /mi-taller y PUT /mi-taller */
data class MiTaller(
    val id: Long,
    @SerializedName("nombre_taller") val nombreTaller: String,
    val biografia: String?,
    @SerializedName("foto_url") val fotoUrl: String?,
    val whatsapp: String,
    @SerializedName("direccion_taller") val direccionTaller: String,
    @SerializedName("cp_taller") val cpTaller: String,
    @SerializedName("estado_verificacion") val estadoVerificacion: String,
    @SerializedName("motivo_rechazo") val motivoRechazo: String?,
    val comunidad: ComunidadCorta,
    /** Solo en PUT: true si el taller regresó a revisión por este cambio. */
    @SerializedName("volvio_a_revision") val volvioARevision: Boolean?,
)

/**
 * Cuerpo de POST /mi-taller y PUT /mi-taller.
 * No lleva foto_url: la foto se sube aparte (POST /mi-taller/foto). Si se mandara
 * foto_url en el PUT, la API borraría la foto guardada.
 */
data class TallerPeticion(
    @SerializedName("comunidad_id") val comunidadId: Long,
    @SerializedName("nombre_taller") val nombreTaller: String,
    val biografia: String?,
    val whatsapp: String,
    @SerializedName("direccion_taller") val direccionTaller: String,
    @SerializedName("cp_taller") val cpTaller: String,
)

data class CategoriaPropia(
    val id: Long,
    val slug: String,
    val nombre: String,
)

/** Producto propio en /mi-taller/productos (activos e inactivos; los eliminados ya no aparecen). */
data class MiProducto(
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
    val activo: Boolean,
    val categoria: CategoriaPropia,
    /** Foto principal (viene en el listado) */
    val imagen: String?,
    /** Todas las fotos (vienen en el detalle) */
    val imagenes: List<ImagenProducto>?,
)

/** Cuerpo de POST y PUT /mi-taller/productos. En modo "fijo" el stock es obligatorio. */
data class ProductoPeticion(
    @SerializedName("categoria_id") val categoriaId: Long,
    val nombre: String,
    val descripcion: String?,
    @SerializedName("modo_venta") val modoVenta: String,
    val precio: Double,
    val stock: Int?,
    val material: String?,
    val tecnica: String?,
    @SerializedName("peso_g") val pesoG: Int?,
    @SerializedName("alto_cm") val altoCm: Double?,
    @SerializedName("ancho_cm") val anchoCm: Double?,
    @SerializedName("largo_cm") val largoCm: Double?,
)

/** PATCH /mi-taller/productos/{id}: mostrar u ocultar del catálogo */
data class ActivoPeticion(val activo: Boolean)

/** POST /mi-taller/opciones-entrega (costo_fijo solo si tipo = "costo_fijo") */
data class OpcionEntregaNueva(
    val tipo: String,
    @SerializedName("costo_fijo") val costoFijo: Double?,
    val instrucciones: String?,
    val activo: Boolean,
)

/** PUT /mi-taller/opciones-entrega/{id} (el tipo ya no se puede cambiar) */
data class OpcionEntregaCambios(
    @SerializedName("costo_fijo") val costoFijo: Double?,
    val instrucciones: String?,
    val activo: Boolean,
)

// ---------------- Consultas por WhatsApp ----------------

data class ResumenConsultaProducto(
    @SerializedName("producto_id") val productoId: Long,
    val nombre: String,
    val slug: String,
    val total: Int,
    @SerializedName("boton_tratar") val botonTratar: Int,
    @SerializedName("link_dudas") val linkDudas: Int,
    val ultima: String?,
)

data class ProductoMinimo(val id: Long, val nombre: String)

data class UsuarioMinimo(val id: Long, val nombre: String)

data class ConsultaItem(
    val id: Long,
    val origen: String,
    val canal: String,
    @SerializedName("created_at") val creadoEn: String?,
    val producto: ProductoMinimo,
    /** null si la persona consultó sin iniciar sesión */
    val usuario: UsuarioMinimo?,
)

/** GET /mi-taller/consultas */
data class ConsultasTaller(
    val total: Int,
    @SerializedName("por_producto") val porProducto: List<ResumenConsultaProducto>,
    val consultas: List<ConsultaItem>,
)