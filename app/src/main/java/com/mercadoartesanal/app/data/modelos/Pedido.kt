package com.mercadoartesanal.app.data.modelos

import com.google.gson.annotations.SerializedName

// ---------------- Opciones de entrega ----------------

/** tipo de entrega que ofrece cada taller */
object TipoEntrega {
    const val RECOGER = "recoger_taller"
    const val COSTO_FIJO = "costo_fijo"
    const val PAQUETERIA = "envia"        // paquetería cotizada con Envia.com

    fun etiqueta(tipo: String?): String = when (tipo) {
        RECOGER -> "Recoger en taller"
        COSTO_FIJO -> "Envío con costo fijo"
        PAQUETERIA -> "Envío por paquetería"
        else -> "Entrega"
    }
}

/** GET /productores/{id}/opciones-entrega */
data class OpcionEntrega(
    val id: Long,
    @SerializedName("productor_id") val productorId: Long,
    val tipo: String,
    @SerializedName("costo_fijo") val costoFijo: Double?,
    val instrucciones: String?,
    val activo: Boolean,
)

data class ItemPedido(
    @SerializedName("producto_id") val productoId: Long,
    val cantidad: Int,
)

/** POST /envios/cotizar */
data class CotizarPeticion(
    @SerializedName("productor_id") val productorId: Long,
    @SerializedName("cp_destino") val cpDestino: String,
    val productos: List<ItemPedido>,
)

data class OpcionPaqueteria(
    val paqueteria: String,
    val servicio: String,
    val costo: Double,
    val dias: Int?,
)

data class CotizacionRespuesta(
    @SerializedName("opcion_entrega_id") val opcionEntregaId: Long,
    val opciones: List<OpcionPaqueteria>,
)

/** GET /envios/codigo-postal/{cp}: datos para autocompletar la dirección */
data class CodigoPostal(
    val cp: String,
    val estado: String,
    val ciudad: String?,
    val municipio: String?,
    val colonias: List<String>?,
)

// ---------------- Pedidos ----------------

/**
 * Dirección de envío. Obligatoria si la opción NO es "recoger_taller".
 * paqueteria y servicio solo se mandan si el tipo es "envia".
 */
data class DireccionEnvio(
    val destinatario: String,
    val telefono: String,
    val calle: String,
    val colonia: String,
    val ciudad: String,
    @SerializedName("entidad_federativa") val entidadFederativa: String,
    val cp: String,
    val paqueteria: String? = null,
    val servicio: String? = null,
)

/** POST /pedidos. Un pedido es de UN solo taller. */
data class PedidoPeticion(
    @SerializedName("productor_id") val productorId: Long,
    val productos: List<ItemPedido>,
    @SerializedName("opcion_entrega_id") val opcionEntregaId: Long,
    val envio: DireccionEnvio? = null,
    val nota: String? = null,
)

data class DetallePedido(
    @SerializedName("producto_id") val productoId: Long,
    @SerializedName("nombre_producto") val nombreProducto: String,
    val cantidad: Int,
    @SerializedName("precio_unitario") val precioUnitario: Double,
    val subtotal: Double,
    val imagen: String?,
)

data class EnvioPedido(
    val tipo: String?,
    val costo: Double?,
    val paqueteria: String?,
    val servicio: String?,
    val destinatario: String?,
    val telefono: String?,
    val calle: String?,
    val colonia: String?,
    val ciudad: String?,
    @SerializedName("entidad_federativa") val entidadFederativa: String?,
    val cp: String?,
    val guia: String?,
    @SerializedName("tracking_url") val trackingUrl: String?,
    @SerializedName("estado_envio") val estadoEnvio: String?,
)

/** Quién compró (lo ve el taller en sus ventas) */
data class CompradorPedido(
    val id: Long,
    val nombre: String,
    val email: String,
)

/** GET /pedidos, GET /pedidos/{id} y GET /mi-taller/pedidos */
data class Pedido(
    val id: Long,
    val estado: String,
    @SerializedName("estado_pago") val estadoPago: String?,
    val subtotal: Double,
    @SerializedName("costo_envio") val costoEnvio: Double,
    val total: Double,
    val nota: String?,
    val productor: ProductorCorto,
    val comprador: CompradorPedido?,
    val envio: EnvioPedido?,
    val productos: List<DetallePedido>?,
    @SerializedName("created_at") val creadoEn: String?,
)

/**
 * POST /pedidos/{id}/pago → checkout_url se abre en el navegador (Mercado Pago).
 * reutilizado = true: es la misma orden que ya estaba abierta, no un cobro nuevo.
 */
data class PagoRespuesta(
    @SerializedName("pago_id") val pagoId: Long,
    @SerializedName("pedido_id") val pedidoId: Long,
    val estado: String,
    @SerializedName("checkout_url") val checkoutUrl: String,
    val reutilizado: Boolean?,
)

/** La API responde 409 con este mensaje si el pedido ya se pagó */
const val MENSAJE_PEDIDO_YA_PAGADO = "El pedido ya fue pagado"

/** Textos para mostrar los estados (los mismos que la web) */
object Estados {
    const val PENDIENTE_PAGO = "pendiente_pago"

    fun pedido(estado: String?): String = when (estado) {
        "pendiente_pago" -> "Pendiente de pago"
        "pagado" -> "Pagado"
        "enviado" -> "Enviado"
        "entregado" -> "Entregado"
        "cancelado" -> "Cancelado"
        else -> estado.orEmpty()
    }

    fun pago(estado: String?): String = when (estado) {
        "pendiente" -> "Pendiente"
        "aprobado" -> "Aprobado"
        "rechazado" -> "Rechazado"
        "reembolsado" -> "Reembolsado"
        else -> estado.orEmpty()
    }

    fun envio(estado: String?): String = when (estado) {
        "pendiente" -> "Pendiente"
        "guia_generada" -> "Guía generada"
        "en_transito" -> "En tránsito"
        "entregado" -> "Entregado"
        else -> estado.orEmpty()
    }
}