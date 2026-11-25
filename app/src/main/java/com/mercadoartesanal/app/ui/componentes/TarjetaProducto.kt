package com.mercadoartesanal.app.ui.componentes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mercadoartesanal.app.data.modelos.ModoVenta
import com.mercadoartesanal.app.data.modelos.ProductoTarjeta
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import com.mercadoartesanal.app.util.formatearPrecio

/** Tarjeta del catálogo (TarjetaProducto.vue): foto 3:4, etiqueta, nombre, taller y precio. */
@Composable
fun TarjetaProducto(producto: ProductoTarjeta, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Box {
            FotoRemota(
                url = producto.imagen,
                descripcion = producto.nombre,
                esquinas = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f),
            )
            EtiquetaVenta(producto.modoVenta, Modifier.padding(8.dp))
        }
        Text(
            text = producto.nombre,
            style = MaterialTheme.typography.titleSmall,
            color = Texto,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 10.dp),
        )
        Text(
            text = "${producto.productor.nombreTaller}, ${producto.comunidad.nombre}",
            style = MaterialTheme.typography.bodySmall,
            color = TextoSecundario,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp),
        )
        Text(
            text = (if (producto.modoVenta == ModoVenta.TRATAR) "Desde " else "") + formatearPrecio(producto.precio),
            style = MaterialTheme.typography.titleMedium,
            color = Texto,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}