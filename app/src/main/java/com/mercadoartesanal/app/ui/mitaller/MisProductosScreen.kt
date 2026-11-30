package com.mercadoartesanal.app.ui.mitaller

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewModelScope
import com.mercadoartesanal.app.data.modelos.MiProducto
import com.mercadoartesanal.app.data.modelos.ModoVenta
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.repository.TallerRepository
import com.mercadoartesanal.app.ui.componentes.Aviso
import com.mercadoartesanal.app.ui.componentes.BarraSuperior
import com.mercadoartesanal.app.ui.componentes.BotonComprar
import com.mercadoartesanal.app.ui.componentes.DialogoConfirmar
import com.mercadoartesanal.app.ui.componentes.EstadoCarga
import com.mercadoartesanal.app.ui.componentes.EstadoVacio
import com.mercadoartesanal.app.ui.componentes.EtiquetaVenta
import com.mercadoartesanal.app.ui.componentes.FilaInterruptor
import com.mercadoartesanal.app.ui.componentes.FotoRemota
import com.mercadoartesanal.app.ui.componentes.MensajeError
import com.mercadoartesanal.app.ui.componentes.Pildora
import com.mercadoartesanal.app.ui.componentes.Tarjeta
import com.mercadoartesanal.app.ui.theme.Primario
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import com.mercadoartesanal.app.util.formatearPrecio
import kotlinx.coroutines.launch

enum class FiltroProductos { TODOS, ACTIVOS, INACTIVOS }

/** Lista de productos del taller (ProductosView.vue): ver, ocultar/mostrar y eliminar. */
class MisProductosViewModel(private val repo: TallerRepository) : ViewModel() {

    var productos by mutableStateOf<List<MiProducto>>(emptyList())
        private set
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var errorLista by mutableStateOf<String?>(null)
        private set
    var aviso by mutableStateOf<String?>(null)
        private set
    var filtro by mutableStateOf(FiltroProductos.TODOS)

    var porEliminar by mutableStateOf<MiProducto?>(null)
    var eliminando by mutableStateOf(false)
        private set
    var cambiandoId by mutableStateOf<Long?>(null)
        private set

    val visibles: List<MiProducto>
        get() = when (filtro) {
            FiltroProductos.TODOS -> productos
            FiltroProductos.ACTIVOS -> productos.filter { it.activo }
            FiltroProductos.INACTIVOS -> productos.filter { !it.activo }
        }

    fun cargar() {
        if (productos.isEmpty()) cargando = true
        error = null
        viewModelScope.launch {
            when (val r = repo.productos()) {
                is Resultado.Exito -> productos = r.datos
                is Resultado.Error -> error = r.textoCompleto
            }
            cargando = false
        }
    }

    /** Mostrar u ocultar del catálogo (cambia la pantalla de inmediato y regresa si falla) */
    fun cambiarVisible(producto: MiProducto, visible: Boolean) {
        if (cambiandoId != null) return
        cambiandoId = producto.id
        errorLista = null
        aviso = null
        productos = productos.map { if (it.id == producto.id) it.copy(activo = visible) else it }
        viewModelScope.launch {
            when (val r = repo.cambiarActivo(producto.id, visible)) {
                is Resultado.Exito -> aviso =
                    if (visible) "\"${producto.nombre}\" visible en el catálogo." else "\"${producto.nombre}\" oculto del catálogo."
                is Resultado.Error -> {
                    productos = productos.map { if (it.id == producto.id) it.copy(activo = producto.activo) else it }
                    errorLista = r.textoCompleto
                }
            }
            cambiandoId = null
        }
    }

    fun confirmarEliminar() {
        val objetivo = porEliminar ?: return
        if (eliminando) return
        eliminando = true
        errorLista = null
        aviso = null
        viewModelScope.launch {
            when (val r = repo.eliminarProducto(objetivo.id)) {
                is Resultado.Exito -> {
                    productos = productos.filterNot { it.id == objetivo.id }
                    aviso = "\"${objetivo.nombre}\" eliminado."
                }
                is Resultado.Error -> errorLista = r.textoCompleto
            }
            porEliminar = null
            eliminando = false
        }
    }
}

@Composable
fun MisProductosScreen(
    vm: MisProductosViewModel,
    onVolver: () -> Unit,
    irANuevo: () -> Unit,
    irAEditar: (id: Long) -> Unit,
) {
    // Recarga al regresar del formulario
    LifecycleResumeEffect(Unit) {
        vm.cargar()
        onPauseOrDispose { }
    }

    Column(Modifier.fillMaxSize()) {
        BarraSuperior(titulo = "Mis productos", onVolver = onVolver)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item { BotonComprar("+ Nuevo producto", irANuevo, grande = true) }

            when {
                vm.cargando -> item { EstadoCarga("Cargando tus productos…") }
                vm.error != null -> item { MensajeError(vm.error!!, onReintentar = vm::cargar) }
                vm.productos.isEmpty() -> item {
                    EstadoVacio("Todavía no tienes productos", "Crea tu primera pieza con el botón de arriba.")
                }
                else -> {
                    item {
                        val activos = vm.productos.count { it.activo }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item { Pildora("Todos (${vm.productos.size})", vm.filtro == FiltroProductos.TODOS, { vm.filtro = FiltroProductos.TODOS }) }
                            item { Pildora("Visibles ($activos)", vm.filtro == FiltroProductos.ACTIVOS, { vm.filtro = FiltroProductos.ACTIVOS }) }
                            item {
                                Pildora(
                                    "Ocultos (${vm.productos.size - activos})",
                                    vm.filtro == FiltroProductos.INACTIVOS,
                                    { vm.filtro = FiltroProductos.INACTIVOS },
                                )
                            }
                        }
                    }
                    vm.aviso?.let { item { Aviso(it) } }
                    vm.errorLista?.let { item { MensajeError(it) } }
                    items(vm.visibles, key = { it.id }) { producto ->
                        TarjetaMiProducto(
                            producto = producto,
                            cambiando = vm.cambiandoId == producto.id,
                            alCambiarVisible = { vm.cambiarVisible(producto, it) },
                            alEditar = { irAEditar(producto.id) },
                            alEliminar = { vm.porEliminar = producto },
                        )
                    }
                }
            }
        }
    }

    vm.porEliminar?.let { producto ->
        DialogoConfirmar(
            titulo = "¿Eliminar \"${producto.nombre}\"?",
            texto = "Dejará de aparecer en tu taller y en el catálogo. Los pedidos anteriores se conservan.",
            textoConfirmar = "Eliminar",
            alConfirmar = vm::confirmarEliminar,
            alCancelar = { vm.porEliminar = null },
            cargando = vm.eliminando,
        )
    }
}

@Composable
private fun TarjetaMiProducto(
    producto: MiProducto,
    cambiando: Boolean,
    alCambiarVisible: (Boolean) -> Unit,
    alEditar: () -> Unit,
    alEliminar: () -> Unit,
) {
    Tarjeta {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FotoRemota(producto.imagen, producto.nombre, Modifier.size(80.dp), esquinas = 14.dp, textoSinFoto = "Sin foto")
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                EtiquetaVenta(producto.modoVenta)
                Text(producto.nombre, style = MaterialTheme.typography.titleSmall, color = Texto)
                Text(
                    (if (producto.modoVenta == ModoVenta.TRATAR) "Desde " else "") + formatearPrecio(producto.precio),
                    style = MaterialTheme.typography.titleMedium,
                    color = Texto,
                )
                Text(
                    "${producto.categoria.nombre} · " +
                            (producto.stock?.let { "Existencia: $it" } ?: "Sobre pedido"),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario,
                )
            }
        }
        FilaInterruptor(
            texto = "Visible en el catálogo",
            activo = producto.activo,
            alCambiar = alCambiarVisible,
            enabled = !cambiando,
            modifier = Modifier.padding(top = 8.dp),
        )
        Row {
            TextButton(onClick = alEditar) { Text("Editar y fotos", color = Texto) }
            TextButton(onClick = alEliminar) { Text("Eliminar", color = Primario) }
        }
    }
}