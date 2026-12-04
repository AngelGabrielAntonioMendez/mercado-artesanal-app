package com.mercadoartesanal.app.ui.mitaller

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mercadoartesanal.app.data.modelos.EstadoVerificacion
import com.mercadoartesanal.app.data.modelos.MiTaller
import com.mercadoartesanal.app.ui.componentes.Aviso
import com.mercadoartesanal.app.ui.componentes.BarraSuperior
import com.mercadoartesanal.app.ui.componentes.BotonComprar
import com.mercadoartesanal.app.ui.componentes.BotonSecundario
import com.mercadoartesanal.app.ui.componentes.CampoTexto
import com.mercadoartesanal.app.ui.componentes.DialogoConfirmar
import com.mercadoartesanal.app.ui.componentes.EstadoCarga
import com.mercadoartesanal.app.ui.componentes.FotoRemota
import com.mercadoartesanal.app.ui.componentes.GrupoPildoras
import com.mercadoartesanal.app.ui.componentes.Inicial
import com.mercadoartesanal.app.ui.componentes.Insignia
import com.mercadoartesanal.app.ui.componentes.MensajeError
import com.mercadoartesanal.app.ui.componentes.OpcionMenu
import com.mercadoartesanal.app.ui.componentes.Tarjeta
import com.mercadoartesanal.app.ui.componentes.TipoInsignia
import com.mercadoartesanal.app.ui.theme.Linea
import com.mercadoartesanal.app.ui.theme.Primario
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import com.mercadoartesanal.app.util.leerImagen
import kotlinx.coroutines.launch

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
                        MenuDelTaller(aprobado = vm.estaAprobado, irASeccion = irASeccion)
                        FotoDelTaller(vm, taller)
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Abre tu taller", style = MaterialTheme.typography.headlineMedium, color = Texto)
                            Text(
                                "Registra los datos de tu taller. Un administrador lo revisará antes de " +
                                        "mostrarlo en el catálogo. Podrás subir su foto justo después de registrarlo.",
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

    if (vm.pidiendoQuitarFoto) {
        DialogoConfirmar(
            titulo = "¿Quitar foto del taller?",
            texto = "La fotografía se eliminará del perfil de tu taller. Puedes subir otra cuando quieras.",
            textoConfirmar = "Quitar foto",
            alConfirmar = vm::quitarFoto,
            alCancelar = { vm.pidiendoQuitarFoto = false },
            cargando = vm.procesandoFoto,
        )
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

/** Productos y Entregas siempre; Ventas y Consultas solo con el taller aprobado (igual que la web). */
@Composable
private fun MenuDelTaller(aprobado: Boolean, irASeccion: (SeccionTaller) -> Unit) {
    Tarjeta {
        Text("Administrar", style = MaterialTheme.typography.titleMedium)
        OpcionMenu(Icons.Outlined.Inventory2, "Productos", { irASeccion(SeccionTaller.PRODUCTOS) }, "Crea, edita y sube fotos")
        HorizontalDivider(color = Linea)
        OpcionMenu(Icons.Outlined.LocalShipping, "Entregas", { irASeccion(SeccionTaller.ENTREGAS) }, "Cómo reciben tus compradores")
        if (aprobado) {
            HorizontalDivider(color = Linea)
            OpcionMenu(Icons.AutoMirrored.Outlined.ReceiptLong, "Ventas", { irASeccion(SeccionTaller.VENTAS) }, "Pedidos de tus compradores")
            HorizontalDivider(color = Linea)
            OpcionMenu(Icons.AutoMirrored.Outlined.Chat, "Consultas", { irASeccion(SeccionTaller.CONSULTAS) }, "Quién te escribió por WhatsApp")
        } else {
            Text(
                EstadoVerificacion.AVISO_EN_REVISION,
                style = MaterialTheme.typography.bodySmall,
                color = TextoSecundario,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

/** Foto del taller subida desde la galería (GestorFotoTaller.vue de la web). */
@Composable
private fun FotoDelTaller(vm: MiTallerViewModel, taller: MiTaller) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val elegirFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { vm.subirFoto(leerImagen(context, uri)) }
    }

    Tarjeta {
        Text("Foto del taller", style = MaterialTheme.typography.titleMedium)
        Text(
            "JPG, PNG o WebP de máximo 5 MB. Sale en el perfil público de tu taller.",
            style = MaterialTheme.typography.bodySmall,
            color = TextoSecundario,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(top = 12.dp),
        ) {
            if (taller.fotoUrl != null) {
                FotoRemota(taller.fotoUrl, taller.nombreTaller, Modifier.size(96.dp), esquinas = 48.dp, textoSinFoto = "")
            } else {
                Inicial(taller.nombreTaller, tamano = 96.dp)
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                BotonSecundario(
                    texto = if (taller.fotoUrl == null) "Subir foto" else "Cambiar foto",
                    onClick = {
                        elegirFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    cargando = vm.procesandoFoto,
                )
                if (taller.fotoUrl != null) {
                    TextButton(onClick = { vm.pidiendoQuitarFoto = true }, enabled = !vm.procesandoFoto) {
                        Text("Quitar foto", color = Primario)
                    }
                }
            }
        }
        vm.errorFoto?.let { MensajeError(it, Modifier.padding(top = 8.dp)) }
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