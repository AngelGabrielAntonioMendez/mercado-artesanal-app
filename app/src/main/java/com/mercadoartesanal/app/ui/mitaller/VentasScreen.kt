package com.mercadoartesanal.app.ui.mitaller

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mercadoartesanal.app.data.modelos.Estados
import com.mercadoartesanal.app.data.modelos.Pedido
import com.mercadoartesanal.app.data.modelos.TipoEntrega
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.repository.TallerRepository
import com.mercadoartesanal.app.ui.componentes.Aviso
import com.mercadoartesanal.app.ui.componentes.BarraSuperior
import com.mercadoartesanal.app.ui.componentes.BotonComprar
import com.mercadoartesanal.app.ui.componentes.BotonPeligro
import com.mercadoartesanal.app.ui.componentes.BotonSecundario
import com.mercadoartesanal.app.ui.componentes.CampoTexto
import com.mercadoartesanal.app.ui.componentes.EstadoCarga
import com.mercadoartesanal.app.ui.componentes.EstadoVacio
import com.mercadoartesanal.app.ui.componentes.FilaDato
import com.mercadoartesanal.app.ui.componentes.Insignia
import com.mercadoartesanal.app.ui.componentes.MensajeError
import com.mercadoartesanal.app.ui.componentes.Pildora
import com.mercadoartesanal.app.ui.componentes.Tarjeta
import com.mercadoartesanal.app.ui.componentes.TipoInsignia
import com.mercadoartesanal.app.ui.theme.Linea
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import com.mercadoartesanal.app.util.formatearFecha
import com.mercadoartesanal.app.util.formatearPrecio
import kotlinx.coroutines.launch

private val FILTROS_VENTAS = listOf(
    null to "Todos",
    "pendiente_pago" to "Pendiente de pago",
    "pagado" to "Pagados",
    "enviado" to "Enviados",
    "entregado" to "Entregados",
    "cancelado" to "Cancelados",
)

/** Qué puede hacer el taller según el estado del pedido (las mismas reglas que la API) */
private fun accionesPosibles(estado: String): List<String> = when (estado) {
    "pendiente_pago" -> listOf("cancelado")
    "pagado" -> listOf("enviado", "cancelado")
    "enviado" -> listOf("entregado")
    else -> emptyList()
}

/** Pedidos que recibe el taller (VentasView.vue): marcar enviado, entregado o cancelar. */
class VentasViewModel(private val repo: TallerRepository) : ViewModel() {

    var pedidos by mutableStateOf<List<Pedido>>(emptyList())
        private set
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var filtro by mutableStateOf<String?>(null)
        private set
    var aviso by mutableStateOf<String?>(null)
        private set

    // ---- Acción abierta sobre un pedido ----
    var pedidoActivoId by mutableStateOf<Long?>(null)
        private set
    var accion by mutableStateOf<String?>(null)
        private set
    var guia by mutableStateOf("")
    var trackingUrl by mutableStateOf("")
    var guardando by mutableStateOf(false)
        private set
    var errorAccion by mutableStateOf<String?>(null)
        private set

    init {
        cargar()
    }

    fun cargar() {
        cargando = true
        error = null
        cerrarAccion()
        viewModelScope.launch {
            when (val r = repo.ventas(filtro)) {
                is Resultado.Exito -> pedidos = r.datos
                is Resultado.Error -> error = r.textoCompleto
            }
            cargando = false
        }
    }

    fun cambiarFiltro(nuevo: String?) {
        if (filtro == nuevo) return
        filtro = nuevo
        aviso = null
        cargar()
    }

    fun abrirAccion(pedidoId: Long, nueva: String) {
        pedidoActivoId = pedidoId
        accion = nueva
        guia = ""
        trackingUrl = ""
        errorAccion = null
    }

    fun cerrarAccion() {
        pedidoActivoId = null
        accion = null
    }

    fun confirmar() {
        val id = pedidoActivoId ?: return
        val estado = accion ?: return
        if (guardando) return
        if (estado == "enviado" && trackingUrl.isNotBlank() && !trackingUrl.trim().startsWith("http")) {
            errorAccion = "El enlace de rastreo debe empezar con http."
            return
        }
        guardando = true
        errorAccion = null
        aviso = null
        viewModelScope.launch {
            val r = repo.cambiarEstadoVenta(
                id = id,
                estado = estado,
                guia = if (estado == "enviado") guia else null,
                trackingUrl = if (estado == "enviado") trackingUrl else null,
            )
            when (r) {
                is Resultado.Exito -> {
                    val actualizado = r.datos
                    pedidos = if (filtro != null && actualizado.estado != filtro) {
                        pedidos.filterNot { it.id == actualizado.id }
                    } else {
                        pedidos.map { if (it.id == actualizado.id) actualizado else it }
                    }
                    aviso = "Pedido #${actualizado.id} ahora está \"${Estados.pedido(actualizado.estado)}\"."
                    cerrarAccion()
                }
                is Resultado.Error -> errorAccion = r.textoCompleto
            }
            guardando = false
        }
    }
}

@Composable
fun VentasScreen(vm: VentasViewModel, onVolver: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        BarraSuperior(titulo = "Ventas", onVolver = onVolver)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(FILTROS_VENTAS) { (valor, texto) ->
                        Pildora(texto, vm.filtro == valor, onClick = { vm.cambiarFiltro(valor) })
                    }
                }
            }
            vm.aviso?.let { item { Aviso(it) } }

            when {
                vm.cargando -> item { EstadoCarga("Cargando ventas…") }
                vm.error != null -> item { MensajeError(vm.error!!, onReintentar = vm::cargar) }
                vm.pedidos.isEmpty() -> item {
                    EstadoVacio("Sin pedidos", "Aquí aparecerán las compras que hagan en tu taller.")
                }
                else -> items(vm.pedidos, key = { it.id }) { pedido -> TarjetaVenta(vm, pedido) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaVenta(vm: VentasViewModel, pedido: Pedido) {
    Tarjeta {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row {
                Column(Modifier.weight(1f)) {
                    Text("Pedido #${pedido.id}", style = MaterialTheme.typography.titleMedium, color = Texto)
                    Text(formatearFecha(pedido.creadoEn), style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                }
                Text(formatearPrecio(pedido.total), style = MaterialTheme.typography.titleMedium, color = Texto)
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val tipo = when (pedido.estado) {
                    "pagado", "entregado" -> TipoInsignia.EXITO
                    "cancelado" -> TipoInsignia.ERROR
                    else -> TipoInsignia.NEUTRO
                }
                Insignia(Estados.pedido(pedido.estado), tipo)
                pedido.estadoPago?.let { Insignia("Pago: ${Estados.pago(it)}", TipoInsignia.NEUTRO) }
            }

            pedido.comprador?.let {
                Text("Comprador: ${it.nombre} · ${it.email}", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
            }

            HorizontalDivider(color = Linea)
            pedido.productos.orEmpty().forEach {
                FilaDato("${it.nombreProducto} ×${it.cantidad}", formatearPrecio(it.subtotal))
            }

            pedido.envio?.let { envio ->
                HorizontalDivider(color = Linea)
                Text(TipoEntrega.etiqueta(envio.tipo), style = MaterialTheme.typography.labelLarge)
                if (envio.tipo != TipoEntrega.RECOGER && envio.destinatario != null) {
                    Text(
                        listOfNotNull(
                            envio.destinatario,
                            envio.telefono?.let { "Tel. $it" },
                            listOfNotNull(envio.calle, envio.colonia, envio.ciudad, envio.entidadFederativa, envio.cp)
                                .joinToString(", "),
                        ).joinToString("\n"),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextoSecundario,
                    )
                }
                envio.paqueteria?.let { Text("$it — ${envio.servicio.orEmpty()}", style = MaterialTheme.typography.bodySmall) }
                envio.guia?.let { Text("Guía: $it", style = MaterialTheme.typography.bodySmall) }
            }
            pedido.nota?.let { Text("Nota: $it", style = MaterialTheme.typography.bodySmall, color = TextoSecundario) }

            // Acciones
            val acciones = accionesPosibles(pedido.estado)
            if (vm.pedidoActivoId == pedido.id) {
                PanelAccion(vm)
            } else if (acciones.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    acciones.forEach { accion ->
                        when (accion) {
                            "enviado" -> BotonSecundario("Marcar enviado", { vm.abrirAccion(pedido.id, accion) })
                            "entregado" -> BotonSecundario("Marcar entregado", { vm.abrirAccion(pedido.id, accion) })
                            else -> BotonPeligro("Cancelar pedido", { vm.abrirAccion(pedido.id, accion) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PanelAccion(vm: VentasViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 4.dp)) {
        val titulo = when (vm.accion) {
            "enviado" -> "Marcar como enviado"
            "entregado" -> "¿Confirmas que el pedido ya se entregó?"
            else -> "¿Cancelar este pedido? Si ya estaba pagado, las piezas regresan a tu existencia."
        }
        Text(titulo, style = MaterialTheme.typography.labelLarge, color = Texto)
        if (vm.accion == "enviado") {
            CampoTexto(vm.guia, { vm.guia = it }, "Número de guía (opcional)")
            CampoTexto(vm.trackingUrl, { vm.trackingUrl = it }, "Enlace de rastreo (opcional)", teclado = KeyboardType.Uri)
        }
        vm.errorAccion?.let { MensajeError(it) }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BotonSecundario("Volver", vm::cerrarAccion, Modifier.weight(1f))
            if (vm.accion == "cancelado") {
                BotonPeligro("Sí, cancelar", vm::confirmar, Modifier.weight(1f), enabled = !vm.guardando)
            } else {
                BotonComprar("Confirmar", vm::confirmar, Modifier.weight(1f), cargando = vm.guardando)
            }
        }
    }
}
