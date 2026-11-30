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

    /** Destino = a dónde ir después de entrar (por ejemplo al checkout) */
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