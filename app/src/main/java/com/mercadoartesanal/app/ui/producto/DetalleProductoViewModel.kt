package com.mercadoartesanal.app.ui.producto

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mercadoartesanal.app.data.carrito.Carrito
import com.mercadoartesanal.app.data.modelos.ProductoDetalle
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.repository.CatalogoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoDetalle(
    val producto: ProductoDetalle? = null,
    val cargando: Boolean = true,
    val error: String? = null,
    val cantidad: Int = 1,
    val enviandoConsulta: Boolean = false,
) {
    /** Máximo que se puede elegir (si no hay stock registrado, 99) */
    val maximo: Int get() = producto?.stock ?: 99
}

/** Lógica del detalle (ProductoView.vue): cantidad, agregar al carrito y contacto por WhatsApp. */
class DetalleProductoViewModel(
    private val slug: String,
    private val repo: CatalogoRepository,
    private val carrito: Carrito,
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoDetalle())
    val estado: StateFlow<EstadoDetalle> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val r = repo.producto(slug)) {
                is Resultado.Exito -> _estado.update { it.copy(producto = r.datos, cargando = false, cantidad = 1) }
                is Resultado.Error -> _estado.update { it.copy(error = r.textoCompleto, cargando = false) }
            }
        }
    }

    fun cambiarCantidad(cambio: Int) {
        _estado.update { it.copy(cantidad = (it.cantidad + cambio).coerceIn(1, it.maximo.coerceAtLeast(1))) }
    }

    /** Regresa null si se agregó, o el mensaje de error del carrito. */
    fun agregarAlCarrito(): String? {
        val actual = _estado.value
        val producto = actual.producto ?: return "El producto no ha cargado."
        return carrito.agregar(producto, actual.cantidad)
    }

    /**
     * Registra la consulta en la API (canal "app") y abre WhatsApp.
     * Si la API falla, abre WhatsApp directo con el número del taller (igual que la web).
     */
    fun consultarWhatsApp(origen: String, abrir: (url: String) -> Unit) {
        val producto = _estado.value.producto ?: return
        if (_estado.value.enviandoConsulta) return
        _estado.update { it.copy(enviandoConsulta = true) }
        viewModelScope.launch {
            val url = when (val r = repo.registrarConsulta(producto.id, origen)) {
                is Resultado.Exito -> r.datos.whatsappUrl
                is Resultado.Error -> producto.productor.whatsapp?.let { "https://wa.me/$it" }
            }
            _estado.update { it.copy(enviandoConsulta = false) }
            url?.let(abrir)
        }
    }
}