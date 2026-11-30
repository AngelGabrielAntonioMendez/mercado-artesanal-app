package com.mercadoartesanal.app.data.remote

import com.google.gson.GsonBuilder
import com.mercadoartesanal.app.BuildConfig
import com.mercadoartesanal.app.data.local.SesionManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Arma Retrofit con:
 *  1) Un interceptor que agrega "Authorization: Bearer <token>" si hay sesión.
 *  2) Si la API responde 401 (token vencido) se cierra la sesión.
 *  3) Log de las peticiones en Logcat (solo en debug).
 *  4) Los campos null SÍ se mandan en el JSON (serializeNulls) para poder borrar
 *     un dato al editar, por ejemplo quitar el material de un producto.
 */
object ClienteApi {

    fun crear(sesion: SesionManager): ApiService {
        val autorizacion = Interceptor { chain ->
            val token = sesion.tokenActual()
            val peticion = chain.request().newBuilder().apply {
                if (token != null) header("Authorization", "Bearer $token")
            }.build()

            val respuesta = chain.proceed(peticion)
            // /auth/login también responde 401 si la contraseña está mal; ahí no hay token y no cerramos nada.
            if (respuesta.code == 401 && token != null) sesion.expirar()
            respuesta
        }

        val log = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }

        val okHttp = OkHttpClient.Builder()
            .addInterceptor(autorizacion)
            .addInterceptor(log)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_URL)
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create(GsonBuilder().serializeNulls().create()))
            .build()
            .create(ApiService::class.java)
    }
}