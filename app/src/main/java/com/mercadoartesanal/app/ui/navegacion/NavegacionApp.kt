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