package com.mercadoartesanal.app.ui.pedidos

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mercadoartesanal.app.data.modelos.MENSAJE_PEDIDO_YA_PAGADO
import com.mercadoartesanal.app.data.modelos.Pedido
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.repository.PedidoRepository
import kotlinx.coroutines.launch

/** "Mis compras" (PedidosView.vue) */
class PedidosViewModel(private val repo: PedidoRepository) : ViewModel() {

    var pedidos by mutableStateOf<List<Pedido>>(emptyList())
        private set
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        if (cargando) return
        cargando = true
        error = null
        viewModelScope.launch {
            when (val r = repo.misPedidos()) {
                is Resultado.Exito -> pedidos = r.datos
                is Resultado.Error -> error = r.textoCompleto
            }
            cargando = false
        }
    }
}

/** Detalle de un pedido (PedidoView.vue). Si está pendiente de pago, permite pagar otra vez. */
class PedidoDetalleViewModel(private val id: Long, private val repo: PedidoRepository) : ViewModel() {

    var pedido by mutableStateOf<Pedido?>(null)
        private set
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var pagando by mutableStateOf(false)
        private set
    var errorPago by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        if (pedido == null) cargando = true
        error = null
        viewModelScope.launch {
            when (val r = repo.pedido(id)) {
                is Resultado.Exito -> pedido = r.datos
                is Resultado.Error -> error = r.textoCompleto
            }
            cargando = false
        }
    }

    /**
     * La API reutiliza la orden de Mercado Pago que ya estaba abierta (no cobra dos veces).
     * Si el pedido ya se pagó, responde 409 "El pedido ya fue pagado": solo recargamos.
     */
    fun pagar(abrir: (url: String) -> Unit) {
        if (pagando) return
        pagando = true
        errorPago = null
        viewModelScope.launch {
            when (val r = repo.crearPago(id)) {
                is Resultado.Exito -> abrir(r.datos.checkoutUrl)
                is Resultado.Error ->
                    if (r.mensaje == MENSAJE_PEDIDO_YA_PAGADO) cargar() else errorPago = r.textoCompleto
            }
            pagando = false
        }
    }
}