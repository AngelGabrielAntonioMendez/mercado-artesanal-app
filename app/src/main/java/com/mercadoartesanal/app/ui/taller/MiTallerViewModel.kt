package com.mercadoartesanal.app.ui.mitaller

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mercadoartesanal.app.data.modelos.Comunidad
import com.mercadoartesanal.app.data.modelos.EstadoVerificacion
import com.mercadoartesanal.app.data.modelos.MiTaller
import com.mercadoartesanal.app.data.modelos.TallerPeticion
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.repository.CatalogoRepository
import com.mercadoartesanal.app.data.repository.TallerRepository
import kotlinx.coroutines.launch

/** "Mi taller" (MiTallerView.vue): registrar el taller o editar sus datos. */
class MiTallerViewModel(
    private val repo: TallerRepository,
    private val catalogo: CatalogoRepository,
) : ViewModel() {

    var cargando by mutableStateOf(true)
        private set
    var errorCarga by mutableStateOf<String?>(null)
        private set

    /** null = la cuenta todavía no tiene taller (se muestra el formulario de registro) */
    var taller by mutableStateOf<MiTaller?>(null)
        private set
    var comunidades by mutableStateOf<List<Comunidad>>(emptyList())
        private set

    // ---- Formulario ----
    var nombreTaller by mutableStateOf("")
    var comunidadId by mutableStateOf<Long?>(null)
    var whatsapp by mutableStateOf("")
    var direccion by mutableStateOf("")
    var cp by mutableStateOf("")
    var biografia by mutableStateOf("")
    var fotoUrl by mutableStateOf("")

    var guardando by mutableStateOf(false)
        private set
    var errorGuardar by mutableStateOf<String?>(null)
        private set
    var aviso by mutableStateOf<String?>(null)
        private set

    init {
        cargar()
    }

    fun cargar() {
        cargando = true
        errorCarga = null
        viewModelScope.launch {
            when (val c = catalogo.comunidades()) {
                is Resultado.Exito -> comunidades = c.datos
                is Resultado.Error -> errorCarga = c.textoCompleto
            }
            when (val t = repo.miTaller()) {
                is Resultado.Exito -> {
                    taller = t.datos
                    llenar(t.datos)
                }
                // 403 = todavía no registra su taller: no es un error
                is Resultado.Error -> if (t.codigo != 403) errorCarga = t.textoCompleto
            }
            cargando = false
        }
    }

    private fun llenar(t: MiTaller) {
        nombreTaller = t.nombreTaller
        comunidadId = t.comunidad.id
        whatsapp = t.whatsapp
        direccion = t.direccionTaller
        cp = t.cpTaller
        biografia = t.biografia.orEmpty()
        fotoUrl = t.fotoUrl.orEmpty()
    }

    fun guardar() {
        if (guardando) return
        aviso = null
        val comunidad = comunidadId
        val errores = buildList {
            if (nombreTaller.isBlank()) add("Escribe el nombre del taller.")
            if (comunidad == null) add("Elige tu comunidad.")
            if (!WHATSAPP_VALIDO.matches(whatsapp.trim())) add("El WhatsApp debe tener solo dígitos con lada (10 a 15), por ejemplo 529511234567.")
            if (direccion.isBlank()) add("Escribe la dirección del taller.")
            if (!CP_VALIDO.matches(cp.trim())) add("El código postal debe tener 5 dígitos.")
            if (fotoUrl.isNotBlank() && !fotoUrl.trim().startsWith("http")) add("La foto debe ser un enlace que empiece con http.")
        }
        if (errores.isNotEmpty() || comunidad == null) {
            errorGuardar = errores.joinToString("\n")
            return
        }

        val datos = TallerPeticion(
            comunidadId = comunidad,
            nombreTaller = nombreTaller.trim(),
            // La API rechaza "" en foto_url: los opcionales vacíos van como null
            biografia = biografia.trim().ifBlank { null },
            fotoUrl = fotoUrl.trim().ifBlank { null },
            whatsapp = whatsapp.trim(),
            direccionTaller = direccion.trim(),
            cpTaller = cp.trim(),
        )

        guardando = true
        errorGuardar = null
        viewModelScope.launch {
            val anterior = taller
            val r = if (anterior == null) repo.crearTaller(datos) else repo.actualizarTaller(datos)
            when (r) {
                is Resultado.Exito -> {
                    taller = r.datos
                    llenar(r.datos)
                    aviso = when {
                        anterior == null ->
                            "Taller registrado. Quedará pendiente de aprobación antes de mostrarse en el catálogo."
                        r.datos.volvioARevision == true && anterior.estadoVerificacion == EstadoVerificacion.RECHAZADO ->
                            "Cambios guardados. Tu taller volvió a revisión para ser evaluado nuevamente."
                        r.datos.volvioARevision == true ->
                            "Tu taller volvió a revisión porque cambiaste el nombre o la comunidad."
                        else -> "Cambios guardados."
                    }
                }
                is Resultado.Error -> errorGuardar = r.textoCompleto
            }
            guardando = false
        }
    }

    private companion object {
        val WHATSAPP_VALIDO = Regex("^[0-9]{10,15}$")
        val CP_VALIDO = Regex("^[0-9]{5}$")
    }
}