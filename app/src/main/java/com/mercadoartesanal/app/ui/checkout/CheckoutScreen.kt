package com.mercadoartesanal.app.ui.checkout

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mercadoartesanal.app.data.modelos.TipoEntrega
import com.mercadoartesanal.app.ui.componentes.BarraSuperior
import com.mercadoartesanal.app.ui.componentes.BotonComprar
import com.mercadoartesanal.app.ui.componentes.BotonSecundario
import com.mercadoartesanal.app.ui.componentes.CampoTexto
import com.mercadoartesanal.app.ui.componentes.EstadoCarga
import com.mercadoartesanal.app.ui.componentes.EstadoVacio
import com.mercadoartesanal.app.ui.componentes.FilaDato
import com.mercadoartesanal.app.ui.componentes.GrupoPildoras
import com.mercadoartesanal.app.ui.componentes.MensajeError
import com.mercadoartesanal.app.ui.componentes.Tarjeta
import com.mercadoartesanal.app.ui.theme.Linea
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import com.mercadoartesanal.app.util.abrirEnlace
import com.mercadoartesanal.app.util.formatearPrecio

@Composable
fun CheckoutScreen(
    vm: CheckoutViewModel,
    onVolver: () -> Unit,
    alCrearPedido: (pedidoId: Long) -> Unit,
) {
    val context = LocalContext.current
    val items = vm.items

    Column(Modifier.fillMaxSize()) {
        BarraSuperior(titulo = "Pagar", onVolver = onVolver)

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
        ) {
            when {
                vm.cargando -> EstadoCarga("Cargando opciones de entrega…")
                vm.error != null -> MensajeError(vm.error!!, onReintentar = vm::cargar)
                items.isEmpty() -> EstadoVacio("Tu carrito está vacío", "Agrega piezas para poder pagar.")
                else -> {
                    // ---- Resumen ----
                    Tarjeta {
                        Text("Tu pedido", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Taller: ${items.first().nombreTaller}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextoSecundario,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                        items.forEach { FilaDato("${it.nombre} ×${it.cantidad}", formatearPrecio(it.subtotal)) }
                        FilaDato("Subtotal", formatearPrecio(vm.subtotal), destacado = true)
                    }

                    // ---- Entrega ----
                    Text("Entrega", style = MaterialTheme.typography.titleLarge)
                    if (vm.opciones.isEmpty()) {
                        EstadoVacio("Sin opciones de entrega", "Este taller no tiene opciones de entrega configuradas.")
                    }
                    vm.opciones.forEach { opcion ->
                        val costo = when (opcion.tipo) {
                            TipoEntrega.RECOGER -> "Gratis"
                            TipoEntrega.COSTO_FIJO -> formatearPrecio(opcion.costoFijo ?: 0.0)
                            else -> "Se cotiza con tu código postal"
                        }
                        OpcionSeleccionable(
                            titulo = TipoEntrega.etiqueta(opcion.tipo),
                            detalle = listOfNotNull(costo, opcion.instrucciones).joinToString("\n"),
                            seleccionada = vm.seleccionada?.id == opcion.id,
                            onClick = { vm.elegir(opcion) },
                        )
                    }

                    // ---- Dirección ----
                    if (vm.necesitaDireccion) {
                        Text("Dirección de envío", style = MaterialTheme.typography.titleLarge)
                        CampoTexto(vm.destinatario, { vm.destinatario = it }, "Destinatario")
                        CampoTexto(vm.telefono, { vm.telefono = it.filter(Char::isDigit) }, "Teléfono", teclado = KeyboardType.Phone)
                        CampoTexto(
                            vm.cp, vm::cambiarCp, "Código postal",
                            teclado = KeyboardType.Number,
                            ayuda = when {
                                vm.consultandoCp -> "Buscando código postal…"
                                vm.avisoCp != null -> null
                                else -> "Con el código postal se llenan el estado, la ciudad y la colonia"
                            },
                            error = vm.avisoCp,
                        )
                        CampoTexto(vm.calle, { vm.calle = it }, "Calle y número")
                        if (vm.colonias.isNotEmpty()) {
                            GrupoPildoras<String?>(
                                titulo = "Colonia",
                                opciones = vm.colonias.map { it to it } + (null to "Otra"),
                                seleccion = if (vm.otraColonia) null else vm.colonia.ifBlank { "" },
                                alElegir = vm::elegirColonia,
                            )
                        }
                        if (vm.colonias.isEmpty() || vm.otraColonia) {
                            CampoTexto(vm.colonia, { vm.colonia = it }, if (vm.otraColonia) "Escribe tu colonia" else "Colonia")
                        }
                        CampoTexto(vm.ciudad, { vm.ciudad = it }, "Ciudad")
                        CampoTexto(vm.entidad, { vm.entidad = it }, "Estado")

                        // ---- Paquetería ----
                        if (vm.esPaqueteria) {
                            BotonSecundario(
                                texto = "Cotizar envío",
                                onClick = vm::cotizar,
                                cargando = vm.cotizando,
                                enabled = vm.cp.length == 5,
                            )
                            vm.errorCotizacion?.let { MensajeError(it) }
                            vm.cotizaciones.forEach { opcion ->
                                val dias = opcion.dias?.let { " · $it ${if (it == 1) "día" else "días"}" }.orEmpty()
                                OpcionSeleccionable(
                                    titulo = "${opcion.paqueteria} — ${opcion.servicio}",
                                    detalle = formatearPrecio(opcion.costo) + dias,
                                    seleccionada = vm.paqueteria == opcion,
                                    onClick = { vm.paqueteria = opcion },
                                )
                            }
                        }
                    }

                    // ---- Nota ----
                    CampoTexto(
                        vm.nota, { vm.nota = it }, "Nota (opcional)",
                        lineas = 2, ayuda = "Instrucciones especiales, envolver para regalo…",
                    )

                    // ---- Total y pagar ----
                    Tarjeta {
                        if (vm.costoEnvio > 0) FilaDato("Envío", formatearPrecio(vm.costoEnvio))
                        FilaDato("Total", formatearPrecio(vm.total), destacado = true)
                        vm.errorPedido?.let { MensajeError(it, Modifier.padding(vertical = 8.dp)) }
                        BotonComprar(
                            texto = "Pagar con Mercado Pago",
                            onClick = {
                                vm.confirmar { pedidoId, urlPago ->
                                    if (urlPago != null) {
                                        abrirEnlace(context, urlPago)
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "El pedido se creó, pero no se pudo abrir el pago. Intenta desde el pedido.",
                                            Toast.LENGTH_LONG,
                                        ).show()
                                    }
                                    alCrearPedido(pedidoId)
                                }
                            },
                            enabled = vm.puedePagar,
                            cargando = vm.enviando,
                            grande = true,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                        Text(
                            "Se abrirá Mercado Pago en el navegador. Al terminar, regresa a la app para ver tu pedido.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextoSecundario,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

/** Opción con botón de radio (entrega o paquetería) */
@Composable
private fun OpcionSeleccionable(titulo: String, detalle: String, seleccionada: Boolean, onClick: () -> Unit) {
    val forma = RoundedCornerShape(14.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .border(if (seleccionada) 2.dp else 1.dp, if (seleccionada) Texto else Linea, forma)
            .clickable(onClick = onClick)
            .padding(end = 12.dp, top = 8.dp, bottom = 8.dp),
    ) {
        RadioButton(
            selected = seleccionada,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = Texto, unselectedColor = TextoSecundario),
        )
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.labelLarge, color = Texto)
            Text(detalle, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
        }
    }
}