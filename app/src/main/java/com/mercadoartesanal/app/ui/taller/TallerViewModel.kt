package com.mercadoartesanal.app.ui.taller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mercadoartesanal.app.data.modelos.FiltrosProductos
import com.mercadoartesanal.app.data.modelos.ProductoTarjeta
import com.mercadoartesanal.app.data.modelos.Taller
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.repository.CatalogoRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EstadoTaller(
    val taller: Taller? = null,
    val productos: List<ProductoTarjeta> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null,
)

/** Perfil público de un taller y sus piezas (TallerView.vue). */
class TallerViewModel(private val id: Long, private val repo: CatalogoRepository) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoTaller())
    val estado: StateFlow<EstadoTaller> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _estado.value = EstadoTaller(cargando = true)
        viewModelScope.launch {
            // Las dos peticiones al mismo tiempo
            val taller = async { repo.taller(id) }
            val productos = async { repo.productos(FiltrosProductos(productor = id, limite = 50)) }

            _estado.value = when (val t = taller.await()) {
                is Resultado.Error -> EstadoTaller(cargando = false, error = t.textoCompleto)
                is Resultado.Exito -> EstadoTaller(
                    taller = t.datos,
                    productos = (productos.await() as? Resultado.Exito)?.datos?.productos.orEmpty(),
                    cargando = false,
                )
            }
        }
    }
}