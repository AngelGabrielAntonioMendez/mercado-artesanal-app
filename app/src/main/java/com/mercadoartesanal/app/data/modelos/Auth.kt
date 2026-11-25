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
    val rol: String,              // "usuario" o "admin"
    val productor: TallerResumen?,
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