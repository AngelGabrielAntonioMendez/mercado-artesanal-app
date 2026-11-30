package com.mercadoartesanal.app.ui.navegacion

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Groups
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
import com.mercadoartesanal.app.ui.mitaller.ConsultasScreen
import com.mercadoartesanal.app.ui.mitaller.ConsultasViewModel
import com.mercadoartesanal.app.ui.mitaller.EntregasScreen
import com.mercadoartesanal.app.ui.mitaller.EntregasViewModel
import com.mercadoartesanal.app.ui.mitaller.MiTallerScreen
import com.mercadoartesanal.app.ui.mitaller.MiTallerViewModel
import com.mercadoartesanal.app.ui.mitaller.MisProductosScreen
import com.mercadoartesanal.app.ui.mitaller.MisProductosViewModel
import com.mercadoartesanal.app.ui.mitaller.ProductoFormScreen
import com.mercadoartesanal.app.ui.mitaller.ProductoFormViewModel
import com.mercadoartesanal.app.ui.mitaller.SeccionTaller
import com.mercadoartesanal.app.ui.mitaller.VentasScreen
import com.mercadoartesanal.app.ui.mitaller.VentasViewModel
import com.mercadoartesanal.app.ui.pedidos.PedidoDetalleScreen
import com.mercadoartesanal.app.ui.pedidos.PedidoDetalleViewModel
import com.mercadoartesanal.app.ui.pedidos.PedidosScreen
import com.mercadoartesanal.app.ui.pedidos.PedidosViewModel
import com.mercadoartesanal.app.ui.producto.DetalleProductoScreen
import com.mercadoartesanal.app.ui.producto.DetalleProductoViewModel
import com.mercadoartesanal.app.ui.taller.TallerScreen
import com.mercadoartesanal.app.ui.taller.TallerViewModel
import com.mercadoartesanal.app.ui.taller.TalleresScreen
import com.mercadoartesanal.app.ui.taller.TalleresViewModel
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
    const val TALLERES = "talleres"
    const val CARRITO = "carrito"
    const val PEDIDOS = "pedidos"
    const val CUENTA = "cuenta"
    const val PRODUCTO = "producto/{slug}"
    const val TALLER = "taller/{id}"
    const val CHECKOUT = "checkout"
    const val PEDIDO = "pedido/{id}"
    const val LOGIN = "login?destino={destino}"
    const val REGISTRO = "registro?destino={destino}"

    // Panel del artesano
    const val MI_TALLER = "mi-taller"
    const val MIS_PRODUCTOS = "mi-taller/productos"
    const val PRODUCTO_FORM = "mi-taller/producto?id={id}"
    const val ENTREGAS = "mi-taller/entregas"
    const val VENTAS = "mi-taller/ventas"
    const val CONSULTAS = "mi-taller/consultas"

    fun producto(slug: String) = "producto/$slug"
    fun taller(id: Long) = "taller/$id"
    fun pedido(id: Long) = "pedido/$id"

    /** destino = a dónde ir después de entrar (por ejemplo al checkout) */
    fun login(destino: String? = null) = if (destino == null) "login" else "login?destino=$destino"
    fun registro(destino: String? = null) = if (destino == null) "registro" else "registro?destino=$destino"

    /** id = null → producto nuevo */
    fun productoForm(id: Long? = null) = if (id == null) "mi-taller/producto" else "mi-taller/producto?id=$id"
}

private data class Pestana(val ruta: String, val texto: String, val icono: ImageVector)

private val pestanas = listOf(
    Pestana(Rutas.CATALOGO, "Catálogo", Icons.Outlined.Storefront),
    Pestana(Rutas.TALLERES, "Talleres", Icons.Outlined.Groups),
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
            // La barra de abajo solo se ve en las 5 pantallas principales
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

            composable(Rutas.TALLERES) {
                TalleresScreen(
                    vm = viewModel { TalleresViewModel(app.catalogoRepository) },
                    irATaller = { id -> nav.navigate(Rutas.taller(id)) },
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
                    irAMiTaller = { nav.navigate(Rutas.MI_TALLER) },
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

            // ---------- Panel del artesano ----------
            composable(Rutas.MI_TALLER) {
                MiTallerScreen(
                    vm = viewModel { MiTallerViewModel(app.tallerRepository, app.catalogoRepository) },
                    onVolver = { nav.popBackStack() },
                    irASeccion = { seccion ->
                        nav.navigate(
                            when (seccion) {
                                SeccionTaller.PRODUCTOS -> Rutas.MIS_PRODUCTOS
                                SeccionTaller.ENTREGAS -> Rutas.ENTREGAS
                                SeccionTaller.VENTAS -> Rutas.VENTAS
                                SeccionTaller.CONSULTAS -> Rutas.CONSULTAS
                            }
                        )
                    },
                )
            }

            composable(Rutas.MIS_PRODUCTOS) {
                MisProductosScreen(
                    vm = viewModel { MisProductosViewModel(app.tallerRepository) },
                    onVolver = { nav.popBackStack() },
                    irANuevo = { nav.navigate(Rutas.productoForm()) },
                    irAEditar = { id -> nav.navigate(Rutas.productoForm(id)) },
                )
            }

            composable(
                Rutas.PRODUCTO_FORM,
                arguments = listOf(navArgument("id") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }),
            ) { e ->
                val id = e.arguments?.getString("id")?.toLongOrNull()
                ProductoFormScreen(
                    vm = viewModel { ProductoFormViewModel(id, app.tallerRepository, app.catalogoRepository) },
                    onVolver = { nav.popBackStack() },
                )
            }

            composable(Rutas.ENTREGAS) {
                EntregasScreen(
                    vm = viewModel { EntregasViewModel(app.tallerRepository) },
                    onVolver = { nav.popBackStack() },
                )
            }

            composable(Rutas.VENTAS) {
                VentasScreen(
                    vm = viewModel { VentasViewModel(app.tallerRepository) },
                    onVolver = { nav.popBackStack() },
                )
            }

            composable(Rutas.CONSULTAS) {
                ConsultasScreen(
                    vm = viewModel { ConsultasViewModel(app.tallerRepository) },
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