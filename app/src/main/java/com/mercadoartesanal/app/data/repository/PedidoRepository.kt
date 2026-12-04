package com.mercadoartesanal.app.data.repository

import com.mercadoartesanal.app.data.modelos.CotizarPeticion
import com.mercadoartesanal.app.data.modelos.ItemPedido
import com.mercadoartesanal.app.data.modelos.PedidoPeticion
import com.mercadoartesanal.app.data.remote.ApiService
import com.mercadoartesanal.app.data.remote.llamarApi

/** Entrega, pedidos y pago. Las rutas de pedidos requieren sesión (el token lo pone ClienteApi). */
class PedidoRepository(private val api: ApiService) {

    suspend fun opcionesEntrega(productorId: Long) = llamarApi { api.opcionesEntrega(productorId) }

    suspend fun cotizarEnvio(productorId: Long, cp: String, productos: List<ItemPedido>) =
        llamarApi { api.cotizarEnvio(CotizarPeticion(productorId, cp, productos)) }

    /** Estado, ciudad y colonias de un código postal de México */
    suspend fun codigoPostal(cp: String) = llamarApi { api.codigoPostal(cp) }

    suspend fun crearPedido(peticion: PedidoPeticion) = llamarApi { api.crearPedido(peticion) }

    /** Crea el pago en Mercado Pago y regresa checkout_url para abrirlo en el navegador. */
    suspend fun crearPago(pedidoId: Long) = llamarApi { api.crearPago(pedidoId) }

    suspend fun misPedidos() = llamarApi { api.misPedidos() }

    suspend fun pedido(id: Long) = llamarApi { api.pedido(id) }
}