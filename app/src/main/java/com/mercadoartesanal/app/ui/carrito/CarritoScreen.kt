package com.mercadoartesanal.app.ui.carrito

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mercadoartesanal.app.data.carrito.Carrito
import com.mercadoartesanal.app.data.carrito.ItemCarrito
import com.mercadoartesanal.app.ui.componentes.BotonComprar
import com.mercadoartesanal.app.ui.componentes.EstadoVacio
import com.mercadoartesanal.app.ui.componentes.FilaDato
import com.mercadoartesanal.app.ui.componentes.FotoRemota
import com.mercadoartesanal.app.ui.componentes.Tarjeta
import com.mercadoartesanal.app.ui.theme.Linea
import com.mercadoartesanal.app.ui.theme.Superficie
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import com.mercadoartesanal.app.util.formatearPrecio

/** Pestaña "Carrito" (CarritoView.vue). Lee el carrito directo: no necesita ViewModel. */
@Composable
fun CarritoScreen(
    carrito: Carrito,
    irAProducto: (slug: String) -> Unit,
    irACatalogo: () -> Unit,
    continuar: () -> Unit,
) {
    val items by carrito.items.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val mostrarError: (String?) -> Unit = { error ->
        if (error != null) Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item { Text("Tu carrito", style = MaterialTheme.typography.headlineLarge, color = Texto) }

        if (items.isEmpty()) {
            item {
                EstadoVacio(
                    titulo = "Tu carrito está vacío",
                    texto = "Agrega piezas de precio fijo desde el catálogo.",
                    textoBoton = "Ver piezas",
                    onBoton = irACatalogo,
                )
            }
            return@LazyColumn
        }

        item {
            Text(
                "Taller: ${items.first().nombreTaller} · Cada compra es con un solo taller.",
                style = MaterialTheme.typography.bodySmall,
                color = TextoSecundario,
            )
        }

        items(items, key = { it.productoId }) { item ->
            FilaCarrito(
                item = item,
                alAbrir = { irAProducto(item.slug) },
                alCambiar = { nueva -> mostrarError(carrito.cambiarCantidad(item.productoId, nueva)) },
                alQuitar = { carrito.quitar(item.productoId) },
            )
        }

        item {
            Tarjeta {
                FilaDato("Subtotal", formatearPrecio(items.sumOf { it.subtotal }), destacado = true)
                Text(
                    "El envío se calcula en el siguiente paso.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                BotonComprar("Continuar al pago", continuar, grande = true)
                TextButton(onClick = { carrito.vaciar() }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Vaciar carrito", color = TextoSecundario)
                }
            }
        }
    }
}

@Composable
private fun FilaCarrito(
    item: ItemCarrito,
    alAbrir: () -> Unit,
    alCambiar: (Int) -> Unit,
    alQuitar: () -> Unit,
) {
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            FotoRemota(
                url = item.imagen,
                descripcion = item.nombre,
                esquinas = 14.dp,
                modifier = Modifier
                    .size(84.dp)
                    .clickable(onClick = alAbrir),
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(item.nombre, style = MaterialTheme.typography.titleSmall, color = Texto, maxLines = 2)
                Text(formatearPrecio(item.precio), style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Superficie)
                            .border(1.dp, Linea, CircleShape),
                    ) {
                        IconButton(onClick = { alCambiar(item.cantidad - 1) }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Filled.Remove, contentDescription = "Quitar uno", modifier = Modifier.size(18.dp))
                        }
                        Text("${item.cantidad}", style = MaterialTheme.typography.labelLarge)
                        IconButton(
                            onClick = { alCambiar(item.cantidad + 1) },
                            enabled = item.stock == null || item.cantidad < item.stock,
                            modifier = Modifier.size(36.dp),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Agregar uno", modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(onClick = alQuitar) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Quitar del carrito", tint = TextoSecundario)
                    }
                }
            }
            Text(formatearPrecio(item.subtotal), style = MaterialTheme.typography.titleSmall, color = Texto)
        }
        HorizontalDivider(color = Linea, modifier = Modifier.padding(top = 14.dp))
    }
}