package com.mercadoartesanal.app.ui.checkout

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mercadoartesanal.app.data.carrito.Carrito
import com.mercadoartesanal.app.data.carrito.ItemCarrito
import com.mercadoartesanal.app.data.modelos.DireccionEnvio
import com.mercadoartesanal.app.data.modelos.ItemPedido
import com.mercadoartesanal.app.data.modelos.OpcionEntrega
import com.mercadoartesanal.app.data.modelos.OpcionPaqueteria
import com.mercadoartesanal.app.data.modelos.PedidoPeticion
import com.mercadoartesanal.app.data.modelos.TipoEntrega
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.repository.PedidoRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Checkout (CheckoutView.vue): elegir entrega → dirección → (cotizar paquetería) → crear pedido → pagar.
 * El pago se hace en Mercado Pago, en el navegador.
 */
class CheckoutViewModel(
    private val repo: PedidoRepository,
    private val carrito: Carrito,
) : ViewModel() {

    /** Copia del carrito al abrir el checkout (el carrito se vacía al crear el pedido). */
    val items: List<ItemCarrito> = carrito.items.value
    private val tallerId: Long? = items.firstOrNull()?.productorId

    // ---- Carga de opciones de entrega ----
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var opciones by mutableStateOf<List<OpcionEntrega>>(emptyList())
        private set
    var seleccionada by mutableStateOf<OpcionEntrega?>(null)
        private set

    // ---- Dirección ----
    var destinatario by mutableStateOf("")
    var telefono by mutableStateOf("")
    var calle by mutableStateOf("")
    var colonia by mutableStateOf("")
    var ciudad by mutableStateOf("")
    var entidad by mutableStateOf("")
    var cp by mutableStateOf("")
        private set
    var nota by mutableStateOf("")

    // ---- Autocompletar con el código postal ----
    var consultandoCp by mutableStateOf(false)
        private set
    var avisoCp by mutableStateOf<String?>(null)
        private set
    /** Colonias del código postal; vacía = se escribe a mano */
    var colonias by mutableStateOf<List<String>>(emptyList())
        private set
    /** true si eligió "Otra" y escribe su colonia a mano */
    var otraColonia by mutableStateOf(false)
        private set
    private var trabajoCp: Job? = null

    // ---- Paquetería ----
    var cotizando by mutableStateOf(false)
        private set
    var errorCotizacion by mutableStateOf<String?>(null)
        private set
    var cotizaciones by mutableStateOf<List<OpcionPaqueteria>>(emptyList())
        private set
    var paqueteria by mutableStateOf<OpcionPaqueteria?>(null)

    // ---- Pedido ----
    var enviando by mutableStateOf(false)
        private set
    var errorPedido by mutableStateOf<String?>(null)
        private set

    val necesitaDireccion: Boolean get() = seleccionada != null && seleccionada?.tipo != TipoEntrega.RECOGER
    val esPaqueteria: Boolean get() = seleccionada?.tipo == TipoEntrega.PAQUETERIA

    val costoEnvio: Double
        get() = when (seleccionada?.tipo) {
            TipoEntrega.COSTO_FIJO -> seleccionada?.costoFijo ?: 0.0
            TipoEntrega.PAQUETERIA -> paqueteria?.costo ?: 0.0
            else -> 0.0
        }

    val subtotal: Double = items.sumOf { it.subtotal }
    val total: Double get() = subtotal + costoEnvio

    val puedePagar: Boolean
        get() {
            if (seleccionada == null || enviando) return false
            if (necesitaDireccion && listOf(destinatario, telefono, calle, colonia, ciudad, entidad, cp).any { it.isBlank() }) {
                return false
            }
            return !esPaqueteria || paqueteria != null
        }

    init {
        cargar()
    }

    fun cargar() {
        val tallerId = tallerId ?: run {
            cargando = false
            return
        }
        cargando = true
        error = null
        viewModelScope.launch {
            when (val r = repo.opcionesEntrega(tallerId)) {
                is Resultado.Exito -> {
                    opciones = r.datos.filter { it.activo }
                    if (opciones.size == 1) elegir(opciones.first())
                }
                is Resultado.Error -> error = r.textoCompleto
            }
            cargando = false
        }
    }

    /**
     * Al completar 5 dígitos consulta GET /envios/codigo-postal/{cp} y llena estado, ciudad y colonias
     * (igual que CheckoutView.vue). Si falla, el comprador escribe los datos a mano.
     */
    fun cambiarCp(texto: String) {
        val nuevo = texto.filter(Char::isDigit).take(5)
        if (nuevo == cp) return
        cp = nuevo
        cotizaciones = emptyList()
        paqueteria = null
        trabajoCp?.cancel()
        avisoCp = null
        if (colonias.isNotEmpty()) {
            colonias = emptyList()
            if (!otraColonia) colonia = ""
        }
        otraColonia = false
        if (nuevo.length < 5) {
            consultandoCp = false
            return
        }
        consultandoCp = true
        trabajoCp = viewModelScope.launch {
            when (val r = repo.codigoPostal(nuevo)) {
                is Resultado.Exito -> {
                    val datos = r.datos
                    entidad = datos.estado
                    ciudad = datos.ciudad?.ifBlank { null } ?: datos.municipio.orEmpty()
                    colonias = datos.colonias.orEmpty()
                    when {
                        colonia.isNotBlank() && colonia in colonias -> Unit
                        colonias.size == 1 -> colonia = colonias.first()
                        colonia.isNotBlank() -> otraColonia = true
                    }
                }
                is Resultado.Error -> avisoCp =
                    if (r.codigo == 404) "Código postal no encontrado."
                    else "No se pudo consultar el código postal. Escribe los datos a mano."
            }
            consultandoCp = false
        }
    }

    fun elegirColonia(nombre: String?) {
        // null = "Otra": se escribe a mano
        otraColonia = nombre == null
        colonia = nombre.orEmpty()
    }

    fun elegir(opcion: OpcionEntrega) {
        seleccionada = opcion
        cotizaciones = emptyList()
        paqueteria = null
        errorCotizacion = null
    }

    fun cotizar() {
        val tallerId = tallerId ?: return
        if (!CP_VALIDO.matches(cp)) {
            errorCotizacion = "El código postal debe tener 5 dígitos."
            return
        }
        cotizando = true
        errorCotizacion = null
        cotizaciones = emptyList()
        paqueteria = null
        viewModelScope.launch {
            when (val r = repo.cotizarEnvio(tallerId, cp, paraApi())) {
                is Resultado.Exito -> {
                    cotizaciones = r.datos.opciones
                    if (cotizaciones.size == 1) paqueteria = cotizaciones.first()
                    if (cotizaciones.isEmpty()) errorCotizacion = "No hay paqueterías disponibles para ese código postal."
                }
                is Resultado.Error -> errorCotizacion = r.textoCompleto
            }
            cotizando = false
        }
    }

    /**
     * Crea el pedido y luego el pago.
     * alListo(pedidoId, urlDePago): urlDePago es null si el pedido se creó pero el pago falló
     * (se puede volver a intentar desde el detalle del pedido).
     */
    fun confirmar(alListo: (pedidoId: Long, urlPago: String?) -> Unit) {
        val opcion = seleccionada ?: return
        val tallerId = tallerId ?: return
        if (!puedePagar) return

        if (necesitaDireccion) {
            val errores = buildList {
                if (!TELEFONO_VALIDO.matches(telefono.trim())) add("El teléfono debe tener solo dígitos (10 a 15).")
                if (!CP_VALIDO.matches(cp.trim())) add("El código postal debe tener 5 dígitos.")
            }
            if (errores.isNotEmpty()) {
                errorPedido = errores.joinToString("\n")
                return
            }
        }

        val direccion = if (!necesitaDireccion) null else DireccionEnvio(
            destinatario = destinatario.trim(),
            telefono = telefono.trim(),
            calle = calle.trim(),
            colonia = colonia.trim(),
            ciudad = ciudad.trim(),
            entidadFederativa = entidad.trim(),
            cp = cp.trim(),
            paqueteria = if (esPaqueteria) paqueteria?.paqueteria else null,
            servicio = if (esPaqueteria) paqueteria?.servicio else null,
        )

        val peticion = PedidoPeticion(
            productorId = tallerId,
            productos = paraApi(),
            opcionEntregaId = opcion.id,
            envio = direccion,
            nota = nota.trim().ifBlank { null },
        )

        enviando = true
        errorPedido = null
        viewModelScope.launch {
            when (val pedido = repo.crearPedido(peticion)) {
                is Resultado.Error -> {
                    errorPedido = pedido.textoCompleto
                    enviando = false
                }
                is Resultado.Exito -> {
                    // El pedido ya existe: el carrito se vacía aunque el pago falle
                    carrito.vaciar()
                    val pago = repo.crearPago(pedido.datos.id)
                    enviando = false
                    alListo(pedido.datos.id, (pago as? Resultado.Exito)?.datos?.checkoutUrl)
                }
            }
        }
    }

    private fun paraApi() = items.map { ItemPedido(it.productoId, it.cantidad) }

    private companion object {
        val CP_VALIDO = Regex("^[0-9]{5}$")
        val TELEFONO_VALIDO = Regex("^[0-9]{10,15}$")
    }
}