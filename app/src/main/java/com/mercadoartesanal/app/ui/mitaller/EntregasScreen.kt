package com.mercadoartesanal.app.ui.mitaller

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mercadoartesanal.app.data.modelos.OpcionEntrega
import com.mercadoartesanal.app.data.modelos.OpcionEntregaCambios
import com.mercadoartesanal.app.data.modelos.OpcionEntregaNueva
import com.mercadoartesanal.app.data.modelos.TipoEntrega
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.repository.TallerRepository
import com.mercadoartesanal.app.ui.componentes.Aviso
import com.mercadoartesanal.app.ui.componentes.BarraSuperior
import com.mercadoartesanal.app.ui.componentes.BotonComprar
import com.mercadoartesanal.app.ui.componentes.BotonSecundario
import com.mercadoartesanal.app.ui.componentes.CampoTexto
import com.mercadoartesanal.app.ui.componentes.DialogoConfirmar
import com.mercadoartesanal.app.ui.componentes.EstadoCarga
import com.mercadoartesanal.app.ui.componentes.FilaInterruptor
import com.mercadoartesanal.app.ui.componentes.GrupoPildoras
import com.mercadoartesanal.app.ui.componentes.MensajeError
import com.mercadoartesanal.app.ui.componentes.Tarjeta
import com.mercadoartesanal.app.ui.theme.Primario
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import com.mercadoartesanal.app.util.formatearPrecio
import kotlinx.coroutines.launch

private val TODOS_LOS_TIPOS = listOf(TipoEntrega.PAQUETERIA, TipoEntrega.COSTO_FIJO, TipoEntrega.RECOGER)

private fun descripcionEntrega(tipo: String) = when (tipo) {
    TipoEntrega.PAQUETERIA -> "Cotiza en tiempo real según el código postal y las medidas del producto (Envia.com)."
    TipoEntrega.COSTO_FIJO -> "Tarifa única que tú defines para los envíos."
    else -> "El comprador recoge en la dirección de tu taller, sin costo."
}

/** Opciones de entrega del taller (EntregasView.vue). Solo puede haber una de cada tipo. */
class EntregasViewModel(private val repo: TallerRepository) : ViewModel() {

    var opciones by mutableStateOf<List<OpcionEntrega>>(emptyList())
        private set
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var errorAccion by mutableStateOf<String?>(null)
        private set
    var aviso by mutableStateOf<String?>(null)
        private set
    var procesando by mutableStateOf(false)
        private set

    // ---- Nueva opción ----
    var nuevoTipo by mutableStateOf<String?>(null)
    var nuevoCosto by mutableStateOf("")
    var nuevasInstrucciones by mutableStateOf("")

    // ---- Edición ----
    var editandoId by mutableStateOf<Long?>(null)
        private set
    var editCosto by mutableStateOf("")
    var editInstrucciones by mutableStateOf("")

    var porEliminar by mutableStateOf<OpcionEntrega?>(null)

    val tiposDisponibles: List<String> get() = TODOS_LOS_TIPOS.filter { t -> opciones.none { it.tipo == t } }

    init {
        cargar()
    }

    fun cargar() {
        cargando = true
        error = null
        viewModelScope.launch {
            when (val r = repo.opcionesEntrega()) {
                is Resultado.Exito -> {
                    opciones = r.datos
                    nuevoTipo = tiposDisponibles.firstOrNull()
                }
                is Resultado.Error -> error = r.textoCompleto
            }
            cargando = false
        }
    }

    private fun costoValido(texto: String): Double? =
        texto.replace(",", ".").trim().toDoubleOrNull()?.takeIf { it >= 0 }

    private fun ejecutar(accion: suspend () -> String?) {
        if (procesando) return
        procesando = true
        errorAccion = null
        aviso = null
        viewModelScope.launch {
            aviso = accion()
            procesando = false
        }
    }

    fun crear() {
        val tipo = nuevoTipo ?: return
        val costo = costoValido(nuevoCosto)
        if (tipo == TipoEntrega.COSTO_FIJO && costo == null) {
            errorAccion = "Escribe el costo del envío (0 o más)."
            return
        }
        ejecutar {
            val datos = OpcionEntregaNueva(
                tipo = tipo,
                costoFijo = if (tipo == TipoEntrega.COSTO_FIJO) costo else null,
                instrucciones = nuevasInstrucciones.trim().ifBlank { null },
                activo = true,
            )
            when (val r = repo.crearOpcion(datos)) {
                is Resultado.Exito -> {
                    opciones = opciones + r.datos
                    nuevoTipo = tiposDisponibles.firstOrNull()
                    nuevoCosto = ""
                    nuevasInstrucciones = ""
                    "Opción agregada."
                }
                is Resultado.Error -> {
                    errorAccion = r.textoCompleto
                    null
                }
            }
        }
    }

    fun abrirEdicion(opcion: OpcionEntrega) {
        editandoId = opcion.id
        editCosto = opcion.costoFijo?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() }.orEmpty()
        editInstrucciones = opcion.instrucciones.orEmpty()
        errorAccion = null
    }

    fun cerrarEdicion() {
        editandoId = null
    }

    private suspend fun actualizar(opcion: OpcionEntrega, cambios: OpcionEntregaCambios, mensaje: String): String? =
        when (val r = repo.actualizarOpcion(opcion.id, cambios)) {
            is Resultado.Exito -> {
                opciones = opciones.map { if (it.id == opcion.id) r.datos else it }
                mensaje
            }
            is Resultado.Error -> {
                errorAccion = r.textoCompleto
                null
            }
        }

    fun guardarEdicion(opcion: OpcionEntrega) {
        val costo = costoValido(editCosto)
        if (opcion.tipo == TipoEntrega.COSTO_FIJO && costo == null) {
            errorAccion = "Escribe el costo del envío (0 o más)."
            return
        }
        ejecutar {
            val cambios = OpcionEntregaCambios(
                costoFijo = if (opcion.tipo == TipoEntrega.COSTO_FIJO) costo else null,
                instrucciones = editInstrucciones.trim().ifBlank { null },
                activo = opcion.activo,
            )
            actualizar(opcion, cambios, "Cambios guardados.").also { if (it != null) editandoId = null }
        }
    }

    fun cambiarActivo(opcion: OpcionEntrega, activo: Boolean) {
        ejecutar {
            val cambios = OpcionEntregaCambios(opcion.costoFijo, opcion.instrucciones, activo)
            actualizar(opcion, cambios, if (activo) "Opción activada." else "Opción desactivada.")
        }
    }

    fun confirmarEliminar() {
        val objetivo = porEliminar ?: return
        ejecutar {
            val r = repo.eliminarOpcion(objetivo.id)
            porEliminar = null
            when (r) {
                is Resultado.Exito -> {
                    opciones = opciones.filterNot { it.id == objetivo.id }
                    if (nuevoTipo == null) nuevoTipo = tiposDisponibles.firstOrNull()
                    "Opción eliminada."
                }
                is Resultado.Error -> {
                    errorAccion = r.textoCompleto
                    null
                }
            }
        }
    }
}

@Composable
fun EntregasScreen(vm: EntregasViewModel, onVolver: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        BarraSuperior(titulo = "Opciones de entrega", onVolver = onVolver)

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
        ) {
            when {
                vm.cargando -> EstadoCarga()
                vm.error != null -> MensajeError(vm.error!!, onReintentar = vm::cargar)
                else -> {
                    Text(
                        "Así pueden recibir tus piezas los compradores. Sin opciones activas no se puede pagar en tu taller.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextoSecundario,
                    )
                    vm.aviso?.let { Aviso(it) }
                    vm.errorAccion?.let { MensajeError(it) }

                    vm.opciones.forEach { opcion ->
                        if (vm.editandoId == opcion.id) EdicionOpcion(vm, opcion) else TarjetaOpcion(vm, opcion)
                    }

                    if (vm.tiposDisponibles.isNotEmpty()) NuevaOpcion(vm)
                }
            }
        }
    }

    vm.porEliminar?.let { opcion ->
        DialogoConfirmar(
            titulo = "¿Eliminar \"${TipoEntrega.etiqueta(opcion.tipo)}\"?",
            texto = "Los compradores ya no podrán elegir esta opción.",
            textoConfirmar = "Eliminar",
            alConfirmar = vm::confirmarEliminar,
            alCancelar = { vm.porEliminar = null },
            cargando = vm.procesando,
        )
    }
}

@Composable
private fun TarjetaOpcion(vm: EntregasViewModel, opcion: OpcionEntrega) {
    Tarjeta {
        Text(TipoEntrega.etiqueta(opcion.tipo), style = MaterialTheme.typography.titleMedium, color = Texto)
        Text(descripcionEntrega(opcion.tipo), style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
        if (opcion.tipo == TipoEntrega.COSTO_FIJO) {
            Text(
                "Costo: ${formatearPrecio(opcion.costoFijo ?: 0.0)}",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
        opcion.instrucciones?.let {
            Text("Instrucciones: $it", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
        }
        FilaInterruptor(
            texto = "Activa",
            activo = opcion.activo,
            alCambiar = { vm.cambiarActivo(opcion, it) },
            enabled = !vm.procesando,
            modifier = Modifier.padding(top = 8.dp),
        )
        Row {
            TextButton(onClick = { vm.abrirEdicion(opcion) }) { Text("Editar", color = Texto) }
            TextButton(onClick = { vm.porEliminar = opcion }) { Text("Eliminar", color = Primario) }
        }
    }
}

@Composable
private fun EdicionOpcion(vm: EntregasViewModel, opcion: OpcionEntrega) {
    Tarjeta {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Editar: ${TipoEntrega.etiqueta(opcion.tipo)}", style = MaterialTheme.typography.titleMedium)
            if (opcion.tipo == TipoEntrega.COSTO_FIJO) {
                CampoTexto(vm.editCosto, { vm.editCosto = it }, "Costo del envío", teclado = KeyboardType.Decimal)
            }
            CampoTexto(vm.editInstrucciones, { vm.editInstrucciones = it }, "Instrucciones (opcional)", lineas = 2)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BotonSecundario("Cancelar", vm::cerrarEdicion, Modifier.weight(1f))
                BotonComprar("Guardar", { vm.guardarEdicion(opcion) }, Modifier.weight(1f), cargando = vm.procesando)
            }
        }
    }
}

@Composable
private fun NuevaOpcion(vm: EntregasViewModel) {
    Tarjeta {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Agregar opción", style = MaterialTheme.typography.titleLarge)
            GrupoPildoras(
                titulo = "Tipo",
                opciones = vm.tiposDisponibles.map { it to TipoEntrega.etiqueta(it) },
                seleccion = vm.nuevoTipo,
                alElegir = { vm.nuevoTipo = it },
            )
            vm.nuevoTipo?.let {
                Text(descripcionEntrega(it), style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
            }
            if (vm.nuevoTipo == TipoEntrega.COSTO_FIJO) {
                CampoTexto(vm.nuevoCosto, { vm.nuevoCosto = it }, "Costo del envío", teclado = KeyboardType.Decimal)
            }
            CampoTexto(
                vm.nuevasInstrucciones, { vm.nuevasInstrucciones = it }, "Instrucciones (opcional)",
                lineas = 2, ayuda = "Ejemplo: horario para recoger",
            )
            BotonComprar("Agregar", vm::crear, cargando = vm.procesando, grande = true)
        }
    }
}