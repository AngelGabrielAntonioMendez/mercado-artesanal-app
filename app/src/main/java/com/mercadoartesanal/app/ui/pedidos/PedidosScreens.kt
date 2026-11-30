package com.mercadoartesanal.app.ui.pedidos

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.mercadoartesanal.app.data.modelos.Estados
import com.mercadoartesanal.app.data.modelos.Pedido
import com.mercadoartesanal.app.data.modelos.TipoEntrega
import com.mercadoartesanal.app.ui.componentes.BarraSuperior
import com.mercadoartesanal.app.ui.componentes.BotonComprar
import com.mercadoartesanal.app.ui.componentes.BotonSecundario
import com.mercadoartesanal.app.ui.componentes.EstadoCarga
import com.mercadoartesanal.app.ui.componentes.EstadoVacio
import com.mercadoartesanal.app.ui.componentes.FilaDato
import com.mercadoartesanal.app.ui.componentes.FotoRemota
import com.mercadoartesanal.app.ui.componentes.Insignia
import com.mercadoartesanal.app.ui.componentes.MensajeError
import com.mercadoartesanal.app.ui.componentes.Tarjeta
import com.mercadoartesanal.app.ui.componentes.TipoInsignia
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import com.mercadoartesanal.app.util.abrirEnlace
import com.mercadoartesanal.app.util.formatearFecha
import com.mercadoartesanal.app.util.formatearPrecio

private fun tipoEstadoPedido(estado: String) = when (estado) {
    "pagado", "entregado" -> TipoInsignia.EXITO
    "cancelado" -> TipoInsignia.ERROR
    else -> TipoInsignia.NEUTRO
}

private fun tipoEstadoPago(estado: String) = when (estado) {
    "aprobado" -> TipoInsignia.EXITO
    "rechazado" -> TipoInsignia.ERROR
    else -> TipoInsignia.NEUTRO
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InsigniasPedido(pedido: Pedido) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Insignia(Estados.pedido(pedido.estado), tipoEstadoPedido(pedido.estado))
        pedido.estadoPago?.let { Insignia("Pago: ${Estados.pago(it)}", tipoEstadoPago(it)) }
    }
}

// ======================= Mis compras =======================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedidosScreen(
    vm: PedidosViewModel,
    haySesion: Boolean,
    irALogin: () -> Unit,
    irAPedido: (id: Long) -> Unit,
) {
    // Recarga cada vez que la pantalla se muestra (por ejemplo al regresar de Mercado Pago)
    LifecycleResumeEffect(haySesion) {
        if (haySesion) vm.cargar()
        onPauseOrDispose { }
    }

    if (!haySesion) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Mis compras", style = MaterialTheme.typography.headlineLarge, color = Texto)
            EstadoVacio(
                titulo = "Inicia sesión",
                texto = "Entra a tu cuenta para ver tus pedidos.",
                textoBoton = "Iniciar sesión",
                onBoton = irALogin,
            )
        }
        return
    }

    PullToRefreshBox(
        isRefreshing = vm.cargando && vm.pedidos.isNotEmpty(),
        onRefresh = vm::cargar,
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item { Text("Mis compras", style = MaterialTheme.typography.headlineLarge, color = Texto) }
            when {
                vm.cargando && vm.pedidos.isEmpty() -> item { EstadoCarga("Cargando tus pedidos…") }
                vm.error != null -> item { MensajeError(vm.error!!, onReintentar = vm::cargar) }
                vm.pedidos.isEmpty() -> item {
                    EstadoVacio("Todavía no tienes compras", "Cuando compres una pieza aparecerá aquí.")
                }
                else -> items(vm.pedidos, key = { it.id }) { pedido ->
                    Tarjeta(Modifier.clickable { irAPedido(pedido.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Pedido #${pedido.id}", style = MaterialTheme.typography.titleMedium, color = Texto)
                                Text(
                                    "${pedido.productor.nombreTaller} · ${formatearFecha(pedido.creadoEn)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextoSecundario,
                                )
                            }
                            Text(formatearPrecio(pedido.total), style = MaterialTheme.typography.titleMedium, color = Texto)
                        }
                        Column(Modifier.padding(top = 10.dp)) { InsigniasPedido(pedido) }
                    }
                }
            }
        }
    }
}

// ======================= Detalle del pedido =======================

@Composable
fun PedidoDetalleScreen(vm: PedidoDetalleViewModel, onVolver: () -> Unit) {
    val context = LocalContext.current

    LifecycleResumeEffect(Unit) {
        vm.cargar()
        onPauseOrDispose { }
    }

    Column(Modifier.fillMaxSize()) {
        BarraSuperior(titulo = "Pedido", onVolver = onVolver)

        val pedido = vm.pedido
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            when {
                vm.cargando -> EstadoCarga()
                vm.error != null && pedido == null -> MensajeError(vm.error!!, onReintentar = vm::cargar)
                pedido != null -> {
                    Column {
                        Text("Pedido #${pedido.id}", style = MaterialTheme.typography.headlineLarge, color = Texto)
                        Text(formatearFecha(pedido.creadoEn), style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                    }
                    InsigniasPedido(pedido)

                    if (pedido.estado == Estados.PENDIENTE_PAGO) {
                        vm.errorPago?.let { MensajeError(it) }
                        BotonComprar(
                            texto = "Pagar con Mercado Pago",
                            onClick = { vm.pagar { url -> abrirEnlace(context, url) } },
                            cargando = vm.pagando,
                            grande = true,
                        )
                        BotonSecundario("Ya pagué, actualizar", vm::cargar)
                    }

                    Tarjeta {
                        Text("Taller", style = MaterialTheme.typography.titleMedium)
                        Text(pedido.productor.nombreTaller, style = MaterialTheme.typography.bodyLarge)
                    }

                    Tarjeta {
                        Text("Productos", style = MaterialTheme.typography.titleMedium)
                        pedido.productos.orEmpty().forEach { item ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(top = 12.dp),
                            ) {
                                FotoRemota(item.imagen, item.nombreProducto, Modifier.size(56.dp), esquinas = 12.dp)
                                Column(Modifier.weight(1f)) {
                                    Text(item.nombreProducto, style = MaterialTheme.typography.labelLarge, color = Texto)
                                    Text(
                                        "${formatearPrecio(item.precioUnitario)} × ${item.cantidad}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextoSecundario,
                                    )
                                }
                                Text(formatearPrecio(item.subtotal), style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    pedido.envio?.let { envio ->
                        Tarjeta {
                            Text("Entrega", style = MaterialTheme.typography.titleMedium)
                            Text(TipoEntrega.etiqueta(envio.tipo), style = MaterialTheme.typography.bodyLarge)
                            if (envio.tipo != TipoEntrega.RECOGER && envio.destinatario != null) {
                                Text(
                                    listOfNotNull(
                                        envio.destinatario,
                                        envio.calle,
                                        "${envio.colonia}, ${envio.ciudad}",
                                        "${envio.entidadFederativa} ${envio.cp}",
                                        envio.telefono?.let { "Tel: $it" },
                                    ).joinToString("\n"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextoSecundario,
                                    modifier = Modifier.padding(top = 6.dp),
                                )
                            }
                            envio.paqueteria?.let {
                                Text("$it — ${envio.servicio.orEmpty()}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp))
                            }
                            envio.guia?.let { Text("Guía: $it", style = MaterialTheme.typography.bodyMedium) }
                            envio.trackingUrl?.let { url ->
                                BotonSecundario("Rastrear envío", { abrirEnlace(context, url) }, Modifier.padding(top = 8.dp))
                            }
                            envio.estadoEnvio?.let {
                                Insignia(
                                    Estados.envio(it),
                                    if (it == "entregado") TipoInsignia.EXITO else TipoInsignia.NEUTRO,
                                    Modifier.padding(top = 10.dp),
                                )
                            }
                        }
                    }

                    pedido.nota?.let {
                        Tarjeta {
                            Text("Nota", style = MaterialTheme.typography.titleMedium)
                            Text(it, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    Tarjeta {
                        FilaDato("Subtotal", formatearPrecio(pedido.subtotal))
                        if (pedido.costoEnvio > 0) FilaDato("Envío", formatearPrecio(pedido.costoEnvio))
                        FilaDato("Total", formatearPrecio(pedido.total), destacado = true)
                    }
                }
            }
        }
    }
}