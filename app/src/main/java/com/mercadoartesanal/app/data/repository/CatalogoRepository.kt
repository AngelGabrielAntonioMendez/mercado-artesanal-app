package com.mercadoartesanal.app.data.repository

import com.mercadoartesanal.app.data.modelos.ConsultaPeticion
import com.mercadoartesanal.app.data.modelos.FiltrosProductos
import com.mercadoartesanal.app.data.remote.ApiService
import com.mercadoartesanal.app.data.remote.llamarApi

/** Todo lo público: productos, categorías, comunidades, talleres y consultas por WhatsApp. */
class CatalogoRepository(private val api: ApiService) {

    suspend fun productos(filtros: FiltrosProductos) = llamarApi { api.productos(filtros.aQuery()) }

    suspend fun producto(slug: String) = llamarApi { api.producto(slug) }

    suspend fun categorias() = llamarApi { api.categorias() }

    suspend fun comunidades() = llamarApi { api.comunidades() }

    suspend fun talleres() = llamarApi { api.talleres() }

    suspend fun taller(id: Long) = llamarApi { api.taller(id) }

    /** Registra la consulta (para las estadísticas del taller) y regresa el link de WhatsApp. */
    suspend fun registrarConsulta(productoId: Long, origen: String) =
        llamarApi { api.registrarConsulta(ConsultaPeticion(productoId, origen)) }
}