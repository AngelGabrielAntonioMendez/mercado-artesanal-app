package com.mercadoartesanal.app.ui.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mercadoartesanal.app.ui.theme.Linea
import com.mercadoartesanal.app.ui.theme.Primario
import com.mercadoartesanal.app.ui.theme.SobrePrimario
import com.mercadoartesanal.app.ui.theme.SobreWhatsApp
import com.mercadoartesanal.app.ui.theme.Superficie
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.WhatsApp

/*
 * Los 3 botones de la web (BotonBase.vue):
 *  - Comprar (rojo barro): SOLO para comprar / pagar.
 *  - WhatsApp (verde): SOLO para contactar por WhatsApp.
 *  - Secundario (crema con borde): todo lo demás.
 * Son "píldoras" de 44 dp de alto, o 52 dp si grande = true.
 */

@Composable
private fun BotonPildora(
    texto: String,
    onClick: () -> Unit,
    fondo: Color,
    colorTexto: Color,
    modifier: Modifier,
    enabled: Boolean,
    cargando: Boolean,
    grande: Boolean,
    borde: BorderStroke? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !cargando,
        shape = CircleShape,
        border = borde,
        colors = ButtonDefaults.buttonColors(
            containerColor = fondo,
            contentColor = colorTexto,
            disabledContainerColor = fondo.copy(alpha = 0.55f),
            disabledContentColor = colorTexto.copy(alpha = 0.8f),
        ),
        contentPadding = PaddingValues(horizontal = 24.dp),
        modifier = modifier
            .heightIn(min = if (grande) 52.dp else 44.dp)
            .then(if (grande) Modifier.fillMaxWidth() else Modifier),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (cargando) {
                CircularProgressIndicator(
                    color = colorTexto,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(texto, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun BotonComprar(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cargando: Boolean = false,
    grande: Boolean = false,
) = BotonPildora(texto, onClick, Primario, SobrePrimario, modifier, enabled, cargando, grande)

@Composable
fun BotonWhatsApp(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cargando: Boolean = false,
    grande: Boolean = false,
) = BotonPildora(texto, onClick, WhatsApp, SobreWhatsApp, modifier, enabled, cargando, grande)

@Composable
fun BotonSecundario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cargando: Boolean = false,
    grande: Boolean = false,
) = BotonPildora(
    texto, onClick, Superficie, Texto, modifier, enabled, cargando, grande,
    borde = BorderStroke(1.dp, Linea),
)