package com.mercadoartesanal.app.ui.cuenta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mercadoartesanal.app.data.local.EstadoSesion
import com.mercadoartesanal.app.ui.componentes.BotonComprar
import com.mercadoartesanal.app.ui.componentes.BotonSecundario
import com.mercadoartesanal.app.ui.componentes.EstadoCarga
import com.mercadoartesanal.app.ui.componentes.Inicial
import com.mercadoartesanal.app.ui.componentes.Insignia
import com.mercadoartesanal.app.ui.componentes.OpcionMenu
import com.mercadoartesanal.app.ui.componentes.Tarjeta
import com.mercadoartesanal.app.ui.componentes.TipoInsignia
import com.mercadoartesanal.app.ui.theme.Linea
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario

/** Pestaña "Cuenta": iniciar sesión, ver tus datos, entrar a Mi taller y salir. */
@Composable
fun CuentaScreen(
    estado: EstadoSesion,
    irALogin: () -> Unit,
    irARegistro: () -> Unit,
    irACompras: () -> Unit,
    irAMiTaller: () -> Unit,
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
                        "Inicia sesión para comprar piezas de precio fijo, seguir tus pedidos o abrir tu taller. " +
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
                    OpcionMenu(Icons.Outlined.Storefront, "Mi taller", irAMiTaller, "Vende tus piezas o abre tu taller")
                }

                BotonSecundario("Cerrar sesión", cerrarSesion, grande = true)
            }
        }
    }
}