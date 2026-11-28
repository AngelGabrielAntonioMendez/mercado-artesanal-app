package com.mercadoartesanal.app.ui.catalogo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mercadoartesanal.app.data.modelos.Categoria
import com.mercadoartesanal.app.data.modelos.Comunidad
import com.mercadoartesanal.app.data.modelos.FiltrosProductos
import com.mercadoartesanal.app.data.modelos.ProductoTarjeta
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.repository.CatalogoRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoCatalogo(
    val productos: List<ProductoTarjeta> = emptyList(),
    val total: Int = 0,
    val totalPaginas: Int = 1,
    val filtros: FiltrosProductos = FiltrosProductos(),
    val cargando: Boolean = true,      // primera página
    val cargandoMas: Boolean = false,  // páginas siguientes (scroll infinito)
    val error: String? = null,
    val categorias: List<Categoria> = emptyList(),
    val comunidades: List<Comunidad> = emptyList(),
) {
    val hayMas: Boolean get() = filtros.pagina < totalPaginas
}

/**
 * Lógica del catálogo (CatalogoView.vue de la web): búsqueda, filtros y paginación.
 * En lugar de botones "Anterior / Siguiente" la app carga la siguiente página al llegar al final.
 */
class CatalogoViewModel(private val repo: CatalogoRepository) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoCatalogo())
    val estado: StateFlow<EstadoCatalogo> = _estado.asStateFlow()

    private var trabajo: Job? = null

    init {
        cargarOpciones()
        cargar()
    }

    /** Categorías y comunidades para los filtros. Si fallan, el catálogo sigue funcionando. */
    private fun cargarOpciones() = viewModelScope.launch {
        (repo.categorias() as? Resultado.Exito)?.let { r -> _estado.update { it.copy(categorias = r.datos) } }
        (repo.comunidades() as? Resultado.Exito)?.let { r -> _estado.update { it.copy(comunidades = r.datos) } }
    }

    /** Carga la primera página con los filtros actuales. */
    fun cargar() {
        trabajo?.cancel()
        val filtros = _estado.value.filtros.copy(pagina = 1)
        _estado.update { it.copy(filtros = filtros, cargando = true, cargandoMas = false, error = null) }
        trabajo = viewModelScope.launch {
            when (val r = repo.productos(filtros)) {
                is Resultado.Exito -> _estado.update {
                    it.copy(
                        productos = r.datos.productos,
                        total = r.datos.total,
                        totalPaginas = r.datos.totalPaginas,
                        cargando = false,
                    )
                }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, error = r.textoCompleto) }
            }
        }
    }

    /** Siguiente página (se llama al llegar al final de la lista). */
    fun cargarMas() {
        val actual = _estado.value
        if (actual.cargando || actual.cargandoMas || !actual.hayMas || actual.error != null) return
        val filtros = actual.filtros.copy(pagina = actual.filtros.pagina + 1)
        _estado.update { it.copy(cargandoMas = true) }
        trabajo = viewModelScope.launch {
            when (val r = repo.productos(filtros)) {
                is Resultado.Exito -> _estado.update {
                    it.copy(
                        productos = it.productos + r.datos.productos,
                        filtros = filtros,
                        totalPaginas = r.datos.totalPaginas,
                        cargandoMas = false,
                    )
                }
                is Resultado.Error -> _estado.update { it.copy(cargandoMas = false) }
            }
        }
    }

    fun buscar(texto: String) {
        _estado.update { it.copy(filtros = it.filtros.copy(q = texto.trim().ifBlank { null })) }
        cargar()
    }

    fun elegirCategoria(slug: String?) {
        _estado.update { it.copy(filtros = it.filtros.copy(categoria = slug)) }
        cargar()
    }

    /** Lo que se eligió en la hoja de "Filtros". */
    fun aplicarFiltros(region: String?, comunidad: Long?, modo: String?, orden: String) {
        _estado.update {
            it.copy(filtros = it.filtros.copy(region = region, comunidad = comunidad, modo = modo, orden = orden))
        }
        cargar()
    }

    fun limpiarFiltros() {
        _estado.update { it.copy(filtros = FiltrosProductos()) }
        cargar()
    }
}