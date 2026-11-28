package com.mercadoartesanal.app.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.repository.AuthRepository
import kotlinx.coroutines.launch

/** Lógica de las pantallas de login y registro (las mismas validaciones que la API). */
class AuthViewModel(private val repo: AuthRepository) : ViewModel() {

    var nombre by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var telefono by mutableStateOf("")

    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun limpiarError() {
        error = null
    }

    fun iniciarSesion(alEntrar: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            error = "Escribe tu correo y tu contraseña."
            return
        }
        ejecutar(alEntrar) { repo.login(email, password) }
    }

    fun registrarse(alEntrar: () -> Unit) {
        val errores = buildList {
            if (nombre.isBlank()) add("Escribe tu nombre.")
            if (!EMAIL_VALIDO.matches(email.trim())) add("El correo no es válido.")
            if (password.length < 8) add("La contraseña debe tener al menos 8 caracteres.")
            if (telefono.isNotBlank() && !TELEFONO_VALIDO.matches(telefono.trim())) {
                add("El teléfono debe tener solo dígitos (10 a 15).")
            }
        }
        if (errores.isNotEmpty()) {
            error = errores.joinToString("\n")
            return
        }
        ejecutar(alEntrar) { repo.registrar(nombre, email, password, telefono) }
    }

    private fun ejecutar(alEntrar: () -> Unit, accion: suspend () -> Resultado<*>) {
        if (cargando) return
        cargando = true
        error = null
        viewModelScope.launch {
            when (val r = accion()) {
                is Resultado.Exito -> {
                    password = ""
                    alEntrar()
                }
                is Resultado.Error -> error = r.textoCompleto
            }
            cargando = false
        }
    }

    private companion object {
        val EMAIL_VALIDO = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
        val TELEFONO_VALIDO = Regex("^[0-9]{10,15}$")
    }
}