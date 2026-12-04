package com.mercadoartesanal.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mercadoartesanal.app.data.modelos.Usuario
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(name = "sesion")

/** Estado de la sesión que observa toda la app. */
sealed interface EstadoSesion {
    /** Todavía se está leyendo el teléfono (dura milisegundos al abrir la app). */
    data object Cargando : EstadoSesion
    data object SinSesion : EstadoSesion
    data class Activa(
        val token: String,
        val nombre: String,
        val email: String,
        val rol: String,
    ) : EstadoSesion
}

/**
 * Guarda el token JWT y los datos básicos del usuario en el teléfono (DataStore),
 * para no pedir login cada vez que se abre la app. (Es lo mismo que hace la web con localStorage.)
 */
class SesionManager(context: Context, private val scope: CoroutineScope) {

    private val dataStore = context.applicationContext.dataStore

    private object Claves {
        val TOKEN = stringPreferencesKey("token")
        val NOMBRE = stringPreferencesKey("nombre")
        val EMAIL = stringPreferencesKey("email")
        val ROL = stringPreferencesKey("rol")
    }

    val estado: StateFlow<EstadoSesion> = dataStore.data
        .map { prefs ->
            val token = prefs[Claves.TOKEN]
            if (token == null) {
                EstadoSesion.SinSesion
            } else {
                EstadoSesion.Activa(
                    token = token,
                    nombre = prefs[Claves.NOMBRE].orEmpty(),
                    email = prefs[Claves.EMAIL].orEmpty(),
                    rol = prefs[Claves.ROL] ?: "usuario",
                )
            }
        }
        .stateIn(scope, SharingStarted.Eagerly, EstadoSesion.Cargando)

    /** Lo usa el interceptor de OkHttp (no puede ser suspend). */
    fun tokenActual(): String? = (estado.value as? EstadoSesion.Activa)?.token

    suspend fun guardar(token: String, usuario: Usuario) {
        dataStore.edit {
            it[Claves.TOKEN] = token
            it[Claves.NOMBRE] = usuario.nombre
            it[Claves.EMAIL] = usuario.email
            it[Claves.ROL] = usuario.rol
        }
    }

    /** Actualiza nombre, correo y rol sin tocar el token (después de editar el perfil) */
    suspend fun actualizarDatos(usuario: Usuario) {
        dataStore.edit {
            it[Claves.NOMBRE] = usuario.nombre
            it[Claves.EMAIL] = usuario.email
            it[Claves.ROL] = usuario.rol
        }
    }

    suspend fun cerrar() {
        dataStore.edit { it.clear() }
    }

    /** Se llama desde el interceptor cuando la API dice 401 (token vencido). */
    fun expirar() {
        scope.launch { cerrar() }
    }
}