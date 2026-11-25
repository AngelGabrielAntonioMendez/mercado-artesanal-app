package com.mercadoartesanal.app.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mercadoartesanal.app.data.modelos.ModoVenta
import com.mercadoartesanal.app.ui.theme.EtiquetaFondo
import com.mercadoartesanal.app.ui.theme.EtiquetaTexto
import com.mercadoartesanal.app.ui.theme.ErrorFondo
import com.mercadoartesanal.app.ui.theme.ExitoFondo
import com.mercadoartesanal.app.ui.theme.Fondo
import com.mercadoartesanal.app.ui.theme.FuenteTitulos
import com.mercadoartesanal.app.ui.theme.Linea
import com.mercadoartesanal.app.ui.theme.Primario
import com.mercadoartesanal.app.ui.theme.Suave
import com.mercadoartesanal.app.ui.theme.Superficie
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario
import com.mercadoartesanal.app.ui.theme.WhatsApp

/** Píldora amarilla "Precio fijo" / "Precio a tratar" (EtiquetaVenta.vue) */
@Composable
fun EtiquetaVenta(modo: String, modifier: Modifier = Modifier) {
    Text(
        text = if (modo == ModoVenta.FIJO) "Precio fijo" else "Precio a tratar",
        style = MaterialTheme.typography.labelSmall,
        color = EtiquetaTexto,
        maxLines = 1,
        modifier = modifier
            .background(EtiquetaFondo, CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

enum class TipoInsignia { EXITO, ERROR, NEUTRO }

/** Estado de un pedido o pago: verde, rojo o neutro */
@Composable
fun Insignia(texto: String, tipo: TipoInsignia, modifier: Modifier = Modifier) {
    val (fondo, color) = when (tipo) {
        TipoInsignia.EXITO -> ExitoFondo to WhatsApp
        TipoInsignia.ERROR -> ErrorFondo to Primario
        TipoInsignia.NEUTRO -> Suave to TextoSecundario
    }
    Text(
        text = texto,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        modifier = modifier
            .background(fondo, CircleShape)
            .padding(horizontal = 12.dp, vertical = 5.dp),
    )
}

/** Opción seleccionable (categorías, regiones, orden…). Seleccionada = café oscuro. */
@Composable
fun Pildora(texto: String, seleccionada: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        style = MaterialTheme.typography.labelMedium,
        color = if (seleccionada) Fondo else Texto,
        maxLines = 1,
        modifier = modifier
            .clip(CircleShape)
            .background(if (seleccionada) Texto else Superficie)
            .border(1.dp, if (seleccionada) Texto else Linea, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
    )
}

/** Campo de texto con el estilo de la web (borde crema, esquinas de 14 dp). */
@Composable
fun CampoTexto(
    valor: String,
    alCambiar: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    teclado: KeyboardType = KeyboardType.Text,
    esPassword: Boolean = false,
    lineas: Int = 1,
    ayuda: String? = null,
    error: String? = null,
) {
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        singleLine = lineas == 1,
        minLines = lineas,
        isError = error != null,
        supportingText = (error ?: ayuda)?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        visualTransformation = if (esPassword) PasswordVisualTransformation() else VisualTransformation.None,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Superficie,
            unfocusedContainerColor = Superficie,
            unfocusedBorderColor = Linea,
            focusedBorderColor = Texto,
            focusedLabelColor = Texto,
            cursorColor = Texto,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

/** Barra de arriba de las pantallas internas, con flecha para regresar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior(titulo: String, onVolver: (() -> Unit)? = null) {
    Column {
        CenterAlignedTopAppBar(
            title = { Text(titulo, style = MaterialTheme.typography.titleMedium) },
            navigationIcon = {
                if (onVolver != null) {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                }
            },
            // Los márgenes del sistema (barra de estado) ya los pone el Scaffold principal
            windowInsets = WindowInsets(0, 0, 0, 0),
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Superficie),
        )
        HorizontalDivider(color = Linea)
    }
}

/** Foto desde una URL con fondo crema mientras carga (o si no hay foto). */
@Composable
fun FotoRemota(
    url: String?,
    descripcion: String?,
    modifier: Modifier = Modifier,
    esquinas: Dp = 18.dp,
    textoSinFoto: String = "Foto",
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(esquinas))
            .background(Suave),
    ) {
        Text(textoSinFoto, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = descripcion,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/** Círculo con la inicial (avatar cuando no hay foto) */
@Composable
fun Inicial(texto: String, tamano: Dp = 40.dp, colorFondo: Color = EtiquetaFondo) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(tamano)
            .background(colorFondo, CircleShape),
    ) {
        Text(
            text = texto.trim().take(1).uppercase().ifEmpty { "?" },
            fontFamily = FuenteTitulos,
            style = MaterialTheme.typography.titleMedium,
            color = EtiquetaTexto,
            textAlign = TextAlign.Center,
        )
    }
}

/** Fila "etiqueta ........ valor" (ficha técnica, totales) */
@Composable
fun FilaDato(etiqueta: String, valor: String, modifier: Modifier = Modifier, destacado: Boolean = false) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
    ) {
        Text(
            etiqueta,
            style = if (destacado) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (destacado) Texto else TextoSecundario,
            modifier = Modifier.weight(1f),
        )
        Text(
            valor,
            style = if (destacado) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = Texto,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.3f),
        )
    }
}

/** Tarjeta blanca con borde (secciones de detalle, checkout, pedido) */
@Composable
fun Tarjeta(modifier: Modifier = Modifier, contenido: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Superficie)
            .border(1.dp, Linea, RoundedCornerShape(18.dp))
            .padding(16.dp),
        content = contenido,
    )
}