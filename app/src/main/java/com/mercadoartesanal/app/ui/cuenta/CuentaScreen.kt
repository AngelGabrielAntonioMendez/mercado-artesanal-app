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