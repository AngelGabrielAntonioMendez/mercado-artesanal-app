package com.mercadoartesanal.app

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.request.crossfade
import coil3.svg.SvgDecoder
import com.mercadoartesanal.app.data.carrito.Carrito
import com.mercadoartesanal.app.data.local.SesionManager
import com.mercadoartesanal.app.data.remote.ApiService
import com.mercadoartesanal.app.data.remote.ClienteApi
import com.mercadoartesanal.app.data.repository.AuthRepository
import com.mercadoartesanal.app.data.repository.CatalogoRepository
import com.mercadoartesanal.app.data.repository.PedidoRepository
import com.mercadoartesanal.app.data.repository.TallerRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Se crea UNA vez al abrir la app, antes que cualquier pantalla.
 * Aquí viven los objetos compartidos (API, sesión, repositorios y carrito)
 * para que todas las pantallas usen los mismos.
 * Se registra en AndroidManifest.xml con android:name=".MercadoApp"
 */
class MercadoApp : Application(), SingletonImageLoader.Factory {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val sesion: SesionManager by lazy { SesionManager(this, scope) }
    private val api: ApiService by lazy { ClienteApi.crear(sesion) }

    val authRepository by lazy { AuthRepository(api, sesion) }
    val catalogoRepository by lazy { CatalogoRepository(api) }
    val pedidoRepository by lazy { PedidoRepository(api) }
    val tallerRepository by lazy { TallerRepository(api) }
    val carrito by lazy { Carrito() }

    /** Configuración de Coil (carga de imágenes): también entiende SVG y hace un fundido suave. */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components { add(SvgDecoder.Factory()) }
            .crossfade(true)
            .build()
}