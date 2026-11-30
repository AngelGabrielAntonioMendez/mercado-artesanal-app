package com.mercadoartesanal.app.ui.mitaller

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mercadoartesanal.app.data.modelos.Categoria
import com.mercadoartesanal.app.data.modelos.ImagenProducto
import com.mercadoartesanal.app.data.modelos.MiProducto
import com.mercadoartesanal.app.data.modelos.ModoVenta
import com.mercadoartesanal.app.data.modelos.ProductoPeticion
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.repository.CatalogoRepository
import com.mercadoartesanal.app.data.repository.TallerRepository
import com.mercadoartesanal.app.util.ImagenElegida
import kotlinx.coroutines.launch

/**
 * Crear o editar un producto y administrar sus fotos (ProductosView.vue + GestorImagenesProducto.vue).
 * idInicial = null → producto nuevo. Al crearlo se queda en la pantalla para subir fotos.
 */
class ProductoFormViewModel(
    idInicial: Long?,
    private val repo: TallerRepository,
    private val catalogo: CatalogoRepository,
) : ViewModel() {

    /** id del producto; null mientras no se ha creado */
    var productoId by mutableStateOf(idInicial)
        private set

    var cargando by mutableStateOf(true)
        private set
    var errorCarga by mutableStateOf<String?>(null)
        private set
    var categorias by mutableStateOf<List<Categoria>>(emptyList())
        private set

    // ---- Formulario (los números se escriben como texto) ----
    var nombre by mutableStateOf("")
    var categoriaId by mutableStateOf<Long?>(null)
    var modoVenta by mutableStateOf(ModoVenta.FIJO)
    var precio by mutableStateOf("")
    var stock by mutableStateOf("")
    var descripcion by mutableStateOf("")
    var material by mutableStateOf("")
    var tecnica by mutableStateOf("")
    var pesoG by mutableStateOf("")
    var alto by mutableStateOf("")
    var ancho by mutableStateOf("")
    var largo by mutableStateOf("")

    var guardando by mutableStateOf(false)
        private set
    var errorGuardar by mutableStateOf<String?>(null)
        private set
    var aviso by mutableStateOf<String?>(null)
        private set

    // ---- Fotos ----
    var imagenes by mutableStateOf<List<ImagenProducto>>(emptyList())
        private set
    var subiendo by mutableStateOf(false)
        private set
    var procesandoFotoId by mutableStateOf<Long?>(null)
        private set
    var errorFotos by mutableStateOf<String?>(null)
        private set

    init {
        cargar()
    }

    fun cargar() {
        cargando = true
        errorCarga = null
        viewModelScope.launch {
            when (val c = catalogo.categorias()) {
                is Resultado.Exito -> categorias = c.datos
                is Resultado.Error -> errorCarga = c.textoCompleto
            }
            productoId?.let { id ->
                when (val p = repo.producto(id)) {
                    is Resultado.Exito -> llenar(p.datos)
                    is Resultado.Error -> errorCarga = p.textoCompleto
                }
            }
            cargando = false
        }
    }

    private fun texto(valor: Number?): String = when (valor) {
        null -> ""
        is Double -> if (valor % 1.0 == 0.0) valor.toLong().toString() else valor.toString()
        else -> valor.toString()
    }

    private fun llenar(p: MiProducto) {
        nombre = p.nombre
        categoriaId = p.categoria.id
        modoVenta = p.modoVenta
        precio = texto(p.precio)
        stock = texto(p.stock)
        descripcion = p.descripcion.orEmpty()
        material = p.material.orEmpty()
        tecnica = p.tecnica.orEmpty()
        pesoG = texto(p.pesoG)
        alto = texto(p.medidasCm?.alto)
        ancho = texto(p.medidasCm?.ancho)
        largo = texto(p.medidasCm?.largo)
        imagenes = p.imagenes.orEmpty()
    }

    fun guardar() {
        if (guardando) return
        aviso = null
        val categoria = categoriaId
        val precioNumero = precio.replace(",", ".").toDoubleOrNull()
        val stockNumero = stock.trim().toIntOrNull()

        val errores = buildList {
            if (nombre.isBlank()) add("Escribe el nombre del producto.")
            if (categoria == null) add("Elige una categoría.")
            if (precioNumero == null || precioNumero <= 0) add("Escribe un precio mayor a 0.")
            if (modoVenta == ModoVenta.FIJO && stockNumero == null) add("En precio fijo la existencia es obligatoria.")
            if (stock.isNotBlank() && stockNumero == null) add("La existencia debe ser un número entero.")
        }
        if (errores.isNotEmpty() || categoria == null || precioNumero == null) {
            errorGuardar = errores.joinToString("\n")
            return
        }

        fun decimal(t: String) = t.replace(",", ".").trim().toDoubleOrNull()
        val datos = ProductoPeticion(
            categoriaId = categoria,
            nombre = nombre.trim(),
            descripcion = descripcion.trim().ifBlank { null },
            modoVenta = modoVenta,
            precio = precioNumero,
            stock = stockNumero,
            material = material.trim().ifBlank { null },
            tecnica = tecnica.trim().ifBlank { null },
            pesoG = pesoG.trim().toIntOrNull(),
            altoCm = decimal(alto),
            anchoCm = decimal(ancho),
            largoCm = decimal(largo),
        )

        guardando = true
        errorGuardar = null
        viewModelScope.launch {
            val id = productoId
            val r = if (id == null) repo.crearProducto(datos) else repo.actualizarProducto(id, datos)
            when (r) {
                is Resultado.Exito -> {
                    productoId = r.datos.id
                    llenar(r.datos)
                    aviso = if (id == null) "\"${r.datos.nombre}\" creado. Ya puedes subir sus fotos." else "Cambios guardados."
                }
                is Resultado.Error -> errorGuardar = r.textoCompleto
            }
            guardando = false
        }
    }

    // ---------------- Fotos ----------------

    fun subirFoto(imagen: ImagenElegida?) {
        val id = productoId ?: return
        errorFotos = null
        when {
            imagen == null -> errorFotos = "No se pudo leer la foto."
            imagen.tipo !in FORMATOS -> errorFotos = "Formato no válido. Usa una imagen JPG, PNG o WebP."
            imagen.bytes.size > MAXIMO_BYTES -> errorFotos = "La imagen supera el límite de 5 MB."
            else -> {
                subiendo = true
                viewModelScope.launch {
                    when (val r = repo.subirImagen(id, imagen.bytes, imagen.tipo)) {
                        is Resultado.Exito -> recargarFotos(id)
                        is Resultado.Error -> errorFotos = r.textoCompleto
                    }
                    subiendo = false
                }
            }
        }
    }

    fun marcarPrincipal(imagenId: Long) {
        val id = productoId ?: return
        procesandoFotoId = imagenId
        errorFotos = null
        viewModelScope.launch {
            when (val r = repo.marcarPrincipal(id, imagenId)) {
                is Resultado.Exito -> imagenes = r.datos
                is Resultado.Error -> errorFotos = r.textoCompleto
            }
            procesandoFotoId = null
        }
    }

    fun eliminarFoto(imagenId: Long) {
        val id = productoId ?: return
        procesandoFotoId = imagenId
        errorFotos = null
        viewModelScope.launch {
            when (val r = repo.eliminarImagen(id, imagenId)) {
                is Resultado.Exito -> recargarFotos(id)
                is Resultado.Error -> errorFotos = r.textoCompleto
            }
            procesandoFotoId = null
        }
    }

    /** La API reordena y elige otra principal al subir o borrar: se vuelve a pedir el detalle. */
    private suspend fun recargarFotos(id: Long) {
        when (val r = repo.producto(id)) {
            is Resultado.Exito -> imagenes = r.datos.imagenes.orEmpty()
            is Resultado.Error -> errorFotos = r.textoCompleto
        }
    }

    private companion object {
        val FORMATOS = setOf("image/jpeg", "image/png", "image/webp")
        const val MAXIMO_BYTES = 5 * 1024 * 1024
    }
}