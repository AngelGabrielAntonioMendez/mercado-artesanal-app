package com.mercadoartesanal.app.ui.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.mercadoartesanal.app.ui.theme.ErrorFondo
import com.mercadoartesanal.app.ui.theme.ExitoFondo
import com.mercadoartesanal.app.ui.theme.Fondo
import com.mercadoartesanal.app.ui.theme.Linea
import com.mercadoartesanal.app.ui.theme.Primario
import com.mercadoartesanal.app.ui.theme.Superficie
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import com.mercadoartesanal.app.ui.theme.WhatsApp

// Componentes del panel del artesano (DialogoConfirmar.vue, InterruptorBase.vue y BotonBase "peligro" de la web)

/** Botón para eliminar o cancelar: borde rojo sobre fondo rosado (distinto del botón de comprar). */
@Composable
fun BotonPeligro(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        border = BorderStroke(1.dp, Primario),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = ErrorFondo,
            contentColor = Primario,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp),
        modifier = modifier.heightIn(min = 44.dp),
    ) {
        Text(texto, style = MaterialTheme.typography.labelLarge)
    }
}

/** Ventana para confirmar una acción que no se puede deshacer. */
@Composable
fun DialogoConfirmar(
    titulo: String,
    texto: String,
    textoConfirmar: String,
    alConfirmar: () -> Unit,
    alCancelar: () -> Unit,
    cargando: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = { if (!cargando) alCancelar() },
        containerColor = Fondo,
        title = { Text(titulo, style = MaterialTheme.typography.titleLarge, color = Texto) },
        text = { Text(texto, style = MaterialTheme.typography.bodyMedium, color = TextoSecundario) },
        confirmButton = { BotonPeligro(if (cargando) "Un momento…" else textoConfirmar, alConfirmar, enabled = !cargando) },
        dismissButton = {
            TextButton(onClick = alCancelar, enabled = !cargando) { Text("Cancelar", color = Texto) }
        },
    )
}

/** Interruptor con texto (por ejemplo "Visible en el catálogo"). */
@Composable
fun FilaInterruptor(
    texto: String,
    activo: Boolean,
    alCambiar: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    detalle: String? = null,
    enabled: Boolean = true,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.weight(1f)) {
            Text(texto, style = MaterialTheme.typography.labelMedium, color = Texto)
            detalle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = TextoSecundario) }
        }
        Switch(
            checked = activo,
            onCheckedChange = alCambiar,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Superficie,
                checkedTrackColor = WhatsApp,
                uncheckedThumbColor = TextoSecundario,
                uncheckedTrackColor = Linea,
                uncheckedBorderColor = Linea,
            ),
        )
    }
}

/** Mensaje verde de "listo, se guardó". */
@Composable
fun Aviso(texto: String, modifier: Modifier = Modifier) {
    Text(
        texto,
        style = MaterialTheme.typography.bodyMedium,
        color = WhatsApp,
        modifier = modifier
            .fillMaxWidth()
            .background(ExitoFondo, RoundedCornerShape(14.dp))
            .padding(14.dp),
    )
}

/** Título + opciones en píldoras; sirve como "select" (categoría, comunidad, modo de venta…). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> GrupoPildoras(
    titulo: String,
    opciones: List<Pair<T, String>>,
    seleccion: T?,
    alElegir: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier) {
        Text(titulo, style = MaterialTheme.typography.labelMedium, color = Texto)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            opciones.forEach { (valor, texto) ->
                Pildora(texto, seleccion == valor, onClick = { alElegir(valor) })
            }
        }
    }
}

/** Renglón de menú con ícono y flecha (Mi taller → Productos, Entregas…). */
@Composable
fun OpcionMenu(icono: ImageVector, texto: String, onClick: () -> Unit, detalle: String? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
    ) {
        Icon(icono, contentDescription = null, tint = Texto)
        Column(Modifier.weight(1f)) {
            Text(texto, style = MaterialTheme.typography.labelLarge, color = Texto)
            detalle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = TextoSecundario) }
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextoSecundario)
    }
}