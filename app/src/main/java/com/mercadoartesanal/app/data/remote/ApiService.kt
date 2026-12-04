package com.mercadoartesanal.app.data.remote

import com.mercadoartesanal.app.data.modelos.ActivoPeticion
import com.mercadoartesanal.app.data.modelos.AuthRespuesta
import com.mercadoartesanal.app.data.modelos.Categoria
import com.mercadoartesanal.app.data.modelos.Comunidad
import com.mercadoartesanal.app.data.modelos.ConsultaPeticion
import com.mercadoartesanal.app.data.modelos.ConsultaRespuesta
import com.mercadoartesanal.app.data.modelos.CodigoPostal
import com.mercadoartesanal.app.data.modelos.ConsultasTaller
import com.mercadoartesanal.app.data.modelos.CotizacionRespuesta
import com.mercadoartesanal.app.data.modelos.CotizarPeticion
import com.mercadoartesanal.app.data.modelos.ImagenProducto
import com.mercadoartesanal.app.data.modelos.LoginPeticion
import com.mercadoartesanal.app.data.modelos.MiProducto
import com.mercadoartesanal.app.data.modelos.MiTaller
import com.mercadoartesanal.app.data.modelos.OpcionEntrega
import com.mercadoartesanal.app.data.modelos.OpcionEntregaCambios
import com.mercadoartesanal.app.data.modelos.OpcionEntregaNueva
import com.mercadoartesanal.app.data.modelos.PagoRespuesta
import com.mercadoartesanal.app.data.modelos.PasswordPeticion
import com.mercadoartesanal.app.data.modelos.PaginaProductos
import com.mercadoartesanal.app.data.modelos.Pedido
import com.mercadoartesanal.app.data.modelos.PedidoPeticion
import com.mercadoartesanal.app.data.modelos.PerfilPeticion
import com.mercadoartesanal.app.data.modelos.ProductoDetalle
import com.mercadoartesanal.app.data.modelos.ProductoPeticion
import com.mercadoartesanal.app.data.modelos.RegistroPeticion
import com.mercadoartesanal.app.data.modelos.Taller
import com.mercadoartesanal.app.data.modelos.TallerPeticion
import com.mercadoartesanal.app.data.modelos.Usuario
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.QueryMap

/**
 * Las rutas de mercado-artesanal-api que usa la app (las mismas que usa la web).
 * La URL base (…/api/) está en app/build.gradle.kts → BuildConfig.API_URL.
 * El token se agrega solo en ClienteApi.
 * Las rutas que regresan 204 (sin contenido) usan Response<Unit>.
 */
interface ApiService {

    // ---------- Auth ----------
    @POST("auth/login")
    suspend fun login(@Body datos: LoginPeticion): Response<AuthRespuesta>

    @POST("auth/registro")
    suspend fun registro(@Body datos: RegistroPeticion): Response<AuthRespuesta>

    @GET("auth/perfil")
    suspend fun perfil(): Response<Usuario>

    @PUT("auth/perfil")
    suspend fun actualizarPerfil(@Body datos: PerfilPeticion): Response<Usuario>

    @PUT("auth/password")
    suspend fun cambiarPassword(@Body datos: PasswordPeticion): Response<Unit>

    // ---------- Catálogo (público) ----------
    @GET("productos")
    suspend fun productos(@QueryMap filtros: Map<String, String>): Response<PaginaProductos>

    @GET("productos/{slug}")
    suspend fun producto(@Path("slug") slug: String): Response<ProductoDetalle>

    @GET("categorias")
    suspend fun categorias(): Response<List<Categoria>>

    @GET("comunidades")
    suspend fun comunidades(): Response<List<Comunidad>>

    @GET("productores")
    suspend fun talleres(): Response<List<Taller>>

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

    @GET("envios/codigo-postal/{cp}")
    suspend fun codigoPostal(@Path("cp") cp: String): Response<CodigoPostal>

    // ---------- Pedidos (requieren sesión) ----------
    @POST("pedidos")
    suspend fun crearPedido(@Body datos: PedidoPeticion): Response<Pedido>

    @GET("pedidos")
    suspend fun misPedidos(): Response<List<Pedido>>

    @GET("pedidos/{id}")
    suspend fun pedido(@Path("id") id: Long): Response<Pedido>

    @POST("pedidos/{id}/pago")
    suspend fun crearPago(@Path("id") id: Long): Response<PagoRespuesta>

    // ---------- Panel del artesano: mi taller ----------
    @GET("mi-taller")
    suspend fun miTaller(): Response<MiTaller>

    @POST("mi-taller")
    suspend fun crearTaller(@Body datos: TallerPeticion): Response<MiTaller>

    @PUT("mi-taller")
    suspend fun actualizarTaller(@Body datos: TallerPeticion): Response<MiTaller>

    /** La foto del taller va en el campo "foto" (jpg, png o webp; máximo 5 MB) */
    @Multipart
    @POST("mi-taller/foto")
    suspend fun subirFotoTaller(@Part foto: MultipartBody.Part): Response<MiTaller>

    @DELETE("mi-taller/foto")
    suspend fun eliminarFotoTaller(): Response<Unit>

    // ---------- Panel del artesano: productos ----------
    @GET("mi-taller/productos")
    suspend fun misProductos(): Response<List<MiProducto>>

    @GET("mi-taller/productos/{id}")
    suspend fun miProducto(@Path("id") id: Long): Response<MiProducto>

    @POST("mi-taller/productos")
    suspend fun crearProducto(@Body datos: ProductoPeticion): Response<MiProducto>

    @PUT("mi-taller/productos/{id}")
    suspend fun actualizarProducto(@Path("id") id: Long, @Body datos: ProductoPeticion): Response<MiProducto>

    @PATCH("mi-taller/productos/{id}")
    suspend fun cambiarActivo(@Path("id") id: Long, @Body datos: ActivoPeticion): Response<MiProducto>

    @DELETE("mi-taller/productos/{id}")
    suspend fun eliminarProducto(@Path("id") id: Long): Response<Unit>

    /** La foto va en el campo "imagen" (jpg, png o webp; máximo 5 MB) */
    @Multipart
    @POST("mi-taller/productos/{id}/imagenes")
    suspend fun subirImagen(@Path("id") id: Long, @Part imagen: MultipartBody.Part): Response<ImagenProducto>

    @DELETE("mi-taller/productos/{id}/imagenes/{imagenId}")
    suspend fun eliminarImagen(@Path("id") id: Long, @Path("imagenId") imagenId: Long): Response<Unit>

    @PATCH("mi-taller/productos/{id}/imagenes/{imagenId}/principal")
    suspend fun marcarPrincipal(@Path("id") id: Long, @Path("imagenId") imagenId: Long): Response<List<ImagenProducto>>

    // ---------- Panel del artesano: entregas ----------
    @GET("mi-taller/opciones-entrega")
    suspend fun misOpcionesEntrega(): Response<List<OpcionEntrega>>

    @POST("mi-taller/opciones-entrega")
    suspend fun crearOpcionEntrega(@Body datos: OpcionEntregaNueva): Response<OpcionEntrega>

    @PUT("mi-taller/opciones-entrega/{id}")
    suspend fun actualizarOpcionEntrega(@Path("id") id: Long, @Body datos: OpcionEntregaCambios): Response<OpcionEntrega>

    @DELETE("mi-taller/opciones-entrega/{id}")
    suspend fun eliminarOpcionEntrega(@Path("id") id: Long): Response<Unit>

    // ---------- Panel del artesano: ventas y consultas ----------
    @GET("mi-taller/pedidos")
    suspend fun ventas(@QueryMap filtros: Map<String, String>): Response<List<Pedido>>

    /** Cuerpo: { estado, guia?, tracking_url? }. guia y tracking_url solo al pasar a "enviado". */
    @PATCH("mi-taller/pedidos/{id}")
    suspend fun cambiarEstadoVenta(@Path("id") id: Long, @Body datos: Map<String, String>): Response<Pedido>

    @GET("mi-taller/consultas")
    suspend fun consultas(@QueryMap filtros: Map<String, String>): Response<ConsultasTaller>
}