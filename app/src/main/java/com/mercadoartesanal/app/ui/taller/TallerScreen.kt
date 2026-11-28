package com.mercadoartesanal.app.ui.taller

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mercadoartesanal.app.data.modelos.Taller
import com.mercadoartesanal.app.ui.componentes.BarraSuperior
import com.mercadoartesanal.app.ui.componentes.BotonWhatsApp
import com.mercadoartesanal.app.ui.componentes.EstadoCarga
import com.mercadoartesanal.app.ui.componentes.EstadoVacio
import com.mercadoartesanal.app.ui.componentes.FotoRemota
import com.mercadoartesanal.app.ui.componentes.Inicial
import com.mercadoartesanal.app.ui.componentes.MensajeError
import com.mercadoartesanal.app.ui.componentes.TarjetaProducto
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import com.mercadoartesanal.app.util.abrirEnlace

@Composable
fun TallerScreen(vm: TallerViewModel, onVolver: () -> Unit, irAProducto: (slug: String) -> Unit) {
    val estado by vm.estado.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        BarraSuperior(titulo = "Taller", onVolver = onVolver)

        val taller = estado.taller
        when {
            estado.cargando -> EstadoCarga("Cargando taller…")
            estado.error != null -> MensajeError(estado.error!!, onReintentar = vm::cargar)
            taller != null -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) { PerfilTaller(taller) }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text("Piezas del taller", style = MaterialTheme.typography.titleLarge, color = Texto)
                }

                if (estado.productos.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EstadoVacio("Sin piezas por ahora", "Este taller todavía no publica piezas.")
                    }
                }
                items(estado.productos, key = { it.id }) { producto ->
                    TarjetaProducto(producto, onClick = { irAProducto(producto.slug) })
                }
            }
        }
    }
}

@Composable
private fun PerfilTaller(taller: Taller) {
    val context = LocalContext.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (taller.fotoUrl != null) {
            FotoRemota(taller.fotoUrl, taller.artesano, Modifier.size(96.dp), esquinas = 48.dp, textoSinFoto = "")
        } else {
            Inicial(taller.artesano ?: taller.nombreTaller, tamano = 96.dp)
        }
        Text(taller.nombreTaller, style = MaterialTheme.typography.headlineMedium, color = Texto)
        taller.artesano?.let {
            Text("Maestro(a): $it", style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
        }
        Text(
            listOfNotNull(taller.comunidad.nombre, taller.comunidad.municipio, taller.comunidad.region)
                .distinct().joinToString(", "),
            style = MaterialTheme.typography.bodySmall,
            color = TextoSecundario,
        )
        taller.biografia?.let {
            Text(it, style = MaterialTheme.typography.bodyLarge, color = Texto)
        }
        taller.whatsapp?.let { numero ->
            BotonWhatsApp(
                texto = "Escribir por WhatsApp",
                onClick = { abrirEnlace(context, "https://wa.me/$numero") },
            )
        }
    }
}