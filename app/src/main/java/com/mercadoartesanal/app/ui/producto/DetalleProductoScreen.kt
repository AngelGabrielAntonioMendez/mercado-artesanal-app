package com.mercadoartesanal.app.ui.producto

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.mercadoartesanal.app.data.modelos.ModoVenta
import com.mercadoartesanal.app.data.modelos.OrigenConsulta
import com.mercadoartesanal.app.data.modelos.ProductoDetalle
import com.mercadoartesanal.app.ui.componentes.BarraSuperior
import com.mercadoartesanal.app.ui.componentes.BotonComprar
import com.mercadoartesanal.app.ui.componentes.BotonWhatsApp
import com.mercadoartesanal.app.ui.componentes.EstadoCarga
import com.mercadoartesanal.app.ui.componentes.EtiquetaVenta
import com.mercadoartesanal.app.ui.componentes.FilaDato
import com.mercadoartesanal.app.ui.componentes.FotoRemota
import com.mercadoartesanal.app.ui.componentes.Inicial
import com.mercadoartesanal.app.ui.componentes.MensajeError
import com.mercadoartesanal.app.ui.componentes.Tarjeta
import com.mercadoartesanal.app.ui.theme.Linea
import com.mercadoartesanal.app.ui.theme.Primario
import com.mercadoartesanal.app.ui.theme.Superficie
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import com.mercadoartesanal.app.ui.theme.WhatsApp
import com.mercadoartesanal.app.util.abrirEnlace
import com.mercadoartesanal.app.util.formatearPrecio
import kotlinx.coroutines.launch

@Composable
fun DetalleProductoScreen(
    vm: DetalleProductoViewModel,
    onVolver: () -> Unit,
    irATaller: (id: Long) -> Unit,
    irACarrito: () -> Unit,
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val avisos = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Scaffold(
        topBar = { BarraSuperior(titulo = "", onVolver = onVolver) },
        snackbarHost = { SnackbarHost(avisos) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { relleno ->
        val producto = estado.producto
        Box(Modifier.padding(relleno)) {
            when {
                estado.cargando -> EstadoCarga("Cargando información de la pieza…")
                estado.error != null -> MensajeError(estado.error!!, Modifier.padding(16.dp), onReintentar = vm::cargar)
                producto != null -> ContenidoDetalle(
                    producto = producto,
                    estado = estado,
                    alCambiarCantidad = vm::cambiarCantidad,
                    alAgregar = {
                        val error = vm.agregarAlCarrito()
                        scope.launch {
                            if (error != null) {
                                avisos.showSnackbar(error)
                            } else {
                                val r = avisos.showSnackbar(
                                    message = "Se agregaron ${estado.cantidad} pieza(s) a tu carrito.",
                                    actionLabel = "Ver carrito",
                                )
                                if (r == SnackbarResult.ActionPerformed) irACarrito()
                            }
                        }
                    },
                    alConsultar = { origen -> vm.consultarWhatsApp(origen) { url -> abrirEnlace(context, url) } },
                    irATaller = { irATaller(producto.productor.id) },
                )
            }
        }
    }
}

@Composable
private fun ContenidoDetalle(
    producto: ProductoDetalle,
    estado: EstadoDetalle,
    alCambiarCantidad: (Int) -> Unit,
    alAgregar: () -> Unit,
    alConsultar: (origen: String) -> Unit,
    irATaller: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Galeria(producto)

        // Taller · comunidad
        Text(
            text = "${producto.productor.nombreTaller} · ${producto.comunidad.nombre}, ${producto.comunidad.region}",
            style = MaterialTheme.typography.bodyMedium,
            color = TextoSecundario,
            modifier = Modifier.clickable(onClick = irATaller),
        )
        Text(producto.nombre, style = MaterialTheme.typography.headlineLarge, color = Texto)

        // Precio y stock
        Column {
            Text(
                text = (if (producto.modoVenta == ModoVenta.TRATAR) "Desde " else "") + formatearPrecio(producto.precio),
                style = MaterialTheme.typography.headlineMedium,
                color = Texto,
            )
            if (producto.modoVenta == ModoVenta.FIJO) {
                val stock = producto.stock ?: 0
                Text(
                    text = if (stock > 0) "$stock disponible(s) en taller" else "Agotado temporalmente",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (stock > 0) TextoSecundario else Primario,
                )
            }
        }

        // Acciones: un solo botón principal (rojo para comprar o verde para WhatsApp)
        if (producto.modoVenta == ModoVenta.FIJO) {
            SelectorCantidad(estado.cantidad, estado.maximo, alCambiarCantidad)
            BotonComprar(
                texto = "Agregar al carrito",
                onClick = alAgregar,
                enabled = (producto.stock ?: 0) > 0,
                grande = true,
            )
            TextButton(onClick = { alConsultar(OrigenConsulta.LINK_DUDAS) }, enabled = !estado.enviandoConsulta) {
                Text(
                    "¿Dudas? Pregúntale a ${producto.productor.artesano ?: "el taller"} por WhatsApp",
                    style = MaterialTheme.typography.labelMedium,
                    color = WhatsApp,
                )
            }
        } else {
            BotonWhatsApp(
                texto = "Consultar por WhatsApp",
                onClick = { alConsultar(OrigenConsulta.BOTON_TRATAR) },
                cargando = estado.enviandoConsulta,
                grande = true,
            )
            Text(
                "Esta pieza se elabora por encargo o a la medida. Contacta directamente al taller " +
                        "para acordar acabados, tiempo y precio.",
                style = MaterialTheme.typography.bodySmall,
                color = TextoSecundario,
            )
        }

        HorizontalDivider(color = Linea)

        producto.descripcion?.takeIf { it.isNotBlank() }?.let {
            Text("Sobre esta pieza", style = MaterialTheme.typography.titleLarge, color = Texto)
            Text(it, style = MaterialTheme.typography.bodyLarge, color = Texto)
        }

        FichaTecnica(producto)
        TarjetaTaller(producto, irATaller)
    }
}

@Composable
private fun Galeria(producto: ProductoDetalle) {
    val imagenes = producto.imagenes.orEmpty()
    val paginas = rememberPagerState { imagenes.size.coerceAtLeast(1) }
    val scope = rememberCoroutineScope()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box {
            HorizontalPager(
                state = paginas,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(18.dp)),
            ) { pagina ->
                FotoRemota(
                    url = imagenes.getOrNull(pagina)?.url,
                    descripcion = producto.nombre,
                    textoSinFoto = "Foto no disponible",
                    modifier = Modifier.fillMaxSize(),
                )
            }
            EtiquetaVenta(producto.modoVenta, Modifier.padding(12.dp))
        }

        // Miniaturas si hay más de una foto
        if (imagenes.size > 1) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(imagenes) { indice, imagen ->
                    AsyncImage(
                        model = imagen.url,
                        contentDescription = "Foto ${indice + 1}",
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = 2.dp,
                                color = if (paginas.currentPage == indice) Texto else Linea,
                                shape = RoundedCornerShape(12.dp),
                            )
                            .clickable { scope.launch { paginas.animateScrollToPage(indice) } },
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectorCantidad(cantidad: Int, maximo: Int, alCambiar: (Int) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(CircleShape)
            .background(Superficie)
            .border(1.dp, Linea, CircleShape),
    ) {
        IconButton(onClick = { alCambiar(-1) }, enabled = cantidad > 1) {
            Icon(Icons.Filled.Remove, contentDescription = "Disminuir cantidad")
        }
        Text(
            "$cantidad",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
        IconButton(onClick = { alCambiar(1) }, enabled = cantidad < maximo) {
            Icon(Icons.Filled.Add, contentDescription = "Aumentar cantidad")
        }
    }
}

@Composable
private fun FichaTecnica(producto: ProductoDetalle) {
    val medidas = producto.medidasCm
    val hayMedidas = medidas != null && (medidas.alto != null || medidas.ancho != null || medidas.largo != null)
    fun cm(valor: Double?) = valor?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: "—"

    Text("Ficha técnica", style = MaterialTheme.typography.titleLarge, color = Texto)
    Column {
        FilaDato("Rama artesanal", producto.categoria.nombre)
        producto.material?.let { FilaDato("Materiales", it) }
        producto.tecnica?.let { FilaDato("Técnica", it) }
        if (hayMedidas) FilaDato("Dimensiones", "${cm(medidas?.alto)} × ${cm(medidas?.ancho)} × ${cm(medidas?.largo)} cm")
        producto.pesoG?.let { FilaDato("Peso estimado", "$it g") }
    }
}

@Composable
private fun TarjetaTaller(producto: ProductoDetalle, irATaller: () -> Unit) {
    val taller = producto.productor
    Tarjeta {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            if (taller.fotoUrl != null) {
                FotoRemota(taller.fotoUrl, taller.artesano, Modifier.size(56.dp), esquinas = 28.dp, textoSinFoto = "")
            } else {
                Inicial(taller.artesano ?: taller.nombreTaller, tamano = 56.dp)
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                Text(taller.nombreTaller, style = MaterialTheme.typography.titleMedium, color = Texto)
                taller.artesano?.let {
                    Text("Maestro(a): $it", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                }
                taller.biografia?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = Texto, maxLines = 4)
                }
                Text(
                    "Conoce la historia del taller →",
                    style = MaterialTheme.typography.labelMedium,
                    color = Texto,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clickable(onClick = irATaller),
                )
            }
        }
    }
}