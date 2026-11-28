package com.mercadoartesanal.app.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mercadoartesanal.app.ui.componentes.BarraSuperior
import com.mercadoartesanal.app.ui.componentes.BotonComprar
import com.mercadoartesanal.app.ui.componentes.CampoTexto
import com.mercadoartesanal.app.ui.componentes.MensajeError
import com.mercadoartesanal.app.ui.componentes.Tarjeta
import com.mercadoartesanal.app.ui.theme.Primario
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario

@Composable
private fun FormularioAuth(
    titulo: String,
    subtitulo: String,
    onVolver: () -> Unit,
    contenido: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        BarraSuperior(titulo = "", onVolver = onVolver)
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 24.dp),
        ) {
            Text("Mercado Artesanal", style = MaterialTheme.typography.titleMedium, color = Primario)
            Text(titulo, style = MaterialTheme.typography.headlineLarge, color = Texto)
            Text(subtitulo, style = MaterialTheme.typography.bodyLarge, color = TextoSecundario)
            Tarjeta {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { contenido() }
            }
        }
    }
}

@Composable
fun LoginScreen(
    vm: AuthViewModel,
    alEntrar: () -> Unit,
    irARegistro: () -> Unit,
    onVolver: () -> Unit,
) {
    FormularioAuth(
        titulo = "Inicia sesión",
        subtitulo = "Para comprar y ver tus pedidos.",
        onVolver = onVolver,
    ) {
        CampoTexto(vm.email, { vm.email = it }, "Correo electrónico", teclado = KeyboardType.Email)
        CampoTexto(vm.password, { vm.password = it }, "Contraseña", teclado = KeyboardType.Password, esPassword = true)

        vm.error?.let { MensajeError(it) }

        BotonComprar(
            texto = "Entrar",
            onClick = { vm.iniciarSesion(alEntrar) },
            cargando = vm.cargando,
            grande = true,
        )
        TextButton(onClick = { vm.limpiarError(); irARegistro() }) {
            Text("¿No tienes cuenta? Crea una", color = Texto, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun RegistroScreen(
    vm: AuthViewModel,
    alEntrar: () -> Unit,
    irALogin: () -> Unit,
    onVolver: () -> Unit,
) {
    FormularioAuth(
        titulo = "Crea tu cuenta",
        subtitulo = "Compra directo a los talleres de Oaxaca.",
        onVolver = onVolver,
    ) {
        CampoTexto(vm.nombre, { vm.nombre = it }, "Nombre completo")
        CampoTexto(vm.email, { vm.email = it }, "Correo electrónico", teclado = KeyboardType.Email)
        CampoTexto(
            vm.telefono, { vm.telefono = it }, "Teléfono (opcional)",
            teclado = KeyboardType.Phone, ayuda = "Solo dígitos, 10 a 15",
        )
        CampoTexto(
            vm.password, { vm.password = it }, "Contraseña",
            teclado = KeyboardType.Password, esPassword = true, ayuda = "Mínimo 8 caracteres",
        )

        vm.error?.let { MensajeError(it) }

        BotonComprar(
            texto = "Crear cuenta",
            onClick = { vm.registrarse(alEntrar) },
            cargando = vm.cargando,
            grande = true,
        )
        TextButton(onClick = { vm.limpiarError(); irALogin() }) {
            Text("¿Ya tienes cuenta? Inicia sesión", color = Texto, style = MaterialTheme.typography.labelLarge)
        }
    }
}