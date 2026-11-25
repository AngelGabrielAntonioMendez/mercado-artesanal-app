package com.mercadoartesanal.app.data.remote

import com.mercadoartesanal.app.data.modelos.AuthRespuesta
import com.mercadoartesanal.app.data.modelos.Categoria
import com.mercadoartesanal.app.data.modelos.Comunidad
import com.mercadoartesanal.app.data.modelos.ConsultaPeticion
import com.mercadoartesanal.app.data.modelos.ConsultaRespuesta
import com.mercadoartesanal.app.data.modelos.CotizacionRespuesta
import com.mercadoartesanal.app.data.modelos.CotizarPeticion
import com.mercadoartesanal.app.data.modelos.LoginPeticion
import com.mercadoartesanal.app.data.modelos.OpcionEntrega
import com.mercadoartesanal.app.data.modelos.PagoRespuesta
import com.mercadoartesanal.app.data.modelos.PaginaProductos
import com.mercadoartesanal.app.data.modelos.Pedido
import com.mercadoartesanal.app.data.modelos.PedidoPeticion
import com.mercadoartesanal.app.data.modelos.ProductoDetalle
import com.mercadoartesanal.app.data.modelos.RegistroPeticion
import com.mercadoartesanal.app.data.modelos.Taller
import com.mercadoartesanal.app.data.modelos.Usuario
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.QueryMap

/**
 * Las rutas de mercado-artesanal-api que usa la app (las mismas que usa la web).
 * La URL base (…/api/) está en app/build.gradle.kts → BuildConfig.API_URL.
 * El token se agrega solo en ClienteApi.
 */
interface ApiService {

    // ---------- Auth ----------
    @POST("auth/login")
    suspend fun login(@Body datos: LoginPeticion): Response<AuthRespuesta>

    @POST("auth/registro")
    suspend fun registro(@Body datos: RegistroPeticion): Response<AuthRespuesta>

    @GET("auth/perfil")
    suspend fun perfil(): Response<Usuario>

    // ---------- Catálogo (público) ----------
    @GET("productos")
    suspend fun productos(@QueryMap filtros: Map<String, String>): Response<PaginaProductos>

    @GET("productos/{slug}")
    suspend fun producto(@Path("slug") slug: String): Response<ProductoDetalle>

    @GET("categorias")
    suspend fun categorias(): Response<List<Categoria>>

    @GET("comunidades")
    suspend fun comunidades(): Response<List<Comunidad>>

    @GET("productores/{id}")
    suspend fun taller(@Path("id") id: Long): Response<Taller>

    // ---------- Contacto por WhatsApp ----------
    @POST("consultas")
    suspend fun registrarConsulta(@Body datos: ConsultaPeticion): Response<ConsultaRespuesta>

    // ---------- Entrega ----------
    @GET("productores/{id}/opciones-entrega")
    suspend fun opcionesEntrega(@Path("id") productorId: Long): Response<List<OpcionEntrega>>

    @POST("envios/cotizar")
    suspend fun cotizarEnvio(@Body datos: CotizarPeticion): Response<CotizacionRespuesta>

    // ---------- Pedidos (requieren sesión) ----------
    @POST("pedidos")
    suspend fun crearPedido(@Body datos: PedidoPeticion): Response<Pedido>

    @GET("pedidos")
    suspend fun misPedidos(): Response<List<Pedido>>

    @GET("pedidos/{id}")
    suspend fun pedido(@Path("id") id: Long): Response<Pedido>

    @POST("pedidos/{id}/pago")
    suspend fun crearPago(@Path("id") id: Long): Response<PagoRespuesta>
}