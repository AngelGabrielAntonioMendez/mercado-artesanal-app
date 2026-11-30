package com.mercadoartesanal.app.ui.mitaller

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mercadoartesanal.app.data.modelos.ImagenProducto
import com.mercadoartesanal.app.data.modelos.ModoVenta
import com.mercadoartesanal.app.ui.componentes.Aviso
import com.mercadoartesanal.app.ui.componentes.BarraSuperior
import com.mercadoartesanal.app.ui.componentes.BotonComprar
import com.mercadoartesanal.app.ui.componentes.BotonSecundario
import com.mercadoartesanal.app.ui.componentes.CampoTexto
import com.mercadoartesanal.app.ui.componentes.EstadoCarga
import com.mercadoartesanal.app.ui.componentes.FotoRemota
import com.mercadoartesanal.app.ui.componentes.GrupoPildoras
import com.mercadoartesanal.app.ui.componentes.Insignia
import com.mercadoartesanal.app.ui.componentes.MensajeError
import com.mercadoartesanal.app.ui.componentes.Tarjeta
import com.mercadoartesanal.app.ui.componentes.TipoInsignia
import com.mercadoartesanal.app.ui.theme.Primario
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import com.mercadoartesanal.app.util.leerImagen
import kotlinx.coroutines.launch

@Composable
fun ProductoFormScreen(vm: ProductoFormViewModel, onVolver: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Selector de fotos de Android (no pide permisos)
    val elegirFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { vm.subirFoto(leerImagen(context, uri)) }
    }

    Column(Modifier.fillMaxSize()) {
        BarraSuperior(titulo = if (vm.productoId == null) "Nuevo producto" else "Editar producto", onVolver = onVolver)

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
        ) {
            when {
                vm.cargando -> EstadoCarga()
                vm.errorCarga != null -> MensajeError(vm.errorCarga!!, onReintentar = vm::cargar)
                else -> {
                    Formulario(vm)
                    if (vm.productoId != null) {
                        Fotos(
                            vm = vm,
                            alSubir = {
                                elegirFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                        )
                    } else {
                        Text(
                            "Guarda el producto para poder subir sus fotos.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextoSecundario,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Formulario(vm: ProductoFormViewModel) {
    Tarjeta {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CampoTexto(vm.nombre, { vm.nombre = it }, "Nombre de la pieza")
            GrupoPildoras(
                titulo = "Categoría",
                opciones = vm.categorias.map { it.id to it.nombre },
                seleccion = vm.categoriaId,
                alElegir = { vm.categoriaId = it },
            )
            GrupoPildoras(
                titulo = "Tipo de venta",
                opciones = listOf(
                    ModoVenta.FIJO to "Precio fijo (compra en línea)",
                    ModoVenta.TRATAR to "Precio a tratar (WhatsApp)",
                ),
                seleccion = vm.modoVenta,
                alElegir = { vm.modoVenta = it },
            )
            CampoTexto(
                vm.precio, { vm.precio = it }, if (vm.modoVenta == ModoVenta.TRATAR) "Precio desde" else "Precio",
                teclado = KeyboardType.Decimal, ayuda = "En pesos mexicanos",
            )
            CampoTexto(
                vm.stock, { vm.stock = it.filter(Char::isDigit) }, "Existencia",
                teclado = KeyboardType.Number,
                ayuda = if (vm.modoVenta == ModoVenta.FIJO) "Obligatoria en precio fijo" else "Vacía = se hace sobre pedido",
            )
            CampoTexto(vm.descripcion, { vm.descripcion = it }, "Descripción (opcional)", lineas = 3)
            CampoTexto(vm.material, { vm.material = it }, "Materiales (opcional)")
            CampoTexto(vm.tecnica, { vm.tecnica = it }, "Técnica (opcional)")

            Text("Para cotizar envíos (opcional)", style = MaterialTheme.typography.labelMedium, color = Texto)
            CampoTexto(vm.pesoG, { vm.pesoG = it.filter(Char::isDigit) }, "Peso en gramos", teclado = KeyboardType.Number)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoTexto(vm.alto, { vm.alto = it }, "Alto cm", Modifier.weight(1f), teclado = KeyboardType.Decimal)
                CampoTexto(vm.ancho, { vm.ancho = it }, "Ancho cm", Modifier.weight(1f), teclado = KeyboardType.Decimal)
                CampoTexto(vm.largo, { vm.largo = it }, "Largo cm", Modifier.weight(1f), teclado = KeyboardType.Decimal)
            }

            vm.errorGuardar?.let { MensajeError(it) }
            vm.aviso?.let { Aviso(it) }

            BotonComprar(
                texto = if (vm.productoId == null) "Crear producto" else "Guardar cambios",
                onClick = vm::guardar,
                cargando = vm.guardando,
                grande = true,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Fotos(vm: ProductoFormViewModel, alSubir: () -> Unit) {
    Tarjeta {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Fotos", style = MaterialTheme.typography.titleLarge)
            Text(
                "JPG, PNG o WebP de máximo 5 MB. La foto principal es la que sale en el catálogo.",
                style = MaterialTheme.typography.bodySmall,
                color = TextoSecundario,
            )

            vm.errorFotos?.let { MensajeError(it) }

            if (vm.imagenes.isEmpty()) {
                Text("Este producto todavía no tiene fotos.", style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                vm.imagenes.forEach { imagen ->
                    FotoEditable(
                        imagen = imagen,
                        ocupada = vm.procesandoFotoId == imagen.id,
                        alMarcarPrincipal = { vm.marcarPrincipal(imagen.id) },
                        alEliminar = { vm.eliminarFoto(imagen.id) },
                    )
                }
            }

            BotonSecundario(
                texto = if (vm.subiendo) "Subiendo foto…" else "+ Subir foto",
                onClick = alSubir,
                cargando = vm.subiendo,
            )
        }
    }
}

@Composable
private fun FotoEditable(
    imagen: ImagenProducto,
    ocupada: Boolean,
    alMarcarPrincipal: () -> Unit,
    alEliminar: () -> Unit,
) {
    Column(Modifier.width(140.dp)) {
        Box {
            FotoRemota(imagen.url, "Foto del producto", Modifier.size(140.dp), esquinas = 14.dp)
            if (imagen.esPrincipal) {
                Insignia("Principal", TipoInsignia.EXITO, Modifier.padding(8.dp))
            }
        }
        if (!imagen.esPrincipal) {
            TextButton(onClick = alMarcarPrincipal, enabled = !ocupada) {
                Text("Hacer principal", color = Texto, style = MaterialTheme.typography.labelMedium)
            }
        }
        TextButton(onClick = alEliminar, enabled = !ocupada) {
            Text("Eliminar", color = Primario, style = MaterialTheme.typography.labelMedium)
        }
    }
}