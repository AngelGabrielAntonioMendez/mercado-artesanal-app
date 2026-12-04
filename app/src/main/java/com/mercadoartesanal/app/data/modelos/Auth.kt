package com.mercadoartesanal.app.data.modelos

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

/** POST /auth/login */
data class LoginPeticion(
    val email: String,
    val password: String,
)

/** POST /auth/registro (telefono es opcional: solo dígitos, 10 a 15) */
data class RegistroPeticion(
    val nombre: String,
    val email: String,
    val password: String,
    val telefono: String? = null,
)

/** Taller del usuario (solo viene en GET /auth/perfil; null si no tiene). */
data class TallerResumen(
    val id: Long,
    @SerializedName("nombre_taller") val nombreTaller: String,
    @SerializedName("estado_verificacion") val estadoVerificacion: String,
)

data class Usuario(
    val id: Long,
    val nombre: String,
    val email: String,
    val telefono: String?,
    val rol: String,              // "usuario", "evaluador" o "admin"
    val productor: TallerResumen?,
)

/** Roles de la API. El evaluador revisa talleres (desde la web) y no puede tener taller. */
object Roles {
    const val USUARIO = "usuario"
    const val EVALUADOR = "evaluador"
    const val ADMIN = "admin"

    fun etiqueta(rol: String): String? = when (rol) {
        ADMIN -> "Administrador"
        EVALUADOR -> "Evaluador"
        else -> null
    }
}

/** PUT /auth/perfil: solo nombre y teléfono (telefono null lo borra) */
data class PerfilPeticion(
    val nombre: String,
    val telefono: String?,
)

/** PUT /auth/password (responde 204 sin contenido) */
data class PasswordPeticion(
    val actual: String,
    val nueva: String,
)

/** Respuesta de login y registro */
data class AuthRespuesta(
    val usuario: Usuario,
    val token: String,
)

/** Así responde la API cuando algo sale mal: { error, detalles } */
data class ErrorApi(
    val error: String?,
    val detalles: JsonElement?,
    val detalle: String?,
)