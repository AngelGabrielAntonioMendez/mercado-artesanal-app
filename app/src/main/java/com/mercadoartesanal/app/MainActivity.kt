package com.mercadoartesanal.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mercadoartesanal.app.ui.navegacion.NavegacionApp
import com.mercadoartesanal.app.ui.theme.MercadoArtesanalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Íconos oscuros en la barra de estado (nuestro fondo es crema, aunque el teléfono esté en modo oscuro)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            MercadoArtesanalTheme {
                NavegacionApp()
            }
        }
    }
}