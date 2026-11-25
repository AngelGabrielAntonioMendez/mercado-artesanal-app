# Mercado Artesanal – App Android (versión 2: diseño de la web)

Guía para armar la app **paso a paso** en Android Studio (Kotlin + Jetpack Compose), con el mismo diseño de la página web: estilo "Pericón", colores barro y crema, y fuentes Bricolage Grotesque y Onest.

- **No tiene backend propio.** Es un cliente de `mercado-artesanal-api`, igual que la web, y usa la API que ya está publicada en Hostinger:
  `https://oaken-darkgray-panther-10.hostingersite.com/api/`
- Funciona directo en tu **Samsung**. Ya no hace falta correr la API en tu PC.
- Todo el código de esta guía **ya se compiló** en un proyecto de prueba, y los modelos se probaron contra tu API real.
- Cada paso termina con un **commit**, y al final de cada paso el proyecto compila.

## Cómo queda dividido el proyecto

```
app/src/main/java/com/mercadoartesanal/app/
├── MainActivity.kt            ← arranca la app
├── MercadoApp.kt              ← objetos compartidos (API, sesión, carrito)
├── data/                      ← LÓGICA: datos y conexión con la API
│   ├── modelos/               ← clases que representan el JSON
│   ├── remote/                ← Retrofit (peticiones HTTP)
│   ├── local/                 ← sesión guardada en el teléfono
│   ├── repository/            ← funciones que usan las pantallas
│   └── carrito/               ← reglas del carrito
├── ui/                        ← INTERFAZ: pantallas
│   ├── theme/                 ← colores, fuentes y formas
│   ├── componentes/           ← botones, tarjetas, etiquetas (como shared/components de la web)
│   ├── navegacion/            ← rutas y barra de abajo
│   ├── auth/  catalogo/  producto/  taller/
│   ├── carrito/  checkout/  pedidos/  cuenta/
│   └── Fabrica.kt
└── util/                      ← formato de precios y fechas, abrir enlaces
```

## Pasos

| Paso | Qué haces | Commit |
|---|---|---|
| A | Limpiar el repo y evitar el error de memoria | `chore: ignorar guia y logs` |
| 1 | Terminar dependencias y URL de la API | `build: dependencias y url de la api` |
| 2 | Tema: colores y fuentes de la web | `feat: tema pericon con fuentes de la web` |
| 3 | Modelos | `feat: modelos de la api` |
| 4 | Conexión con la API y sesión | `feat: cliente de la api y sesion` |
| 5 | Repositorios, carrito y MercadoApp | `feat: repositorios y carrito` |
| 6 | Utilidades y componentes visuales | `feat: componentes visuales` |
| 7 | Login, registro y cuenta | `feat: login, registro y cuenta` |
| 8 | Catálogo | `feat: catalogo` |
| 9 | Detalle de producto y **primera prueba** | `feat: detalle de producto y navegacion` |
| 10 | Perfil del taller | `feat: perfil del taller` |
| 11 | Carrito | `feat: carrito` |
| 12 | Checkout y pago | `feat: checkout con mercado pago` |
| 13 | Mis compras y navegación final (**prueba completa**) | `feat: mis compras y navegacion final` |

### Cómo crear paquetes y archivos en Android Studio

- **Paquete (carpeta):** en el panel izquierdo (vista *Android*), clic derecho sobre `com.mercadoartesanal.app` (dentro de `kotlin+java`) → **New → Package** → escribe por ejemplo `data.modelos` → Enter. Los puntos crean subcarpetas.
- **Archivo Kotlin:** clic derecho sobre el paquete → **New → Kotlin Class/File** → elige **File** → escribe el nombre **sin** `.kt` → Enter. Borra lo que traiga y pega el código completo.
- La **primera línea** de cada archivo (`package ...`) debe coincidir con la carpeta. Si lo creas en la carpeta correcta, ya coincide.
- Si una palabra sale en rojo: revisa que el archivo esté en la carpeta correcta y que ya hayas hecho los pasos anteriores. Todos los `import` ya vienen incluidos.

---

## PASO A – Limpieza antes de empezar

### A.1 Que la guía y los logs no se suban a GitHub

En el commit del Paso 0 se subió también esta guía. Abre el archivo **`.gitignore`** de la raíz del proyecto (no el de `app/`) y agrega al final:

```
# Guía y archivos que no son del proyecto
GUIA-PASO-A-PASO.md
hs_err_pid*.log
replay_pid*.log
.kotlin/
```

En la **Terminal** de Android Studio:

```powershell
git rm --cached GUIA-PASO-A-PASO.md
```

```powershell
Remove-Item hs_err_pid*.log, replay_pid*.log
```

Los archivos `hs_err_pid...log` aparecieron porque **Gradle se quedó sin memoria** y se cerró. Para que no vuelva a pasar:

### A.2 Aumentar la memoria virtual de Windows (una sola vez)

Tu PC tiene 16 GB de RAM, pero Windows tiene poca **memoria virtual** (archivo de paginación) y Gradle se cae al compilar.

1. Presiona **Win + R**, escribe `sysdm.cpl` y presiona Enter.
2. Pestaña **Opciones avanzadas** → en *Rendimiento* da clic en **Configuración…**
3. Pestaña **Opciones avanzadas** → en *Memoria virtual* da clic en **Cambiar…**
4. Activa **"Administrar automáticamente el tamaño del archivo de paginación para todas las unidades"** → Aceptar.
5. **Reinicia la PC.**

Mientras compilas, cierra las pestañas del navegador que no uses.

```powershell
git add .
```

```powershell
git commit -m "chore: ignorar guia y logs"
```

---

## PASO 1 – Terminar dependencias y URL de la API

Ya hiciste casi todo este paso. Solo faltan dos cosas.

### 1.1 `gradle/libs.versions.toml`

En la sección `[libraries]`, **debajo** de la línea `coil-network-okhttp = ...`, agrega:

```toml
coil-svg = { group = "io.coil-kt.coil3", name = "coil-svg", version.ref = "coil" }
```

> Las fotos de ejemplo de la base (`placehold.co`) son imágenes **SVG**. Sin `coil-svg` se verían vacías.

### 1.2 `app/build.gradle.kts` (Module :app) – **reemplaza todo el archivo**

Selecciona todo (Ctrl + A), bórralo y pega:

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.mercadoartesanal.app"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.mercadoartesanal.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            // La API ya está publicada en Hostinger (la misma que usa la página web).
            // Si algún día quieres probar con la API en tu PC desde el emulador,
            // cambia esta URL por "http://10.0.2.2:3000/api/"
            buildConfigField("String", "API_URL", "\"https://oaken-darkgray-panther-10.hostingersite.com/api/\"")
        }
        release {
            buildConfigField("String", "API_URL", "\"https://oaken-darkgray-panther-10.hostingersite.com/api/\"")
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Navegación, iconos y ViewModel en Compose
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

    // Imágenes (fotos de productos; coil-svg para las imágenes de ejemplo de placehold.co)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.coil.svg)
}
```

Da clic en **Sync Now** (barra de arriba) y espera a que termine.

`network_security_config.xml` y el Manifest se quedan como los tienes; en el Paso 5 reemplazas el Manifest completo.

```powershell
git add .
```

```powershell
git commit -m "build: dependencias y url de la api"
```

---

## PASO 2 – Tema "Pericón" (colores y fuentes de la web)

### 2.1 Descargar las fuentes

1. Entra a **https://fonts.google.com/specimen/Bricolage+Grotesque** → **Get font** → **Download all**. Descomprime el zip.
2. Entra a **https://fonts.google.com/specimen/Onest** → **Get font** → **Download all**. Descomprime el zip.
3. En Android Studio: clic derecho sobre **`res`** → **New → Android Resource Directory** → en *Resource type* elige **font** → OK. Se crea `res/font`.
4. Clic derecho sobre `res/font` → **Open In → Explorer**. Copia ahí estos 3 archivos (de la carpeta `static` de cada zip) y **cámbiales el nombre** así:

| Archivo del zip (carpeta `static/`) | Nuevo nombre (exacto) |
|---|---|
| El de Bricolage que termina en **`-Bold.ttf`** (por ejemplo `BricolageGrotesque_24pt-Bold.ttf`) | `bricolage_grotesque_bold.ttf` |
| `Onest-Regular.ttf` | `onest_regular.ttf` |
| `Onest-SemiBold.ttf` | `onest_semibold.ttf` |

> Android solo acepta nombres en **minúsculas, números y guion bajo**. Con mayúsculas o guiones normales la app no compila.

### 2.2 Reemplaza los 3 archivos de `ui/theme`

Están en `com.mercadoartesanal.app` → `ui.theme`. En cada uno: Ctrl + A, borrar y pegar.

**`ui/theme/Color.kt`**

```kotlin
package com.mercadoartesanal.app.ui.theme

import androidx.compose.ui.graphics.Color

// Paleta "Pericón": los mismos colores de la página web (src/shared/styles/tokens.css).
// Regla de la web: el rojo barro es SOLO para comprar y el verde SOLO para WhatsApp.

val Fondo = Color(0xFFFFF8EC)            // --color-fondo
val Superficie = Color(0xFFFFFCF5)       // --color-superficie
val Texto = Color(0xFF2A1F14)            // --color-texto
val TextoSecundario = Color(0xFF6D5F4C)  // --color-texto-secundario
val Linea = Color(0xFFEFE1C6)            // --color-linea
val Suave = Color(0xFFFBEFD6)            // --color-suave

val Primario = Color(0xFFA63D2A)         // --color-primario (rojo barro)
val PrimarioOscuro = Color(0xFF8C3122)   // --color-primario-hover
val SobrePrimario = Color(0xFFFFF8EC)    // --color-sobre-primario

val WhatsApp = Color(0xFF1E7A46)         // --color-whatsapp
val SobreWhatsApp = Color(0xFFFFFDFA)    // --color-sobre-whatsapp

val EtiquetaFondo = Color(0xFFFCE7B2)    // --color-etiqueta-fondo
val EtiquetaTexto = Color(0xFF5A4310)    // --color-etiqueta-texto

val ErrorFondo = Color(0xFFFBE4DC)       // --color-error-fondo
val ExitoFondo = Color(0xFFDDF0E2)
```

**`ui/theme/Type.kt`**

```kotlin
package com.mercadoartesanal.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mercadoartesanal.app.R

// Las mismas fuentes de la web: Bricolage Grotesque (títulos) y Onest (texto).
// Los archivos .ttf van en app/src/main/res/font/

val FuenteTitulos = FontFamily(
    Font(R.font.bricolage_grotesque_bold, FontWeight.Bold),
)

val FuenteTexto = FontFamily(
    Font(R.font.onest_regular, FontWeight.Normal),
    Font(R.font.onest_semibold, FontWeight.SemiBold),
)

private fun titulo(tamano: Int, alto: Int) = TextStyle(
    fontFamily = FuenteTitulos,
    fontWeight = FontWeight.Bold,
    fontSize = tamano.sp,
    lineHeight = alto.sp,
)

private fun texto(tamano: Int, alto: Int, peso: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = FuenteTexto,
    fontWeight = peso,
    fontSize = tamano.sp,
    lineHeight = alto.sp,
)

val Tipografia = Typography(
    // Títulos (h1, h2, h3 de la web)
    headlineLarge = titulo(30, 34),
    headlineMedium = titulo(24, 28),
    headlineSmall = titulo(22, 26),
    titleLarge = titulo(20, 24),
    titleMedium = titulo(17, 21),
    titleSmall = titulo(15, 19),

    // Texto normal
    bodyLarge = texto(16, 24),
    bodyMedium = texto(14, 20),
    bodySmall = texto(13, 18),

    // Botones y etiquetas
    labelLarge = texto(16, 20, FontWeight.SemiBold),
    labelMedium = texto(13, 16, FontWeight.SemiBold),
    labelSmall = texto(11, 14, FontWeight.SemiBold),
)
```

**`ui/theme/Theme.kt`**

```kotlin
package com.mercadoartesanal.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// La web solo tiene modo claro, así que la app también.
private val Colores = lightColorScheme(
    primary = Primario,
    onPrimary = SobrePrimario,
    primaryContainer = Suave,
    onPrimaryContainer = Texto,
    secondary = WhatsApp,
    onSecondary = SobreWhatsApp,
    secondaryContainer = EtiquetaFondo,
    onSecondaryContainer = EtiquetaTexto,
    background = Fondo,
    onBackground = Texto,
    surface = Superficie,
    onSurface = Texto,
    surfaceVariant = Suave,
    onSurfaceVariant = TextoSecundario,
    surfaceContainerLowest = Superficie,
    surfaceContainerLow = Superficie,
    surfaceContainer = Superficie,
    surfaceContainerHigh = Superficie,
    surfaceContainerHighest = Suave,
    outline = Linea,
    outlineVariant = Linea,
    error = Primario,
    onError = SobrePrimario,
    errorContainer = ErrorFondo,
    onErrorContainer = Primario,
)

// Radios de la web: 14 px controles, 18 px fotos
val Formas = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MercadoArtesanalTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Colores,
        typography = Tipografia,
        shapes = Formas,
        content = content,
    )
}
```

Dale ▶ **Run**. Todavía verás el "Hello Android", pero ya con la fuente Onest y el fondo crema.

```powershell
git add .
```

```powershell
git commit -m "feat: tema pericon con fuentes de la web"
```

---

## PASO 3 – Modelos (las clases que representan el JSON)

Crea el paquete **`data.modelos`** y dentro 3 archivos:

**`data/modelos/Auth.kt`**

```kotlin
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
```

**`data/modelos/Catalogo.kt`**

```kotlin
package com.mercadoartesanal.app.data.modelos

import com.google.gson.annotations.SerializedName

/** modo_venta "fijo": se compra en la app. "tratar": el precio se platica por WhatsApp. */
object ModoVenta {
    const val FIJO = "fijo"
    const val TRATAR = "tratar"
}

/** Las 8 regiones de Oaxaca (las mismas que acepta la API en ?region=) */
val REGIONES = listOf(
    "Cañada", "Costa", "Istmo", "Mixteca",
    "Papaloapan", "Sierra Norte", "Sierra Sur", "Valles Centrales",
)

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
    val municipio: String?,
)

/** Cada producto de GET /productos (la tarjeta del catálogo) */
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
    @SerializedName("peso_g") val pesoG: Int?,
    @SerializedName("medidas_cm") val medidasCm: Medidas?,
    val imagenes: List<ImagenProducto>?,
    val categoria: CategoriaCorta,
    val productor: ProductorDetalle,
    val comunidad: ComunidadCorta,
)

/** GET /categorias */
data class Categoria(
    val id: Long,
    val nombre: String,
    val slug: String,
    val descripcion: String?,
    @SerializedName("total_productos") val totalProductos: Int?,
)

/** GET /comunidades */
data class Comunidad(
    val id: Long,
    val nombre: String,
    val municipio: String,
    val region: String,
)

/** GET /productores/{id} (perfil público de un taller) */
data class Taller(
    val id: Long,
    @SerializedName("nombre_taller") val nombreTaller: String,
    val artesano: String?,
    val biografia: String?,
    @SerializedName("foto_url") val fotoUrl: String?,
    val whatsapp: String?,
    val comunidad: ComunidadCorta,
    @SerializedName("total_productos") val totalProductos: Int?,
)

/** Desde qué botón se pidió el contacto por WhatsApp */
object OrigenConsulta {
    const val BOTON_TRATAR = "boton_tratar"   // botón verde de productos "a tratar"
    const val LINK_DUDAS = "link_dudas"       // link "¿Dudas?" de productos de precio fijo
}

/** POST /consultas: la API guarda la consulta y regresa el link de WhatsApp */
data class ConsultaPeticion(
    @SerializedName("producto_id") val productoId: Long,
    val origen: String,
    val canal: String = "app",
)

data class ConsultaRespuesta(
    val id: Long,
    @SerializedName("whatsapp_url") val whatsappUrl: String,
)

/**
 * Filtros de GET /productos. Se convierten a parámetros de la URL con [aQuery].
 * orden: recientes | precio_asc | precio_desc
 */
data class FiltrosProductos(
    val q: String? = null,
    val categoria: String? = null,   // slug de la categoría
    val region: String? = null,
    val comunidad: Long? = null,
    val productor: Long? = null,
    val modo: String? = null,        // fijo | tratar
    val orden: String = "recientes",
    val pagina: Int = 1,
    val limite: Int = 12,
) {
    /** true si el usuario cambió algo (sin contar la página) */
    val hayFiltros: Boolean
        get() = !q.isNullOrBlank() || categoria != null || region != null ||
            comunidad != null || modo != null || orden != "recientes"

    fun aQuery(): Map<String, String> = buildMap {
        q?.takeIf { it.isNotBlank() }?.let { put("q", it.trim()) }
        categoria?.let { put("categoria", it) }
        region?.let { put("region", it) }
        comunidad?.let { put("comunidad", it.toString()) }
        productor?.let { put("productor", it.toString()) }
        modo?.let { put("modo", it) }
        put("orden", orden)
        put("pagina", pagina.toString())
        put("limite", limite.toString())
    }
}
```

**`data/modelos/Pedido.kt`**

```kotlin
package com.mercadoartesanal.app.data.modelos

import com.google.gson.annotations.SerializedName

// ---------------- Opciones de entrega ----------------

/** tipo de entrega que ofrece cada taller */
object TipoEntrega {
    const val RECOGER = "recoger_taller"
    const val COSTO_FIJO = "costo_fijo"
    const val PAQUETERIA = "envia"        // paquetería cotizada con Envia.com

    fun etiqueta(tipo: String?): String = when (tipo) {
        RECOGER -> "Recoger en taller"
        COSTO_FIJO -> "Envío con costo fijo"
        PAQUETERIA -> "Envío por paquetería"
        else -> "Entrega"
    }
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
    val dias: Int?,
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

/** POST /pedidos. Un pedido es de UN solo taller. */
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
    val telefono: String?,
    val calle: String?,
    val colonia: String?,
    val ciudad: String?,
    @SerializedName("entidad_federativa") val entidadFederativa: String?,
    val cp: String?,
    val guia: String?,
    @SerializedName("tracking_url") val trackingUrl: String?,
    @SerializedName("estado_envio") val estadoEnvio: String?,
)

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

/** POST /pedidos/{id}/pago → checkout_url se abre en el navegador (Mercado Pago) */
data class PagoRespuesta(
    @SerializedName("pago_id") val pagoId: Long,
    @SerializedName("pedido_id") val pedidoId: Long,
    val estado: String,
    @SerializedName("checkout_url") val checkoutUrl: String,
)

/** Textos para mostrar los estados (los mismos que la web) */
object Estados {
    const val PENDIENTE_PAGO = "pendiente_pago"

    fun pedido(estado: String?): String = when (estado) {
        "pendiente_pago" -> "Pendiente de pago"
        "pagado" -> "Pagado"
        "enviado" -> "Enviado"
        "entregado" -> "Entregado"
        "cancelado" -> "Cancelado"
        else -> estado.orEmpty()
    }

    fun pago(estado: String?): String = when (estado) {
        "pendiente" -> "Pendiente"
        "aprobado" -> "Aprobado"
        "rechazado" -> "Rechazado"
        "reembolsado" -> "Reembolsado"
        else -> estado.orEmpty()
    }

    fun envio(estado: String?): String = when (estado) {
        "pendiente" -> "Pendiente"
        "guia_generada" -> "Guía generada"
        "en_transito" -> "En tránsito"
        "entregado" -> "Entregado"
        else -> estado.orEmpty()
    }
}
```

**Build → Make Project** (o Ctrl + F9) para comprobar que compila.

```powershell
git add .
```

```powershell
git commit -m "feat: modelos de la api"
```

---

## PASO 4 – Conexión con la API y sesión

Crea el paquete **`data.remote`** con 3 archivos:

**`data/remote/ApiService.kt`**: todas las rutas de la API que usa la app.

```kotlin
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
```

**`data/remote/Resultado.kt`**: convierte cada respuesta en "éxito" o "mensaje de error".

```kotlin
package com.mercadoartesanal.app.data.remote

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.mercadoartesanal.app.data.modelos.ErrorApi
import kotlinx.coroutines.CancellationException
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
        val detalles: List<String> = emptyList(),  // errores de validación que manda la API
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
        // La API manda { error, detalles } (ver error.middleware.js de la API)
        val error = runCatching {
            gson.fromJson(respuesta.errorBody()?.string(), ErrorApi::class.java)
        }.getOrNull()
        Resultado.Error(
            mensaje = error?.error ?: "Error del servidor (${respuesta.code()})",
            codigo = respuesta.code(),
            detalles = aTextos(error?.detalles) + listOfNotNull(error?.detalle),
        )
    }
} catch (e: CancellationException) {
    throw e // la pantalla se cerró: no es un error
} catch (e: IOException) {
    Resultado.Error("No se pudo conectar con el servidor. Revisa tu conexión.")
} catch (e: Exception) {
    Resultado.Error("Ocurrió un error inesperado: ${e.message}")
}
```

**`data/remote/ClienteApi.kt`**: arma Retrofit y agrega el token.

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
 *  2) Si la API responde 401 (token vencido) se cierra la sesión.
 *  3) Log de las peticiones en Logcat (solo en debug).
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
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
```

Crea el paquete **`data.local`** con:

**`data/local/SesionManager.kt`**: guarda el token en el teléfono.

```kotlin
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

    suspend fun cerrar() {
        dataStore.edit { it.clear() }
    }

    /** Se llama desde el interceptor cuando la API dice 401 (token vencido). */
    fun expirar() {
        scope.launch { cerrar() }
    }
}
```

Ctrl + F9 para compilar. Si `BuildConfig` sale en rojo, haz **Build → Rebuild Project**.

```powershell
git add .
```

```powershell
git commit -m "feat: cliente de la api y sesion"
```

---

## PASO 5 – Repositorios, carrito y MercadoApp

Crea el paquete **`data.repository`** con 3 archivos:

**`data/repository/AuthRepository.kt`**

```kotlin
package com.mercadoartesanal.app.data.repository

import com.mercadoartesanal.app.data.local.SesionManager
import com.mercadoartesanal.app.data.modelos.AuthRespuesta
import com.mercadoartesanal.app.data.modelos.LoginPeticion
import com.mercadoartesanal.app.data.modelos.RegistroPeticion
import com.mercadoartesanal.app.data.modelos.Usuario
import com.mercadoartesanal.app.data.remote.ApiService
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.remote.llamarApi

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

    private suspend fun guardarSiSalioBien(resultado: Resultado<AuthRespuesta>): Resultado<Usuario> =
        when (resultado) {
            is Resultado.Exito -> {
                sesion.guardar(resultado.datos.token, resultado.datos.usuario)
                Resultado.Exito(resultado.datos.usuario)
            }
            is Resultado.Error -> resultado
        }
}
```

**`data/repository/CatalogoRepository.kt`**

```kotlin
package com.mercadoartesanal.app.data.repository

import com.mercadoartesanal.app.data.modelos.ConsultaPeticion
import com.mercadoartesanal.app.data.modelos.FiltrosProductos
import com.mercadoartesanal.app.data.remote.ApiService
import com.mercadoartesanal.app.data.remote.llamarApi

/** Todo lo público: productos, categorías, comunidades, talleres y consultas por WhatsApp. */
class CatalogoRepository(private val api: ApiService) {

    suspend fun productos(filtros: FiltrosProductos) = llamarApi { api.productos(filtros.aQuery()) }

    suspend fun producto(slug: String) = llamarApi { api.producto(slug) }

    suspend fun categorias() = llamarApi { api.categorias() }

    suspend fun comunidades() = llamarApi { api.comunidades() }

    suspend fun taller(id: Long) = llamarApi { api.taller(id) }

    /** Registra la consulta (para las estadísticas del taller) y regresa el link de WhatsApp. */
    suspend fun registrarConsulta(productoId: Long, origen: String) =
        llamarApi { api.registrarConsulta(ConsultaPeticion(productoId, origen)) }
}
```

**`data/repository/PedidoRepository.kt`**

```kotlin
package com.mercadoartesanal.app.data.repository

import com.mercadoartesanal.app.data.modelos.CotizarPeticion
import com.mercadoartesanal.app.data.modelos.ItemPedido
import com.mercadoartesanal.app.data.modelos.PedidoPeticion
import com.mercadoartesanal.app.data.remote.ApiService
import com.mercadoartesanal.app.data.remote.llamarApi

/** Entrega, pedidos y pago. Las rutas de pedidos requieren sesión (el token lo pone ClienteApi). */
class PedidoRepository(private val api: ApiService) {

    suspend fun opcionesEntrega(productorId: Long) = llamarApi { api.opcionesEntrega(productorId) }

    suspend fun cotizarEnvio(productorId: Long, cp: String, productos: List<ItemPedido>) =
        llamarApi { api.cotizarEnvio(CotizarPeticion(productorId, cp, productos)) }

    suspend fun crearPedido(peticion: PedidoPeticion) = llamarApi { api.crearPedido(peticion) }

    /** Crea el pago en Mercado Pago y regresa checkout_url para abrirlo en el navegador. */
    suspend fun crearPago(pedidoId: Long) = llamarApi { api.crearPago(pedidoId) }

    suspend fun misPedidos() = llamarApi { api.misPedidos() }

    suspend fun pedido(id: Long) = llamarApi { api.pedido(id) }
}
```

Crea el paquete **`data.carrito`** con:

**`data/carrito/Carrito.kt`**: las mismas reglas que el carrito de la web.

```kotlin
package com.mercadoartesanal.app.data.carrito

import com.mercadoartesanal.app.data.modelos.ModoVenta
import com.mercadoartesanal.app.data.modelos.ProductoDetalle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ItemCarrito(
    val productoId: Long,
    val slug: String,
    val nombre: String,
    val precio: Double,
    val cantidad: Int,
    val imagen: String?,
    val productorId: Long,
    val nombreTaller: String,
    val stock: Int?,
) {
    val subtotal: Double get() = precio * cantidad
}

/**
 * Carrito de compras (las mismas reglas que src/stores/carrito.ts de la web):
 *  - Solo productos de precio fijo.
 *  - Todos los productos deben ser del MISMO taller (la API crea un pedido por taller).
 *  - No se puede pasar del stock.
 * Las funciones regresan null si todo salió bien, o el mensaje de error.
 */
class Carrito {

    private val _items = MutableStateFlow<List<ItemCarrito>>(emptyList())
    val items: StateFlow<List<ItemCarrito>> = _items.asStateFlow()

    fun agregar(producto: ProductoDetalle, cantidad: Int): String? {
        if (producto.modoVenta != ModoVenta.FIJO) {
            return "Este producto es de precio a tratar: consúltalo por WhatsApp."
        }
        if (cantidad < 1) return "La cantidad debe ser al menos 1."

        val actuales = _items.value
        val primero = actuales.firstOrNull()
        if (primero != null && primero.productorId != producto.productor.id) {
            return "Tu carrito tiene productos de \"${primero.nombreTaller}\". Cada compra es con un solo " +
                "taller: termina esa compra o vacía el carrito para agregar productos de " +
                "\"${producto.productor.nombreTaller}\"."
        }

        val existente = actuales.find { it.productoId == producto.id }
        val nuevaCantidad = (existente?.cantidad ?: 0) + cantidad
        if (producto.stock != null && nuevaCantidad > producto.stock) {
            return "Solo hay ${producto.stock} disponibles de este producto."
        }

        val imagen = producto.imagenes?.let { lista -> (lista.find { it.esPrincipal } ?: lista.firstOrNull())?.url }
        val item = ItemCarrito(
            productoId = producto.id,
            slug = producto.slug,
            nombre = producto.nombre,
            precio = producto.precio,
            cantidad = nuevaCantidad,
            imagen = imagen,
            productorId = producto.productor.id,
            nombreTaller = producto.productor.nombreTaller,
            stock = producto.stock,
        )
        _items.update { lista ->
            if (existente == null) lista + item
            else lista.map { if (it.productoId == producto.id) item else it }
        }
        return null
    }

    fun cambiarCantidad(productoId: Long, cantidad: Int): String? {
        val item = _items.value.find { it.productoId == productoId } ?: return "El producto no está en el carrito."
        if (cantidad < 1) {
            quitar(productoId)
            return null
        }
        if (item.stock != null && cantidad > item.stock) {
            return "Solo hay ${item.stock} disponibles de este producto."
        }
        _items.update { lista -> lista.map { if (it.productoId == productoId) it.copy(cantidad = cantidad) else it } }
        return null
    }

    fun quitar(productoId: Long) {
        _items.update { lista -> lista.filterNot { it.productoId == productoId } }
    }

    fun vaciar() {
        _items.value = emptyList()
    }
}
```

**`MercadoApp.kt`**: va en la raíz, **junto a `MainActivity.kt`** (clic derecho sobre `com.mercadoartesanal.app` → New → Kotlin Class/File → File).

```kotlin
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
    val carrito by lazy { Carrito() }

    /** Configuración de Coil (carga de imágenes): también entiende SVG y hace un fundido suave. */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components { add(SvgDecoder.Factory()) }
            .crossfade(true)
            .build()
}
```

### `app/src/main/AndroidManifest.xml` – **reemplaza todo el archivo**

Lo nuevo es `android:name=".MercadoApp"`. Sin esa línea, la app se cierra al abrir.

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <uses-permission android:name="android.permission.INTERNET" />

    <application
        android:name=".MercadoApp"
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.MercadoArtesanal"
        android:networkSecurityConfig="@xml/network_security_config">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:label="@string/app_name"
            android:theme="@style/Theme.MercadoArtesanal"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />

                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>
```

Ctrl + F9.

```powershell
git add .
```

```powershell
git commit -m "feat: repositorios y carrito"
```

---

## PASO 6 – Utilidades y componentes visuales

Crea el paquete **`util`** con:

**`util/Formato.kt`**: precios en pesos y fechas, como en la web.

```kotlin
package com.mercadoartesanal.app.util

import java.text.NumberFormat
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val mexico: Locale = Locale.forLanguageTag("es-MX")

private val pesos: NumberFormat = NumberFormat.getCurrencyInstance(mexico).apply {
    minimumFractionDigits = 0
    maximumFractionDigits = 2
}

/** 1450.0 → "$1,450"   ·   99.5 → "$99.5" (igual que formatearPrecio de la web) */
fun formatearPrecio(valor: Double): String = pesos.format(valor)

private val formatoFecha = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy, HH:mm", mexico)

/** "2026-11-25T16:30:00.000Z" → "25 de noviembre de 2026, 10:30" (hora del teléfono) */
fun formatearFecha(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    return runCatching {
        OffsetDateTime.parse(iso).atZoneSameInstant(ZoneId.systemDefault()).format(formatoFecha)
    }.getOrDefault(iso)
}
```

**`util/Enlaces.kt`**: abre WhatsApp, Mercado Pago o el rastreo de un envío.

```kotlin
package com.mercadoartesanal.app.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri

/**
 * Abre un enlace fuera de la app: WhatsApp (wa.me), Mercado Pago o el rastreo de un envío.
 * Android decide con qué app abrirlo (WhatsApp, Chrome, etc.).
 */
fun abrirEnlace(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No hay una app para abrir este enlace", Toast.LENGTH_SHORT).show()
    }
}
```

En el paquete **`ui`** (ya existe; ahí está `theme`) crea:

**`ui/Fabrica.kt`**

```kotlin
package com.mercadoartesanal.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.mercadoartesanal.app.MercadoApp

/**
 * Da acceso a MercadoApp (repositorios, sesión, carrito) desde cualquier pantalla.
 * Uso:  val app = appMercado()
 *       val vm: CatalogoViewModel = viewModel { CatalogoViewModel(app.catalogoRepository) }
 */
@Composable
fun appMercado(): MercadoApp = LocalContext.current.applicationContext as MercadoApp
```

Crea el paquete **`ui.componentes`** con 4 archivos. Son el equivalente de `src/shared/components` de la web:

**`ui/componentes/Botones.kt`**: los 3 botones de la web (rojo comprar, verde WhatsApp, crema secundario).

```kotlin
package com.mercadoartesanal.app.ui.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mercadoartesanal.app.ui.theme.Linea
import com.mercadoartesanal.app.ui.theme.Primario
import com.mercadoartesanal.app.ui.theme.SobrePrimario
import com.mercadoartesanal.app.ui.theme.SobreWhatsApp
import com.mercadoartesanal.app.ui.theme.Superficie
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.WhatsApp

/*
 * Los 3 botones de la web (BotonBase.vue):
 *  - Comprar (rojo barro): SOLO para comprar / pagar.
 *  - WhatsApp (verde): SOLO para contactar por WhatsApp.
 *  - Secundario (crema con borde): todo lo demás.
 * Son "píldoras" de 44 dp de alto, o 52 dp si grande = true.
 */

@Composable
private fun BotonPildora(
    texto: String,
    onClick: () -> Unit,
    fondo: Color,
    colorTexto: Color,
    modifier: Modifier,
    enabled: Boolean,
    cargando: Boolean,
    grande: Boolean,
    borde: BorderStroke? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !cargando,
        shape = CircleShape,
        border = borde,
        colors = ButtonDefaults.buttonColors(
            containerColor = fondo,
            contentColor = colorTexto,
            disabledContainerColor = fondo.copy(alpha = 0.55f),
            disabledContentColor = colorTexto.copy(alpha = 0.8f),
        ),
        contentPadding = PaddingValues(horizontal = 24.dp),
        modifier = modifier
            .heightIn(min = if (grande) 52.dp else 44.dp)
            .then(if (grande) Modifier.fillMaxWidth() else Modifier),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (cargando) {
                CircularProgressIndicator(
                    color = colorTexto,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(texto, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun BotonComprar(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cargando: Boolean = false,
    grande: Boolean = false,
) = BotonPildora(texto, onClick, Primario, SobrePrimario, modifier, enabled, cargando, grande)

@Composable
fun BotonWhatsApp(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cargando: Boolean = false,
    grande: Boolean = false,
) = BotonPildora(texto, onClick, WhatsApp, SobreWhatsApp, modifier, enabled, cargando, grande)

@Composable
fun BotonSecundario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cargando: Boolean = false,
    grande: Boolean = false,
) = BotonPildora(
    texto, onClick, Superficie, Texto, modifier, enabled, cargando, grande,
    borde = BorderStroke(1.dp, Linea),
)
```

**`ui/componentes/Elementos.kt`**: etiqueta de venta, insignias, píldoras, campos de texto, barra superior y fotos.

```kotlin
package com.mercadoartesanal.app.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mercadoartesanal.app.data.modelos.ModoVenta
import com.mercadoartesanal.app.ui.theme.EtiquetaFondo
import com.mercadoartesanal.app.ui.theme.EtiquetaTexto
import com.mercadoartesanal.app.ui.theme.ErrorFondo
import com.mercadoartesanal.app.ui.theme.ExitoFondo
import com.mercadoartesanal.app.ui.theme.Fondo
import com.mercadoartesanal.app.ui.theme.FuenteTitulos
import com.mercadoartesanal.app.ui.theme.Linea
import com.mercadoartesanal.app.ui.theme.Primario
import com.mercadoartesanal.app.ui.theme.Suave
import com.mercadoartesanal.app.ui.theme.Superficie
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import com.mercadoartesanal.app.ui.theme.WhatsApp

/** Píldora amarilla "Precio fijo" / "Precio a tratar" (EtiquetaVenta.vue) */
@Composable
fun EtiquetaVenta(modo: String, modifier: Modifier = Modifier) {
    Text(
        text = if (modo == ModoVenta.FIJO) "Precio fijo" else "Precio a tratar",
        style = MaterialTheme.typography.labelSmall,
        color = EtiquetaTexto,
        maxLines = 1,
        modifier = modifier
            .background(EtiquetaFondo, CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

enum class TipoInsignia { EXITO, ERROR, NEUTRO }

/** Estado de un pedido o pago: verde, rojo o neutro */
@Composable
fun Insignia(texto: String, tipo: TipoInsignia, modifier: Modifier = Modifier) {
    val (fondo, color) = when (tipo) {
        TipoInsignia.EXITO -> ExitoFondo to WhatsApp
        TipoInsignia.ERROR -> ErrorFondo to Primario
        TipoInsignia.NEUTRO -> Suave to TextoSecundario
    }
    Text(
        text = texto,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        modifier = modifier
            .background(fondo, CircleShape)
            .padding(horizontal = 12.dp, vertical = 5.dp),
    )
}

/** Opción seleccionable (categorías, regiones, orden…). Seleccionada = café oscuro. */
@Composable
fun Pildora(texto: String, seleccionada: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        style = MaterialTheme.typography.labelMedium,
        color = if (seleccionada) Fondo else Texto,
        maxLines = 1,
        modifier = modifier
            .clip(CircleShape)
            .background(if (seleccionada) Texto else Superficie)
            .border(1.dp, if (seleccionada) Texto else Linea, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
    )
}

/** Campo de texto con el estilo de la web (borde crema, esquinas de 14 dp). */
@Composable
fun CampoTexto(
    valor: String,
    alCambiar: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    teclado: KeyboardType = KeyboardType.Text,
    esPassword: Boolean = false,
    lineas: Int = 1,
    ayuda: String? = null,
    error: String? = null,
) {
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        singleLine = lineas == 1,
        minLines = lineas,
        isError = error != null,
        supportingText = (error ?: ayuda)?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        visualTransformation = if (esPassword) PasswordVisualTransformation() else VisualTransformation.None,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Superficie,
            unfocusedContainerColor = Superficie,
            unfocusedBorderColor = Linea,
            focusedBorderColor = Texto,
            focusedLabelColor = Texto,
            cursorColor = Texto,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

/** Barra de arriba de las pantallas internas, con flecha para regresar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior(titulo: String, onVolver: (() -> Unit)? = null) {
    Column {
        CenterAlignedTopAppBar(
            title = { Text(titulo, style = MaterialTheme.typography.titleMedium) },
            navigationIcon = {
                if (onVolver != null) {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                }
            },
            // Los márgenes del sistema (barra de estado) ya los pone el Scaffold principal
            windowInsets = WindowInsets(0, 0, 0, 0),
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Superficie),
        )
        HorizontalDivider(color = Linea)
    }
}

/** Foto desde una URL con fondo crema mientras carga (o si no hay foto). */
@Composable
fun FotoRemota(
    url: String?,
    descripcion: String?,
    modifier: Modifier = Modifier,
    esquinas: Dp = 18.dp,
    textoSinFoto: String = "Foto",
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(esquinas))
            .background(Suave),
    ) {
        Text(textoSinFoto, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = descripcion,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/** Círculo con la inicial (avatar cuando no hay foto) */
@Composable
fun Inicial(texto: String, tamano: Dp = 40.dp, colorFondo: Color = EtiquetaFondo) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(tamano)
            .background(colorFondo, CircleShape),
    ) {
        Text(
            text = texto.trim().take(1).uppercase().ifEmpty { "?" },
            fontFamily = FuenteTitulos,
            style = MaterialTheme.typography.titleMedium,
            color = EtiquetaTexto,
            textAlign = TextAlign.Center,
        )
    }
}

/** Fila "etiqueta ........ valor" (ficha técnica, totales) */
@Composable
fun FilaDato(etiqueta: String, valor: String, modifier: Modifier = Modifier, destacado: Boolean = false) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
    ) {
        Text(
            etiqueta,
            style = if (destacado) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (destacado) Texto else TextoSecundario,
            modifier = Modifier.weight(1f),
        )
        Text(
            valor,
            style = if (destacado) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = Texto,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.3f),
        )
    }
}

/** Tarjeta blanca con borde (secciones de detalle, checkout, pedido) */
@Composable
fun Tarjeta(modifier: Modifier = Modifier, contenido: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Superficie)
            .border(1.dp, Linea, RoundedCornerShape(18.dp))
            .padding(16.dp),
        content = contenido,
    )
}
```

**`ui/componentes/Estados.kt`**: cargando, error y vacío.

```kotlin
package com.mercadoartesanal.app.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mercadoartesanal.app.ui.theme.ErrorFondo
import com.mercadoartesanal.app.ui.theme.Primario
import com.mercadoartesanal.app.ui.theme.Suave
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario

// Los 3 estados de toda pantalla que carga datos (igual que EstadoCarga.vue y MensajeError.vue)

@Composable
fun EstadoCarga(texto: String = "Cargando…", modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
    ) {
        CircularProgressIndicator(color = Primario, strokeWidth = 3.dp, modifier = Modifier.size(32.dp))
        Text(texto, style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
    }
}

@Composable
fun MensajeError(mensaje: String, modifier: Modifier = Modifier, onReintentar: (() -> Unit)? = null) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .background(ErrorFondo, RoundedCornerShape(14.dp))
            .padding(16.dp),
    ) {
        Text(mensaje, style = MaterialTheme.typography.bodyMedium, color = Primario)
        if (onReintentar != null) {
            BotonSecundario(texto = "Reintentar", onClick = onReintentar)
        }
    }
}

@Composable
fun EstadoVacio(
    titulo: String,
    texto: String,
    modifier: Modifier = Modifier,
    textoBoton: String? = null,
    onBoton: () -> Unit = {},
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .background(Suave, RoundedCornerShape(18.dp))
            .padding(horizontal = 20.dp, vertical = 32.dp),
    ) {
        Text(titulo, style = MaterialTheme.typography.titleLarge, color = Texto, textAlign = TextAlign.Center)
        Text(texto, style = MaterialTheme.typography.bodyMedium, color = TextoSecundario, textAlign = TextAlign.Center)
        if (textoBoton != null) {
            BotonSecundario(texto = textoBoton, onClick = onBoton, modifier = Modifier.padding(top = 6.dp))
        }
    }
}
```

**`ui/componentes/TarjetaProducto.kt`**: la tarjeta del catálogo.

```kotlin
package com.mercadoartesanal.app.ui.componentes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mercadoartesanal.app.data.modelos.ModoVenta
import com.mercadoartesanal.app.data.modelos.ProductoTarjeta
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import com.mercadoartesanal.app.util.formatearPrecio

/** Tarjeta del catálogo (TarjetaProducto.vue): foto 3:4, etiqueta, nombre, taller y precio. */
@Composable
fun TarjetaProducto(producto: ProductoTarjeta, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Box {
            FotoRemota(
                url = producto.imagen,
                descripcion = producto.nombre,
                esquinas = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f),
            )
            EtiquetaVenta(producto.modoVenta, Modifier.padding(8.dp))
        }
        Text(
            text = producto.nombre,
            style = MaterialTheme.typography.titleSmall,
            color = Texto,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 10.dp),
        )
        Text(
            text = "${producto.productor.nombreTaller}, ${producto.comunidad.nombre}",
            style = MaterialTheme.typography.bodySmall,
            color = TextoSecundario,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp),
        )
        Text(
            text = (if (producto.modoVenta == ModoVenta.TRATAR) "Desde " else "") + formatearPrecio(producto.precio),
            style = MaterialTheme.typography.titleMedium,
            color = Texto,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}
```

Ctrl + F9.

```powershell
git add .
```

```powershell
git commit -m "feat: componentes visuales"
```

---

## PASO 7 – Login, registro y cuenta

Crea el paquete **`ui.auth`** con 2 archivos:

**`ui/auth/AuthViewModel.kt`**

```kotlin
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
```

**`ui/auth/AuthScreens.kt`**

```kotlin
package com.mercadoartesanal.app.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mercadoartesanal.app.ui.componentes.BarraSuperior
import com.mercadoartesanal.app.ui.componentes.BotonComprar
import com.mercadoartesanal.app.ui.componentes.CampoTexto
import com.mercadoartesanal.app.ui.componentes.MensajeError
import com.mercadoartesanal.app.ui.componentes.Tarjeta
import com.mercadoartesanal.app.ui.theme.Primario
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario

@Composable
private fun FormularioAuth(
    titulo: String,
    subtitulo: String,
    onVolver: () -> Unit,
    contenido: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        BarraSuperior(titulo = "", onVolver = onVolver)
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 24.dp),
        ) {
            Text("Mercado Artesanal", style = MaterialTheme.typography.titleMedium, color = Primario)
            Text(titulo, style = MaterialTheme.typography.headlineLarge, color = Texto)
            Text(subtitulo, style = MaterialTheme.typography.bodyLarge, color = TextoSecundario)
            Tarjeta {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { contenido() }
            }
        }
    }
}

@Composable
fun LoginScreen(
    vm: AuthViewModel,
    alEntrar: () -> Unit,
    irARegistro: () -> Unit,
    onVolver: () -> Unit,
) {
    FormularioAuth(
        titulo = "Inicia sesión",
        subtitulo = "Para comprar y ver tus pedidos.",
        onVolver = onVolver,
    ) {
        CampoTexto(vm.email, { vm.email = it }, "Correo electrónico", teclado = KeyboardType.Email)
        CampoTexto(vm.password, { vm.password = it }, "Contraseña", teclado = KeyboardType.Password, esPassword = true)

        vm.error?.let { MensajeError(it) }

        BotonComprar(
            texto = "Entrar",
            onClick = { vm.iniciarSesion(alEntrar) },
            cargando = vm.cargando,
            grande = true,
        )
        TextButton(onClick = { vm.limpiarError(); irARegistro() }) {
            Text("¿No tienes cuenta? Crea una", color = Texto, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun RegistroScreen(
    vm: AuthViewModel,
    alEntrar: () -> Unit,
    irALogin: () -> Unit,
    onVolver: () -> Unit,
) {
    FormularioAuth(
        titulo = "Crea tu cuenta",
        subtitulo = "Compra directo a los talleres de Oaxaca.",
        onVolver = onVolver,
    ) {
        CampoTexto(vm.nombre, { vm.nombre = it }, "Nombre completo")
        CampoTexto(vm.email, { vm.email = it }, "Correo electrónico", teclado = KeyboardType.Email)
        CampoTexto(
            vm.telefono, { vm.telefono = it }, "Teléfono (opcional)",
            teclado = KeyboardType.Phone, ayuda = "Solo dígitos, 10 a 15",
        )
        CampoTexto(
            vm.password, { vm.password = it }, "Contraseña",
            teclado = KeyboardType.Password, esPassword = true, ayuda = "Mínimo 8 caracteres",
        )

        vm.error?.let { MensajeError(it) }

        BotonComprar(
            texto = "Crear cuenta",
            onClick = { vm.registrarse(alEntrar) },
            cargando = vm.cargando,
            grande = true,
        )
        TextButton(onClick = { vm.limpiarError(); irALogin() }) {
            Text("¿Ya tienes cuenta? Inicia sesión", color = Texto, style = MaterialTheme.typography.labelLarge)
        }
    }
}
```

Crea el paquete **`ui.cuenta`** con:

**`ui/cuenta/CuentaScreen.kt`**

```kotlin
package com.mercadoartesanal.app.ui.cuenta

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.mercadoartesanal.app.data.local.EstadoSesion
import com.mercadoartesanal.app.ui.componentes.BotonComprar
import com.mercadoartesanal.app.ui.componentes.BotonSecundario
import com.mercadoartesanal.app.ui.componentes.EstadoCarga
import com.mercadoartesanal.app.ui.componentes.Inicial
import com.mercadoartesanal.app.ui.componentes.Insignia
import com.mercadoartesanal.app.ui.componentes.Tarjeta
import com.mercadoartesanal.app.ui.componentes.TipoInsignia
import com.mercadoartesanal.app.ui.theme.Linea
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario

/** Pestaña "Cuenta": iniciar sesión o ver los datos del usuario y salir. */
@Composable
fun CuentaScreen(
    estado: EstadoSesion,
    irALogin: () -> Unit,
    irARegistro: () -> Unit,
    irACompras: () -> Unit,
    cerrarSesion: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text("Mi cuenta", style = MaterialTheme.typography.headlineLarge, color = Texto)

        when (estado) {
            EstadoSesion.Cargando -> EstadoCarga()

            EstadoSesion.SinSesion -> Tarjeta {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Bienvenido a Mercado Artesanal", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Inicia sesión para comprar piezas de precio fijo y seguir tus pedidos. " +
                            "Puedes ver el catálogo sin cuenta.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextoSecundario,
                    )
                    BotonComprar("Iniciar sesión", irALogin, grande = true)
                    BotonSecundario("Crear cuenta", irARegistro, grande = true)
                }
            }

            is EstadoSesion.Activa -> {
                Tarjeta {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Inicial(estado.nombre, tamano = 52.dp)
                        Column(Modifier.weight(1f)) {
                            Text(estado.nombre, style = MaterialTheme.typography.titleLarge, color = Texto)
                            Text(estado.email, style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
                        }
                    }
                    if (estado.rol == "admin") {
                        Insignia("Administrador", TipoInsignia.NEUTRO, Modifier.padding(top = 12.dp))
                    }
                }

                Tarjeta {
                    OpcionMenu(Icons.AutoMirrored.Outlined.ReceiptLong, "Mis compras", irACompras)
                    HorizontalDivider(color = Linea)
                    Text(
                        "La administración de talleres y productos se hace desde la página web.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextoSecundario,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }

                BotonSecundario("Cerrar sesión", cerrarSesion, grande = true)
            }
        }
    }
}

@Composable
private fun OpcionMenu(icono: ImageVector, texto: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
    ) {
        Icon(icono, contentDescription = null, tint = Texto)
        Text(texto, style = MaterialTheme.typography.labelLarge, color = Texto, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextoSecundario)
    }
}
```

Ctrl + F9. Todavía no se ven estas pantallas; se conectan en el Paso 9.

```powershell
git add .
```

```powershell
git commit -m "feat: login, registro y cuenta"
```

---

## PASO 8 – Catálogo

Crea el paquete **`ui.catalogo`** con 2 archivos:

**`ui/catalogo/CatalogoViewModel.kt`**: búsqueda, filtros y carga de páginas.

```kotlin
package com.mercadoartesanal.app.ui.catalogo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mercadoartesanal.app.data.modelos.Categoria
import com.mercadoartesanal.app.data.modelos.Comunidad
import com.mercadoartesanal.app.data.modelos.FiltrosProductos
import com.mercadoartesanal.app.data.modelos.ProductoTarjeta
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.repository.CatalogoRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoCatalogo(
    val productos: List<ProductoTarjeta> = emptyList(),
    val total: Int = 0,
    val totalPaginas: Int = 1,
    val filtros: FiltrosProductos = FiltrosProductos(),
    val cargando: Boolean = true,      // primera página
    val cargandoMas: Boolean = false,  // páginas siguientes (scroll infinito)
    val error: String? = null,
    val categorias: List<Categoria> = emptyList(),
    val comunidades: List<Comunidad> = emptyList(),
) {
    val hayMas: Boolean get() = filtros.pagina < totalPaginas
}

/**
 * Lógica del catálogo (CatalogoView.vue de la web): búsqueda, filtros y paginación.
 * En lugar de botones "Anterior / Siguiente" la app carga la siguiente página al llegar al final.
 */
class CatalogoViewModel(private val repo: CatalogoRepository) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoCatalogo())
    val estado: StateFlow<EstadoCatalogo> = _estado.asStateFlow()

    private var trabajo: Job? = null

    init {
        cargarOpciones()
        cargar()
    }

    /** Categorías y comunidades para los filtros. Si fallan, el catálogo sigue funcionando. */
    private fun cargarOpciones() = viewModelScope.launch {
        (repo.categorias() as? Resultado.Exito)?.let { r -> _estado.update { it.copy(categorias = r.datos) } }
        (repo.comunidades() as? Resultado.Exito)?.let { r -> _estado.update { it.copy(comunidades = r.datos) } }
    }

    /** Carga la primera página con los filtros actuales. */
    fun cargar() {
        trabajo?.cancel()
        val filtros = _estado.value.filtros.copy(pagina = 1)
        _estado.update { it.copy(filtros = filtros, cargando = true, cargandoMas = false, error = null) }
        trabajo = viewModelScope.launch {
            when (val r = repo.productos(filtros)) {
                is Resultado.Exito -> _estado.update {
                    it.copy(
                        productos = r.datos.productos,
                        total = r.datos.total,
                        totalPaginas = r.datos.totalPaginas,
                        cargando = false,
                    )
                }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, error = r.textoCompleto) }
            }
        }
    }

    /** Siguiente página (se llama al llegar al final de la lista). */
    fun cargarMas() {
        val actual = _estado.value
        if (actual.cargando || actual.cargandoMas || !actual.hayMas || actual.error != null) return
        val filtros = actual.filtros.copy(pagina = actual.filtros.pagina + 1)
        _estado.update { it.copy(cargandoMas = true) }
        trabajo = viewModelScope.launch {
            when (val r = repo.productos(filtros)) {
                is Resultado.Exito -> _estado.update {
                    it.copy(
                        productos = it.productos + r.datos.productos,
                        filtros = filtros,
                        totalPaginas = r.datos.totalPaginas,
                        cargandoMas = false,
                    )
                }
                is Resultado.Error -> _estado.update { it.copy(cargandoMas = false) }
            }
        }
    }

    fun buscar(texto: String) {
        _estado.update { it.copy(filtros = it.filtros.copy(q = texto.trim().ifBlank { null })) }
        cargar()
    }

    fun elegirCategoria(slug: String?) {
        _estado.update { it.copy(filtros = it.filtros.copy(categoria = slug)) }
        cargar()
    }

    /** Lo que se eligió en la hoja de "Filtros". */
    fun aplicarFiltros(region: String?, comunidad: Long?, modo: String?, orden: String) {
        _estado.update {
            it.copy(filtros = it.filtros.copy(region = region, comunidad = comunidad, modo = modo, orden = orden))
        }
        cargar()
    }

    fun limpiarFiltros() {
        _estado.update { it.copy(filtros = FiltrosProductos()) }
        cargar()
    }
}
```

**`ui/catalogo/CatalogoScreen.kt`**: encabezado, buscador, categorías, filtros y cuadrícula de 2 columnas.

```kotlin
package com.mercadoartesanal.app.ui.catalogo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mercadoartesanal.app.data.modelos.Comunidad
import com.mercadoartesanal.app.data.modelos.FiltrosProductos
import com.mercadoartesanal.app.data.modelos.ModoVenta
import com.mercadoartesanal.app.data.modelos.REGIONES
import com.mercadoartesanal.app.ui.componentes.BotonComprar
import com.mercadoartesanal.app.ui.componentes.BotonSecundario
import com.mercadoartesanal.app.ui.componentes.EstadoCarga
import com.mercadoartesanal.app.ui.componentes.EstadoVacio
import com.mercadoartesanal.app.ui.componentes.MensajeError
import com.mercadoartesanal.app.ui.componentes.Pildora
import com.mercadoartesanal.app.ui.componentes.TarjetaProducto
import com.mercadoartesanal.app.ui.theme.Fondo
import com.mercadoartesanal.app.ui.theme.Primario
import com.mercadoartesanal.app.ui.theme.Suave
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogoScreen(vm: CatalogoViewModel, irAProducto: (slug: String) -> Unit) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    var texto by rememberSaveable { mutableStateOf(estado.filtros.q.orEmpty()) }
    var mostrarFiltros by rememberSaveable { mutableStateOf(false) }
    val grid = rememberLazyGridState()
    val foco = LocalFocusManager.current

    // Scroll infinito: cuando se ven los últimos 4 elementos, pide la siguiente página
    val cercaDelFinal by remember {
        derivedStateOf {
            val ultimo = grid.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            ultimo >= grid.layoutInfo.totalItemsCount - 4
        }
    }
    LaunchedEffect(cercaDelFinal, estado.productos.size) {
        if (cercaDelFinal) vm.cargarMas()
    }

    PullToRefreshBox(
        isRefreshing = estado.cargando && estado.productos.isNotEmpty(),
        onRefresh = vm::cargar,
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            state = grid,
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            filaCompleta {
                Encabezado(
                    texto = texto,
                    alCambiarTexto = { texto = it },
                    alBuscar = {
                        foco.clearFocus()
                        vm.buscar(texto)
                    },
                    alLimpiarTexto = {
                        texto = ""
                        vm.buscar("")
                    },
                )
            }

            filaCompleta {
                BarraCategorias(
                    estado = estado,
                    alElegir = vm::elegirCategoria,
                    alAbrirFiltros = { mostrarFiltros = true },
                )
            }

            when {
                estado.cargando && estado.productos.isEmpty() -> filaCompleta {
                    EstadoCarga("Cargando piezas del catálogo…")
                }

                estado.error != null -> filaCompleta {
                    MensajeError(estado.error!!, onReintentar = vm::cargar)
                }

                estado.productos.isEmpty() -> filaCompleta {
                    EstadoVacio(
                        titulo = "No encontramos piezas con estos filtros",
                        texto = "Prueba cambiando la región, la categoría o quitando la búsqueda.",
                        textoBoton = "Ver todas las piezas",
                        onBoton = {
                            texto = ""
                            vm.limpiarFiltros()
                        },
                    )
                }

                else -> {
                    filaCompleta {
                        val t = estado.total
                        Text(
                            "$t ${if (t == 1) "pieza artesanal encontrada" else "piezas artesanales encontradas"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextoSecundario,
                        )
                    }
                    items(estado.productos, key = { it.id }) { producto ->
                        TarjetaProducto(producto, onClick = { irAProducto(producto.slug) })
                    }
                    if (estado.cargandoMas) {
                        filaCompleta { EstadoCarga("Cargando más piezas…") }
                    }
                }
            }
        }
    }

    if (mostrarFiltros) {
        HojaFiltros(
            filtros = estado.filtros,
            comunidades = estado.comunidades,
            alCerrar = { mostrarFiltros = false },
            alAplicar = { region, comunidad, modo, orden ->
                mostrarFiltros = false
                vm.aplicarFiltros(region, comunidad, modo, orden)
            },
            alLimpiar = {
                mostrarFiltros = false
                texto = ""
                vm.limpiarFiltros()
            },
        )
    }
}

/** Un elemento que ocupa las 2 columnas de la cuadrícula */
private fun LazyGridScope.filaCompleta(contenido: @Composable () -> Unit) {
    item(span = { GridItemSpan(maxLineSpan) }) { contenido() }
}

@Composable
private fun Encabezado(
    texto: String,
    alCambiarTexto: (String) -> Unit,
    alBuscar: () -> Unit,
    alLimpiarTexto: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Mercado Artesanal", style = MaterialTheme.typography.titleLarge, color = Texto)

        OutlinedTextField(
            value = texto,
            onValueChange = alCambiarTexto,
            placeholder = { Text("Buscar barro negro, textiles, alebrijes…") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (texto.isNotEmpty()) {
                    IconButton(onClick = alLimpiarTexto) {
                        Icon(Icons.Filled.Close, contentDescription = "Borrar búsqueda")
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { alBuscar() }),
            shape = CircleShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Suave,
                unfocusedContainerColor = Suave,
                unfocusedBorderColor = Suave,
                focusedBorderColor = Texto,
                cursorColor = Texto,
                unfocusedPlaceholderColor = TextoSecundario,
                focusedPlaceholderColor = TextoSecundario,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        // "Hero" de la web
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 8.dp),
        ) {
            Text("TIERRA VIVA, ARTE INMORTAL", style = MaterialTheme.typography.labelMedium, color = Primario)
            Text("Oaxaca y sus Maestros Artesanos", style = MaterialTheme.typography.headlineLarge, color = Texto)
            Text(
                "Cada pieza cuenta la historia de una comunidad. Compra directa a talleres " +
                    "familiares con precio justo y origen certificado.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextoSecundario,
            )
        }
    }
}

@Composable
private fun BarraCategorias(estado: EstadoCatalogo, alElegir: (String?) -> Unit, alAbrirFiltros: () -> Unit) {
    val f = estado.filtros
    val filtrosExtra = listOfNotNull(f.region, f.comunidad, f.modo).size + if (f.orden != "recientes") 1 else 0

    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Pildora(
                texto = if (filtrosExtra > 0) "Filtros ($filtrosExtra)" else "Filtros",
                seleccionada = filtrosExtra > 0,
                onClick = alAbrirFiltros,
            )
        }
        item { Pildora("Todas", f.categoria == null, onClick = { alElegir(null) }) }
        items(estado.categorias, key = { it.slug }) { categoria ->
            Pildora(categoria.nombre, f.categoria == categoria.slug, onClick = { alElegir(categoria.slug) })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun HojaFiltros(
    filtros: FiltrosProductos,
    comunidades: List<Comunidad>,
    alCerrar: () -> Unit,
    alAplicar: (region: String?, comunidad: Long?, modo: String?, orden: String) -> Unit,
    alLimpiar: () -> Unit,
) {
    // Copias locales: solo se aplican al tocar "Ver resultados"
    var region by remember { mutableStateOf(filtros.region) }
    var comunidad by remember { mutableStateOf(filtros.comunidad) }
    var modo by remember { mutableStateOf(filtros.modo) }
    var orden by remember { mutableStateOf(filtros.orden) }

    val comunidadesVisibles = if (region == null) comunidades else comunidades.filter { it.region == region }

    ModalBottomSheet(
        onDismissRequest = alCerrar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Fondo,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Tune, contentDescription = null, tint = Texto)
                Text("Filtros", style = MaterialTheme.typography.headlineSmall, color = Texto)
            }

            GrupoOpciones("Región") {
                Pildora("Todas", region == null, onClick = { region = null; comunidad = null })
                REGIONES.forEach { r ->
                    Pildora(r, region == r, onClick = { region = r; comunidad = null })
                }
            }

            if (comunidadesVisibles.isNotEmpty()) {
                GrupoOpciones("Comunidad") {
                    Pildora("Todas", comunidad == null, onClick = { comunidad = null })
                    comunidadesVisibles.forEach { c ->
                        Pildora(c.nombre, comunidad == c.id, onClick = { comunidad = c.id })
                    }
                }
            }

            GrupoOpciones("Tipo de venta") {
                Pildora("Todos", modo == null, onClick = { modo = null })
                Pildora("Precio fijo (compra en línea)", modo == ModoVenta.FIJO, onClick = { modo = ModoVenta.FIJO })
                Pildora("Precio a tratar (WhatsApp)", modo == ModoVenta.TRATAR, onClick = { modo = ModoVenta.TRATAR })
            }

            GrupoOpciones("Ordenar por") {
                Pildora("Más recientes", orden == "recientes", onClick = { orden = "recientes" })
                Pildora("Menor precio", orden == "precio_asc", onClick = { orden = "precio_asc" })
                Pildora("Mayor precio", orden == "precio_desc", onClick = { orden = "precio_desc" })
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BotonSecundario("Limpiar", alLimpiar, modifier = Modifier.weight(1f))
                BotonComprar(
                    "Ver resultados",
                    onClick = { alAplicar(region, comunidad, modo, orden) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GrupoOpciones(titulo: String, opciones: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(titulo, style = MaterialTheme.typography.titleSmall, color = Texto)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) { opciones() }
    }
}
```

Ctrl + F9.

```powershell
git add .
```

```powershell
git commit -m "feat: catalogo"
```

---

## PASO 9 – Detalle de producto y primera prueba

Crea el paquete **`ui.producto`** con 2 archivos:

**`ui/producto/DetalleProductoViewModel.kt`**

```kotlin
package com.mercadoartesanal.app.ui.producto

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mercadoartesanal.app.data.carrito.Carrito
import com.mercadoartesanal.app.data.modelos.ProductoDetalle
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.repository.CatalogoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoDetalle(
    val producto: ProductoDetalle? = null,
    val cargando: Boolean = true,
    val error: String? = null,
    val cantidad: Int = 1,
    val enviandoConsulta: Boolean = false,
) {
    /** Máximo que se puede elegir (si no hay stock registrado, 99) */
    val maximo: Int get() = producto?.stock ?: 99
}

/** Lógica del detalle (ProductoView.vue): cantidad, agregar al carrito y contacto por WhatsApp. */
class DetalleProductoViewModel(
    private val slug: String,
    private val repo: CatalogoRepository,
    private val carrito: Carrito,
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoDetalle())
    val estado: StateFlow<EstadoDetalle> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val r = repo.producto(slug)) {
                is Resultado.Exito -> _estado.update { it.copy(producto = r.datos, cargando = false, cantidad = 1) }
                is Resultado.Error -> _estado.update { it.copy(error = r.textoCompleto, cargando = false) }
            }
        }
    }

    fun cambiarCantidad(cambio: Int) {
        _estado.update { it.copy(cantidad = (it.cantidad + cambio).coerceIn(1, it.maximo.coerceAtLeast(1))) }
    }

    /** Regresa null si se agregó, o el mensaje de error del carrito. */
    fun agregarAlCarrito(): String? {
        val actual = _estado.value
        val producto = actual.producto ?: return "El producto no ha cargado."
        return carrito.agregar(producto, actual.cantidad)
    }

    /**
     * Registra la consulta en la API (canal "app") y abre WhatsApp.
     * Si la API falla, abre WhatsApp directo con el número del taller (igual que la web).
     */
    fun consultarWhatsApp(origen: String, abrir: (url: String) -> Unit) {
        val producto = _estado.value.producto ?: return
        if (_estado.value.enviandoConsulta) return
        _estado.update { it.copy(enviandoConsulta = true) }
        viewModelScope.launch {
            val url = when (val r = repo.registrarConsulta(producto.id, origen)) {
                is Resultado.Exito -> r.datos.whatsappUrl
                is Resultado.Error -> producto.productor.whatsapp?.let { "https://wa.me/$it" }
            }
            _estado.update { it.copy(enviandoConsulta = false) }
            url?.let(abrir)
        }
    }
}
```

**`ui/producto/DetalleProductoScreen.kt`**: galería, precio, cantidad, botón rojo o verde, ficha técnica y taller.

```kotlin
package com.mercadoartesanal.app.ui.producto

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.mercadoartesanal.app.data.modelos.ModoVenta
import com.mercadoartesanal.app.data.modelos.OrigenConsulta
import com.mercadoartesanal.app.data.modelos.ProductoDetalle
import com.mercadoartesanal.app.ui.componentes.BarraSuperior
import com.mercadoartesanal.app.ui.componentes.BotonComprar
import com.mercadoartesanal.app.ui.componentes.BotonWhatsApp
import com.mercadoartesanal.app.ui.componentes.EstadoCarga
import com.mercadoartesanal.app.ui.componentes.EtiquetaVenta
import com.mercadoartesanal.app.ui.componentes.FilaDato
import com.mercadoartesanal.app.ui.componentes.FotoRemota
import com.mercadoartesanal.app.ui.componentes.Inicial
import com.mercadoartesanal.app.ui.componentes.MensajeError
import com.mercadoartesanal.app.ui.componentes.Tarjeta
import com.mercadoartesanal.app.ui.theme.Linea
import com.mercadoartesanal.app.ui.theme.Primario
import com.mercadoartesanal.app.ui.theme.Superficie
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import com.mercadoartesanal.app.ui.theme.WhatsApp
import com.mercadoartesanal.app.util.abrirEnlace
import com.mercadoartesanal.app.util.formatearPrecio
import kotlinx.coroutines.launch

@Composable
fun DetalleProductoScreen(
    vm: DetalleProductoViewModel,
    onVolver: () -> Unit,
    irATaller: (id: Long) -> Unit,
    irACarrito: () -> Unit,
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val avisos = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Scaffold(
        topBar = { BarraSuperior(titulo = "", onVolver = onVolver) },
        snackbarHost = { SnackbarHost(avisos) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { relleno ->
        val producto = estado.producto
        Box(Modifier.padding(relleno)) {
            when {
                estado.cargando -> EstadoCarga("Cargando información de la pieza…")
                estado.error != null -> MensajeError(estado.error!!, Modifier.padding(16.dp), onReintentar = vm::cargar)
                producto != null -> ContenidoDetalle(
                    producto = producto,
                    estado = estado,
                    alCambiarCantidad = vm::cambiarCantidad,
                    alAgregar = {
                        val error = vm.agregarAlCarrito()
                        scope.launch {
                            if (error != null) {
                                avisos.showSnackbar(error)
                            } else {
                                val r = avisos.showSnackbar(
                                    message = "Se agregaron ${estado.cantidad} pieza(s) a tu carrito.",
                                    actionLabel = "Ver carrito",
                                )
                                if (r == SnackbarResult.ActionPerformed) irACarrito()
                            }
                        }
                    },
                    alConsultar = { origen -> vm.consultarWhatsApp(origen) { url -> abrirEnlace(context, url) } },
                    irATaller = { irATaller(producto.productor.id) },
                )
            }
        }
    }
}

@Composable
private fun ContenidoDetalle(
    producto: ProductoDetalle,
    estado: EstadoDetalle,
    alCambiarCantidad: (Int) -> Unit,
    alAgregar: () -> Unit,
    alConsultar: (origen: String) -> Unit,
    irATaller: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Galeria(producto)

        // Taller · comunidad
        Text(
            text = "${producto.productor.nombreTaller} · ${producto.comunidad.nombre}, ${producto.comunidad.region}",
            style = MaterialTheme.typography.bodyMedium,
            color = TextoSecundario,
            modifier = Modifier.clickable(onClick = irATaller),
        )
        Text(producto.nombre, style = MaterialTheme.typography.headlineLarge, color = Texto)

        // Precio y stock
        Column {
            Text(
                text = (if (producto.modoVenta == ModoVenta.TRATAR) "Desde " else "") + formatearPrecio(producto.precio),
                style = MaterialTheme.typography.headlineMedium,
                color = Texto,
            )
            if (producto.modoVenta == ModoVenta.FIJO) {
                val stock = producto.stock ?: 0
                Text(
                    text = if (stock > 0) "$stock disponible(s) en taller" else "Agotado temporalmente",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (stock > 0) TextoSecundario else Primario,
                )
            }
        }

        // Acciones: un solo botón principal (rojo para comprar o verde para WhatsApp)
        if (producto.modoVenta == ModoVenta.FIJO) {
            SelectorCantidad(estado.cantidad, estado.maximo, alCambiarCantidad)
            BotonComprar(
                texto = "Agregar al carrito",
                onClick = alAgregar,
                enabled = (producto.stock ?: 0) > 0,
                grande = true,
            )
            TextButton(onClick = { alConsultar(OrigenConsulta.LINK_DUDAS) }, enabled = !estado.enviandoConsulta) {
                Text(
                    "¿Dudas? Pregúntale a ${producto.productor.artesano ?: "el taller"} por WhatsApp",
                    style = MaterialTheme.typography.labelMedium,
                    color = WhatsApp,
                )
            }
        } else {
            BotonWhatsApp(
                texto = "Consultar por WhatsApp",
                onClick = { alConsultar(OrigenConsulta.BOTON_TRATAR) },
                cargando = estado.enviandoConsulta,
                grande = true,
            )
            Text(
                "Esta pieza se elabora por encargo o a la medida. Contacta directamente al taller " +
                    "para acordar acabados, tiempo y precio.",
                style = MaterialTheme.typography.bodySmall,
                color = TextoSecundario,
            )
        }

        HorizontalDivider(color = Linea)

        producto.descripcion?.takeIf { it.isNotBlank() }?.let {
            Text("Sobre esta pieza", style = MaterialTheme.typography.titleLarge, color = Texto)
            Text(it, style = MaterialTheme.typography.bodyLarge, color = Texto)
        }

        FichaTecnica(producto)
        TarjetaTaller(producto, irATaller)
    }
}

@Composable
private fun Galeria(producto: ProductoDetalle) {
    val imagenes = producto.imagenes.orEmpty()
    val paginas = rememberPagerState { imagenes.size.coerceAtLeast(1) }
    val scope = rememberCoroutineScope()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box {
            HorizontalPager(
                state = paginas,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(18.dp)),
            ) { pagina ->
                FotoRemota(
                    url = imagenes.getOrNull(pagina)?.url,
                    descripcion = producto.nombre,
                    textoSinFoto = "Foto no disponible",
                    modifier = Modifier.fillMaxSize(),
                )
            }
            EtiquetaVenta(producto.modoVenta, Modifier.padding(12.dp))
        }

        // Miniaturas si hay más de una foto
        if (imagenes.size > 1) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(imagenes) { indice, imagen ->
                    AsyncImage(
                        model = imagen.url,
                        contentDescription = "Foto ${indice + 1}",
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = 2.dp,
                                color = if (paginas.currentPage == indice) Texto else Linea,
                                shape = RoundedCornerShape(12.dp),
                            )
                            .clickable { scope.launch { paginas.animateScrollToPage(indice) } },
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectorCantidad(cantidad: Int, maximo: Int, alCambiar: (Int) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(CircleShape)
            .background(Superficie)
            .border(1.dp, Linea, CircleShape),
    ) {
        IconButton(onClick = { alCambiar(-1) }, enabled = cantidad > 1) {
            Icon(Icons.Filled.Remove, contentDescription = "Disminuir cantidad")
        }
        Text(
            "$cantidad",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
        IconButton(onClick = { alCambiar(1) }, enabled = cantidad < maximo) {
            Icon(Icons.Filled.Add, contentDescription = "Aumentar cantidad")
        }
    }
}

@Composable
private fun FichaTecnica(producto: ProductoDetalle) {
    val medidas = producto.medidasCm
    val hayMedidas = medidas != null && (medidas.alto != null || medidas.ancho != null || medidas.largo != null)
    fun cm(valor: Double?) = valor?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: "—"

    Text("Ficha técnica", style = MaterialTheme.typography.titleLarge, color = Texto)
    Column {
        FilaDato("Rama artesanal", producto.categoria.nombre)
        producto.material?.let { FilaDato("Materiales", it) }
        producto.tecnica?.let { FilaDato("Técnica", it) }
        if (hayMedidas) FilaDato("Dimensiones", "${cm(medidas?.alto)} × ${cm(medidas?.ancho)} × ${cm(medidas?.largo)} cm")
        producto.pesoG?.let { FilaDato("Peso estimado", "$it g") }
    }
}

@Composable
private fun TarjetaTaller(producto: ProductoDetalle, irATaller: () -> Unit) {
    val taller = producto.productor
    Tarjeta {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            if (taller.fotoUrl != null) {
                FotoRemota(taller.fotoUrl, taller.artesano, Modifier.size(56.dp), esquinas = 28.dp, textoSinFoto = "")
            } else {
                Inicial(taller.artesano ?: taller.nombreTaller, tamano = 56.dp)
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                Text(taller.nombreTaller, style = MaterialTheme.typography.titleMedium, color = Texto)
                taller.artesano?.let {
                    Text("Maestro(a): $it", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                }
                taller.biografia?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = Texto, maxLines = 4)
                }
                Text(
                    "Conoce la historia del taller →",
                    style = MaterialTheme.typography.labelMedium,
                    color = Texto,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clickable(onClick = irATaller),
                )
            }
        }
    }
}
```

Crea el paquete **`ui.navegacion`** con:

**`ui/navegacion/NavegacionApp.kt`** – **versión 1** (solo Catálogo y Cuenta; en el Paso 13 la reemplazas completa)

```kotlin
package com.mercadoartesanal.app.ui.navegacion

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mercadoartesanal.app.ui.appMercado
import com.mercadoartesanal.app.ui.auth.AuthViewModel
import com.mercadoartesanal.app.ui.auth.LoginScreen
import com.mercadoartesanal.app.ui.auth.RegistroScreen
import com.mercadoartesanal.app.ui.catalogo.CatalogoScreen
import com.mercadoartesanal.app.ui.catalogo.CatalogoViewModel
import com.mercadoartesanal.app.ui.cuenta.CuentaScreen
import com.mercadoartesanal.app.ui.producto.DetalleProductoScreen
import com.mercadoartesanal.app.ui.producto.DetalleProductoViewModel
import com.mercadoartesanal.app.ui.theme.Fondo
import com.mercadoartesanal.app.ui.theme.Suave
import com.mercadoartesanal.app.ui.theme.Superficie
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import kotlinx.coroutines.launch

/** Nombres de las pantallas (como las rutas de la web) */
object Rutas {
    const val CATALOGO = "catalogo"
    const val CUENTA = "cuenta"
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val PRODUCTO = "producto/{slug}"

    fun producto(slug: String) = "producto/$slug"
}

private data class Pestana(val ruta: String, val texto: String, val icono: ImageVector)

// VERSIÓN 1: solo catálogo, detalle y cuenta. En el último paso se reemplaza completa.
private val pestanas = listOf(
    Pestana(Rutas.CATALOGO, "Catálogo", Icons.Outlined.Storefront),
    Pestana(Rutas.CUENTA, "Cuenta", Icons.Outlined.Person),
)

@Composable
fun NavegacionApp() {
    val app = appMercado()
    val nav = rememberNavController()
    val sesion by app.sesion.estado.collectAsStateWithLifecycle()
    val entrada by nav.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = Fondo,
        bottomBar = {
            // La barra de abajo solo se ve en las pantallas principales
            if (pestanas.any { it.ruta == rutaActual }) {
                NavigationBar(containerColor = Superficie) {
                    pestanas.forEach { pestana ->
                        NavigationBarItem(
                            selected = rutaActual == pestana.ruta,
                            onClick = { irAPestana(nav, pestana.ruta) },
                            icon = { Icon(pestana.icono, contentDescription = null) },
                            label = { Text(pestana.texto) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Texto,
                                selectedTextColor = Texto,
                                indicatorColor = Suave,
                                unselectedIconColor = TextoSecundario,
                                unselectedTextColor = TextoSecundario,
                            ),
                        )
                    }
                }
            }
        },
    ) { relleno ->
        NavHost(
            navController = nav,
            startDestination = Rutas.CATALOGO,
            modifier = Modifier.padding(relleno),
        ) {
            composable(Rutas.CATALOGO) {
                CatalogoScreen(
                    vm = viewModel { CatalogoViewModel(app.catalogoRepository) },
                    irAProducto = { slug -> nav.navigate(Rutas.producto(slug)) },
                )
            }

            composable(
                Rutas.PRODUCTO,
                arguments = listOf(navArgument("slug") { type = NavType.StringType }),
            ) { e ->
                val slug = e.arguments?.getString("slug").orEmpty()
                DetalleProductoScreen(
                    vm = viewModel { DetalleProductoViewModel(slug, app.catalogoRepository, app.carrito) },
                    onVolver = { nav.popBackStack() },
                    irATaller = { },   // se conecta en el último paso
                    irACarrito = { },  // se conecta en el último paso
                )
            }

            composable(Rutas.CUENTA) {
                CuentaScreen(
                    estado = sesion,
                    irALogin = { nav.navigate(Rutas.LOGIN) },
                    irARegistro = { nav.navigate(Rutas.REGISTRO) },
                    irACompras = { },  // se conecta en el último paso
                    cerrarSesion = { scope.launch { app.authRepository.cerrarSesion() } },
                )
            }

            composable(Rutas.LOGIN) {
                LoginScreen(
                    vm = viewModel { AuthViewModel(app.authRepository) },
                    alEntrar = { nav.popBackStack() },
                    irARegistro = { nav.navigate(Rutas.REGISTRO) { popUpTo(Rutas.LOGIN) { inclusive = true } } },
                    onVolver = { nav.popBackStack() },
                )
            }

            composable(Rutas.REGISTRO) {
                RegistroScreen(
                    vm = viewModel { AuthViewModel(app.authRepository) },
                    alEntrar = { nav.popBackStack() },
                    irALogin = { nav.navigate(Rutas.LOGIN) { popUpTo(Rutas.REGISTRO) { inclusive = true } } },
                    onVolver = { nav.popBackStack() },
                )
            }
        }
    }
}

/** Cambia de pestaña sin apilar pantallas repetidas (y recuerda dónde ibas en cada una). */
private fun irAPestana(nav: NavHostController, ruta: String) {
    nav.navigate(ruta) {
        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
```

### Reemplaza todo `MainActivity.kt`

```kotlin
package com.mercadoartesanal.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mercadoartesanal.app.ui.navegacion.NavegacionApp
import com.mercadoartesanal.app.ui.theme.MercadoArtesanalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Íconos oscuros en la barra de estado (nuestro fondo es crema, aunque el teléfono esté en modo oscuro)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            MercadoArtesanalTheme {
                NavegacionApp()
            }
        }
    }
}
```

### ✅ Primera prueba (▶ Run en tu Samsung)

Necesitas internet en el teléfono. Revisa:

1. El catálogo muestra el encabezado "Oaxaca y sus Maestros Artesanos", el buscador, las categorías y los 10 productos.
2. Busca `barro` y presiona la lupa del teclado.
3. **Filtros** → por ejemplo "Precio fijo" → **Ver resultados**.
4. Abre un producto **de precio fijo** (botón rojo "Agregar al carrito") y uno **a tratar** (botón verde de WhatsApp, que abre WhatsApp).
5. Pestaña **Cuenta** → **Crear cuenta** o **Iniciar sesión**. Al entrar ves tu nombre y tu correo. Prueba también **Cerrar sesión**.

```powershell
git add .
```

```powershell
git commit -m "feat: detalle de producto y navegacion"
```

---

## PASO 10 – Perfil del taller

Crea el paquete **`ui.taller`** con 2 archivos:

**`ui/taller/TallerViewModel.kt`**

```kotlin
package com.mercadoartesanal.app.ui.taller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mercadoartesanal.app.data.modelos.FiltrosProductos
import com.mercadoartesanal.app.data.modelos.ProductoTarjeta
import com.mercadoartesanal.app.data.modelos.Taller
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.repository.CatalogoRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EstadoTaller(
    val taller: Taller? = null,
    val productos: List<ProductoTarjeta> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null,
)

/** Perfil público de un taller y sus piezas (TallerView.vue). */
class TallerViewModel(private val id: Long, private val repo: CatalogoRepository) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoTaller())
    val estado: StateFlow<EstadoTaller> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _estado.value = EstadoTaller(cargando = true)
        viewModelScope.launch {
            // Las dos peticiones al mismo tiempo
            val taller = async { repo.taller(id) }
            val productos = async { repo.productos(FiltrosProductos(productor = id, limite = 50)) }

            _estado.value = when (val t = taller.await()) {
                is Resultado.Error -> EstadoTaller(cargando = false, error = t.textoCompleto)
                is Resultado.Exito -> EstadoTaller(
                    taller = t.datos,
                    productos = (productos.await() as? Resultado.Exito)?.datos?.productos.orEmpty(),
                    cargando = false,
                )
            }
        }
    }
}
```

**`ui/taller/TallerScreen.kt`**

```kotlin
package com.mercadoartesanal.app.ui.taller

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mercadoartesanal.app.data.modelos.Taller
import com.mercadoartesanal.app.ui.componentes.BarraSuperior
import com.mercadoartesanal.app.ui.componentes.BotonWhatsApp
import com.mercadoartesanal.app.ui.componentes.EstadoCarga
import com.mercadoartesanal.app.ui.componentes.EstadoVacio
import com.mercadoartesanal.app.ui.componentes.FotoRemota
import com.mercadoartesanal.app.ui.componentes.Inicial
import com.mercadoartesanal.app.ui.componentes.MensajeError
import com.mercadoartesanal.app.ui.componentes.TarjetaProducto
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import com.mercadoartesanal.app.util.abrirEnlace

@Composable
fun TallerScreen(vm: TallerViewModel, onVolver: () -> Unit, irAProducto: (slug: String) -> Unit) {
    val estado by vm.estado.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        BarraSuperior(titulo = "Taller", onVolver = onVolver)

        val taller = estado.taller
        when {
            estado.cargando -> EstadoCarga("Cargando taller…")
            estado.error != null -> MensajeError(estado.error!!, onReintentar = vm::cargar)
            taller != null -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) { PerfilTaller(taller) }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text("Piezas del taller", style = MaterialTheme.typography.titleLarge, color = Texto)
                }

                if (estado.productos.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EstadoVacio("Sin piezas por ahora", "Este taller todavía no publica piezas.")
                    }
                }
                items(estado.productos, key = { it.id }) { producto ->
                    TarjetaProducto(producto, onClick = { irAProducto(producto.slug) })
                }
            }
        }
    }
}

@Composable
private fun PerfilTaller(taller: Taller) {
    val context = LocalContext.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (taller.fotoUrl != null) {
            FotoRemota(taller.fotoUrl, taller.artesano, Modifier.size(96.dp), esquinas = 48.dp, textoSinFoto = "")
        } else {
            Inicial(taller.artesano ?: taller.nombreTaller, tamano = 96.dp)
        }
        Text(taller.nombreTaller, style = MaterialTheme.typography.headlineMedium, color = Texto)
        taller.artesano?.let {
            Text("Maestro(a): $it", style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
        }
        Text(
            listOfNotNull(taller.comunidad.nombre, taller.comunidad.municipio, taller.comunidad.region)
                .distinct().joinToString(", "),
            style = MaterialTheme.typography.bodySmall,
            color = TextoSecundario,
        )
        taller.biografia?.let {
            Text(it, style = MaterialTheme.typography.bodyLarge, color = Texto)
        }
        taller.whatsapp?.let { numero ->
            BotonWhatsApp(
                texto = "Escribir por WhatsApp",
                onClick = { abrirEnlace(context, "https://wa.me/$numero") },
            )
        }
    }
}
```

Ctrl + F9.

```powershell
git add .
```

```powershell
git commit -m "feat: perfil del taller"
```

---

## PASO 11 – Carrito

Crea el paquete **`ui.carrito`** con:

**`ui/carrito/CarritoScreen.kt`**

```kotlin
package com.mercadoartesanal.app.ui.carrito

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mercadoartesanal.app.data.carrito.Carrito
import com.mercadoartesanal.app.data.carrito.ItemCarrito
import com.mercadoartesanal.app.ui.componentes.BotonComprar
import com.mercadoartesanal.app.ui.componentes.EstadoVacio
import com.mercadoartesanal.app.ui.componentes.FilaDato
import com.mercadoartesanal.app.ui.componentes.FotoRemota
import com.mercadoartesanal.app.ui.componentes.Tarjeta
import com.mercadoartesanal.app.ui.theme.Linea
import com.mercadoartesanal.app.ui.theme.Superficie
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import com.mercadoartesanal.app.util.formatearPrecio

/** Pestaña "Carrito" (CarritoView.vue). Lee el carrito directo: no necesita ViewModel. */
@Composable
fun CarritoScreen(
    carrito: Carrito,
    irAProducto: (slug: String) -> Unit,
    irACatalogo: () -> Unit,
    continuar: () -> Unit,
) {
    val items by carrito.items.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val mostrarError: (String?) -> Unit = { error ->
        if (error != null) Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item { Text("Tu carrito", style = MaterialTheme.typography.headlineLarge, color = Texto) }

        if (items.isEmpty()) {
            item {
                EstadoVacio(
                    titulo = "Tu carrito está vacío",
                    texto = "Agrega piezas de precio fijo desde el catálogo.",
                    textoBoton = "Ver piezas",
                    onBoton = irACatalogo,
                )
            }
            return@LazyColumn
        }

        item {
            Text(
                "Taller: ${items.first().nombreTaller} · Cada compra es con un solo taller.",
                style = MaterialTheme.typography.bodySmall,
                color = TextoSecundario,
            )
        }

        items(items, key = { it.productoId }) { item ->
            FilaCarrito(
                item = item,
                alAbrir = { irAProducto(item.slug) },
                alCambiar = { nueva -> mostrarError(carrito.cambiarCantidad(item.productoId, nueva)) },
                alQuitar = { carrito.quitar(item.productoId) },
            )
        }

        item {
            Tarjeta {
                FilaDato("Subtotal", formatearPrecio(items.sumOf { it.subtotal }), destacado = true)
                Text(
                    "El envío se calcula en el siguiente paso.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                BotonComprar("Continuar al pago", continuar, grande = true)
                TextButton(onClick = { carrito.vaciar() }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Vaciar carrito", color = TextoSecundario)
                }
            }
        }
    }
}

@Composable
private fun FilaCarrito(
    item: ItemCarrito,
    alAbrir: () -> Unit,
    alCambiar: (Int) -> Unit,
    alQuitar: () -> Unit,
) {
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            FotoRemota(
                url = item.imagen,
                descripcion = item.nombre,
                esquinas = 14.dp,
                modifier = Modifier
                    .size(84.dp)
                    .clickable(onClick = alAbrir),
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(item.nombre, style = MaterialTheme.typography.titleSmall, color = Texto, maxLines = 2)
                Text(formatearPrecio(item.precio), style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Superficie)
                            .border(1.dp, Linea, CircleShape),
                    ) {
                        IconButton(onClick = { alCambiar(item.cantidad - 1) }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Filled.Remove, contentDescription = "Quitar uno", modifier = Modifier.size(18.dp))
                        }
                        Text("${item.cantidad}", style = MaterialTheme.typography.labelLarge)
                        IconButton(
                            onClick = { alCambiar(item.cantidad + 1) },
                            enabled = item.stock == null || item.cantidad < item.stock,
                            modifier = Modifier.size(36.dp),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Agregar uno", modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(onClick = alQuitar) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Quitar del carrito", tint = TextoSecundario)
                    }
                }
            }
            Text(formatearPrecio(item.subtotal), style = MaterialTheme.typography.titleSmall, color = Texto)
        }
        HorizontalDivider(color = Linea, modifier = Modifier.padding(top = 14.dp))
    }
}
```

Ctrl + F9.

```powershell
git add .
```

```powershell
git commit -m "feat: carrito"
```

---

## PASO 12 – Checkout y pago con Mercado Pago

Crea el paquete **`ui.checkout`** con 2 archivos:

**`ui/checkout/CheckoutViewModel.kt`**: entrega, dirección, cotización, crear pedido y crear pago.

```kotlin
package com.mercadoartesanal.app.ui.checkout

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mercadoartesanal.app.data.carrito.Carrito
import com.mercadoartesanal.app.data.carrito.ItemCarrito
import com.mercadoartesanal.app.data.modelos.DireccionEnvio
import com.mercadoartesanal.app.data.modelos.ItemPedido
import com.mercadoartesanal.app.data.modelos.OpcionEntrega
import com.mercadoartesanal.app.data.modelos.OpcionPaqueteria
import com.mercadoartesanal.app.data.modelos.PedidoPeticion
import com.mercadoartesanal.app.data.modelos.TipoEntrega
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.repository.PedidoRepository
import kotlinx.coroutines.launch

/**
 * Checkout (CheckoutView.vue): elegir entrega → dirección → (cotizar paquetería) → crear pedido → pagar.
 * El pago se hace en Mercado Pago, en el navegador.
 */
class CheckoutViewModel(
    private val repo: PedidoRepository,
    private val carrito: Carrito,
) : ViewModel() {

    /** Copia del carrito al abrir el checkout (el carrito se vacía al crear el pedido). */
    val items: List<ItemCarrito> = carrito.items.value
    private val tallerId: Long? = items.firstOrNull()?.productorId

    // ---- Carga de opciones de entrega ----
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var opciones by mutableStateOf<List<OpcionEntrega>>(emptyList())
        private set
    var seleccionada by mutableStateOf<OpcionEntrega?>(null)
        private set

    // ---- Dirección ----
    var destinatario by mutableStateOf("")
    var telefono by mutableStateOf("")
    var calle by mutableStateOf("")
    var colonia by mutableStateOf("")
    var ciudad by mutableStateOf("")
    var entidad by mutableStateOf("")
    var cp by mutableStateOf("")
    var nota by mutableStateOf("")

    // ---- Paquetería ----
    var cotizando by mutableStateOf(false)
        private set
    var errorCotizacion by mutableStateOf<String?>(null)
        private set
    var cotizaciones by mutableStateOf<List<OpcionPaqueteria>>(emptyList())
        private set
    var paqueteria by mutableStateOf<OpcionPaqueteria?>(null)

    // ---- Pedido ----
    var enviando by mutableStateOf(false)
        private set
    var errorPedido by mutableStateOf<String?>(null)
        private set

    val necesitaDireccion: Boolean get() = seleccionada != null && seleccionada?.tipo != TipoEntrega.RECOGER
    val esPaqueteria: Boolean get() = seleccionada?.tipo == TipoEntrega.PAQUETERIA

    val costoEnvio: Double
        get() = when (seleccionada?.tipo) {
            TipoEntrega.COSTO_FIJO -> seleccionada?.costoFijo ?: 0.0
            TipoEntrega.PAQUETERIA -> paqueteria?.costo ?: 0.0
            else -> 0.0
        }

    val subtotal: Double = items.sumOf { it.subtotal }
    val total: Double get() = subtotal + costoEnvio

    val puedePagar: Boolean
        get() {
            if (seleccionada == null || enviando) return false
            if (necesitaDireccion && listOf(destinatario, telefono, calle, colonia, ciudad, entidad, cp).any { it.isBlank() }) {
                return false
            }
            return !esPaqueteria || paqueteria != null
        }

    init {
        cargar()
    }

    fun cargar() {
        val tallerId = tallerId ?: run {
            cargando = false
            return
        }
        cargando = true
        error = null
        viewModelScope.launch {
            when (val r = repo.opcionesEntrega(tallerId)) {
                is Resultado.Exito -> {
                    opciones = r.datos.filter { it.activo }
                    if (opciones.size == 1) elegir(opciones.first())
                }
                is Resultado.Error -> error = r.textoCompleto
            }
            cargando = false
        }
    }

    fun elegir(opcion: OpcionEntrega) {
        seleccionada = opcion
        cotizaciones = emptyList()
        paqueteria = null
        errorCotizacion = null
    }

    fun cotizar() {
        val tallerId = tallerId ?: return
        if (!CP_VALIDO.matches(cp)) {
            errorCotizacion = "El código postal debe tener 5 dígitos."
            return
        }
        cotizando = true
        errorCotizacion = null
        cotizaciones = emptyList()
        paqueteria = null
        viewModelScope.launch {
            when (val r = repo.cotizarEnvio(tallerId, cp, paraApi())) {
                is Resultado.Exito -> {
                    cotizaciones = r.datos.opciones
                    if (cotizaciones.size == 1) paqueteria = cotizaciones.first()
                    if (cotizaciones.isEmpty()) errorCotizacion = "No hay paqueterías disponibles para ese código postal."
                }
                is Resultado.Error -> errorCotizacion = r.textoCompleto
            }
            cotizando = false
        }
    }

    /**
     * Crea el pedido y luego el pago.
     * alListo(pedidoId, urlDePago): urlDePago es null si el pedido se creó pero el pago falló
     * (se puede volver a intentar desde el detalle del pedido).
     */
    fun confirmar(alListo: (pedidoId: Long, urlPago: String?) -> Unit) {
        val opcion = seleccionada ?: return
        val tallerId = tallerId ?: return
        if (!puedePagar) return

        if (necesitaDireccion) {
            val errores = buildList {
                if (!TELEFONO_VALIDO.matches(telefono.trim())) add("El teléfono debe tener solo dígitos (10 a 15).")
                if (!CP_VALIDO.matches(cp.trim())) add("El código postal debe tener 5 dígitos.")
            }
            if (errores.isNotEmpty()) {
                errorPedido = errores.joinToString("\n")
                return
            }
        }

        val direccion = if (!necesitaDireccion) null else DireccionEnvio(
            destinatario = destinatario.trim(),
            telefono = telefono.trim(),
            calle = calle.trim(),
            colonia = colonia.trim(),
            ciudad = ciudad.trim(),
            entidadFederativa = entidad.trim(),
            cp = cp.trim(),
            paqueteria = if (esPaqueteria) paqueteria?.paqueteria else null,
            servicio = if (esPaqueteria) paqueteria?.servicio else null,
        )

        val peticion = PedidoPeticion(
            productorId = tallerId,
            productos = paraApi(),
            opcionEntregaId = opcion.id,
            envio = direccion,
            nota = nota.trim().ifBlank { null },
        )

        enviando = true
        errorPedido = null
        viewModelScope.launch {
            when (val pedido = repo.crearPedido(peticion)) {
                is Resultado.Error -> {
                    errorPedido = pedido.textoCompleto
                    enviando = false
                }
                is Resultado.Exito -> {
                    // El pedido ya existe: el carrito se vacía aunque el pago falle
                    carrito.vaciar()
                    val pago = repo.crearPago(pedido.datos.id)
                    enviando = false
                    alListo(pedido.datos.id, (pago as? Resultado.Exito)?.datos?.checkoutUrl)
                }
            }
        }
    }

    private fun paraApi() = items.map { ItemPedido(it.productoId, it.cantidad) }

    private companion object {
        val CP_VALIDO = Regex("^[0-9]{5}$")
        val TELEFONO_VALIDO = Regex("^[0-9]{10,15}$")
    }
}
```

**`ui/checkout/CheckoutScreen.kt`**

```kotlin
package com.mercadoartesanal.app.ui.checkout

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mercadoartesanal.app.data.modelos.TipoEntrega
import com.mercadoartesanal.app.ui.componentes.BarraSuperior
import com.mercadoartesanal.app.ui.componentes.BotonComprar
import com.mercadoartesanal.app.ui.componentes.BotonSecundario
import com.mercadoartesanal.app.ui.componentes.CampoTexto
import com.mercadoartesanal.app.ui.componentes.EstadoCarga
import com.mercadoartesanal.app.ui.componentes.EstadoVacio
import com.mercadoartesanal.app.ui.componentes.FilaDato
import com.mercadoartesanal.app.ui.componentes.MensajeError
import com.mercadoartesanal.app.ui.componentes.Tarjeta
import com.mercadoartesanal.app.ui.theme.Linea
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import com.mercadoartesanal.app.util.abrirEnlace
import com.mercadoartesanal.app.util.formatearPrecio

@Composable
fun CheckoutScreen(
    vm: CheckoutViewModel,
    onVolver: () -> Unit,
    alCrearPedido: (pedidoId: Long) -> Unit,
) {
    val context = LocalContext.current
    val items = vm.items

    Column(Modifier.fillMaxSize()) {
        BarraSuperior(titulo = "Pagar", onVolver = onVolver)

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
        ) {
            when {
                vm.cargando -> EstadoCarga("Cargando opciones de entrega…")
                vm.error != null -> MensajeError(vm.error!!, onReintentar = vm::cargar)
                items.isEmpty() -> EstadoVacio("Tu carrito está vacío", "Agrega piezas para poder pagar.")
                else -> {
                    // ---- Resumen ----
                    Tarjeta {
                        Text("Tu pedido", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Taller: ${items.first().nombreTaller}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextoSecundario,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                        items.forEach { FilaDato("${it.nombre} ×${it.cantidad}", formatearPrecio(it.subtotal)) }
                        FilaDato("Subtotal", formatearPrecio(vm.subtotal), destacado = true)
                    }

                    // ---- Entrega ----
                    Text("Entrega", style = MaterialTheme.typography.titleLarge)
                    if (vm.opciones.isEmpty()) {
                        EstadoVacio("Sin opciones de entrega", "Este taller no tiene opciones de entrega configuradas.")
                    }
                    vm.opciones.forEach { opcion ->
                        val costo = when (opcion.tipo) {
                            TipoEntrega.RECOGER -> "Gratis"
                            TipoEntrega.COSTO_FIJO -> formatearPrecio(opcion.costoFijo ?: 0.0)
                            else -> "Se cotiza con tu código postal"
                        }
                        OpcionSeleccionable(
                            titulo = TipoEntrega.etiqueta(opcion.tipo),
                            detalle = listOfNotNull(costo, opcion.instrucciones).joinToString("\n"),
                            seleccionada = vm.seleccionada?.id == opcion.id,
                            onClick = { vm.elegir(opcion) },
                        )
                    }

                    // ---- Dirección ----
                    if (vm.necesitaDireccion) {
                        Text("Dirección de envío", style = MaterialTheme.typography.titleLarge)
                        CampoTexto(vm.destinatario, { vm.destinatario = it }, "Destinatario")
                        CampoTexto(vm.telefono, { vm.telefono = it.filter(Char::isDigit) }, "Teléfono", teclado = KeyboardType.Phone)
                        CampoTexto(vm.calle, { vm.calle = it }, "Calle y número")
                        CampoTexto(vm.colonia, { vm.colonia = it }, "Colonia")
                        CampoTexto(vm.ciudad, { vm.ciudad = it }, "Ciudad")
                        CampoTexto(vm.entidad, { vm.entidad = it }, "Estado")
                        CampoTexto(
                            vm.cp, { vm.cp = it.filter(Char::isDigit).take(5) }, "Código postal",
                            teclado = KeyboardType.Number,
                        )

                        // ---- Paquetería ----
                        if (vm.esPaqueteria) {
                            BotonSecundario(
                                texto = "Cotizar envío",
                                onClick = vm::cotizar,
                                cargando = vm.cotizando,
                                enabled = vm.cp.length == 5,
                            )
                            vm.errorCotizacion?.let { MensajeError(it) }
                            vm.cotizaciones.forEach { opcion ->
                                val dias = opcion.dias?.let { " · $it ${if (it == 1) "día" else "días"}" }.orEmpty()
                                OpcionSeleccionable(
                                    titulo = "${opcion.paqueteria} — ${opcion.servicio}",
                                    detalle = formatearPrecio(opcion.costo) + dias,
                                    seleccionada = vm.paqueteria == opcion,
                                    onClick = { vm.paqueteria = opcion },
                                )
                            }
                        }
                    }

                    // ---- Nota ----
                    CampoTexto(
                        vm.nota, { vm.nota = it }, "Nota (opcional)",
                        lineas = 2, ayuda = "Instrucciones especiales, envolver para regalo…",
                    )

                    // ---- Total y pagar ----
                    Tarjeta {
                        if (vm.costoEnvio > 0) FilaDato("Envío", formatearPrecio(vm.costoEnvio))
                        FilaDato("Total", formatearPrecio(vm.total), destacado = true)
                        vm.errorPedido?.let { MensajeError(it, Modifier.padding(vertical = 8.dp)) }
                        BotonComprar(
                            texto = "Pagar con Mercado Pago",
                            onClick = {
                                vm.confirmar { pedidoId, urlPago ->
                                    if (urlPago != null) {
                                        abrirEnlace(context, urlPago)
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "El pedido se creó, pero no se pudo abrir el pago. Intenta desde el pedido.",
                                            Toast.LENGTH_LONG,
                                        ).show()
                                    }
                                    alCrearPedido(pedidoId)
                                }
                            },
                            enabled = vm.puedePagar,
                            cargando = vm.enviando,
                            grande = true,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                        Text(
                            "Se abrirá Mercado Pago en el navegador. Al terminar, regresa a la app para ver tu pedido.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextoSecundario,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

/** Opción con botón de radio (entrega o paquetería) */
@Composable
private fun OpcionSeleccionable(titulo: String, detalle: String, seleccionada: Boolean, onClick: () -> Unit) {
    val forma = RoundedCornerShape(14.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .border(if (seleccionada) 2.dp else 1.dp, if (seleccionada) Texto else Linea, forma)
            .clickable(onClick = onClick)
            .padding(end = 12.dp, top = 8.dp, bottom = 8.dp),
    ) {
        RadioButton(
            selected = seleccionada,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = Texto, unselectedColor = TextoSecundario),
        )
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.labelLarge, color = Texto)
            Text(detalle, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
        }
    }
}
```

Ctrl + F9.

```powershell
git add .
```

```powershell
git commit -m "feat: checkout con mercado pago"
```

---

## PASO 13 – Mis compras y navegación final

Crea el paquete **`ui.pedidos`** con 2 archivos:

**`ui/pedidos/PedidosViewModel.kt`**

```kotlin
package com.mercadoartesanal.app.ui.pedidos

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mercadoartesanal.app.data.modelos.Pedido
import com.mercadoartesanal.app.data.remote.Resultado
import com.mercadoartesanal.app.data.repository.PedidoRepository
import kotlinx.coroutines.launch

/** "Mis compras" (PedidosView.vue) */
class PedidosViewModel(private val repo: PedidoRepository) : ViewModel() {

    var pedidos by mutableStateOf<List<Pedido>>(emptyList())
        private set
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        if (cargando) return
        cargando = true
        error = null
        viewModelScope.launch {
            when (val r = repo.misPedidos()) {
                is Resultado.Exito -> pedidos = r.datos
                is Resultado.Error -> error = r.textoCompleto
            }
            cargando = false
        }
    }
}

/** Detalle de un pedido (PedidoView.vue). Si está pendiente de pago, permite pagar otra vez. */
class PedidoDetalleViewModel(private val id: Long, private val repo: PedidoRepository) : ViewModel() {

    var pedido by mutableStateOf<Pedido?>(null)
        private set
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var pagando by mutableStateOf(false)
        private set
    var errorPago by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        if (pedido == null) cargando = true
        error = null
        viewModelScope.launch {
            when (val r = repo.pedido(id)) {
                is Resultado.Exito -> pedido = r.datos
                is Resultado.Error -> error = r.textoCompleto
            }
            cargando = false
        }
    }

    fun pagar(abrir: (url: String) -> Unit) {
        if (pagando) return
        pagando = true
        errorPago = null
        viewModelScope.launch {
            when (val r = repo.crearPago(id)) {
                is Resultado.Exito -> abrir(r.datos.checkoutUrl)
                is Resultado.Error -> errorPago = r.textoCompleto
            }
            pagando = false
        }
    }
}
```

**`ui/pedidos/PedidosScreens.kt`**: lista de compras y detalle de un pedido.

```kotlin
package com.mercadoartesanal.app.ui.pedidos

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.mercadoartesanal.app.data.modelos.Estados
import com.mercadoartesanal.app.data.modelos.Pedido
import com.mercadoartesanal.app.data.modelos.TipoEntrega
import com.mercadoartesanal.app.ui.componentes.BarraSuperior
import com.mercadoartesanal.app.ui.componentes.BotonComprar
import com.mercadoartesanal.app.ui.componentes.BotonSecundario
import com.mercadoartesanal.app.ui.componentes.EstadoCarga
import com.mercadoartesanal.app.ui.componentes.EstadoVacio
import com.mercadoartesanal.app.ui.componentes.FilaDato
import com.mercadoartesanal.app.ui.componentes.FotoRemota
import com.mercadoartesanal.app.ui.componentes.Insignia
import com.mercadoartesanal.app.ui.componentes.MensajeError
import com.mercadoartesanal.app.ui.componentes.Tarjeta
import com.mercadoartesanal.app.ui.componentes.TipoInsignia
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import com.mercadoartesanal.app.util.abrirEnlace
import com.mercadoartesanal.app.util.formatearFecha
import com.mercadoartesanal.app.util.formatearPrecio

private fun tipoEstadoPedido(estado: String) = when (estado) {
    "pagado", "entregado" -> TipoInsignia.EXITO
    "cancelado" -> TipoInsignia.ERROR
    else -> TipoInsignia.NEUTRO
}

private fun tipoEstadoPago(estado: String) = when (estado) {
    "aprobado" -> TipoInsignia.EXITO
    "rechazado" -> TipoInsignia.ERROR
    else -> TipoInsignia.NEUTRO
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InsigniasPedido(pedido: Pedido) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Insignia(Estados.pedido(pedido.estado), tipoEstadoPedido(pedido.estado))
        pedido.estadoPago?.let { Insignia("Pago: ${Estados.pago(it)}", tipoEstadoPago(it)) }
    }
}

// ======================= Mis compras =======================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedidosScreen(
    vm: PedidosViewModel,
    haySesion: Boolean,
    irALogin: () -> Unit,
    irAPedido: (id: Long) -> Unit,
) {
    // Recarga cada vez que la pantalla se muestra (por ejemplo al regresar de Mercado Pago)
    LifecycleResumeEffect(haySesion) {
        if (haySesion) vm.cargar()
        onPauseOrDispose { }
    }

    if (!haySesion) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Mis compras", style = MaterialTheme.typography.headlineLarge, color = Texto)
            EstadoVacio(
                titulo = "Inicia sesión",
                texto = "Entra a tu cuenta para ver tus pedidos.",
                textoBoton = "Iniciar sesión",
                onBoton = irALogin,
            )
        }
        return
    }

    PullToRefreshBox(
        isRefreshing = vm.cargando && vm.pedidos.isNotEmpty(),
        onRefresh = vm::cargar,
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item { Text("Mis compras", style = MaterialTheme.typography.headlineLarge, color = Texto) }
            when {
                vm.cargando && vm.pedidos.isEmpty() -> item { EstadoCarga("Cargando tus pedidos…") }
                vm.error != null -> item { MensajeError(vm.error!!, onReintentar = vm::cargar) }
                vm.pedidos.isEmpty() -> item {
                    EstadoVacio("Todavía no tienes compras", "Cuando compres una pieza aparecerá aquí.")
                }
                else -> items(vm.pedidos, key = { it.id }) { pedido ->
                    Tarjeta(Modifier.clickable { irAPedido(pedido.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Pedido #${pedido.id}", style = MaterialTheme.typography.titleMedium, color = Texto)
                                Text(
                                    "${pedido.productor.nombreTaller} · ${formatearFecha(pedido.creadoEn)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextoSecundario,
                                )
                            }
                            Text(formatearPrecio(pedido.total), style = MaterialTheme.typography.titleMedium, color = Texto)
                        }
                        Column(Modifier.padding(top = 10.dp)) { InsigniasPedido(pedido) }
                    }
                }
            }
        }
    }
}

// ======================= Detalle del pedido =======================

@Composable
fun PedidoDetalleScreen(vm: PedidoDetalleViewModel, onVolver: () -> Unit) {
    val context = LocalContext.current

    LifecycleResumeEffect(Unit) {
        vm.cargar()
        onPauseOrDispose { }
    }

    Column(Modifier.fillMaxSize()) {
        BarraSuperior(titulo = "Pedido", onVolver = onVolver)

        val pedido = vm.pedido
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            when {
                vm.cargando -> EstadoCarga()
                vm.error != null && pedido == null -> MensajeError(vm.error!!, onReintentar = vm::cargar)
                pedido != null -> {
                    Column {
                        Text("Pedido #${pedido.id}", style = MaterialTheme.typography.headlineLarge, color = Texto)
                        Text(formatearFecha(pedido.creadoEn), style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                    }
                    InsigniasPedido(pedido)

                    if (pedido.estado == Estados.PENDIENTE_PAGO) {
                        vm.errorPago?.let { MensajeError(it) }
                        BotonComprar(
                            texto = "Pagar con Mercado Pago",
                            onClick = { vm.pagar { url -> abrirEnlace(context, url) } },
                            cargando = vm.pagando,
                            grande = true,
                        )
                        BotonSecundario("Ya pagué, actualizar", vm::cargar)
                    }

                    Tarjeta {
                        Text("Taller", style = MaterialTheme.typography.titleMedium)
                        Text(pedido.productor.nombreTaller, style = MaterialTheme.typography.bodyLarge)
                    }

                    Tarjeta {
                        Text("Productos", style = MaterialTheme.typography.titleMedium)
                        pedido.productos.orEmpty().forEach { item ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(top = 12.dp),
                            ) {
                                FotoRemota(item.imagen, item.nombreProducto, Modifier.size(56.dp), esquinas = 12.dp)
                                Column(Modifier.weight(1f)) {
                                    Text(item.nombreProducto, style = MaterialTheme.typography.labelLarge, color = Texto)
                                    Text(
                                        "${formatearPrecio(item.precioUnitario)} × ${item.cantidad}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextoSecundario,
                                    )
                                }
                                Text(formatearPrecio(item.subtotal), style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    pedido.envio?.let { envio ->
                        Tarjeta {
                            Text("Entrega", style = MaterialTheme.typography.titleMedium)
                            Text(TipoEntrega.etiqueta(envio.tipo), style = MaterialTheme.typography.bodyLarge)
                            if (envio.tipo != TipoEntrega.RECOGER && envio.destinatario != null) {
                                Text(
                                    listOfNotNull(
                                        envio.destinatario,
                                        envio.calle,
                                        "${envio.colonia}, ${envio.ciudad}",
                                        "${envio.entidadFederativa} ${envio.cp}",
                                        envio.telefono?.let { "Tel: $it" },
                                    ).joinToString("\n"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextoSecundario,
                                    modifier = Modifier.padding(top = 6.dp),
                                )
                            }
                            envio.paqueteria?.let {
                                Text("$it — ${envio.servicio.orEmpty()}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp))
                            }
                            envio.guia?.let { Text("Guía: $it", style = MaterialTheme.typography.bodyMedium) }
                            envio.trackingUrl?.let { url ->
                                BotonSecundario("Rastrear envío", { abrirEnlace(context, url) }, Modifier.padding(top = 8.dp))
                            }
                            envio.estadoEnvio?.let {
                                Insignia(
                                    Estados.envio(it),
                                    if (it == "entregado") TipoInsignia.EXITO else TipoInsignia.NEUTRO,
                                    Modifier.padding(top = 10.dp),
                                )
                            }
                        }
                    }

                    pedido.nota?.let {
                        Tarjeta {
                            Text("Nota", style = MaterialTheme.typography.titleMedium)
                            Text(it, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    Tarjeta {
                        FilaDato("Subtotal", formatearPrecio(pedido.subtotal))
                        if (pedido.costoEnvio > 0) FilaDato("Envío", formatearPrecio(pedido.costoEnvio))
                        FilaDato("Total", formatearPrecio(pedido.total), destacado = true)
                    }
                }
            }
        }
    }
}
```

### Reemplaza todo `ui/navegacion/NavegacionApp.kt` (versión final, 4 pestañas)

```kotlin
package com.mercadoartesanal.app.ui.navegacion

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mercadoartesanal.app.data.local.EstadoSesion
import com.mercadoartesanal.app.ui.appMercado
import com.mercadoartesanal.app.ui.auth.AuthViewModel
import com.mercadoartesanal.app.ui.auth.LoginScreen
import com.mercadoartesanal.app.ui.auth.RegistroScreen
import com.mercadoartesanal.app.ui.carrito.CarritoScreen
import com.mercadoartesanal.app.ui.catalogo.CatalogoScreen
import com.mercadoartesanal.app.ui.catalogo.CatalogoViewModel
import com.mercadoartesanal.app.ui.checkout.CheckoutScreen
import com.mercadoartesanal.app.ui.checkout.CheckoutViewModel
import com.mercadoartesanal.app.ui.cuenta.CuentaScreen
import com.mercadoartesanal.app.ui.pedidos.PedidoDetalleScreen
import com.mercadoartesanal.app.ui.pedidos.PedidoDetalleViewModel
import com.mercadoartesanal.app.ui.pedidos.PedidosScreen
import com.mercadoartesanal.app.ui.pedidos.PedidosViewModel
import com.mercadoartesanal.app.ui.producto.DetalleProductoScreen
import com.mercadoartesanal.app.ui.producto.DetalleProductoViewModel
import com.mercadoartesanal.app.ui.taller.TallerScreen
import com.mercadoartesanal.app.ui.taller.TallerViewModel
import com.mercadoartesanal.app.ui.theme.Fondo
import com.mercadoartesanal.app.ui.theme.Primario
import com.mercadoartesanal.app.ui.theme.SobrePrimario
import com.mercadoartesanal.app.ui.theme.Suave
import com.mercadoartesanal.app.ui.theme.Superficie
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import kotlinx.coroutines.launch

/** Nombres de las pantallas (como las rutas de la web) */
object Rutas {
    const val CATALOGO = "catalogo"
    const val CARRITO = "carrito"
    const val PEDIDOS = "pedidos"
    const val CUENTA = "cuenta"
    const val PRODUCTO = "producto/{slug}"
    const val TALLER = "taller/{id}"
    const val CHECKOUT = "checkout"
    const val PEDIDO = "pedido/{id}"
    const val LOGIN = "login?destino={destino}"
    const val REGISTRO = "registro?destino={destino}"

    fun producto(slug: String) = "producto/$slug"
    fun taller(id: Long) = "taller/$id"
    fun pedido(id: Long) = "pedido/$id"

    /** destino = a dónde ir después de entrar (por ejemplo al checkout) */
    fun login(destino: String? = null) = if (destino == null) "login" else "login?destino=$destino"
    fun registro(destino: String? = null) = if (destino == null) "registro" else "registro?destino=$destino"
}

private data class Pestana(val ruta: String, val texto: String, val icono: ImageVector)

private val pestanas = listOf(
    Pestana(Rutas.CATALOGO, "Catálogo", Icons.Outlined.Storefront),
    Pestana(Rutas.CARRITO, "Carrito", Icons.Outlined.ShoppingCart),
    Pestana(Rutas.PEDIDOS, "Compras", Icons.AutoMirrored.Outlined.ReceiptLong),
    Pestana(Rutas.CUENTA, "Cuenta", Icons.Outlined.Person),
)

@Composable
fun NavegacionApp() {
    val app = appMercado()
    val nav = rememberNavController()
    val sesion by app.sesion.estado.collectAsStateWithLifecycle()
    val itemsCarrito by app.carrito.items.collectAsStateWithLifecycle()
    val entrada by nav.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route
    val scope = rememberCoroutineScope()
    val haySesion = sesion is EstadoSesion.Activa

    Scaffold(
        containerColor = Fondo,
        bottomBar = {
            // La barra de abajo solo se ve en las 4 pantallas principales
            if (pestanas.any { it.ruta == rutaActual }) {
                NavigationBar(containerColor = Superficie) {
                    pestanas.forEach { pestana ->
                        NavigationBarItem(
                            selected = rutaActual == pestana.ruta,
                            onClick = { irAPestana(nav, pestana.ruta) },
                            icon = {
                                val cantidad = itemsCarrito.sumOf { it.cantidad }
                                if (pestana.ruta == Rutas.CARRITO && cantidad > 0) {
                                    BadgedBox(badge = {
                                        Badge(containerColor = Primario, contentColor = SobrePrimario) {
                                            Text(if (cantidad > 99) "99+" else "$cantidad")
                                        }
                                    }) { Icon(pestana.icono, contentDescription = null) }
                                } else {
                                    Icon(pestana.icono, contentDescription = null)
                                }
                            },
                            label = { Text(pestana.texto) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Texto,
                                selectedTextColor = Texto,
                                indicatorColor = Suave,
                                unselectedIconColor = TextoSecundario,
                                unselectedTextColor = TextoSecundario,
                            ),
                        )
                    }
                }
            }
        },
    ) { relleno ->
        NavHost(
            navController = nav,
            startDestination = Rutas.CATALOGO,
            modifier = Modifier.padding(relleno),
        ) {
            // ---------- Pestañas ----------
            composable(Rutas.CATALOGO) {
                CatalogoScreen(
                    vm = viewModel { CatalogoViewModel(app.catalogoRepository) },
                    irAProducto = { slug -> nav.navigate(Rutas.producto(slug)) },
                )
            }

            composable(Rutas.CARRITO) {
                CarritoScreen(
                    carrito = app.carrito,
                    irAProducto = { slug -> nav.navigate(Rutas.producto(slug)) },
                    irACatalogo = { irAPestana(nav, Rutas.CATALOGO) },
                    continuar = {
                        // Para pagar hay que tener sesión (igual que la web)
                        if (haySesion) nav.navigate(Rutas.CHECKOUT)
                        else nav.navigate(Rutas.login(destino = Rutas.CHECKOUT))
                    },
                )
            }

            composable(Rutas.PEDIDOS) {
                PedidosScreen(
                    vm = viewModel { PedidosViewModel(app.pedidoRepository) },
                    haySesion = haySesion,
                    irALogin = { nav.navigate(Rutas.login()) },
                    irAPedido = { id -> nav.navigate(Rutas.pedido(id)) },
                )
            }

            composable(Rutas.CUENTA) {
                CuentaScreen(
                    estado = sesion,
                    irALogin = { nav.navigate(Rutas.login()) },
                    irARegistro = { nav.navigate(Rutas.registro()) },
                    irACompras = { irAPestana(nav, Rutas.PEDIDOS) },
                    cerrarSesion = { scope.launch { app.authRepository.cerrarSesion() } },
                )
            }

            // ---------- Pantallas internas ----------
            composable(
                Rutas.PRODUCTO,
                arguments = listOf(navArgument("slug") { type = NavType.StringType }),
            ) { e ->
                val slug = e.arguments?.getString("slug").orEmpty()
                DetalleProductoScreen(
                    vm = viewModel { DetalleProductoViewModel(slug, app.catalogoRepository, app.carrito) },
                    onVolver = { nav.popBackStack() },
                    irATaller = { id -> nav.navigate(Rutas.taller(id)) },
                    irACarrito = { irAPestana(nav, Rutas.CARRITO) },
                )
            }

            composable(
                Rutas.TALLER,
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { e ->
                val id = e.arguments?.getLong("id") ?: 0L
                TallerScreen(
                    vm = viewModel { TallerViewModel(id, app.catalogoRepository) },
                    onVolver = { nav.popBackStack() },
                    irAProducto = { slug -> nav.navigate(Rutas.producto(slug)) },
                )
            }

            composable(Rutas.CHECKOUT) {
                CheckoutScreen(
                    vm = viewModel { CheckoutViewModel(app.pedidoRepository, app.carrito) },
                    onVolver = { nav.popBackStack() },
                    alCrearPedido = { id ->
                        // Se cambia el checkout por el detalle del pedido
                        nav.navigate(Rutas.pedido(id)) { popUpTo(Rutas.CHECKOUT) { inclusive = true } }
                    },
                )
            }

            composable(
                Rutas.PEDIDO,
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { e ->
                val id = e.arguments?.getLong("id") ?: 0L
                PedidoDetalleScreen(
                    vm = viewModel { PedidoDetalleViewModel(id, app.pedidoRepository) },
                    onVolver = { nav.popBackStack() },
                )
            }

            // ---------- Login y registro ----------
            composable(Rutas.LOGIN, arguments = listOf(argumentoDestino())) { e ->
                val destino = e.arguments?.getString("destino")
                LoginScreen(
                    vm = viewModel { AuthViewModel(app.authRepository) },
                    alEntrar = { despuesDeEntrar(nav, destino) },
                    irARegistro = { nav.navigate(Rutas.registro(destino)) { popUpTo(Rutas.LOGIN) { inclusive = true } } },
                    onVolver = { nav.popBackStack() },
                )
            }

            composable(Rutas.REGISTRO, arguments = listOf(argumentoDestino())) { e ->
                val destino = e.arguments?.getString("destino")
                RegistroScreen(
                    vm = viewModel { AuthViewModel(app.authRepository) },
                    alEntrar = { despuesDeEntrar(nav, destino) },
                    irALogin = { nav.navigate(Rutas.login(destino)) { popUpTo(Rutas.REGISTRO) { inclusive = true } } },
                    onVolver = { nav.popBackStack() },
                )
            }
        }
    }
}

private fun argumentoDestino() = navArgument("destino") {
    type = NavType.StringType
    nullable = true
    defaultValue = null
}

/** Cierra el login y, si había un destino (por ejemplo el checkout), va para allá. */
private fun despuesDeEntrar(nav: NavHostController, destino: String?) {
    nav.popBackStack()
    if (destino != null) nav.navigate(destino)
}

/** Cambia de pestaña sin apilar pantallas repetidas (y recuerda dónde ibas en cada una). */
private fun irAPestana(nav: NavHostController, ruta: String) {
    nav.navigate(ruta) {
        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
```

### ✅ Prueba completa (▶ Run)

1. Abre **"Cántaro de barro negro"** (taller *Barro Negro Doña Catalina*). Es el que tiene opciones de entrega configuradas en la base.
2. **Agregar al carrito** → en el aviso de abajo toca **Ver carrito**. La pestaña Carrito muestra el número de piezas.
3. Cambia la cantidad con − y +. Si intentas agregar un producto de **otro** taller, sale un mensaje (un pedido es de un solo taller).
4. **Continuar al pago**. Si no has iniciado sesión, te pide entrar y luego regresa al checkout.
5. Elige **Recoger en taller** (no pide dirección) o **Envío con costo fijo** (pide dirección) → **Pagar con Mercado Pago**.
6. Se abre Mercado Pago en el navegador (modo de prueba/sandbox de tu API). Al terminar, **regresa a la app**: el pedido se actualiza solo.
7. Pestaña **Compras**: aparece tu pedido con su estado. Si quedó "Pendiente de pago", ábrelo y usa **Pagar con Mercado Pago** otra vez.
8. En un detalle de producto, toca el nombre del taller o **"Conoce la historia del taller →"** para ver el perfil del taller.

```powershell
git add .
```

```powershell
git commit -m "feat: mis compras y navegacion final"
```

---

## Subir a GitHub

Crea en GitHub un repo vacío (por ejemplo `mercado-artesanal-app`), **sin README**, y:

```powershell
git branch -M main
```

```powershell
git remote add origin https://github.com/TU-USUARIO/mercado-artesanal-app.git
```

```powershell
git push -u origin main
```

---

## Problemas comunes

| Síntoma | Causa / solución |
|---|---|
| `Gradle build daemon disappeared` o aparecen archivos `hs_err_pid…log` | Falta memoria virtual: haz el Paso A.2 y reinicia la PC. Cierra pestañas del navegador. |
| `Unresolved reference: R.font...` o error con los archivos de fuente | Los `.ttf` no están en `res/font` o el nombre no es exactamente `bricolage_grotesque_bold.ttf`, `onest_regular.ttf`, `onest_semibold.ttf`. |
| `BuildConfig` en rojo | Falta `buildConfig = true` en `app/build.gradle.kts` → **Build → Rebuild Project**. |
| `Unresolved reference: libs.coil.svg` | Falta la línea del Paso 1.1 o no diste **Sync Now**. |
| La app se cierra al abrir | Falta `android:name=".MercadoApp"` en el Manifest (Paso 5). |
| "No se pudo conectar con el servidor" | El teléfono no tiene internet, o la API en Hostinger está caída. Prueba abrir `https://oaken-darkgray-panther-10.hostingersite.com/api/health` en el navegador del teléfono. |
| Las fotos salen vacías (solo "Foto") | Falta `coil-svg` (Paso 1) o `add(SvgDecoder.Factory())` en `MercadoApp.kt`. |
| Algo sale en rojo y el archivo está bien | La línea `package` no coincide con la carpeta, o falta un paso anterior. |
| El checkout dice "Este taller no tiene opciones de entrega" | Ese taller no tiene opciones en la base. Prueba con productos de *Barro Negro Doña Catalina*. |
| Después de pagar, Mercado Pago abre la página web | Es normal: la API regresa a `FRONT_URL` (la web). Vuelve a la app y el pedido se actualiza. |

## Siguiente fase (opcional)

- Panel del artesano ("Mi taller": productos, ventas, consultas). En la web todavía está "en construcción".
- Guardar el carrito en el teléfono para que no se pierda al cerrar la app.
