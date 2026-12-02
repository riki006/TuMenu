package com.example.wsanrdoid.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.wsanrdoid.data.model.Promocion
import com.example.wsanrdoid.ui.viewmodel.PromocionesViewModel
import com.example.wsanrdoid.ui.viewmodel.EnvioPromocionViewModel
import androidx.compose.ui.window.DialogProperties

private val FondoPromociones = Color(0xFFFDF8F3)
private val NaranjaPromociones = Color(0xFFFF6900)
private val CafePromociones = Color(0xFF382419)
private val GrisPromociones = Color(0xFF85766E)
private val NaranjaClaroPromociones = Color(0xFFFFEDDF)
private val VerdePromociones = Color(0xFF2E9B72)
private val RojoPromociones = Color(0xFFD84335)
private val AzulPromociones = Color(0xFF2563EB)

private const val URL_PROMOCIONES =
    "http://10.103.237.126/tu_menu/"

private fun urlImagenPromocion(imagen: String?): String? {
    val ruta = imagen?.trim()

    if (ruta.isNullOrBlank() ||
        ruta.equals("null", ignoreCase = true)
    ) {
        return null
    }

    return when {
        ruta.startsWith("http://") ||
                ruta.startsWith("https://") -> ruta

        ruta.startsWith("/tu_menu/") ->
            URL_PROMOCIONES.removeSuffix("/tu_menu/") + ruta

        ruta.startsWith("tu_menu/") ->
            URL_PROMOCIONES.removeSuffix("tu_menu/") + ruta

        else ->
            URL_PROMOCIONES + ruta.trimStart('/')
    }
}

private fun formatearFechaPromocion(fecha: String): String {
    return try {
        val partes = fecha.take(10).split("-")

        if (partes.size == 3) {
            "${partes[2]}/${partes[1]}/${partes[0]}"
        } else {
            fecha
        }
    } catch (e: Exception) {
        fecha
    }
}

private fun colorEstadoPromocion(promocion: Promocion): Color {
    return when {
        promocion.estaInactiva -> GrisPromociones
        promocion.estaVencida -> RojoPromociones
        promocion.estaProgramada -> AzulPromociones
        promocion.estaVigente -> VerdePromociones
        else -> GrisPromociones
    }
}

// =====================================================
// PANTALLA PRINCIPAL
// =====================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionPromocionesScreen(
    token: String,
    onVolver: () -> Unit,
    onAgregar: (() -> Unit)? = null,
    onEditar: ((Promocion) -> Unit)? = null,
    promocionesViewModel: PromocionesViewModel = viewModel()
) {
    val vm = promocionesViewModel
    val envio: EnvioPromocionViewModel = viewModel(key = "envio_promociones_admin")
    LaunchedEffect(token) { envio.configurarSesion(token) }
    val panelEnvio = envio.promocionSeleccionada != null


    var promocionParaEliminar by remember {
        mutableStateOf<Promocion?>(null)
    }

    var mostrarDetalle by remember {
        mutableStateOf(false)
    }

    var mostrarFiltroEstado by remember {
        mutableStateOf(false)
    }

    val habilitado =
        vm.promocionesCargadas &&
                !vm.ocupado &&
                !vm.requiereIniciarSesion && !panelEnvio && !envio.ocupado

    // Configurar la sesión sin limpiar el ViewModel
    // cuando se navega hacia el formulario.

    LaunchedEffect(token) {
        promocionParaEliminar = null
        mostrarDetalle = false

        vm.configurarSesion(
            token = token,
            esAdministrador = true
        )
    }

    // La limpieza del ViewModel se realizará
    // desde AdminScreen al abandonar el módulo.

    BackHandler(enabled = true) {
        if (!vm.procesando && !envio.ocupado) {
            when {
                panelEnvio -> envio.cerrarEnvio()
                mostrarDetalle -> {
                    mostrarDetalle = false
                    vm.cerrarDetalle()
                }

                promocionParaEliminar != null -> {
                    promocionParaEliminar = null
                }

                else -> {
                    onVolver()
                }
            }
        }
    }

    Scaffold(
        containerColor = FondoPromociones,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Gestionar promociones",
                        color = CafePromociones,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onVolver,
                        enabled = !vm.procesando && !panelEnvio && !envio.ocupado
                    ) {
                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = CafePromociones
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            vm.actualizarPromociones()
                        },
                        enabled =
                            !vm.ocupado &&
                                    !vm.requiereIniciarSesion
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar",
                            tint = NaranjaPromociones
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = FondoPromociones
                )
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 30.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // ==========================================
            // RESUMEN
            // ==========================================

            item {
                Text(
                    text = "Resumen de promociones",
                    color = CafePromociones,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                ResumenPromocionesAdmin(vm = vm)
            }

            // ==========================================
            // NUEVA PROMOCION
            // ==========================================

            item {
                Button(
                    onClick = {
                        onAgregar?.invoke()
                    },
                    enabled = habilitado && onAgregar != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NaranjaPromociones,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = "Nueva promoción",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (onAgregar == null) {
                    Text(
                        text = "El registro de promociones todavía no está disponible.",
                        color = GrisPromociones,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }

            // ==========================================
            // MENSAJES
            // ==========================================

            vm.mensaje?.let { mensaje ->
                item {
                    MensajePromocionesAdmin(
                        mensaje = mensaje,
                        esError = false,
                        onCerrar = {
                            vm.limpiarMensaje()
                        }
                    )
                }
            }

            vm.mensajeError?.let { error ->
                item {
                    MensajePromocionesAdmin(
                        mensaje = error,
                        esError = true,
                        onCerrar = {
                            vm.limpiarError()
                        }
                    )
                }
            }

            // ==========================================
            // SESION NO DISPONIBLE
            // ==========================================

            if (vm.requiereIniciarSesion) {

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = RojoPromociones,
                                modifier = Modifier.size(48.dp)
                            )

                            Text(
                                text = "Sesión no disponible",
                                color = CafePromociones,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Regresa al panel, cierra sesión e inicia sesión nuevamente como administrador.",
                                color = GrisPromociones,
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )

                            Button(
                                onClick = onVolver,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NaranjaPromociones
                                )
                            ) {
                                Text("Regresar al panel")
                            }
                        }
                    }
                }

            } else {

                // ======================================
                // BUSCADOR
                // ======================================

                item {
                    OutlinedTextField(
                        value = vm.busqueda,
                        onValueChange = {
                            vm.cambiarBusqueda(it)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !vm.procesando,
                        placeholder = {
                            Text(
                                text = "Buscar promociones...",
                                fontSize = 14.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = NaranjaPromociones
                            )
                        },
                        trailingIcon = {
                            if (vm.busqueda.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        vm.cambiarBusqueda("")
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Limpiar búsqueda"
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NaranjaPromociones,
                            unfocusedBorderColor = GrisPromociones,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            cursorColor = NaranjaPromociones
                        )
                    )
                }

                // ======================================
                // FILTROS POR TIPO
                // ======================================

                item {
                    Text(
                        text = "Tipo de promoción",
                        color = CafePromociones,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(6.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FiltroTipoPromocion(
                            titulo = "Todas",
                            seleccionado = vm.filtroTipo == "todas",
                            habilitado = !vm.procesando,
                            onClick = {
                                vm.cambiarFiltroTipo("todas")
                            }
                        )

                        FiltroTipoPromocion(
                            titulo = "Públicas",
                            seleccionado = vm.filtroTipo == "publicas",
                            habilitado = !vm.procesando,
                            onClick = {
                                vm.cambiarFiltroTipo("publicas")
                            }
                        )

                        FiltroTipoPromocion(
                            titulo = "Exclusivas",
                            seleccionado = vm.filtroTipo == "exclusivas",
                            habilitado = !vm.procesando,
                            onClick = {
                                vm.cambiarFiltroTipo("exclusivas")
                            }
                        )
                    }
                }

                // ======================================
                // FILTRO POR ESTADO
                // ======================================

                item {
                    val estadoVisible = when (vm.filtroEstado) {
                        "vigente" -> "Vigentes"
                        "programada" -> "Programadas"
                        "vencida" -> "Vencidas"
                        "inactiva" -> "Inactivas"
                        else -> "Todos los estados"
                    }

                    Column {
                        Text(
                            text = "Estado de la promoción",
                            color = CafePromociones,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(8.dp))

                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = {
                                    mostrarFiltroEstado = true
                                },
                                enabled = !vm.procesando,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = CafePromociones
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FilterList,
                                    contentDescription = null,
                                    tint = NaranjaPromociones
                                )

                                Spacer(Modifier.width(8.dp))

                                Text(
                                    text = estadoVisible,
                                    modifier = Modifier.weight(1f)
                                )

                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Seleccionar estado"
                                )
                            }

                            DropdownMenu(
                                expanded = mostrarFiltroEstado,
                                onDismissRequest = {
                                    mostrarFiltroEstado = false
                                }
                            ) {
                                listOf(
                                    "todos" to "Todos los estados",
                                    "vigente" to "Vigentes",
                                    "programada" to "Programadas",
                                    "vencida" to "Vencidas",
                                    "inactiva" to "Inactivas"
                                ).forEach { (valor, nombre) ->

                                    DropdownMenuItem(
                                        text = {
                                            Text(nombre)
                                        },
                                        onClick = {
                                            vm.cambiarFiltroEstado(valor)
                                            mostrarFiltroEstado = false
                                        },
                                        trailingIcon = {
                                            if (vm.filtroEstado == valor) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = NaranjaPromociones
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // ======================================
                // RESULTADOS Y LIMPIAR FILTROS
                // ======================================

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${vm.totalFiltradas} de ${vm.totalPromociones} promociones",
                            color = GrisPromociones,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )

                        if (
                            vm.busqueda.isNotBlank() ||
                            vm.filtroTipo != "todas" ||
                            vm.filtroEstado != "todos"
                        ) {
                            TextButton(
                                onClick = {
                                    vm.limpiarFiltros()
                                },
                                enabled = !vm.procesando
                            ) {
                                Text(
                                    text = "Limpiar filtros",
                                    color = NaranjaPromociones,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                // ======================================
                // ESTADO DEL LISTADO
                // ======================================

                when {

                    vm.cargando -> {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment =
                                    Alignment.CenterHorizontally,
                                verticalArrangement =
                                    Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = NaranjaPromociones
                                )

                                Text(
                                    text = "Cargando promociones...",
                                    color = GrisPromociones,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    !vm.promocionesCargadas -> {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment =
                                        Alignment.CenterHorizontally,
                                    verticalArrangement =
                                        Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ErrorOutline,
                                        contentDescription = null,
                                        tint = RojoPromociones,
                                        modifier = Modifier.size(48.dp)
                                    )

                                    Text(
                                        text = "No se pudieron cargar las promociones",
                                        color = CafePromociones,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )

                                    Text(
                                        text = vm.mensajeError
                                            ?: "Comprueba tu conexión e inténtalo nuevamente.",
                                        color = GrisPromociones,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center
                                    )

                                    Button(
                                        onClick = {
                                            vm.actualizarPromociones()
                                        },
                                        enabled = !vm.ocupado,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = NaranjaPromociones
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = null
                                        )

                                        Spacer(Modifier.width(8.dp))

                                        Text("Reintentar")
                                    }
                                }
                            }
                        }
                    }

                    vm.promocionesFiltradas.isEmpty() -> {
                        item {
                            EstadoVacioPromociones(
                                hayPromociones = vm.promociones.isNotEmpty(),
                                onLimpiarFiltros = {
                                    vm.limpiarFiltros()
                                }
                            )
                        }
                    }

                    else -> {
                        items(
                            items = vm.promocionesFiltradas,
                            key = {
                                it.id_promocion
                            }
                        ) { promocion ->

                            TarjetaPromocionAdmin(
                                promocion = promocion,
                                habilitado = habilitado,
                                procesando = vm.estaProcesando(
                                    promocion.id_promocion
                                ),
                                puedeEditar = onEditar != null,
                                onDetalle = {
                                    mostrarDetalle = true
                                    vm.abrirDetalle(promocion)
                                },
                                onEditar = {
                                    onEditar?.invoke(promocion)
                                },
                                onEliminar = {
                                    promocionParaEliminar = promocion
                                },
                                puedeEnviar = !envio.requiereIniciarSesion && !envio.accesoDenegado,
                                onEnviar = { envio.prepararEnvio(promocion) }
                            )
                        }
                    }
                }
            }
        }
    }

    // ==========================================
    // DIALOGO DE DETALLE
    // ==========================================

    if (panelEnvio) {
        PanelEnvioPromocionAdmin(envio)
    }

    if (mostrarDetalle) {
        DetallePromocionAdminDialog(
            promocion = vm.promocionSeleccionada,
            cargando = vm.cargandoDetalle,
            error = vm.errorDetalle,
            onCerrar = {
                mostrarDetalle = false
                vm.cerrarDetalle()
            }
        )
    }

    // ==========================================
    // CONFIRMAR ELIMINACION
    // ==========================================

    promocionParaEliminar?.let { promocion ->

        ConfirmarEliminarPromocionDialog(
            promocion = promocion,
            habilitado = habilitado,
            onCancelar = {
                promocionParaEliminar = null
            },
            onConfirmar = {
                promocionParaEliminar = null
                vm.eliminarPromocion(promocion)
            }
        )
    }
}

// =====================================================
// RESUMEN DE PROMOCIONES
// =====================================================

@Composable
private fun ResumenPromocionesAdmin(
    vm: PromocionesViewModel
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TarjetaEstadisticaPromocion(
                titulo = "Total",
                cantidad = vm.totalPromociones,
                icono = Icons.Default.LocalOffer,
                color = NaranjaPromociones,
                modifier = Modifier.weight(1f)
            )

            TarjetaEstadisticaPromocion(
                titulo = "Vigentes",
                cantidad = vm.totalVigentes,
                icono = Icons.Default.CheckCircle,
                color = VerdePromociones,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TarjetaEstadisticaPromocion(
                titulo = "Programadas",
                cantidad = vm.totalProgramadas,
                icono = Icons.Default.DateRange,
                color = AzulPromociones,
                modifier = Modifier.weight(1f)
            )

            TarjetaEstadisticaPromocion(
                titulo = "No vigentes",
                cantidad = vm.totalNoVigentes,
                icono = Icons.Default.AccessTime,
                color = RojoPromociones,
                modifier = Modifier.weight(1f)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = vm.totalPublicas.toString(),
                        color = NaranjaPromociones,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Públicas",
                        color = GrisPromociones,
                        fontSize = 12.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .width(1.dp)
                        .background(NaranjaClaroPromociones)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = vm.totalExclusivas.toString(),
                        color = AzulPromociones,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Exclusivas",
                        color = GrisPromociones,
                        fontSize = 12.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .width(1.dp)
                        .background(NaranjaClaroPromociones)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = vm.totalInactivas.toString(),
                        color = RojoPromociones,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Inactivas",
                        color = GrisPromociones,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

// =====================================================
// TARJETA DE ESTADISTICA
// =====================================================

@Composable
private fun TarjetaEstadisticaPromocion(
    titulo: String,
    cantidad: Int,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(23.dp)
                )
            }

            Spacer(Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = cantidad.toString(),
                    color = CafePromociones,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = titulo,
                    color = GrisPromociones,
                    fontSize = 12.sp
                )
            }
        }
    }
}

// =====================================================
// FILTRO DE TIPO
// =====================================================

@Composable
private fun FiltroTipoPromocion(
    titulo: String,
    seleccionado: Boolean,
    habilitado: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = seleccionado,
        onClick = onClick,
        enabled = habilitado,
        label = {
            Text(
                text = titulo,
                fontSize = 13.sp,
                fontWeight = if (seleccionado) {
                    FontWeight.Bold
                } else {
                    FontWeight.Normal
                }
            )
        },
        leadingIcon = if (seleccionado) {
            {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
            }
        } else {
            null
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = NaranjaClaroPromociones,
            selectedLabelColor = NaranjaPromociones,
            selectedLeadingIconColor = NaranjaPromociones,
            containerColor = Color.White,
            labelColor = CafePromociones
        )
    )
}

// =====================================================
// MENSAJES DE EXITO Y ERROR
// =====================================================

@Composable
private fun MensajePromocionesAdmin(
    mensaje: String,
    esError: Boolean,
    onCerrar: () -> Unit
) {
    val color = if (esError) {
        RojoPromociones
    } else {
        VerdePromociones
    }

    val fondo = if (esError) {
        Color(0xFFFFE9E6)
    } else {
        Color(0xFFE5F5EC)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = fondo
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (esError) {
                    Icons.Default.ErrorOutline
                } else {
                    Icons.Default.CheckCircle
                },
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )

            Spacer(Modifier.width(10.dp))

            Text(
                text = mensaje,
                color = color,
                fontSize = 13.sp,
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = onCerrar,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Cerrar mensaje",
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// =====================================================
// TARJETA DE PROMOCION
// =====================================================

@Composable
private fun TarjetaPromocionAdmin(
    promocion: Promocion,
    habilitado: Boolean,
    procesando: Boolean,
    puedeEditar: Boolean,
    onDetalle: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    puedeEnviar: Boolean,
    onEnviar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                ImagenPromocionAdmin(
                    imagen = promocion.imagen,
                    titulo = promocion.titulo,
                    modifier = Modifier.size(90.dp)
                )

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = promocion.titulo,
                        color = CafePromociones,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(
                            rememberScrollState()
                        ),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        EtiquetaEstadoPromocion(promocion)
                        EtiquetaTipoPromocion(promocion)
                    }

                    Text(
                        text = promocion.nombre_platillo
                            ?.takeIf {
                                it.isNotBlank()
                            }
                            ?: "Promoción general",
                        color = GrisPromociones,
                        fontSize = 12.sp
                    )
                }
            }

            Text(
                text = promocion.descripcion,
                color = CafePromociones,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                maxLines = 3,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )

            promocion.codigo_promocional
                ?.takeIf {
                    it.isNotBlank()
                }
                ?.let { codigo ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(NaranjaClaroPromociones)
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalOffer,
                            contentDescription = null,
                            tint = NaranjaPromociones,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            text = "Código: $codigo",
                            color = NaranjaPromociones,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    tint = GrisPromociones,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = "Desde: ${
                        formatearFechaPromocion(
                            promocion.fecha_inicio
                        )
                    }",
                    color = GrisPromociones,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "Hasta: ${
                        formatearFechaPromocion(
                            promocion.fecha_fin
                        )
                    }",
                    color = GrisPromociones,
                    fontSize = 12.sp
                )
            }

            HorizontalDivider(
                color = NaranjaClaroPromociones
            )

            // ======================================
            // VER DETALLES
            // ======================================

            OutlinedButton(
                onClick = onDetalle,
                enabled = habilitado,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = NaranjaPromociones
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Visibility,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(Modifier.width(8.dp))

                Text("Ver detalles")
            }

            if (promocion.estaActiva && promocion.estaVigente) {
                Button(
                    onClick = onEnviar,
                    enabled = habilitado && puedeEnviar,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = NaranjaPromociones)
                ) { Text("Enviar por correo") }
            }

            // ======================================
            // EDITAR Y ELIMINAR
            // ======================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onEditar,
                    enabled = habilitado && puedeEditar,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = NaranjaPromociones
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text("Editar")
                }

                OutlinedButton(
                    onClick = onEliminar,
                    enabled = habilitado && !procesando,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = RojoPromociones
                    )
                ) {
                    if (procesando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = RojoPromociones,
                            strokeWidth = 2.dp
                        )

                        Spacer(Modifier.width(6.dp))

                        Text("Procesando")

                    } else {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(Modifier.width(6.dp))

                        Text("Eliminar")
                    }
                }
            }
        }
    }
}

// =====================================================
// IMAGEN DE PROMOCION
// =====================================================

@Composable
private fun ImagenPromocionAdmin(
    imagen: String?,
    titulo: String,
    modifier: Modifier = Modifier
) {
    val url = urlImagenPromocion(imagen)

    var errorImagen by remember(url) {
        mutableStateOf(false)
    }

    var cargandoImagen by remember(url) {
        mutableStateOf(url != null)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(NaranjaClaroPromociones),
        contentAlignment = Alignment.Center
    ) {
        if (url != null && !errorImagen) {
            AsyncImage(
                model = url,
                contentDescription = titulo,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onLoading = {
                    cargandoImagen = true
                },
                onSuccess = {
                    cargandoImagen = false
                    errorImagen = false
                },
                onError = {
                    cargandoImagen = false
                    errorImagen = true
                }
            )

            if (cargandoImagen) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = NaranjaPromociones,
                    strokeWidth = 2.dp
                )
            }

        } else {
            Icon(
                imageVector = Icons.Default.LocalOffer,
                contentDescription = "Sin imagen promocional",
                tint = NaranjaPromociones,
                modifier = Modifier.size(38.dp)
            )
        }
    }
}

// =====================================================
// ETIQUETA DE ESTADO
// =====================================================

@Composable
private fun EtiquetaEstadoPromocion(
    promocion: Promocion
) {
    val color = colorEstadoPromocion(promocion)

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(
                horizontal = 8.dp,
                vertical = 5.dp
            )
    ) {
        Text(
            text = promocion.estadoVisible,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// =====================================================
// ETIQUETA DE TIPO
// =====================================================

@Composable
private fun EtiquetaTipoPromocion(
    promocion: Promocion
) {
    val color = if (promocion.esExclusiva) {
        AzulPromociones
    } else {
        NaranjaPromociones
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(
                horizontal = 8.dp,
                vertical = 5.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (promocion.esExclusiva) {
                Icons.Default.Lock
            } else {
                Icons.Default.Public
            },
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(12.dp)
        )

        Spacer(Modifier.width(4.dp))

        Text(
            text = promocion.tipoPromocion,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// =====================================================
// LISTADO VACIO
// =====================================================

@Composable
private fun EstadoVacioPromociones(
    hayPromociones: Boolean,
    onLimpiarFiltros: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 20.dp,
                vertical = 32.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(NaranjaClaroPromociones),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (hayPromociones) {
                    Icons.Default.Search
                } else {
                    Icons.Default.LocalOffer
                },
                contentDescription = null,
                tint = NaranjaPromociones,
                modifier = Modifier.size(42.dp)
            )
        }

        Text(
            text = if (hayPromociones) {
                "No se encontraron promociones"
            } else {
                "No hay promociones registradas"
            },
            color = CafePromociones,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            text = if (hayPromociones) {
                "No existen promociones que coincidan con la búsqueda o los filtros seleccionados."
            } else {
                "Las promociones del restaurante aparecerán en este apartado."
            },
            color = GrisPromociones,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        if (hayPromociones) {
            Button(
                onClick = onLimpiarFiltros,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NaranjaPromociones
                )
            ) {
                Text("Limpiar filtros")
            }
        }
    }
}

// =====================================================
// DIALOGO DE DETALLE DE PROMOCION
// =====================================================

@Composable
private fun DetallePromocionAdminDialog(
    promocion: Promocion?,
    cargando: Boolean,
    error: String?,
    onCerrar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = {
            Text(
                text = "Detalle de promoción",
                color = CafePromociones,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when {

                    cargando -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(30.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = NaranjaPromociones
                            )
                        }
                    }

                    error != null -> {
                        Text(
                            text = error,
                            color = RojoPromociones,
                            fontSize = 14.sp
                        )
                    }

                    promocion != null -> {
                        ImagenPromocionAdmin(
                            imagen = promocion.imagen,
                            titulo = promocion.titulo,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(170.dp)
                        )

                        Text(
                            text = promocion.titulo,
                            color = CafePromociones,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EtiquetaEstadoPromocion(promocion)
                            EtiquetaTipoPromocion(promocion)
                        }

                        HorizontalDivider()

                        CampoDetallePromocion(
                            titulo = "Descripción",
                            valor = promocion.descripcion
                        )

                        CampoDetallePromocion(
                            titulo = "Platillo asociado",
                            valor = promocion.nombre_platillo
                                ?.takeIf {
                                    it.isNotBlank()
                                }
                                ?: "Promoción general"
                        )

                        CampoDetallePromocion(
                            titulo = "Código promocional",
                            valor = promocion.codigo_promocional
                                ?.takeIf {
                                    it.isNotBlank()
                                }
                                ?: "Sin código"
                        )

                        CampoDetallePromocion(
                            titulo = "Condiciones",
                            valor = promocion.condiciones
                                ?.takeIf {
                                    it.isNotBlank()
                                }
                                ?: "Sin condiciones adicionales"
                        )

                        CampoDetallePromocion(
                            titulo = "Fecha de inicio",
                            valor = promocion.fecha_inicio
                        )

                        CampoDetallePromocion(
                            titulo = "Fecha de finalización",
                            valor = promocion.fecha_fin
                        )

                        CampoDetallePromocion(
                            titulo = "Activación",
                            valor = if (promocion.estaActiva) {
                                "Activada"
                            } else {
                                "Desactivada"
                            }
                        )

                        CampoDetallePromocion(
                            titulo = "Fecha de creación",
                            valor = promocion.fecha_creacion
                                ?: "No disponible"
                        )

                        CampoDetallePromocion(
                            titulo = "Última actualización",
                            valor = promocion.fecha_actualizacion
                                ?: "No disponible"
                        )
                    }

                    else -> {
                        Text(
                            text = "No hay información disponible.",
                            color = GrisPromociones
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onCerrar,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NaranjaPromociones
                )
            ) {
                Text("Cerrar")
            }
        },
        containerColor = FondoPromociones
    )
}

// =====================================================
// CAMPO DE DETALLE
// =====================================================

@Composable
private fun CampoDetallePromocion(
    titulo: String,
    valor: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = titulo,
            color = NaranjaPromociones,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = valor,
            color = CafePromociones,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
    }
}

// =====================================================
// CONFIRMACION DE ELIMINACION
// =====================================================

@Composable
private fun ConfirmarEliminarPromocionDialog(
    promocion: Promocion,
    habilitado: Boolean,
    onCancelar: () -> Unit,
    onConfirmar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        icon = {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = null,
                tint = RojoPromociones,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "¿Eliminar promoción?",
                color = CafePromociones,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "¿Estás seguro de que deseas eliminar esta promoción?",
                    color = CafePromociones
                )

                Text(
                    text = promocion.titulo,
                    color = NaranjaPromociones,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Si la promoción no tiene historial de envíos, se eliminará definitivamente.",
                    color = GrisPromociones,
                    fontSize = 13.sp
                )

                Text(
                    text = "Si tiene historial de envíos, se desactivará para conservar los registros.",
                    color = GrisPromociones,
                    fontSize = 13.sp
                )

                Text(
                    text = "La eliminación definitiva no se puede deshacer.",
                    color = RojoPromociones,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmar,
                enabled = habilitado,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RojoPromociones
                )
            ) {
                Text("Eliminar")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onCancelar
            ) {
                Text(
                    text = "Cancelar",
                    color = CafePromociones
                )
            }
        },
        containerColor = FondoPromociones
    )
}

@Composable
private fun PanelEnvioPromocionAdmin(vm: EnvioPromocionViewModel) {
    val promocion = vm.promocionSeleccionada ?: return
    AlertDialog(
        onDismissRequest = { if (!vm.ocupado) vm.cerrarEnvio() },
        properties = DialogProperties(dismissOnBackPress = !vm.ocupado, dismissOnClickOutside = false),
        title = { Text("Enviar por correo", color = CafePromociones) },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(promocion.titulo, fontWeight = FontWeight.Bold)
                Text("Solo clientes con consentimiento activo. Máximo cinco por lote.")
                if (vm.ocupado) {
                    LinearProgressIndicator(Modifier.fillMaxWidth(), color = NaranjaPromociones)
                    Text(if (vm.enviando) "Enviando correos. Espera el resultado." else "Consultando destinatarios…")
                }
                vm.resumen?.let { r ->
                    Text("Suscritos: ${r.total_suscritos}")
                    Text("Disponibles: ${r.disponibles}", fontWeight = FontWeight.Bold)
                    Text("Enviados previamente: ${r.enviados_previamente}")
                    Text("Fallidos: ${r.fallidos_previamente}")
                    Text("Pendientes de revisión: ${r.pendientes_revision}")
                    Text("Cancelados: ${r.cancelados_previamente}")
                }
                Text("Límite del lote")
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..5).forEach { n ->
                        FilterChip(selected = vm.limite == n, onClick = { vm.cambiarLimite(n) }, enabled = vm.puedeSimular, label = { Text(n.toString()) })
                    }
                }
                vm.resultadoEnvio?.let { r ->
                    HorizontalDivider()
                    Text("Resultado del lote", fontWeight = FontWeight.Bold)
                    Text("Aceptados por SMTP: ${r.enviados}")
                    Text("Fallidos: ${r.fallidos} · Cancelados: ${r.cancelados} · Omitidos: ${r.omitidos}")
                    if (r.interrumpido) Text("Lote interrumpido. Revisa el historial.", color = RojoPromociones)
                }
                vm.mensaje?.let { Text(it, color = CafePromociones) }
                vm.mensajeError?.let { Text(it, color = RojoPromociones) }
                if (vm.envioSinConfirmar && !vm.enviando) Text("Resultado incierto. Consulta el estado antes de continuar.", color = RojoPromociones)
                OutlinedButton(onClick = { vm.actualizarEstado() }, enabled = vm.puedeSimular, modifier = Modifier.fillMaxWidth()) { Text("Consultar destinatarios") }
            }
        },
        confirmButton = {
            Button(onClick = { vm.solicitarConfirmacion() }, enabled = vm.puedeEnviar, colors = ButtonDefaults.buttonColors(containerColor = NaranjaPromociones)) { Text("Enviar (${vm.cantidadLote})") }
        },
        dismissButton = { TextButton(onClick = { vm.cerrarEnvio() }, enabled = !vm.ocupado) { Text("Cerrar") } },
        containerColor = FondoPromociones
    )
    if (vm.mostrarConfirmacion) {
        AlertDialog(
            onDismissRequest = { vm.cancelarConfirmacion() },
            title = { Text("¿Confirmar envío?") },
            text = { Text("Se enviará ${promocion.titulo} a un máximo de ${vm.limite} clientes (actualmente ${vm.cantidadLote} disponibles para este lote). El servidor volverá a comprobar el consentimiento. El envío no se puede deshacer.") },
            confirmButton = { Button(onClick = { vm.confirmarEnvio() }, enabled = vm.puedeEnviar) { Text("Confirmar envío") } },
            dismissButton = { TextButton(onClick = { vm.cancelarConfirmacion() }) { Text("Cancelar") } }
        )
    }
}
