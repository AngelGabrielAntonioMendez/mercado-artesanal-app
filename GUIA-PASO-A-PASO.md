# Mercado Artesanal – App Android paso a paso

Guía para armar la app **desde cero** en Android Studio (Kotlin + Jetpack Compose).
Cada paso termina en un **commit**. Al final de cada paso la app compila.

> La app NO tiene backend propio: es un cliente de `mercado-artesanal-api` (igual que la web).
> Nunca se conecta directo a la base de datos.

Orden:

| Paso | Qué haces | Commit sugerido |
|---|---|---|
| 0 | Crear proyecto y repo | `chore: proyecto inicial` |
| 1 | Dependencias y permisos | `build: retrofit, datastore, coil y permisos de red` |
| 2 | Modelos (JSON de la API) | `feat: modelos de la API` |
| 3 | Conexión con la API y sesión | `feat: cliente de la API y manejo de sesion` |
| 4 | Repositorios, carrito y clase Application | `feat: repositorios y carrito` |
| 5 | Tema, utilidades, login y registro | `feat: login y registro` |
| 6 | Catálogo | `feat: catalogo de productos` |
| 7 | Detalle de producto + WhatsApp | `feat: detalle de producto y contacto por WhatsApp` |
| 8 | Carrito | `feat: pantalla de carrito` |

---

## PASO 0 – Crear el proyecto

1. Android Studio → **File → New → New Project → Empty Activity** → Next.
2. Llena así:
   - **Name:** `MercadoArtesanal`
   - **Package name:** `com.mercadoartesanal.app`  ← importante, todos los códigos usan este paquete
   - **Save location:** `C:\DSWW\App Artesanias\mercado-artesanal-app`
   - **Language:** Kotlin
   - **Minimum SDK:** API 26
   - **Build configuration language:** Kotlin DSL (build.gradle.kts)
3. Finish y espera a que Gradle termine de sincronizar.
   - Si al compilar sale **"Aar Dependency compatibility issues … compile against version 37"**: abre `app/build.gradle.kts` y en `compileSdk` cambia `release(36)` por `release(37)` (deja `minorApiLevel = 1`). Luego **Sync Now**. `targetSdk = 36` se queda igual.
4. Dale ▶ Run para comprobar que abre el "Hello Android".

Abre la **Terminal** de Android Studio (abajo) y:

```powershell
git init
git add .
git commit -m "chore: proyecto inicial"
```

(El `.gitignore` que crea Android Studio ya excluye `build/` y `local.properties`.)

---

## PASO 1 – Dependencias y permisos

### 1.1 `gradle/libs.versions.toml`

**No borres nada** de lo que ya tiene. Solo **agrega** estas líneas en cada sección.

En `[versions]` agrega:

```toml
retrofit = "3.0.0"
okhttp = "5.1.0"
datastore = "1.1.7"
coil = "3.3.0"
navigationCompose = "2.10.2"
materialIconsExtended = "1.7.8"
```

En `[libraries]` agrega:

```toml
# Red: Retrofit hace las peticiones HTTP y Gson convierte el JSON en clases Kotlin
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
retrofit-gson = { group = "com.squareup.retrofit2", name = "converter-gson", version.ref = "retrofit" }
okhttp-logging = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "okhttp" }

# Guarda el token JWT en el telefono
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }

# Carga imagenes desde URL
coil-compose = { group = "io.coil-kt.coil3", name = "coil-compose", version.ref = "coil" }
coil-network-okhttp = { group = "io.coil-kt.coil3", name = "coil-network-okhttp", version.ref = "coil" }

# Navegacion entre pantallas, iconos y ViewModel en Compose
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }
androidx-compose-material-icons-extended = { group = "androidx.compose.material", name = "material-icons-extended", version.ref = "materialIconsExtended" }
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycleRuntimeKtx" }
androidx-lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycleRuntimeKtx" }
```

> Si alguna de las últimas cuatro ya existe en tu archivo, no la dupliques.
> Si tu archivo no tiene `lifecycleRuntimeKtx` en `[versions]`, usa el nombre que tenga la versión de lifecycle.

### 1.2 `app/build.gradle.kts`

Dentro de `android { ... }`:

**a)** Busca `buildTypes { release { ... } }` y déjalo así (agrega el bloque `debug` y la línea `buildConfigField` en release, conserva lo demás que ya tenga release):

```kotlin
    buildTypes {
        debug {
            // 10.0.2.2 = "localhost de tu PC" visto desde el emulador.
            // Así pruebas con la API corriendo en tu compu (npm run dev).
            buildConfigField("String", "API_URL", "\"http://10.0.2.2:3000/api/\"")
        }
        release {
            // Cuando la API esté publicada, cambia por tu dominio real (con https).
            buildConfigField("String", "API_URL", "\"https://TU-DOMINIO.com/api/\"")
            // ...lo que ya tenía tu bloque release se queda aquí
        }
    }
```

**b)** Busca `buildFeatures { compose = true }` y agrega `buildConfig = true`:

```kotlin
    buildFeatures {
        compose = true
        buildConfig = true
    }
```

**c)** Dentro de `dependencies { ... }` agrega:

```kotlin
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Conexión con mercado-artesanal-api
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp.logging)

    // Sesión (token JWT)
    implementation(libs.androidx.datastore.preferences)

    // Imágenes
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
```

Dale **Sync Now** (barra amarilla arriba).

### 1.3 Permitir http hacia tu PC

Android bloquea `http://` por defecto. Crea la carpeta `app/src/main/res/xml/` (clic derecho en `res` → New → Directory → `xml`) y dentro el archivo **`network_security_config.xml`**:

```xml
<?xml version="1.0" encoding="utf-8"?>
<!-- Solo permitimos http hacia la API local (emulador -> tu PC).
     En producción la API debe ir por https. -->
<network-security-config>
    <domain-config cleartextTrafficPermitted="true">
        <domain includeSubdomains="false">10.0.2.2</domain>
        <domain includeSubdomains="false">localhost</domain>
    </domain-config>
</network-security-config>
```

### 1.4 `app/src/main/AndroidManifest.xml`

Agrega el permiso de internet **arriba de** `<application`:

```xml
    <uses-permission android:name="android.permission.INTERNET" />
```

Y dentro de la etiqueta `<application ...>` agrega este atributo:

```xml
        android:networkSecurityConfig="@xml/network_security_config"
```

Compila (▶ o **Build → Make Project**) y:

```powershell
git add .
git commit -m "build: retrofit, datastore, coil y permisos de red"
```

---

## PASO 2 – Modelos (las clases que representan el JSON)

Clic derecho en `com.mercadoartesanal.app` → **New → Package** → `data.remote.modelos`.
Dentro crea estos 5 archivos (**New → Kotlin Class/File → File**).

### `data/remote/modelos/Auth.kt`

```kotlin
package com.mercadoartesanal.app.data.remote.modelos

import com.google.gson.annotations.SerializedName

// ---- Lo que se ENVÍA a la API ----

/** POST /auth/login */
data class LoginPeticion(
    val email: String,
    val password: String,
)

/** POST /auth/registro. telefono es opcional (si va null, Gson no lo manda). */
data class RegistroPeticion(
    val nombre: String,
    val email: String,
    val password: String,
    val telefono: String? = null,
)

// ---- Lo que RESPONDE la API ----

/** Usuario que regresa login/registro. rol: "usuario" o "admin". */
data class Usuario(
    val id: Long,
    val nombre: String,
    val email: String,
    val telefono: String?,
    val rol: String,
)

/** Respuesta de login y registro: el usuario y su token JWT. */
data class AuthRespuesta(
    val usuario: Usuario,
    val token: String,
)

/** GET /auth/perfil. Si el usuario tiene taller, trae productor_id y su estado. */
data class Perfil(
    val id: Long,
    val nombre: String,
    val email: String,
    val telefono: String?,
    val rol: String,
    @SerializedName("productor_id") val productorId: Long?,
    @SerializedName("nombre_taller") val nombreTaller: String?,
    @SerializedName("estado_verificacion") val estadoVerificacion: String?, // pendiente | aprobado | rechazado
)
```

### `data/remote/modelos/Producto.kt`

```kotlin
package com.mercadoartesanal.app.data.remote.modelos

import com.google.gson.annotations.SerializedName

/** modo_venta "fijo": se compra en la app. "tratar": se platica el precio por WhatsApp. */
object ModoVenta {
    const val FIJO = "fijo"
    const val TRATAR = "tratar"
}

data class CategoriaCorta(
    val slug: String,
    val nombre: String,
)

data class ProductorCorto(
    val id: Long,
    @SerializedName("nombre_taller") val nombreTaller: String,
)

data class ComunidadCorta(
    val id: Long,
    val nombre: String,
    val region: String,
    val municipio: String? = null,
)

/** Cada producto de GET /productos (la "tarjeta" del catálogo). */
data class ProductoTarjeta(
    val id: Long,
    val nombre: String,
    val slug: String,
    val precio: Double,
    @SerializedName("modo_venta") val modoVenta: String,
    val stock: Int?,
    val imagen: String?,
    val categoria: CategoriaCorta,
    val productor: ProductorCorto,
    val comunidad: ComunidadCorta,
)

/** Respuesta paginada de GET /productos */
data class PaginaProductos(
    val pagina: Int,
    val limite: Int,
    val total: Int,
    @SerializedName("total_paginas") val totalPaginas: Int,
    val productos: List<ProductoTarjeta>,
)

data class ImagenProducto(
    val id: Long,
    val url: String,
    val orden: Int?,
    @SerializedName("es_principal") val esPrincipal: Boolean,
)

data class Medidas(
    val alto: Double?,
    val ancho: Double?,
    val largo: Double?,
)

data class ProductorDetalle(
    val id: Long,
    @SerializedName("nombre_taller") val nombreTaller: String,
    val artesano: String?,
    val biografia: String?,
    @SerializedName("foto_url") val fotoUrl: String?,
    val whatsapp: String?,
)

/** GET /productos/{slug} */
data class ProductoDetalle(
    val id: Long,
    val nombre: String,
    val slug: String,
    val descripcion: String?,
    @SerializedName("modo_venta") val modoVenta: String,
    val precio: Double,
    val stock: Int?,
    val material: String?,
    val tecnica: String?,
    @SerializedName("peso_g") val pesoG: Double?,
    @SerializedName("medidas_cm") val medidasCm: Medidas?,
    val imagenes: List<ImagenProducto>?,
    val categoria: CategoriaCorta,
    val productor: ProductorDetalle,
    val comunidad: ComunidadCorta,
    @SerializedName("whatsapp_url") val whatsappUrl: String?,
)

/**
 * Filtros de GET /productos. Se convierten a query params con [aQuery].
 * orden: recientes | precio_asc | precio_desc. limite máximo: 50.
 */
data class FiltrosProductos(
    val q: String? = null,
    val categoria: String? = null,   // slug de la categoría
    val comunidad: Long? = null,
    val region: String? = null,
    val productor: Long? = null,
    val modo: String? = null,        // fijo | tratar
    val orden: String = "recientes",
    val pagina: Int = 1,
    val limite: Int = 12,
) {
    fun aQuery(): Map<String, String> = buildMap {
        q?.takeIf { it.isNotBlank() }?.let { put("q", it.trim()) }
        categoria?.let { put("categoria", it) }
        comunidad?.let { put("comunidad", it.toString()) }
        region?.let { put("region", it) }
        productor?.let { put("productor", it.toString()) }
        modo?.let { put("modo", it) }
        put("orden", orden)
        put("pagina", pagina.toString())
        put("limite", limite.toString())
    }
}
```

### `data/remote/modelos/Catalogo.kt`

```kotlin
package com.mercadoartesanal.app.data.remote.modelos

import com.google.gson.annotations.SerializedName

/** GET /categorias */
data class Categoria(
    val id: Long,
    val nombre: String,
    val slug: String,
    val descripcion: String?,
    @SerializedName("total_productos") val totalProductos: Int?,
)

/** GET /comunidades/regiones (las 8 regiones de Oaxaca) */
data class Region(
    val region: String,
    @SerializedName("total_comunidades") val totalComunidades: Int,
)

/** GET /comunidades */
data class Comunidad(
    val id: Long,
    val nombre: String,
    val municipio: String?,
    val distrito: String?,
    val region: String,
    @SerializedName("total_productores") val totalProductores: Int?,
)
```

### `data/remote/modelos/Pedido.kt`

```kotlin
package com.mercadoartesanal.app.data.remote.modelos

import com.google.gson.annotations.SerializedName

// ---------------- Opciones de entrega ----------------

/** tipo: recoger_taller | costo_fijo | envia (paquetería cotizada) */
object TipoEntrega {
    const val RECOGER = "recoger_taller"
    const val COSTO_FIJO = "costo_fijo"
    const val PAQUETERIA = "envia"
}

/** GET /productores/{id}/opciones-entrega */
data class OpcionEntrega(
    val id: Long,
    @SerializedName("productor_id") val productorId: Long,
    val tipo: String,
    @SerializedName("costo_fijo") val costoFijo: Double?,
    val instrucciones: String?,
    val activo: Boolean,
)

data class ItemPedido(
    @SerializedName("producto_id") val productoId: Long,
    val cantidad: Int,
)

/** POST /envios/cotizar */
data class CotizarPeticion(
    @SerializedName("productor_id") val productorId: Long,
    @SerializedName("cp_destino") val cpDestino: String,
    val productos: List<ItemPedido>,
)

data class OpcionPaqueteria(
    val paqueteria: String,
    val servicio: String,
    val costo: Double,
)

data class CotizacionRespuesta(
    @SerializedName("opcion_entrega_id") val opcionEntregaId: Long,
    val opciones: List<OpcionPaqueteria>,
)

// ---------------- Pedidos ----------------

/**
 * Dirección de envío. Obligatoria si la opción NO es "recoger_taller".
 * paqueteria y servicio solo se mandan si el tipo es "envia".
 */
data class DireccionEnvio(
    val destinatario: String,
    val telefono: String,
    val calle: String,
    val colonia: String,
    val ciudad: String,
    @SerializedName("entidad_federativa") val entidadFederativa: String,
    val cp: String,
    val paqueteria: String? = null,
    val servicio: String? = null,
)

/** POST /pedidos. Un pedido es de UN solo taller (productor). */
data class PedidoPeticion(
    @SerializedName("productor_id") val productorId: Long,
    val productos: List<ItemPedido>,
    @SerializedName("opcion_entrega_id") val opcionEntregaId: Long,
    val envio: DireccionEnvio? = null,
    val nota: String? = null,
)

data class DetallePedido(
    @SerializedName("producto_id") val productoId: Long,
    @SerializedName("nombre_producto") val nombreProducto: String,
    val cantidad: Int,
    @SerializedName("precio_unitario") val precioUnitario: Double,
    val subtotal: Double,
    val imagen: String?,
)

data class EnvioPedido(
    val tipo: String?,
    val costo: Double?,
    val paqueteria: String?,
    val servicio: String?,
    val destinatario: String?,
    val calle: String?,
    val colonia: String?,
    val ciudad: String?,
    val cp: String?,
    val guia: String?,
    @SerializedName("tracking_url") val trackingUrl: String?,
    @SerializedName("estado_envio") val estadoEnvio: String?,
)

/** Estados posibles de un pedido (columna pedido.estado). */
object EstadoPedido {
    const val PENDIENTE_PAGO = "pendiente_pago"
}

/** GET /pedidos y GET /pedidos/{id} */
data class Pedido(
    val id: Long,
    val estado: String,
    @SerializedName("estado_pago") val estadoPago: String?,
    val subtotal: Double,
    @SerializedName("costo_envio") val costoEnvio: Double,
    val total: Double,
    val nota: String?,
    val productor: ProductorCorto,
    val envio: EnvioPedido?,
    val productos: List<DetallePedido>?,
    @SerializedName("created_at") val creadoEn: String?,
)

/** POST /pedidos/{id}/pago → abre checkout_url (Mercado Pago) en el navegador. */
data class PagoRespuesta(
    @SerializedName("pago_id") val pagoId: Long,
    @SerializedName("pedido_id") val pedidoId: Long,
    val estado: String,
    @SerializedName("checkout_url") val checkoutUrl: String,
)
```

### `data/remote/modelos/Consulta.kt`

```kotlin
package com.mercadoartesanal.app.data.remote.modelos

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

/**
 * POST /consultas. Registra que alguien quiso contactar al artesano y regresa el link de WhatsApp.
 * origen: "boton_tratar" (solo productos modo tratar) | "link_dudas"
 * canal: siempre "app" desde aquí (la web manda "web"), así el taller sabe de dónde llegó.
 */
data class ConsultaPeticion(
    @SerializedName("producto_id") val productoId: Long,
    val origen: String,
    val canal: String = "app",
)

data class ConsultaRespuesta(
    val id: Long?,
    @SerializedName("whatsapp_url") val whatsappUrl: String,
)

/**
 * Forma de los errores de la API: { "error": "...", "detalles": ... }
 * detalles casi siempre es una lista de textos, pero a veces es un objeto; por eso JsonElement.
 */
data class ErrorApi(
    val error: String?,
    val detalles: JsonElement?,
)
```

Compila y:

```powershell
git add .
git commit -m "feat: modelos de la API"
```

---

## PASO 3 – Conexión con la API y sesión

### `data/remote/ApiService.kt`  (paquete `data.remote`)

```kotlin
package com.mercadoartesanal.app.data.remote

import com.mercadoartesanal.app.data.remote.modelos.AuthRespuesta
import com.mercadoartesanal.app.data.remote.modelos.Categoria
import com.mercadoartesanal.app.data.remote.modelos.Comunidad
import com.mercadoartesanal.app.data.remote.modelos.ConsultaPeticion
import com.mercadoartesanal.app.data.remote.modelos.ConsultaRespuesta
import com.mercadoartesanal.app.data.remote.modelos.CotizacionRespuesta
import com.mercadoartesanal.app.data.remote.modelos.CotizarPeticion
import com.mercadoartesanal.app.data.remote.modelos.LoginPeticion
import com.mercadoartesanal.app.data.remote.modelos.OpcionEntrega
import com.mercadoartesanal.app.data.remote.modelos.PagoRespuesta
import com.mercadoartesanal.app.data.remote.modelos.PaginaProductos
import com.mercadoartesanal.app.data.remote.modelos.Pedido
import com.mercadoartesanal.app.data.remote.modelos.PedidoPeticion
import com.mercadoartesanal.app.data.remote.modelos.Perfil
import com.mercadoartesanal.app.data.remote.modelos.ProductoDetalle
import com.mercadoartesanal.app.data.remote.modelos.Region
import com.mercadoartesanal.app.data.remote.modelos.RegistroPeticion
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.QueryMap

/**
 * Todas las rutas de mercado-artesanal-api que usa la app (parte comprador).
 * La URL base (…/api/) está en app/build.gradle.kts → BuildConfig.API_URL.
 * El token se agrega solo en ClienteApi para las rutas que lo piden.
 */
interface ApiService {

    // ---------- Auth ----------
    @POST("auth/login")
    suspend fun login(@Body datos: LoginPeticion): Response<AuthRespuesta>

    @POST("auth/registro")
    suspend fun registro(@Body datos: RegistroPeticion): Response<AuthRespuesta>

    @GET("auth/perfil")
    suspend fun perfil(): Response<Perfil>

    // ---------- Catálogo (público) ----------
    @GET("productos")
    suspend fun productos(@QueryMap filtros: Map<String, String>): Response<PaginaProductos>

    @GET("productos/{slug}")
    suspend fun producto(@Path("slug") slug: String): Response<ProductoDetalle>

    @GET("categorias")
    suspend fun categorias(): Response<List<Categoria>>

    @GET("comunidades")
    suspend fun comunidades(): Response<List<Comunidad>>

    @GET("comunidades/regiones")
    suspend fun regiones(): Response<List<Region>>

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
```

### `data/remote/Resultado.kt`

```kotlin
package com.mercadoartesanal.app.data.remote

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.mercadoartesanal.app.data.remote.modelos.ErrorApi
import retrofit2.Response
import java.io.IOException

/**
 * Lo que regresa cualquier llamada a la API: o salió bien (Exito) o hay un mensaje para el usuario (Error).
 * Así los ViewModels nunca tienen que hacer try/catch.
 */
sealed interface Resultado<out T> {
    data class Exito<T>(val datos: T) : Resultado<T>
    data class Error(
        val mensaje: String,
        val codigo: Int? = null,                   // código HTTP (400, 401, 409…) o null si no hubo respuesta
        val detalles: List<String> = emptyList(),  // errores de validación de la API
    ) : Resultado<Nothing> {
        /** Mensaje + detalles en un solo texto, listo para mostrarse. */
        val textoCompleto: String
            get() = if (detalles.isEmpty()) mensaje else mensaje + "\n• " + detalles.joinToString("\n• ")
    }
}

private val gson = Gson()

private fun aTextos(detalles: JsonElement?): List<String> = when {
    detalles == null || detalles.isJsonNull -> emptyList()
    detalles.isJsonArray -> detalles.asJsonArray.map { if (it.isJsonPrimitive) it.asString else it.toString() }
    detalles.isJsonPrimitive -> listOf(detalles.asString)
    else -> listOf(detalles.toString())
}

/** Ejecuta una llamada de Retrofit y la convierte en [Resultado]. */
suspend fun <T> llamarApi(llamada: suspend () -> Response<T>): Resultado<T> = try {
    val respuesta = llamada()
    val cuerpo = respuesta.body()
    if (respuesta.isSuccessful && cuerpo != null) {
        Resultado.Exito(cuerpo)
    } else {
        // La API manda { error, detalles } en los errores (ver error.middleware.js)
        val error = runCatching {
            gson.fromJson(respuesta.errorBody()?.string(), ErrorApi::class.java)
        }.getOrNull()
        Resultado.Error(
            mensaje = error?.error ?: "Error del servidor (${respuesta.code()})",
            codigo = respuesta.code(),
            detalles = aTextos(error?.detalles),
        )
    }
} catch (e: IOException) {
    Resultado.Error("No hay conexión con el servidor. Revisa tu internet.")
} catch (e: Exception) {
    Resultado.Error("Ocurrió un error inesperado: ${e.message}")
}
```

### `data/local/SesionManager.kt`  (nuevo paquete `data.local`)

```kotlin
package com.mercadoartesanal.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mercadoartesanal.app.data.remote.modelos.Usuario
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(name = "sesion")

/** Estado de la sesión que observa toda la app. */
sealed interface EstadoSesion {
    /** Todavía estamos leyendo el teléfono (dura milisegundos al abrir la app). */
    data object Cargando : EstadoSesion
    data object SinSesion : EstadoSesion
    data class Activa(val token: String, val nombre: String, val rol: String) : EstadoSesion
}

/**
 * Guarda el token JWT y datos básicos del usuario en el teléfono (DataStore),
 * para que al volver a abrir la app no tenga que iniciar sesión otra vez.
 * El token dura lo que diga JWT_EXPIRES_IN en la API (7 días por defecto).
 */
class SesionManager(context: Context, private val scope: CoroutineScope) {

    private val dataStore = context.applicationContext.dataStore

    private object Claves {
        val TOKEN = stringPreferencesKey("token")
        val NOMBRE = stringPreferencesKey("nombre")
        val ROL = stringPreferencesKey("rol")
    }

    val estado: StateFlow<EstadoSesion> = dataStore.data
        .map { prefs ->
            val token = prefs[Claves.TOKEN]
            if (token == null) EstadoSesion.SinSesion
            else EstadoSesion.Activa(token, prefs[Claves.NOMBRE].orEmpty(), prefs[Claves.ROL] ?: "usuario")
        }
        .stateIn(scope, SharingStarted.Eagerly, EstadoSesion.Cargando)

    /** Lo usa el interceptor de OkHttp (no es suspend). */
    fun tokenActual(): String? = (estado.value as? EstadoSesion.Activa)?.token

    suspend fun guardar(token: String, usuario: Usuario) {
        dataStore.edit {
            it[Claves.TOKEN] = token
            it[Claves.NOMBRE] = usuario.nombre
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
```

### `data/remote/ClienteApi.kt`

```kotlin
package com.mercadoartesanal.app.data.remote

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
 *  2) Si la API responde 401 (token vencido o inválido) cerramos la sesión → la app regresa al login.
 *  3) Log de peticiones en Logcat (solo en debug).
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
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_URL)
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
```

> Si `BuildConfig` sale en rojo: **Build → Rebuild Project** (se genera al compilar gracias a `buildConfig = true` del paso 1).

```powershell
git add .
git commit -m "feat: cliente de la API y manejo de sesion"
```

---

## PASO 4 – Repositorios, carrito y clase Application

### `data/repository/AuthRepository.kt`

```kotlin
package com.mercadoartesanal.app.data.repository

import com.mercadoartesanal.app.data.local.SesionManager
import com.mercadoartesanal.app.data.remote.ApiService
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.remote.llamarApi
import com.mercadoartesanal.app.data.remote.modelos.AuthRespuesta
import com.mercadoartesanal.app.data.remote.modelos.LoginPeticion
import com.mercadoartesanal.app.data.remote.modelos.Perfil
import com.mercadoartesanal.app.data.remote.modelos.RegistroPeticion

/** Inicio de sesión, registro y perfil. Si sale bien, guarda el token en el teléfono. */
class AuthRepository(
    private val api: ApiService,
    private val sesion: SesionManager,
) {
    val estadoSesion = sesion.estado

    suspend fun login(email: String, password: String): Resultado<AuthRespuesta> {
        val r = llamarApi { api.login(LoginPeticion(email.trim(), password)) }
        if (r is Resultado.Exito) sesion.guardar(r.datos.token, r.datos.usuario)
        return r
    }

    suspend fun registrar(nombre: String, email: String, password: String, telefono: String?): Resultado<AuthRespuesta> {
        val r = llamarApi {
            api.registro(RegistroPeticion(nombre.trim(), email.trim(), password, telefono?.trim()?.ifBlank { null }))
        }
        if (r is Resultado.Exito) sesion.guardar(r.datos.token, r.datos.usuario)
        return r
    }

    suspend fun perfil(): Resultado<Perfil> = llamarApi { api.perfil() }

    suspend fun cerrarSesion() = sesion.cerrar()
}
```

### `data/repository/CatalogoRepository.kt`

```kotlin
package com.mercadoartesanal.app.data.repository

import com.mercadoartesanal.app.data.remote.ApiService
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.remote.llamarApi
import com.mercadoartesanal.app.data.remote.modelos.Categoria
import com.mercadoartesanal.app.data.remote.modelos.Comunidad
import com.mercadoartesanal.app.data.remote.modelos.ConsultaPeticion
import com.mercadoartesanal.app.data.remote.modelos.ConsultaRespuesta
import com.mercadoartesanal.app.data.remote.modelos.FiltrosProductos
import com.mercadoartesanal.app.data.remote.modelos.PaginaProductos
import com.mercadoartesanal.app.data.remote.modelos.ProductoDetalle
import com.mercadoartesanal.app.data.remote.modelos.Region

/** Todo lo público: productos, categorías, comunidades, regiones y el contacto por WhatsApp. */
class CatalogoRepository(private val api: ApiService) {

    // Las categorías y regiones casi no cambian: las guardamos en memoria la primera vez.
    private var categoriasCache: List<Categoria>? = null
    private var regionesCache: List<Region>? = null

    suspend fun productos(filtros: FiltrosProductos): Resultado<PaginaProductos> =
        llamarApi { api.productos(filtros.aQuery()) }

    suspend fun producto(slug: String): Resultado<ProductoDetalle> =
        llamarApi { api.producto(slug) }

    suspend fun categorias(): Resultado<List<Categoria>> {
        categoriasCache?.let { return Resultado.Exito(it) }
        return llamarApi { api.categorias() }.also { if (it is Resultado.Exito) categoriasCache = it.datos }
    }

    suspend fun regiones(): Resultado<List<Region>> {
        regionesCache?.let { return Resultado.Exito(it) }
        return llamarApi { api.regiones() }.also { if (it is Resultado.Exito) regionesCache = it.datos }
    }

    suspend fun comunidades(): Resultado<List<Comunidad>> = llamarApi { api.comunidades() }

    /**
     * Registra la consulta (para las estadísticas del taller) y regresa el link de WhatsApp.
     * origen: "boton_tratar" o "link_dudas".
     */
    suspend fun contactarPorWhatsapp(productoId: Long, origen: String): Resultado<ConsultaRespuesta> =
        llamarApi { api.registrarConsulta(ConsultaPeticion(productoId, origen)) }
}
```

### `data/repository/PedidoRepository.kt`

```kotlin
package com.mercadoartesanal.app.data.repository

import com.mercadoartesanal.app.data.remote.ApiService
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.remote.llamarApi
import com.mercadoartesanal.app.data.remote.modelos.CotizacionRespuesta
import com.mercadoartesanal.app.data.remote.modelos.CotizarPeticion
import com.mercadoartesanal.app.data.remote.modelos.ItemPedido
import com.mercadoartesanal.app.data.remote.modelos.OpcionEntrega
import com.mercadoartesanal.app.data.remote.modelos.PagoRespuesta
import com.mercadoartesanal.app.data.remote.modelos.Pedido
import com.mercadoartesanal.app.data.remote.modelos.PedidoPeticion

/**
 * Flujo de compra:
 *  1) opcionesEntrega(taller)  → el usuario elige recoger / costo fijo / paquetería
 *  2) cotizarEnvio(...)        → solo si eligió paquetería ("envia")
 *  3) crearPedido(...)         → queda en "pendiente_pago"
 *  4) iniciarPago(pedidoId)    → regresa checkout_url de Mercado Pago para abrir en el navegador
 */
class PedidoRepository(private val api: ApiService) {

    suspend fun opcionesEntrega(productorId: Long): Resultado<List<OpcionEntrega>> =
        llamarApi { api.opcionesEntrega(productorId) }

    suspend fun cotizarEnvio(productorId: Long, cp: String, productos: List<ItemPedido>): Resultado<CotizacionRespuesta> =
        llamarApi { api.cotizarEnvio(CotizarPeticion(productorId, cp.trim(), productos)) }

    suspend fun crearPedido(peticion: PedidoPeticion): Resultado<Pedido> =
        llamarApi { api.crearPedido(peticion) }

    suspend fun misPedidos(): Resultado<List<Pedido>> = llamarApi { api.misPedidos() }

    suspend fun pedido(id: Long): Resultado<Pedido> = llamarApi { api.pedido(id) }

    suspend fun iniciarPago(pedidoId: Long): Resultado<PagoRespuesta> = llamarApi { api.crearPago(pedidoId) }
}
```

### `data/carrito/Carrito.kt`

```kotlin
package com.mercadoartesanal.app.data.carrito

import com.mercadoartesanal.app.data.remote.modelos.ItemPedido
import com.mercadoartesanal.app.data.remote.modelos.ModoVenta
import com.mercadoartesanal.app.data.remote.modelos.ProductoDetalle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ItemCarrito(
    val productoId: Long,
    val slug: String,
    val nombre: String,
    val precio: Double,
    val imagen: String?,
    val stock: Int,
    val cantidad: Int,
) {
    val subtotal: Double get() = precio * cantidad
}

/**
 * Carrito en memoria. Regla de la API: un pedido es de UN solo taller,
 * así que el carrito solo acepta productos del mismo productor.
 */
data class EstadoCarrito(
    val productorId: Long? = null,
    val nombreTaller: String? = null,
    val items: List<ItemCarrito> = emptyList(),
) {
    val total: Double get() = items.sumOf { it.subtotal }
    val cantidadTotal: Int get() = items.sumOf { it.cantidad }
    val estaVacio: Boolean get() = items.isEmpty()

    /** Lo que se manda en POST /pedidos y /envios/cotizar */
    fun aItemsPedido(): List<ItemPedido> = items.map { ItemPedido(it.productoId, it.cantidad) }
}

/** Respuesta de [Carrito.agregar] para que la pantalla sepa qué mensaje mostrar. */
sealed interface ResultadoAgregar {
    data object Agregado : ResultadoAgregar
    data object OtroTaller : ResultadoAgregar      // hay productos de otro taller en el carrito
    data object SinStock : ResultadoAgregar
    data object NoSeVende : ResultadoAgregar       // modo "tratar": se negocia por WhatsApp
}

class Carrito {

    private val _estado = MutableStateFlow(EstadoCarrito())
    val estado: StateFlow<EstadoCarrito> = _estado.asStateFlow()

    companion object {
        const val MAXIMO_PRODUCTOS = 30 // mismo límite que la API (entrega.service.js)
    }

    fun agregar(producto: ProductoDetalle, cantidad: Int = 1): ResultadoAgregar {
        if (producto.modoVenta != ModoVenta.FIJO) return ResultadoAgregar.NoSeVende
        val stock = producto.stock ?: 0
        val actual = _estado.value
        if (actual.productorId != null && actual.productorId != producto.productor.id) {
            return ResultadoAgregar.OtroTaller
        }
        val yaEnCarrito = actual.items.find { it.productoId == producto.id }?.cantidad ?: 0
        if (yaEnCarrito + cantidad > stock) return ResultadoAgregar.SinStock
        if (yaEnCarrito == 0 && actual.items.size >= MAXIMO_PRODUCTOS) return ResultadoAgregar.SinStock

        _estado.update { e ->
            val items = if (yaEnCarrito > 0) {
                e.items.map { if (it.productoId == producto.id) it.copy(cantidad = it.cantidad + cantidad) else it }
            } else {
                e.items + ItemCarrito(
                    productoId = producto.id,
                    slug = producto.slug,
                    nombre = producto.nombre,
                    precio = producto.precio,
                    imagen = producto.imagenes?.firstOrNull()?.url,
                    stock = stock,
                    cantidad = cantidad,
                )
            }
            e.copy(productorId = producto.productor.id, nombreTaller = producto.productor.nombreTaller, items = items)
        }
        return ResultadoAgregar.Agregado
    }

    fun cambiarCantidad(productoId: Long, cantidad: Int) {
        if (cantidad <= 0) return quitar(productoId)
        _estado.update { e ->
            e.copy(items = e.items.map {
                if (it.productoId == productoId) it.copy(cantidad = cantidad.coerceAtMost(it.stock)) else it
            })
        }
    }

    fun quitar(productoId: Long) {
        _estado.update { e ->
            val items = e.items.filterNot { it.productoId == productoId }
            if (items.isEmpty()) EstadoCarrito() else e.copy(items = items)
        }
    }

    fun vaciar() {
        _estado.value = EstadoCarrito()
    }
}
```

### `MercadoApp.kt`  (en la raíz, junto a `MainActivity.kt`)

```kotlin
package com.mercadoartesanal.app

import android.app.Application
import com.mercadoartesanal.app.data.carrito.Carrito
import com.mercadoartesanal.app.data.local.SesionManager
import com.mercadoartesanal.app.data.remote.ApiService
import com.mercadoartesanal.app.data.remote.ClienteApi
import com.mercadoartesanal.app.data.repository.AuthRepository
import com.mercadoartesanal.app.data.repository.CatalogoRepository
import com.mercadoartesanal.app.data.repository.PedidoRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Se crea UNA vez al abrir la app, antes que cualquier pantalla.
 * Aquí viven los objetos compartidos (API, sesión, repositorios, carrito)
 * para que todas las pantallas usen los mismos.
 */
class MercadoApp : Application() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val sesion: SesionManager by lazy { SesionManager(this, scope) }
    private val api: ApiService by lazy { ClienteApi.crear(sesion) }

    val authRepository by lazy { AuthRepository(api, sesion) }
    val catalogoRepository by lazy { CatalogoRepository(api) }
    val pedidoRepository by lazy { PedidoRepository(api) }
    val carrito by lazy { Carrito() }
}
```

### Registrar `MercadoApp` en `AndroidManifest.xml`

Dentro de `<application ...>` agrega el atributo:

```xml
        android:name=".MercadoApp"
```

```powershell
git add .
git commit -m "feat: repositorios y carrito"
```

---

## PASO 5 – Tema, utilidades, login y registro

### 5.1 Tema – reemplaza todo `ui/theme/Theme.kt`

```kotlin
package com.mercadoartesanal.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Colores tierra / barro (después se pueden igualar a los de la página web)
private val Barro = Color(0xFFB5542D)
private val Maiz = Color(0xFFE0A526)
private val Nopal = Color(0xFF4E7D3A)

private val Claro = lightColorScheme(primary = Barro, secondary = Nopal, tertiary = Maiz)
private val Oscuro = darkColorScheme(primary = Color(0xFFFFB59A), secondary = Color(0xFFA6D48D), tertiary = Maiz)

@Composable
fun MercadoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) Oscuro else Claro,
        content = content,
    )
}
```

> Puedes **borrar** `Color.kt` y `Type.kt` de `ui/theme` (ya no se usan).

### 5.2 `util/Formato.kt`

```kotlin
package com.mercadoartesanal.app.util

import java.text.NumberFormat
import java.util.Locale

private val pesos = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-MX"))

/** 1250.5 → "$1,250.50" */
fun Double.aPesos(): String = pesos.format(this)
```

### 5.3 `ui/Fabrica.kt`  (paquete `ui`)

```kotlin
package com.mercadoartesanal.app.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.mercadoartesanal.app.MercadoApp

/** Atajo para sacar MercadoApp (y sus repositorios) dentro de una fábrica de ViewModel. */
fun CreationExtras.app(): MercadoApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MercadoApp
```

### 5.4 `ui/auth/AuthViewModel.kt`

```kotlin
package com.mercadoartesanal.app.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.repository.AuthRepository
import com.mercadoartesanal.app.ui.app
import kotlinx.coroutines.launch

/**
 * Lógica de Login y Registro.
 * Las validaciones son las MISMAS que hace la API (auth.service.js) para avisar antes de enviar.
 * Si sale bien no navegamos a mano: NavegacionApp ve que hay sesión y abre el catálogo.
 */
class AuthViewModel(private val repo: AuthRepository) : ViewModel() {

    var nombre by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var telefono by mutableStateOf("")

    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun iniciarSesion() {
        if (email.isBlank() || password.isBlank()) {
            error = "Escribe tu correo y tu contraseña"
            return
        }
        ejecutar { repo.login(email, password) }
    }

    fun registrarse() {
        val errores = buildList {
            if (nombre.isBlank()) add("Escribe tu nombre")
            if (!EMAIL_VALIDO.matches(email.trim())) add("El correo no es válido")
            if (password.length < 8) add("La contraseña debe tener al menos 8 caracteres")
            if (telefono.isNotBlank() && !TELEFONO_VALIDO.matches(telefono.trim())) add("El teléfono debe tener de 10 a 15 dígitos")
        }
        if (errores.isNotEmpty()) {
            error = errores.joinToString("\n")
            return
        }
        ejecutar { repo.registrar(nombre, email, password, telefono) }
    }

    fun limpiarError() {
        error = null
    }

    private fun ejecutar(accion: suspend () -> Resultado<*>) {
        cargando = true
        error = null
        viewModelScope.launch {
            val r = accion()
            cargando = false
            if (r is Resultado.Error) error = r.textoCompleto
        }
    }

    companion object {
        private val EMAIL_VALIDO = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
        private val TELEFONO_VALIDO = Regex("^[0-9]{10,15}$")

        val Factory = viewModelFactory {
            initializer { AuthViewModel(app().authRepository) }
        }
    }
}
```

### 5.5 `ui/auth/AuthScreens.kt`

```kotlin
package com.mercadoartesanal.app.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun LoginScreen(
    irARegistro: () -> Unit,
    vm: AuthViewModel = viewModel(factory = AuthViewModel.Factory),
) {
    FormularioBase(titulo = "Mercado Artesanal", subtitulo = "Inicia sesión para comprar") {
        CampoCorreo(vm)
        CampoPassword(vm)
        MensajeError(vm.error)
        BotonPrincipal("Entrar", vm.cargando, vm::iniciarSesion)
        TextButton(onClick = { vm.limpiarError(); irARegistro() }) { Text("¿No tienes cuenta? Regístrate") }
    }
}

@Composable
fun RegistroScreen(
    volver: () -> Unit,
    vm: AuthViewModel = viewModel(factory = AuthViewModel.Factory),
) {
    FormularioBase(titulo = "Crear cuenta", subtitulo = "Compra directo a artesanos de Oaxaca") {
        OutlinedTextField(vm.nombre, { vm.nombre = it }, label = { Text("Nombre") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        CampoCorreo(vm)
        OutlinedTextField(
            vm.telefono, { vm.telefono = it }, label = { Text("Teléfono (opcional)") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(),
        )
        CampoPassword(vm)
        MensajeError(vm.error)
        BotonPrincipal("Registrarme", vm.cargando, vm::registrarse)
        TextButton(onClick = { vm.limpiarError(); volver() }) { Text("Ya tengo cuenta") }
    }
}

// ---------- Piezas compartidas ----------

@Composable
private fun FormularioBase(titulo: String, subtitulo: String, contenido: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(titulo, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text(subtitulo, style = MaterialTheme.typography.bodyMedium)
        contenido()
    }
}

@Composable
private fun CampoCorreo(vm: AuthViewModel) = OutlinedTextField(
    vm.email, { vm.email = it }, label = { Text("Correo") }, singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth(),
)

@Composable
private fun CampoPassword(vm: AuthViewModel) = OutlinedTextField(
    vm.password, { vm.password = it }, label = { Text("Contraseña") }, singleLine = true,
    visualTransformation = PasswordVisualTransformation(),
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth(),
)

@Composable
private fun MensajeError(error: String?) {
    if (error != null) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun BotonPrincipal(texto: String, cargando: Boolean, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = !cargando, modifier = Modifier.fillMaxWidth()) {
        if (cargando) CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(20.dp)) else Text(texto)
    }
}
```

### 5.6 `ui/navegacion/NavegacionApp.kt`  (versión 1: solo login)

Por ahora, con sesión iniciada solo muestra un saludo y un botón para salir.
En los siguientes pasos lo vamos ampliando.

```kotlin
package com.mercadoartesanal.app.ui.navegacion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mercadoartesanal.app.MercadoApp
import com.mercadoartesanal.app.data.local.EstadoSesion
import com.mercadoartesanal.app.ui.auth.LoginScreen
import com.mercadoartesanal.app.ui.auth.RegistroScreen
import kotlinx.coroutines.launch

/** Nombres de las rutas en un solo lugar para no equivocarnos al escribirlas. */
object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val CATALOGO = "catalogo"
    const val PRODUCTO = "producto/{slug}"
    const val CARRITO = "carrito"
    fun producto(slug: String) = "producto/$slug"
}

/**
 * Decide qué mostrar según la sesión:
 *  - Cargando  → ruedita (milisegundos)
 *  - SinSesion → Login / Registro
 *  - Activa    → la app
 * Cuando el usuario inicia o cierra sesión (o el token expira), esto cambia solo.
 */
@Composable
fun NavegacionApp(app: MercadoApp) {
    val sesion by app.sesion.estado.collectAsStateWithLifecycle()

    when (val s = sesion) {
        EstadoSesion.Cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        EstadoSesion.SinSesion -> NavegacionSinSesion()
        is EstadoSesion.Activa -> {
            // TEMPORAL (paso 5). En el paso 6 se reemplaza por NavegacionConSesion(app)
            val scope = rememberCoroutineScope()
            Column(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("¡Hola, ${s.nombre}!")
                Button(onClick = { scope.launch { app.authRepository.cerrarSesion() } }) { Text("Cerrar sesión") }
            }
        }
    }
}

@Composable
private fun NavegacionSinSesion() {
    val nav = rememberNavController()
    NavHost(nav, startDestination = Rutas.LOGIN) {
        composable(Rutas.LOGIN) { LoginScreen(irARegistro = { nav.navigate(Rutas.REGISTRO) }) }
        composable(Rutas.REGISTRO) { RegistroScreen(volver = { nav.popBackStack() }) }
    }
}
```

### 5.7 Reemplaza todo `MainActivity.kt`

```kotlin
package com.mercadoartesanal.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.mercadoartesanal.app.ui.navegacion.NavegacionApp
import com.mercadoartesanal.app.ui.theme.MercadoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as MercadoApp
        setContent {
            MercadoTheme {
                Surface(Modifier.fillMaxSize()) {
                    NavegacionApp(app)
                }
            }
        }
    }
}
```

### ✅ Prueba
1. Levanta la API en tu PC: en la carpeta de `mercado-artesanal-api` → `npm run dev`.
2. Corre la app en el **emulador**.
3. Regístrate → debe aparecer "¡Hola, …!". Cierra la app y ábrela: sigue la sesión.
4. En **Logcat** (filtra por `okhttp`) ves cada petición y respuesta.

```powershell
git add .
git commit -m "feat: login y registro"
```

---

## PASO 6 – Catálogo

### `ui/catalogo/CatalogoViewModel.kt`

```kotlin
package com.mercadoartesanal.app.ui.catalogo

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.remote.modelos.Categoria
import com.mercadoartesanal.app.data.remote.modelos.FiltrosProductos
import com.mercadoartesanal.app.data.remote.modelos.ProductoTarjeta
import com.mercadoartesanal.app.data.repository.CatalogoRepository
import com.mercadoartesanal.app.ui.app
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Catálogo con búsqueda, filtro por categoría y "scroll infinito"
 * (carga la siguiente página al llegar al final).
 */
class CatalogoViewModel(private val repo: CatalogoRepository) : ViewModel() {

    var productos by mutableStateOf<List<ProductoTarjeta>>(emptyList())
        private set
    var categorias by mutableStateOf<List<Categoria>>(emptyList())
        private set
    var filtros by mutableStateOf(FiltrosProductos())
        private set
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    private var totalPaginas = 1
    private var busquedaJob: Job? = null

    init {
        viewModelScope.launch {
            (repo.categorias() as? Resultado.Exito)?.let { categorias = it.datos }
        }
        recargar()
    }

    /** Espera 400 ms después de la última tecla para no llamar a la API en cada letra. */
    fun buscar(texto: String) {
        filtros = filtros.copy(q = texto)
        busquedaJob?.cancel()
        busquedaJob = viewModelScope.launch {
            delay(400)
            recargar()
        }
    }

    fun elegirCategoria(slug: String?) {
        filtros = filtros.copy(categoria = if (filtros.categoria == slug) null else slug)
        recargar()
    }

    fun elegirOrden(orden: String) {
        filtros = filtros.copy(orden = orden)
        recargar()
    }

    fun recargar() {
        filtros = filtros.copy(pagina = 1)
        productos = emptyList()
        cargarPagina()
    }

    fun cargarMas() {
        if (cargando || filtros.pagina >= totalPaginas) return
        filtros = filtros.copy(pagina = filtros.pagina + 1)
        cargarPagina()
    }

    private fun cargarPagina() {
        cargando = true
        error = null
        val pedidos = filtros
        viewModelScope.launch {
            when (val r = repo.productos(pedidos)) {
                is Resultado.Exito -> {
                    if (pedidos != filtros) return@launch // el usuario cambió filtros mientras cargaba
                    totalPaginas = r.datos.totalPaginas
                    productos = productos + r.datos.productos
                }
                is Resultado.Error -> error = r.textoCompleto
            }
            cargando = false
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { CatalogoViewModel(app().catalogoRepository) }
        }
    }
}
```

### `ui/catalogo/CatalogoScreen.kt`

```kotlin
package com.mercadoartesanal.app.ui.catalogo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.mercadoartesanal.app.data.remote.modelos.ModoVenta
import com.mercadoartesanal.app.data.remote.modelos.ProductoTarjeta
import com.mercadoartesanal.app.util.aPesos

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogoScreen(
    cantidadCarrito: Int,
    abrirProducto: (slug: String) -> Unit,
    abrirCarrito: () -> Unit,
    cerrarSesion: () -> Unit,
    vm: CatalogoViewModel = viewModel(factory = CatalogoViewModel.Factory),
) {
    val grid = rememberLazyGridState()

    // Cuando faltan 4 productos para el final, pedimos la siguiente página
    val llegoAlFinal by remember {
        derivedStateOf {
            val ultimo = grid.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            ultimo >= grid.layoutInfo.totalItemsCount - 4
        }
    }
    LaunchedEffect(llegoAlFinal) { if (llegoAlFinal) vm.cargarMas() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mercado Artesanal") },
                actions = {
                    IconButton(onClick = abrirCarrito) {
                        BadgedBox(badge = { if (cantidadCarrito > 0) Badge { Text("$cantidadCarrito") } }) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Carrito")
                        }
                    }
                    IconButton(onClick = cerrarSesion) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión")
                    }
                },
            )
        },
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(160.dp),
            state = grid,
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                OutlinedTextField(
                    value = vm.filtros.q.orEmpty(),
                    onValueChange = vm::buscar,
                    placeholder = { Text("Buscar artesanías…") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(vm.categorias, key = { it.slug }) { c ->
                        FilterChip(
                            selected = vm.filtros.categoria == c.slug,
                            onClick = { vm.elegirCategoria(c.slug) },
                            label = { Text(c.nombre) },
                        )
                    }
                }
            }

            items(vm.productos, key = { it.id }) { p -> TarjetaProducto(p) { abrirProducto(p.slug) } }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    when {
                        vm.cargando -> CircularProgressIndicator()
                        vm.error != null -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(vm.error!!, color = MaterialTheme.colorScheme.error)
                            TextButton(onClick = vm::recargar) { Text("Reintentar") }
                        }
                        vm.productos.isEmpty() -> Text("No encontramos productos")
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaProducto(p: ProductoTarjeta, onClick: () -> Unit) {
    Card(modifier = Modifier.clickable(onClick = onClick)) {
        AsyncImage(
            model = p.imagen,
            contentDescription = p.nombre,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
        )
        Column(Modifier.padding(10.dp)) {
            Text(p.nombre, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                if (p.modoVenta == ModoVenta.TRATAR) "Desde ${p.precio.aPesos()}" else p.precio.aPesos(),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                "${p.productor.nombreTaller} · ${p.comunidad.nombre}",
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
```

### Actualiza `NavegacionApp.kt`

**a)** Reemplaza el bloque `is EstadoSesion.Activa -> { ...TEMPORAL... }` por:

```kotlin
        is EstadoSesion.Activa -> NavegacionConSesion(app)
```

y cambia `when (val s = sesion)` por `when (sesion)`.

**b)** Agrega al final del archivo:

```kotlin
@Composable
private fun NavegacionConSesion(app: MercadoApp) {
    val nav = rememberNavController()
    val scope = rememberCoroutineScope()
    val carrito by app.carrito.estado.collectAsStateWithLifecycle()

    NavHost(nav, startDestination = Rutas.CATALOGO) {
        composable(Rutas.CATALOGO) {
            CatalogoScreen(
                cantidadCarrito = carrito.cantidadTotal,
                abrirProducto = { nav.navigate(Rutas.producto(it)) },
                abrirCarrito = { nav.navigate(Rutas.CARRITO) },
                cerrarSesion = {
                    app.carrito.vaciar()
                    scope.launch { app.authRepository.cerrarSesion() }
                },
            )
        }
        // Paso 7: aquí va el detalle del producto
        // Paso 8: aquí va el carrito
    }
}
```

**c)** Agrega el import: `import com.mercadoartesanal.app.ui.catalogo.CatalogoScreen`
(y borra los imports que queden en gris, como `Column`, `Button`, `Arrangement`).

> Por ahora tocar un producto o el carrito marca error de ruta; se arregla en los pasos 7 y 8.

```powershell
git add .
git commit -m "feat: catalogo de productos"
```

---

## PASO 7 – Detalle de producto + WhatsApp

### `ui/producto/DetalleProductoViewModel.kt`

```kotlin
package com.mercadoartesanal.app.ui.producto

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mercadoartesanal.app.data.carrito.Carrito
import com.mercadoartesanal.app.data.carrito.ResultadoAgregar
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.remote.modelos.ProductoDetalle
import com.mercadoartesanal.app.data.repository.CatalogoRepository
import com.mercadoartesanal.app.ui.app
import kotlinx.coroutines.launch

class DetalleProductoViewModel(
    estado: SavedStateHandle,
    private val repo: CatalogoRepository,
    private val carrito: Carrito,
) : ViewModel() {

    /** Viene de la ruta de navegación "producto/{slug}" */
    private val slug: String = checkNotNull(estado["slug"])

    var producto by mutableStateOf<ProductoDetalle?>(null)
        private set
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    /** Mensaje corto para el Snackbar ("Agregado al carrito", etc.) */
    var aviso by mutableStateOf<String?>(null)

    /** Cuando tiene valor, la pantalla abre WhatsApp con este link. */
    var abrirWhatsapp by mutableStateOf<String?>(null)

    init {
        cargar()
    }

    fun cargar() {
        cargando = true
        error = null
        viewModelScope.launch {
            when (val r = repo.producto(slug)) {
                is Resultado.Exito -> producto = r.datos
                is Resultado.Error -> error = r.textoCompleto
            }
            cargando = false
        }
    }

    fun agregarAlCarrito() {
        val p = producto ?: return
        aviso = when (carrito.agregar(p)) {
            ResultadoAgregar.Agregado -> "Agregado al carrito"
            ResultadoAgregar.OtroTaller -> "Tu carrito tiene productos de otro taller. Termina ese pedido o vacíalo."
            ResultadoAgregar.SinStock -> "No hay más piezas disponibles"
            ResultadoAgregar.NoSeVende -> "Este producto se platica por WhatsApp"
        }
    }

    /** origen: "boton_tratar" (precio a tratar) o "link_dudas". */
    fun contactar(origen: String) {
        val p = producto ?: return
        viewModelScope.launch {
            when (val r = repo.contactarPorWhatsapp(p.id, origen)) {
                is Resultado.Exito -> abrirWhatsapp = r.datos.whatsappUrl
                // Si falla el registro de la consulta, igual dejamos que contacte con el link del detalle
                is Resultado.Error -> abrirWhatsapp = p.whatsappUrl ?: run { aviso = r.mensaje; null }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = app()
                DetalleProductoViewModel(createSavedStateHandle(), app.catalogoRepository, app.carrito)
            }
        }
    }
}
```

### `ui/producto/DetalleProductoScreen.kt`

```kotlin
package com.mercadoartesanal.app.ui.producto

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.mercadoartesanal.app.data.remote.modelos.ModoVenta
import com.mercadoartesanal.app.data.remote.modelos.ProductoDetalle
import com.mercadoartesanal.app.util.aPesos

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleProductoScreen(
    volver: () -> Unit,
    vm: DetalleProductoViewModel = viewModel(factory = DetalleProductoViewModel.Factory),
) {
    val contexto = LocalContext.current
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(vm.aviso) {
        vm.aviso?.let { snackbar.showSnackbar(it); vm.aviso = null }
    }
    LaunchedEffect(vm.abrirWhatsapp) {
        vm.abrirWhatsapp?.let {
            contexto.startActivity(Intent(Intent.ACTION_VIEW, it.toUri()))
            vm.abrirWhatsapp = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(vm.producto?.nombre ?: "") },
                navigationIcon = {
                    IconButton(onClick = volver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar") }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
            val p = vm.producto
            when {
                vm.cargando -> CircularProgressIndicator()
                p == null -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(vm.error ?: "No se encontró el producto", color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = vm::cargar) { Text("Reintentar") }
                }
                else -> Contenido(p, vm)
            }
        }
    }
}

@Composable
private fun Contenido(p: ProductoDetalle, vm: DetalleProductoViewModel) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(p.imagenes.orEmpty(), key = { it.id }) { img ->
                AsyncImage(
                    model = img.url, contentDescription = p.nombre, contentScale = ContentScale.Crop,
                    modifier = Modifier.fillParentMaxWidth(0.85f).aspectRatio(1f),
                )
            }
        }

        Text(p.nombre, style = MaterialTheme.typography.headlineSmall)
        Text(
            if (p.modoVenta == ModoVenta.TRATAR) "Desde ${p.precio.aPesos()} · precio a tratar" else p.precio.aPesos(),
            style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary,
        )
        if (p.modoVenta == ModoVenta.FIJO) Text("Disponibles: ${p.stock ?: 0}", style = MaterialTheme.typography.bodySmall)

        if (p.modoVenta == ModoVenta.FIJO) {
            Button(onClick = vm::agregarAlCarrito, enabled = (p.stock ?: 0) > 0, modifier = Modifier.fillMaxWidth()) {
                Text(if ((p.stock ?: 0) > 0) "Agregar al carrito" else "Agotado")
            }
            OutlinedButton(onClick = { vm.contactar("link_dudas") }, modifier = Modifier.fillMaxWidth()) {
                Text("Tengo una duda (WhatsApp)")
            }
        } else {
            Button(onClick = { vm.contactar("boton_tratar") }, modifier = Modifier.fillMaxWidth()) {
                Text("Platicar precio por WhatsApp")
            }
        }

        p.descripcion?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        listOfNotNull(
            p.material?.let { "Material: $it" },
            p.tecnica?.let { "Técnica: $it" },
            "Categoría: ${p.categoria.nombre}",
        ).forEach { Text(it, style = MaterialTheme.typography.bodySmall) }

        Text("Taller", style = MaterialTheme.typography.titleMedium)
        Text("${p.productor.nombreTaller}${p.productor.artesano?.let { " · $it" } ?: ""}")
        Text("${p.comunidad.nombre}, región ${p.comunidad.region}", style = MaterialTheme.typography.bodySmall)
        p.productor.biografia?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
    }
}
```

### En `NavegacionApp.kt`, dentro de `NavegacionConSesion`

Cambia el comentario `// Paso 7: ...` por:

```kotlin
        composable(Rutas.PRODUCTO) { DetalleProductoScreen(volver = { nav.popBackStack() }) }
```

Import: `import com.mercadoartesanal.app.ui.producto.DetalleProductoScreen`

```powershell
git add .
git commit -m "feat: detalle de producto y contacto por WhatsApp"
```

---

## PASO 8 – Carrito

### `ui/carrito/CarritoScreen.kt`

```kotlin
package com.mercadoartesanal.app.ui.carrito

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.mercadoartesanal.app.data.carrito.Carrito
import com.mercadoartesanal.app.util.aPesos

/**
 * Carrito. El botón "Continuar" abrirá el checkout (elegir entrega → crear pedido → pagar),
 * que es el siguiente paso a construir; la lógica ya está en PedidoRepository.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarritoScreen(carrito: Carrito, volver: () -> Unit, continuar: () -> Unit) {
    val estado by carrito.estado.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Carrito") },
                navigationIcon = { IconButton(onClick = volver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar") } },
                actions = { if (!estado.estaVacio) TextButton(onClick = carrito::vaciar) { Text("Vaciar") } },
            )
        },
    ) { padding ->
        if (estado.estaVacio) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Tu carrito está vacío")
            }
            return@Scaffold
        }
        Column(Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Text("Taller: ${estado.nombreTaller}", style = MaterialTheme.typography.titleMedium)
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(estado.items, key = { it.productoId }) { item ->
                    Card {
                        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(item.imagen, item.nombre, contentScale = ContentScale.Crop, modifier = Modifier.size(64.dp))
                            Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                                Text(item.nombre, style = MaterialTheme.typography.bodyMedium)
                                Text(item.subtotal.aPesos(), color = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { carrito.cambiarCantidad(item.productoId, item.cantidad - 1) }) {
                                Icon(if (item.cantidad == 1) Icons.Default.Delete else Icons.Default.Remove, "Menos")
                            }
                            Text("${item.cantidad}")
                            IconButton(
                                onClick = { carrito.cambiarCantidad(item.productoId, item.cantidad + 1) },
                                enabled = item.cantidad < item.stock,
                            ) { Icon(Icons.Default.Add, "Más") }
                        }
                    }
                }
            }
            Text("Subtotal: ${estado.total.aPesos()}", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(vertical = 8.dp))
            Text("El envío se calcula en el siguiente paso.", style = MaterialTheme.typography.bodySmall)
            Button(onClick = continuar, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("Continuar") }
        }
    }
}
```

### `NavegacionApp.kt` final (reemplaza todo el archivo)

```kotlin
package com.mercadoartesanal.app.ui.navegacion

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mercadoartesanal.app.MercadoApp
import com.mercadoartesanal.app.data.local.EstadoSesion
import com.mercadoartesanal.app.ui.auth.LoginScreen
import com.mercadoartesanal.app.ui.auth.RegistroScreen
import com.mercadoartesanal.app.ui.carrito.CarritoScreen
import com.mercadoartesanal.app.ui.catalogo.CatalogoScreen
import com.mercadoartesanal.app.ui.producto.DetalleProductoScreen
import kotlinx.coroutines.launch

/** Nombres de las rutas en un solo lugar para no equivocarnos al escribirlas. */
object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val CATALOGO = "catalogo"
    const val PRODUCTO = "producto/{slug}"
    const val CARRITO = "carrito"
    fun producto(slug: String) = "producto/$slug"
}

/**
 * Decide qué mostrar según la sesión:
 *  - Cargando  → ruedita (milisegundos)
 *  - SinSesion → Login / Registro
 *  - Activa    → Catálogo, detalle, carrito…
 * Cuando el usuario inicia o cierra sesión (o el token expira), esto cambia solo.
 */
@Composable
fun NavegacionApp(app: MercadoApp) {
    val sesion by app.sesion.estado.collectAsStateWithLifecycle()

    when (sesion) {
        EstadoSesion.Cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        EstadoSesion.SinSesion -> NavegacionSinSesion()
        is EstadoSesion.Activa -> NavegacionConSesion(app)
    }
}

@Composable
private fun NavegacionSinSesion() {
    val nav = rememberNavController()
    NavHost(nav, startDestination = Rutas.LOGIN) {
        composable(Rutas.LOGIN) { LoginScreen(irARegistro = { nav.navigate(Rutas.REGISTRO) }) }
        composable(Rutas.REGISTRO) { RegistroScreen(volver = { nav.popBackStack() }) }
    }
}

@Composable
private fun NavegacionConSesion(app: MercadoApp) {
    val nav = rememberNavController()
    val scope = rememberCoroutineScope()
    val contexto = LocalContext.current
    val carrito by app.carrito.estado.collectAsStateWithLifecycle()

    NavHost(nav, startDestination = Rutas.CATALOGO) {
        composable(Rutas.CATALOGO) {
            CatalogoScreen(
                cantidadCarrito = carrito.cantidadTotal,
                abrirProducto = { nav.navigate(Rutas.producto(it)) },
                abrirCarrito = { nav.navigate(Rutas.CARRITO) },
                cerrarSesion = {
                    app.carrito.vaciar()
                    scope.launch { app.authRepository.cerrarSesion() }
                },
            )
        }
        composable(Rutas.PRODUCTO) { DetalleProductoScreen(volver = { nav.popBackStack() }) }
        composable(Rutas.CARRITO) {
            CarritoScreen(
                carrito = app.carrito,
                volver = { nav.popBackStack() },
                // Siguiente paso: pantalla de checkout (entrega → pedido → pago)
                continuar = { Toast.makeText(contexto, "Checkout: siguiente paso", Toast.LENGTH_SHORT).show() },
            )
        }
    }
}
```

```powershell
git add .
git commit -m "feat: pantalla de carrito"
```

---

## Subir a GitHub

Crea un repo vacío en GitHub (por ejemplo `mercado-artesanal-app`) **sin README** y:

```powershell
git branch -M main
git remote add origin https://github.com/TU-USUARIO/mercado-artesanal-app.git
git push -u origin main
```

## Problemas comunes

| Síntoma | Causa / solución |
|---|---|
| "No hay conexión con el servidor" | La API no está corriendo (`npm run dev`) o estás en un celular físico: ahí `10.0.2.2` no sirve, usa la IP de tu PC (ej. `http://192.168.1.50:3000/api/`) y agrégala también a `network_security_config.xml`. |
| `BuildConfig` en rojo | Falta `buildConfig = true` (paso 1.2 b) → Build → Rebuild Project. |
| `Unresolved reference: libs.retrofit` | Falta agregar la línea en `libs.versions.toml` o no diste Sync. |
| La app se cierra al abrir | Falta `android:name=".MercadoApp"` en el Manifest (paso 4). |
| Error 401 después de días | El token venció (7 días): la app te regresa al login sola. |

## Siguiente fase
- Checkout: opciones de entrega → cotizar envío → crear pedido → pagar con Mercado Pago (la lógica ya está en `PedidoRepository`).
- Mis pedidos.
