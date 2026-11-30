package com.mercadoartesanal.app.ui.mitaller

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mercadoartesanal.app.data.modelos.EstadoVerificacion
import com.mercadoartesanal.app.data.modelos.MiTaller
import com.mercadoartesanal.app.ui.componentes.Aviso
import com.mercadoartesanal.app.ui.componentes.BarraSuperior
import com.mercadoartesanal.app.ui.componentes.BotonComprar
import com.mercadoartesanal.app.ui.componentes.CampoTexto
import com.mercadoartesanal.app.ui.componentes.EstadoCarga
import com.mercadoartesanal.app.ui.componentes.GrupoPildoras
import com.mercadoartesanal.app.ui.componentes.Insignia
import com.mercadoartesanal.app.ui.componentes.MensajeError
import com.mercadoartesanal.app.ui.componentes.OpcionMenu
import com.mercadoartesanal.app.ui.componentes.Tarjeta
import com.mercadoartesanal.app.ui.componentes.TipoInsignia
import com.mercadoartesanal.app.ui.theme.Linea
import com.mercadoartesanal.app.ui.theme.Primario
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario

/** Las secciones del panel del artesano (las mismas pestañas que la web) */
enum class SeccionTaller { PRODUCTOS, ENTREGAS, VENTAS, CONSULTAS }

@Composable
fun MiTallerScreen(
    vm: MiTallerViewModel,
    onVolver: () -> Unit,
    irASeccion: (SeccionTaller) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        BarraSuperior(titulo = "Mi taller", onVolver = onVolver)

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
        ) {
            val taller = vm.taller
            when {
                vm.cargando -> EstadoCarga("Cargando tu taller…")
                vm.errorCarga != null -> MensajeError(vm.errorCarga!!, onReintentar = vm::cargar)
                else -> {
                    if (taller != null) {
                        EstadoDelTaller(taller)
                        Tarjeta {
                            Text("Administrar", style = MaterialTheme.typography.titleMedium)
                            OpcionMenu(Icons.Outlined.Inventory2, "Productos", { irASeccion(SeccionTaller.PRODUCTOS) }, "Crea, edita y sube fotos")
                            HorizontalDivider(color = Linea)
                            OpcionMenu(Icons.Outlined.LocalShipping, "Entregas", { irASeccion(SeccionTaller.ENTREGAS) }, "Cómo reciben tus compradores")
                            HorizontalDivider(color = Linea)
                            OpcionMenu(Icons.AutoMirrored.Outlined.ReceiptLong, "Ventas", { irASeccion(SeccionTaller.VENTAS) }, "Pedidos de tus compradores")
                            HorizontalDivider(color = Linea)
                            OpcionMenu(Icons.AutoMirrored.Outlined.Chat, "Consultas", { irASeccion(SeccionTaller.CONSULTAS) }, "Quién te escribió por WhatsApp")
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Abre tu taller", style = MaterialTheme.typography.headlineMedium, color = Texto)
                            Text(
                                "Registra los datos de tu taller. Un administrador lo revisará antes de " +
                                        "mostrarlo en el catálogo.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextoSecundario,
                            )
                        }
                    }
                    FormularioTaller(vm, esNuevo = taller == null)
                }
            }
        }
    }
}

@Composable
private fun EstadoDelTaller(taller: MiTaller) {
    val tipo = when (taller.estadoVerificacion) {
        EstadoVerificacion.APROBADO -> TipoInsignia.EXITO
        EstadoVerificacion.RECHAZADO -> TipoInsignia.ERROR
        else -> TipoInsignia.NEUTRO
    }
    Tarjeta {
        Text(taller.nombreTaller, style = MaterialTheme.typography.headlineSmall, color = Texto)
        Insignia(EstadoVerificacion.etiqueta(taller.estadoVerificacion), tipo, Modifier.padding(vertical = 8.dp))
        Text(EstadoVerificacion.mensaje(taller.estadoVerificacion), style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
        if (taller.estadoVerificacion == EstadoVerificacion.RECHAZADO && !taller.motivoRechazo.isNullOrBlank()) {
            Text(
                "Motivo: ${taller.motivoRechazo}",
                style = MaterialTheme.typography.bodyMedium,
                color = Primario,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun FormularioTaller(vm: MiTallerViewModel, esNuevo: Boolean) {
    Tarjeta {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(if (esNuevo) "Datos del taller" else "Editar datos", style = MaterialTheme.typography.titleLarge)
            if (!esNuevo) {
                Text(
                    "Si cambias el nombre o la comunidad, tu taller vuelve a revisión.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario,
                )
            }
            CampoTexto(vm.nombreTaller, { vm.nombreTaller = it }, "Nombre del taller")
            GrupoPildoras(
                titulo = "Comunidad",
                opciones = vm.comunidades.map { it.id to "${it.nombre} (${it.region})" },
                seleccion = vm.comunidadId,
                alElegir = { vm.comunidadId = it },
            )
            CampoTexto(
                vm.whatsapp, { vm.whatsapp = it.filter(Char::isDigit) }, "WhatsApp con lada",
                teclado = KeyboardType.Phone, ayuda = "Ejemplo: 529511234567",
            )
            CampoTexto(vm.direccion, { vm.direccion = it }, "Dirección del taller")
            CampoTexto(vm.cp, { vm.cp = it.filter(Char::isDigit).take(5) }, "Código postal", teclado = KeyboardType.Number)
            CampoTexto(vm.biografia, { vm.biografia = it }, "Historia del taller (opcional)", lineas = 3)
            CampoTexto(
                vm.fotoUrl, { vm.fotoUrl = it }, "Enlace de una foto (opcional)",
                teclado = KeyboardType.Uri, ayuda = "Debe empezar con https://",
            )

            vm.errorGuardar?.let { MensajeError(it) }
            vm.aviso?.let { Aviso(it) }

            BotonComprar(
                texto = if (esNuevo) "Registrar taller" else "Guardar cambios",
                onClick = vm::guardar,
                cargando = vm.guardando,
                grande = true,
            )
        }
    }
}
