package com.mercadoartesanal.app.ui.mitaller

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mercadoartesanal.app.data.modelos.ConsultaItem
import com.mercadoartesanal.app.data.modelos.ConsultasTaller
import com.mercadoartesanal.app.data.modelos.OrigenConsulta
import com.mercadoartesanal.app.data.modelos.ResumenConsultaProducto
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.repository.TallerRepository
import com.mercadoartesanal.app.ui.componentes.BarraSuperior
import com.mercadoartesanal.app.ui.componentes.EstadoCarga
import com.mercadoartesanal.app.ui.componentes.EstadoVacio
import com.mercadoartesanal.app.ui.componentes.Insignia
import com.mercadoartesanal.app.ui.componentes.MensajeError
import com.mercadoartesanal.app.ui.componentes.Tarjeta
import com.mercadoartesanal.app.ui.componentes.TipoInsignia
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import com.mercadoartesanal.app.ui.theme.WhatsApp
import com.mercadoartesanal.app.util.formatearFecha
import kotlinx.coroutines.launch

/** Consultas por WhatsApp que recibió el taller (ConsultasView.vue). */
class ConsultasViewModel(private val repo: TallerRepository) : ViewModel() {

    var datos by mutableStateOf(ConsultasTaller(0, emptyList(), emptyList()))
        private set
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    /** Producto elegido para ver solo sus consultas (null = todas) */
    var productoFiltro by mutableStateOf<Long?>(null)
        private set

    init {
        cargar()
    }

    fun cargar() {
        cargando = true
        error = null
        viewModelScope.launch {
            when (val r = repo.consultas(productoFiltro)) {
                is Resultado.Exito -> datos = r.datos
                is Resultado.Error -> error = r.textoCompleto
            }
            cargando = false
        }
    }

    fun elegirProducto(id: Long) {
        productoFiltro = if (productoFiltro == id) null else id
        cargar()
    }
}

@Composable
fun ConsultasScreen(vm: ConsultasViewModel, onVolver: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        BarraSuperior(titulo = "Consultas", onVolver = onVolver)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            when {
                vm.cargando && vm.datos.total == 0 -> item { EstadoCarga("Cargando consultas…") }
                vm.error != null -> item { MensajeError(vm.error!!, onReintentar = vm::cargar) }
                vm.datos.total == 0 -> item {
                    EstadoVacio(
                        "Todavía no tienes consultas",
                        "Cuando alguien te escriba por WhatsApp desde la web o la app, aparecerá aquí.",
                    )
                }
                else -> {
                    item {
                        Tarjeta {
                            Text("${vm.datos.total}", style = MaterialTheme.typography.headlineLarge, color = WhatsApp)
                            Text("consultas por WhatsApp en total", style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
                        }
                    }
                    item {
                        Text("Por producto", style = MaterialTheme.typography.titleLarge, color = Texto)
                        Text("Toca uno para ver solo sus consultas.", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                    }
                    items(vm.datos.porProducto, key = { "p${it.productoId}" }) { resumen ->
                        FilaResumen(resumen, elegido = vm.productoFiltro == resumen.productoId, onClick = { vm.elegirProducto(resumen.productoId) })
                    }
                    item {
                        Text(
                            if (vm.productoFiltro == null) "Consultas recientes" else "Consultas del producto",
                            style = MaterialTheme.typography.titleLarge,
                            color = Texto,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                    if (vm.cargando) item { EstadoCarga() }
                    items(vm.datos.consultas, key = { "c${it.id}" }) { FilaConsulta(it) }
                }
            }
        }
    }
}

@Composable
private fun FilaResumen(resumen: ResumenConsultaProducto, elegido: Boolean, onClick: () -> Unit) {
    Tarjeta(Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(resumen.nombre, style = MaterialTheme.typography.titleSmall, color = Texto)
                Text(
                    "Precio a tratar: ${resumen.botonTratar} · Dudas: ${resumen.linkDudas}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario,
                )
            }
            Text("${resumen.total}", style = MaterialTheme.typography.titleLarge, color = Texto)
        }
        if (elegido) Insignia("Viendo este producto", TipoInsignia.NEUTRO, Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun FilaConsulta(consulta: ConsultaItem) {
    Tarjeta {
        Text(consulta.producto.nombre, style = MaterialTheme.typography.labelLarge, color = Texto)
        Text(
            listOf(
                if (consulta.origen == OrigenConsulta.BOTON_TRATAR) "Precio a tratar" else "Duda en producto",
                if (consulta.canal == "app") "desde la app" else "desde la web",
                consulta.usuario?.nombre ?: "sin sesión",
            ).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = TextoSecundario,
        )
        Text(formatearFecha(consulta.creadoEn), style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
    }
}