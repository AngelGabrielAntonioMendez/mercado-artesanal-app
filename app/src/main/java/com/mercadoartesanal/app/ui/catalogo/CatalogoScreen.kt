package com.mercadoartesanal.app.ui.catalogo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mercadoartesanal.app.data.modelos.Comunidad
import com.mercadoartesanal.app.data.modelos.FiltrosProductos
import com.mercadoartesanal.app.data.modelos.ModoVenta
import com.mercadoartesanal.app.data.modelos.REGIONES
import com.mercadoartesanal.app.ui.componentes.BotonComprar
import com.mercadoartesanal.app.ui.componentes.BotonSecundario
import com.mercadoartesanal.app.ui.componentes.EstadoCarga
import com.mercadoartesanal.app.ui.componentes.EstadoVacio
import com.mercadoartesanal.app.ui.componentes.MensajeError
import com.mercadoartesanal.app.ui.componentes.Pildora
import com.mercadoartesanal.app.ui.componentes.TarjetaProducto
import com.mercadoartesanal.app.ui.theme.Fondo
import com.mercadoartesanal.app.ui.theme.Primario
import com.mercadoartesanal.app.ui.theme.Suave
import com.mercadoartesanal.app.ui.theme.Texto
import com.mercadoartesanal.app.ui.theme.TextoSecundario

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogoScreen(vm: CatalogoViewModel, irAProducto: (slug: String) -> Unit) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    var texto by rememberSaveable { mutableStateOf(estado.filtros.q.orEmpty()) }
    var mostrarFiltros by rememberSaveable { mutableStateOf(false) }
    val grid = rememberLazyGridState()
    val foco = LocalFocusManager.current

    // Scroll infinito: cuando se ven los últimos 4 elementos, pide la siguiente página
    val cercaDelFinal by remember {
        derivedStateOf {
            val ultimo = grid.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            ultimo >= grid.layoutInfo.totalItemsCount - 4
        }
    }
    LaunchedEffect(cercaDelFinal, estado.productos.size) {
        if (cercaDelFinal) vm.cargarMas()
    }

    PullToRefreshBox(
        isRefreshing = estado.cargando && estado.productos.isNotEmpty(),
        onRefresh = vm::cargar,
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            state = grid,
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            filaCompleta {
                Encabezado(
                    texto = texto,
                    alCambiarTexto = { texto = it },
                    alBuscar = {
                        foco.clearFocus()
                        vm.buscar(texto)
                    },
                    alLimpiarTexto = {
                        texto = ""
                        vm.buscar("")
                    },
                )
            }

            filaCompleta {
                BarraCategorias(
                    estado = estado,
                    alElegir = vm::elegirCategoria,
                    alAbrirFiltros = { mostrarFiltros = true },
                )
            }

            when {
                estado.cargando && estado.productos.isEmpty() -> filaCompleta {
                    EstadoCarga("Cargando piezas del catálogo…")
                }

                estado.error != null -> filaCompleta {
                    MensajeError(estado.error!!, onReintentar = vm::cargar)
                }

                estado.productos.isEmpty() -> filaCompleta {
                    EstadoVacio(
                        titulo = "No encontramos piezas con estos filtros",
                        texto = "Prueba cambiando la región, la categoría o quitando la búsqueda.",
                        textoBoton = "Ver todas las piezas",
                        onBoton = {
                            texto = ""
                            vm.limpiarFiltros()
                        },
                    )
                }

                else -> {
                    filaCompleta {
                        val t = estado.total
                        Text(
                            "$t ${if (t == 1) "pieza artesanal encontrada" else "piezas artesanales encontradas"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextoSecundario,
                        )
                    }
                    items(estado.productos, key = { it.id }) { producto ->
                        TarjetaProducto(producto, onClick = { irAProducto(producto.slug) })
                    }
                    if (estado.cargandoMas) {
                        filaCompleta { EstadoCarga("Cargando más piezas…") }
                    }
                }
            }
        }
    }

    if (mostrarFiltros) {
        HojaFiltros(
            filtros = estado.filtros,
            comunidades = estado.comunidades,
            alCerrar = { mostrarFiltros = false },
            alAplicar = { region, comunidad, modo, orden ->
                mostrarFiltros = false
                vm.aplicarFiltros(region, comunidad, modo, orden)
            },
            alLimpiar = {
                mostrarFiltros = false
                texto = ""
                vm.limpiarFiltros()
            },
        )
    }
}

/** Un elemento que ocupa las 2 columnas de la cuadrícula */
private fun LazyGridScope.filaCompleta(contenido: @Composable () -> Unit) {
    item(span = { GridItemSpan(maxLineSpan) }) { contenido() }
}

@Composable
private fun Encabezado(
    texto: String,
    alCambiarTexto: (String) -> Unit,
    alBuscar: () -> Unit,
    alLimpiarTexto: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Mercado Artesanal", style = MaterialTheme.typography.titleLarge, color = Texto)

        OutlinedTextField(
            value = texto,
            onValueChange = alCambiarTexto,
            placeholder = { Text("Buscar barro negro, textiles, alebrijes…") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (texto.isNotEmpty()) {
                    IconButton(onClick = alLimpiarTexto) {
                        Icon(Icons.Filled.Close, contentDescription = "Borrar búsqueda")
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { alBuscar() }),
            shape = CircleShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Suave,
                unfocusedContainerColor = Suave,
                unfocusedBorderColor = Suave,
                focusedBorderColor = Texto,
                cursorColor = Texto,
                unfocusedPlaceholderColor = TextoSecundario,
                focusedPlaceholderColor = TextoSecundario,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        // "Hero" de la web
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 8.dp),
        ) {
            Text("TIERRA VIVA, ARTE INMORTAL", style = MaterialTheme.typography.labelMedium, color = Primario)
            Text("Oaxaca y sus Maestros Artesanos", style = MaterialTheme.typography.headlineLarge, color = Texto)
            Text(
                "Cada pieza cuenta la historia de una comunidad. Compra directa a talleres " +
                        "familiares con precio justo y origen certificado.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextoSecundario,
            )
        }
    }
}

@Composable
private fun BarraCategorias(estado: EstadoCatalogo, alElegir: (String?) -> Unit, alAbrirFiltros: () -> Unit) {
    val f = estado.filtros
    val filtrosExtra = listOfNotNull(f.region, f.comunidad, f.modo).size + if (f.orden != "recientes") 1 else 0

    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Pildora(
                texto = if (filtrosExtra > 0) "Filtros ($filtrosExtra)" else "Filtros",
                seleccionada = filtrosExtra > 0,
                onClick = alAbrirFiltros,
            )
        }
        item { Pildora("Todas", f.categoria == null, onClick = { alElegir(null) }) }
        items(estado.categorias, key = { it.slug }) { categoria ->
            Pildora(categoria.nombre, f.categoria == categoria.slug, onClick = { alElegir(categoria.slug) })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun HojaFiltros(
    filtros: FiltrosProductos,
    comunidades: List<Comunidad>,
    alCerrar: () -> Unit,
    alAplicar: (region: String?, comunidad: Long?, modo: String?, orden: String) -> Unit,
    alLimpiar: () -> Unit,
) {
    // Copias locales: solo se aplican al tocar "Ver resultados"
    var region by remember { mutableStateOf(filtros.region) }
    var comunidad by remember { mutableStateOf(filtros.comunidad) }
    var modo by remember { mutableStateOf(filtros.modo) }
    var orden by remember { mutableStateOf(filtros.orden) }

    val comunidadesVisibles = if (region == null) comunidades else comunidades.filter { it.region == region }

    ModalBottomSheet(
        onDismissRequest = alCerrar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Fondo,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Tune, contentDescription = null, tint = Texto)
                Text("Filtros", style = MaterialTheme.typography.headlineSmall, color = Texto)
            }

            GrupoOpciones("Región") {
                Pildora("Todas", region == null, onClick = { region = null; comunidad = null })
                REGIONES.forEach { r ->
                    Pildora(r, region == r, onClick = { region = r; comunidad = null })
                }
            }

            if (comunidadesVisibles.isNotEmpty()) {
                GrupoOpciones("Comunidad") {
                    Pildora("Todas", comunidad == null, onClick = { comunidad = null })
                    comunidadesVisibles.forEach { c ->
                        Pildora(c.nombre, comunidad == c.id, onClick = { comunidad = c.id })
                    }
                }
            }

            GrupoOpciones("Tipo de venta") {
                Pildora("Todos", modo == null, onClick = { modo = null })
                Pildora("Precio fijo (compra en línea)", modo == ModoVenta.FIJO, onClick = { modo = ModoVenta.FIJO })
                Pildora("Precio a tratar (WhatsApp)", modo == ModoVenta.TRATAR, onClick = { modo = ModoVenta.TRATAR })
            }

            GrupoOpciones("Ordenar por") {
                Pildora("Más recientes", orden == "recientes", onClick = { orden = "recientes" })
                Pildora("Menor precio", orden == "precio_asc", onClick = { orden = "precio_asc" })
                Pildora("Mayor precio", orden == "precio_desc", onClick = { orden = "precio_desc" })
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BotonSecundario("Limpiar", alLimpiar, modifier = Modifier.weight(1f))
                BotonComprar(
                    "Ver resultados",
                    onClick = { alAplicar(region, comunidad, modo, orden) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GrupoOpciones(titulo: String, opciones: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(titulo, style = MaterialTheme.typography.titleSmall, color = Texto)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) { opciones() }
    }
}