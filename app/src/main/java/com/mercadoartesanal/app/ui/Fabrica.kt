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