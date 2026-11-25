package com.mercadoartesanal.app.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mercadoartesanal.app.ui.theme.ErrorFondo
import com.mercadoartesanal.app.ui.theme.Primario
import com.mercadoartesanal.app.ui.theme.Suave
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario

// Los 3 estados de toda pantalla que carga datos (igual que EstadoCarga.vue y MensajeError.vue)

@Composable
fun EstadoCarga(texto: String = "Cargando…", modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
    ) {
        CircularProgressIndicator(color = Primario, strokeWidth = 3.dp, modifier = Modifier.size(32.dp))
        Text(texto, style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
    }
}

@Composable
fun MensajeError(mensaje: String, modifier: Modifier = Modifier, onReintentar: (() -> Unit)? = null) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .background(ErrorFondo, RoundedCornerShape(14.dp))
            .padding(16.dp),
    ) {
        Text(mensaje, style = MaterialTheme.typography.bodyMedium, color = Primario)
        if (onReintentar != null) {
            BotonSecundario(texto = "Reintentar", onClick = onReintentar)
        }
    }
}

@Composable
fun EstadoVacio(
    titulo: String,
    texto: String,
    modifier: Modifier = Modifier,
    textoBoton: String? = null,
    onBoton: () -> Unit = {},
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .background(Suave, RoundedCornerShape(18.dp))
            .padding(horizontal = 20.dp, vertical = 32.dp),
    ) {
        Text(titulo, style = MaterialTheme.typography.titleLarge, color = Texto, textAlign = TextAlign.Center)
        Text(texto, style = MaterialTheme.typography.bodyMedium, color = TextoSecundario, textAlign = TextAlign.Center)
        if (textoBoton != null) {
            BotonSecundario(texto = textoBoton, onClick = onBoton, modifier = Modifier.padding(top = 6.dp))
        }
    }
}