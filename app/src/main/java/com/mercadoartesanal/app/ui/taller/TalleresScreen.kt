package com.mercadoartesanal.app.ui.taller

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mercadoartesanal.app.data.modelos.Taller
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.repository.CatalogoRepository
import com.mercadoartesanal.app.ui.componentes.EstadoCarga
import com.mercadoartesanal.app.ui.componentes.EstadoVacio
import com.mercadoartesanal.app.ui.componentes.FotoRemota
import com.mercadoartesanal.app.ui.componentes.Inicial
import com.mercadoartesanal.app.ui.componentes.MensajeError
import com.mercadoartesanal.app.ui.componentes.Pildora
import com.mercadoartesanal.app.ui.componentes.Tarjeta
import com.mercadoartesanal.app.ui.theme.Primario
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import kotlinx.coroutines.launch

/** Lista pública de talleres aprobados (TalleresView.vue de la web) */
class TalleresViewModel(private val repo: CatalogoRepository) : ViewModel() {

    var talleres by mutableStateOf<List<Taller>>(emptyList())
        private set
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var region by mutableStateOf<String?>(null)

    /** Solo las regiones que tienen talleres */
    val regiones: List<String> get() = talleres.map { it.comunidad.region }.distinct().sorted()

    val visibles: List<Taller> get() = if (region == null) talleres else talleres.filter { it.comunidad.region == region }

    init {
        cargar()
    }

    fun cargar() {
        cargando = true
        error = null
        viewModelScope.launch {
            when (val r = repo.talleres()) {
                is Resultado.Exito -> talleres = r.datos
                is Resultado.Error -> error = r.textoCompleto
            }
            cargando = false
        }
    }
}

@Composable
fun TalleresScreen(vm: TalleresViewModel, irATaller: (id: Long) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("LAS MANOS DETRÁS DE CADA PIEZA", style = MaterialTheme.typography.labelMedium, color = Primario)
                Text("Talleres", style = MaterialTheme.typography.headlineLarge, color = Texto)
                Text(
                    "Conoce a las familias artesanas de Oaxaca y compra directo a su taller.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario,
                )
            }
        }

        when {
            vm.cargando -> item { EstadoCarga("Cargando talleres…") }
            vm.error != null -> item { MensajeError(vm.error!!, onReintentar = vm::cargar) }
            vm.talleres.isEmpty() -> item { EstadoVacio("Sin talleres por ahora", "Pronto habrá talleres aprobados.") }
            else -> {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item { Pildora("Todas las regiones", vm.region == null, onClick = { vm.region = null }) }
                        items(vm.regiones) { r -> Pildora(r, vm.region == r, onClick = { vm.region = r }) }
                    }
                }
                item {
                    val n = vm.visibles.size
                    Text(
                        "$n ${if (n == 1) "taller" else "talleres"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextoSecundario,
                    )
                }
                items(vm.visibles, key = { it.id }) { taller ->
                    TarjetaTaller(taller, onClick = { irATaller(taller.id) })
                }
            }
        }
    }
}

@Composable
private fun TarjetaTaller(taller: Taller, onClick: () -> Unit) {
    Tarjeta(Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            if (taller.fotoUrl != null) {
                FotoRemota(taller.fotoUrl, taller.nombreTaller, Modifier.size(64.dp), esquinas = 32.dp, textoSinFoto = "")
            } else {
                Inicial(taller.nombreTaller, tamano = 64.dp)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(taller.nombreTaller, style = MaterialTheme.typography.titleMedium, color = Texto)
                taller.artesano?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                }
                Text(
                    "${taller.comunidad.nombre}, ${taller.comunidad.region}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario,
                )
                taller.biografia?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Texto,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                val piezas = taller.totalProductos ?: 0
                Text(
                    "$piezas ${if (piezas == 1) "pieza" else "piezas"} →",
                    style = MaterialTheme.typography.labelMedium,
                    color = Texto,
                )
            }
        }
    }
}