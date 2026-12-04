# Mercado Artesanal — App Android

App móvil de **Mercado Artesanal**, el mercado en línea de artesanías. Usa la misma API que la página web, así que las cuentas, productos y pedidos son los mismos en los dos lados.

Hecha con **Kotlin + Jetpack Compose** y **Retrofit**.

## Qué se puede hacer
- Crear cuenta, iniciar sesión y ver/editar la cuenta.
- Ver el catálogo, el detalle de cada producto y los talleres.
- Carrito, compra (checkout) y mis pedidos.
- **Mi taller** (artesanos): productos con fotos, ventas, entregas y consultas.

## Cómo correrla
1. Instala **Android Studio** (versión reciente).
2. `File → Open` y elige esta carpeta.
3. Espera a que termine el **Gradle Sync**.
4. Usa un emulador o un celular con **Android 8.0 (API 26) o más**.
5. Presiona **Run ▶**.

## API
La app usa:

```
https://oaken-darkgray-panther-10.hostingersite.com/api/
```

La URL se configura en `app/build.gradle.kts`, en `API_URL`. Para usar la API en tu computadora desde el emulador, cámbiala por `http://10.0.2.2:3000/api/`.

Cuentas de prueba: `catalina@example.com`, `admin@example.com` y `evaluador@example.com`, todas con la contraseña `demo12345`.

## Repositorios relacionados
- Web: https://github.com/AXEL00000000/mercado-artesanal-web
- API: https://github.com/AXEL00000000/mercado-artesanal-api