package com.mercadoartesanal.app.data.repository

import com.mercadoartesanal.app.data.local.SesionManager
import com.mercadoartesanal.app.data.modelos.AuthRespuesta
import com.mercadoartesanal.app.data.modelos.LoginPeticion
import com.mercadoartesanal.app.data.modelos.PasswordPeticion
import com.mercadoartesanal.app.data.modelos.PerfilPeticion
import com.mercadoartesanal.app.data.modelos.RegistroPeticion
import com.mercadoartesanal.app.data.modelos.Usuario
import com.mercadoartesanal.app.data.remote.ApiService
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.remote.llamarApi
import com.mercadoartesanal.app.data.remote.llamarApiSinCuerpo

/** Login, registro y cierre de sesión. Si todo sale bien, guarda el token en el teléfono. */
class AuthRepository(
    private val api: ApiService,
    private val sesion: SesionManager,
) {
    suspend fun login(email: String, password: String): Resultado<Usuario> =
        guardarSiSalioBien(llamarApi { api.login(LoginPeticion(email.trim(), password)) })

    suspend fun registrar(nombre: String, email: String, password: String, telefono: String?): Resultado<Usuario> =
        guardarSiSalioBien(
            llamarApi {
                api.registro(
                    RegistroPeticion(
                        nombre = nombre.trim(),
                        email = email.trim(),
                        password = password,
                        telefono = telefono?.trim()?.ifBlank { null },
                    )
                )
            }
        )

    suspend fun cerrarSesion() = sesion.cerrar()

    /** Datos completos del usuario (con teléfono y taller) */
    suspend fun perfil() = llamarApi { api.perfil() }

    /** Cambia nombre y teléfono, y actualiza el nombre guardado en el teléfono. */
    suspend fun actualizarPerfil(nombre: String, telefono: String?): Resultado<Usuario> {
        val r = llamarApi { api.actualizarPerfil(PerfilPeticion(nombre.trim(), telefono?.trim()?.ifBlank { null })) }
        if (r is Resultado.Exito) sesion.actualizarDatos(r.datos)
        return r
    }

    suspend fun cambiarPassword(actual: String, nueva: String) =
        llamarApiSinCuerpo { api.cambiarPassword(PasswordPeticion(actual, nueva)) }

    private suspend fun guardarSiSalioBien(resultado: Resultado<AuthRespuesta>): Resultado<Usuario> =
        when (resultado) {
            is Resultado.Exito -> {
                sesion.guardar(resultado.datos.token, resultado.datos.usuario)
                Resultado.Exito(resultado.datos.usuario)
            }
            is Resultado.Error -> resultado
        }
}