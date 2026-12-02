package com.example.wsanrdoid.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wsanrdoid.data.model.HistorialEnvio
import com.example.wsanrdoid.ui.viewmodel.HistorialEnviosViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

// ==========================================
// COLORES DEL HISTORIAL
// ==========================================

private val HistorialCrema = Color(0xFFFDF8F3)
private val HistorialNaranja = Color(0xFFFF6900)
private val HistorialCafe = Color(0xFF382419)
private val HistorialGris = Color(0xFF85766E)
private val HistorialVerde = Color(0xFF2E9B72)
private val HistorialRojo = Color(0xFFD84335)
private val HistorialNaranjaClaro = Color(0xFFFFEDDF)

// ==========================================
// PANTALLA PRINCIPAL
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialEnviosScreen(
    token: String,
    onVolver: () -> Unit,
    historialViewModel: HistorialEnviosViewModel =
        viewModel(key = "historial_envios_admin")
) {

    val vm = historialViewModel

    var sesionPreparada by remember(token, vm) {
        mutableStateOf(false)
    }

    LaunchedEffect(token, vm) {

        sesionPreparada = false

        vm.configurarSesion(token)

        sesionPreparada = true
    }

    DisposableEffect(vm, token) {

        onDispose {

            vm.limpiarHistorial()
        }
    }

    val cargando =
        !sesionPreparada || vm.cargando

    val sesionValida =
        sesionPreparada && vm.tieneSesionValida

    val datosConfirmados =
        sesionValida &&
                vm.historialCargado &&
                !cargando

    val regresar: () -> Unit = {

        if (vm.envioSeleccionado != null) {

            vm.cerrarDetalle()

        } else {

            vm.limpiarHistorial()

            onVolver()
        }
    }

    BackHandler {

        regresar()
    }

    Scaffold(

        containerColor = HistorialCrema,

        topBar = {

            TopAppBar(

                title = {

                    Text(
                        text = "Historial de envíos",
                        fontWeight = FontWeight.Bold,
                        color = HistorialCafe
                    )
                },

                navigationIcon = {

                    IconButton(
                        onClick = regresar
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                            tint = HistorialCafe
                        )
                    }
                },

                actions = {

                    IconButton(

                        enabled =
                            sesionValida && !cargando,

                        onClick = {

                            vm.actualizarHistorial()
                        }

                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Refresh,
                            contentDescription =
                                "Actualizar historial",
                            tint = HistorialNaranja
                        )
                    }
                },

                colors = TopAppBarDefaults
                    .topAppBarColors(
                        containerColor = HistorialCrema
                    )
            )
        }

    ) { padding ->

        LazyColumn(

            modifier = Modifier
                .fillMaxSize()
                .padding(padding),

            contentPadding = PaddingValues(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            item {

                EncabezadoHistorial()
            }

            if (sesionValida) {

                item {

                    BuscadorHistorial(vm)
                }

                item {

                    FiltrosEstadoHistorial(vm)
                }

                item {

                    FiltroPromocionHistorial(vm)
                }
            }

            when {

                !sesionPreparada || cargando -> {

                    item {

                        EstadoCargaHistorial()
                    }
                }

                vm.requiereIniciarSesion -> {

                    item {

                        EstadoMensajeHistorial(
                            titulo = "Sesión expirada",
                            mensaje =
                                "Regresa al panel e inicia sesión nuevamente.",
                            textoBoton = "Volver",
                            onAccion = regresar
                        )
                    }
                }

                vm.accesoDenegado -> {

                    item {

                        EstadoMensajeHistorial(
                            titulo = "Acceso denegado",
                            mensaje =
                                "Solo los administradores pueden consultar el historial.",
                            textoBoton = "Volver",
                            onAccion = regresar
                        )
                    }
                }

                vm.mensajeError != null -> {

                    item {

                        EstadoMensajeHistorial(
                            titulo =
                                "No se pudo cargar el historial",
                            mensaje =
                                vm.mensajeError.orEmpty(),
                            textoBoton = "Reintentar",
                            onAccion = {

                                vm.actualizarHistorial()
                            }
                        )
                    }
                }

                datosConfirmados -> {

                    item {

                        EstadisticasHistorial(vm)
                    }

                    item {

                        Text(
                            text =
                                "${vm.totalFiltrados} registro(s) encontrado(s)",
                            fontSize = 14.sp,
                            color = HistorialGris
                        )
                    }

                    if (vm.historial.isEmpty()) {

                        item {

                            EstadoMensajeHistorial(

                                titulo =
                                    "No hay registros",

                                mensaje =
                                    if (vm.tieneFiltros) {

                                        "No existen envíos que coincidan con los filtros."

                                    } else {

                                        "Todavía no se han registrado envíos."
                                    },

                                textoBoton =
                                    if (vm.tieneFiltros) {

                                        "Limpiar filtros"

                                    } else {

                                        "Actualizar"
                                    },

                                onAccion = {

                                    if (vm.tieneFiltros) {

                                        vm.limpiarFiltros()

                                    } else {

                                        vm.actualizarHistorial()
                                    }
                                }
                            )
                        }

                    } else {

                        items(

                            items = vm.historial,

                            key = { envio ->
                                envio.id_envio
                            }

                        ) { envio ->

                            TarjetaHistorialEnvio(

                                envio = envio,

                                onClick = {

                                    vm.abrirDetalle(envio)
                                }
                            )
                        }

                        item {

                            PaginacionHistorial(vm)
                        }
                    }
                }

                else -> {

                    item {

                        EstadoMensajeHistorial(
                            titulo = "Historial no disponible",
                            mensaje =
                                "Actualiza la información para continuar.",
                            textoBoton = "Actualizar",
                            onAccion = {

                                vm.actualizarHistorial()
                            }
                        )
                    }
                }
            }

            item {

                Text(

                    text =
                        "Un correo aceptado por SMTP no garantiza su entrega en la bandeja de entrada.",

                    color = HistorialGris,

                    fontSize = 12.sp,

                    modifier = Modifier.padding(
                        vertical = 8.dp
                    )
                )
            }
        }
    }

    // ==========================================
    // DETALLE DEL ENVIO
    // ==========================================

    if (datosConfirmados) {

        vm.envioSeleccionado?.let { envio ->

            DialogoDetalleHistorial(

                envio = envio,

                onCerrar = {

                    vm.cerrarDetalle()
                }
            )
        }
    }
}

// ==========================================
// ENCABEZADO
// ==========================================

@Composable
private fun EncabezadoHistorial() {

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(20.dp),

        colors = CardDefaults.cardColors(
            containerColor = HistorialNaranja
        )

    ) {

        Row(

            modifier = Modifier.padding(20.dp),

            verticalAlignment =
                Alignment.CenterVertically

        ) {

            Icon(

                imageVector = Icons.Default.Email,

                contentDescription = null,

                tint = Color.White,

                modifier = Modifier.size(42.dp)
            )

            Spacer(
                modifier = Modifier.width(16.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(

                    text = "Correos promocionales",

                    fontSize = 21.sp,

                    fontWeight = FontWeight.Bold,

                    color = Color.White
                )

                Spacer(
                    modifier = Modifier.height(5.dp)
                )

                Text(

                    text =
                        "Consulta los resultados de las promociones enviadas.",

                    fontSize = 13.sp,

                    color = Color.White
                )
            }
        }
    }
}

// ==========================================
// BUSCADOR
// ==========================================

@Composable
private fun BuscadorHistorial(
    vm: HistorialEnviosViewModel
) {

    OutlinedTextField(

        value = vm.busqueda,

        onValueChange = {

            vm.cambiarBusqueda(it)
        },

        modifier = Modifier.fillMaxWidth(),

        singleLine = true,

        placeholder = {

            Text("Buscar correo, cliente o promoción")
        },

        leadingIcon = {

            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Buscar"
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
                        imageVector =
                            Icons.Default.Close,
                        contentDescription =
                            "Limpiar búsqueda"
                    )
                }
            }
        },

        shape = RoundedCornerShape(16.dp),

        colors = OutlinedTextFieldDefaults.colors(

            focusedBorderColor =
                HistorialNaranja,

            unfocusedBorderColor =
                HistorialNaranjaClaro,

            cursorColor =
                HistorialNaranja,

            focusedContainerColor =
                Color.White,

            unfocusedContainerColor =
                Color.White
        )
    )
}

// ==========================================
// FILTROS DE ESTADO
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FiltrosEstadoHistorial(
    vm: HistorialEnviosViewModel
) {

    val filtros = listOf(

        "todos" to "Todos",

        "enviado" to "Enviados",

        "fallido" to "Fallidos",

        "pendiente" to "Pendientes",

        "procesando" to "Procesando",

        "cancelado" to "Cancelados"
    )

    Row(

        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(
                rememberScrollState()
            ),

        horizontalArrangement =
            Arrangement.spacedBy(8.dp)

    ) {

        filtros.forEach { (valor, etiqueta) ->

            FilterChip(

                selected =
                    vm.filtroEstado == valor,

                onClick = {

                    vm.cambiarFiltroEstado(valor)
                },

                label = {

                    Text(etiqueta)
                },

                colors =
                    FilterChipDefaults.filterChipColors(

                        selectedContainerColor =
                            HistorialNaranja,

                        selectedLabelColor =
                            Color.White,

                        containerColor =
                            Color.White,

                        labelColor =
                            HistorialCafe
                    )
            )
        }
    }
}

// ==========================================
// FILTRO POR PROMOCION
// ==========================================

@Composable
private fun FiltroPromocionHistorial(
    vm: HistorialEnviosViewModel
) {

    var textoId by remember(vm.filtroPromocion) {

        mutableStateOf(
            vm.filtroPromocion?.toString().orEmpty()
        )
    }

    val idValido =
        textoId.toIntOrNull()?.takeIf {
            it > 0
        }

    Column(

        verticalArrangement =
            Arrangement.spacedBy(8.dp)

    ) {

        Row(

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)

        ) {

            OutlinedTextField(

                value = textoId,

                onValueChange = { nuevo ->

                    if (
                        nuevo.length <= 10 &&
                        nuevo.all {
                            it in '0'..'9'
                        }
                    ) {

                        textoId = nuevo
                    }
                },

                label = {

                    Text("ID promoción")
                },

                singleLine = true,

                isError =
                    textoId.isNotEmpty() &&
                            idValido == null,

                modifier = Modifier.weight(1f),

                shape = RoundedCornerShape(14.dp)
            )

            Button(

                enabled =
                    textoId.isEmpty() ||
                            idValido != null,

                onClick = {

                    vm.cambiarFiltroPromocion(
                        idValido
                    )
                },

                colors = ButtonDefaults.buttonColors(
                    containerColor =
                        HistorialNaranja
                )

            ) {

                Text("Filtrar")
            }
        }

        if (vm.tieneFiltros) {

            TextButton(

                onClick = {

                    textoId = ""

                    vm.limpiarFiltros()
                }

            ) {

                Text(
                    text = "Limpiar todos los filtros",
                    color = HistorialNaranja
                )
            }
        }
    }
}

// ==========================================
// ESTADISTICAS GENERALES
// ==========================================

@Composable
private fun EstadisticasHistorial(
    vm: HistorialEnviosViewModel
) {

    Column(

        verticalArrangement =
            Arrangement.spacedBy(10.dp)

    ) {

        Text(

            text = "Estadísticas generales",

            fontSize = 19.sp,

            fontWeight = FontWeight.Bold,

            color = HistorialCafe
        )

        Row(

            horizontalArrangement =
                Arrangement.spacedBy(10.dp)

        ) {

            TarjetaEstadisticaHistorial(

                titulo = "Total",

                cantidad = vm.totalEnvios,

                color = HistorialNaranja,

                modifier = Modifier.weight(1f)
            )

            TarjetaEstadisticaHistorial(

                titulo = "Enviados",

                cantidad = vm.totalEnviados,

                color = HistorialVerde,

                modifier = Modifier.weight(1f)
            )
        }

        Row(

            horizontalArrangement =
                Arrangement.spacedBy(10.dp)

        ) {

            TarjetaEstadisticaHistorial(

                titulo = "Fallidos",

                cantidad = vm.totalFallidos,

                color = HistorialRojo,

                modifier = Modifier.weight(1f)
            )

            TarjetaEstadisticaHistorial(

                titulo = "Pendientes",

                cantidad = vm.totalPendientes,

                color = HistorialNaranja,

                modifier = Modifier.weight(1f)
            )
        }

        Row(

            horizontalArrangement =
                Arrangement.spacedBy(10.dp)

        ) {

            TarjetaEstadisticaHistorial(

                titulo = "Procesando",

                cantidad = vm.totalProcesando,

                color = HistorialNaranja,

                modifier = Modifier.weight(1f)
            )

            TarjetaEstadisticaHistorial(

                titulo = "Cancelados",

                cantidad = vm.totalCancelados,

                color = HistorialGris,

                modifier = Modifier.weight(1f)
            )
        }

        Text(

            text =
                "Total de intentos: ${vm.totalIntentos}",

            fontSize = 13.sp,

            color = HistorialGris
        )
    }
}

@Composable
private fun TarjetaEstadisticaHistorial(

    titulo: String,

    cantidad: Int,

    color: Color,

    modifier: Modifier = Modifier

) {

    Card(

        modifier = modifier,

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        elevation =
            CardDefaults.cardElevation(2.dp)

    ) {

        Column(

            modifier = Modifier.padding(16.dp)

        ) {

            Text(

                text = cantidad.toString(),

                fontSize = 28.sp,

                fontWeight = FontWeight.Bold,

                color = color
            )

            Text(

                text = titulo,

                fontSize = 13.sp,

                color = HistorialGris
            )
        }
    }
}

// ==========================================
// TARJETA DE ENVIO
// ==========================================

@Composable
private fun TarjetaHistorialEnvio(

    envio: HistorialEnvio,

    onClick: () -> Unit

) {

    Card(

        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),

        shape = RoundedCornerShape(18.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        elevation =
            CardDefaults.cardElevation(2.dp)

    ) {

        Column(

            modifier = Modifier.padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(8.dp)

        ) {

            Row(

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                Text(

                    text = "Envío #${envio.id_envio}",

                    color = HistorialGris,

                    fontSize = 12.sp,

                    modifier = Modifier.weight(1f)
                )

                EtiquetaEstadoHistorial(envio)
            }

            Text(

                text = envio.promocionVisible,

                fontSize = 17.sp,

                fontWeight = FontWeight.Bold,

                color = HistorialCafe
            )

            Text(

                text = envio.nombreVisible,

                fontSize = 14.sp,

                fontWeight = FontWeight.Medium,

                color = HistorialCafe
            )

            Row(

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                Icon(

                    imageVector = Icons.Default.Email,

                    contentDescription = null,

                    tint = HistorialNaranja,

                    modifier = Modifier.size(18.dp)
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text(

                    text = envio.correo_destino,

                    color = HistorialGris,

                    fontSize = 13.sp,

                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(
                color = HistorialNaranjaClaro
            )

            Text(

                text =
                    "Fecha: ${
                        FormatearFechaHistorial(
                            envio.fecha_envio
                                ?: envio.ultimo_intento
                                ?: envio.fecha_creacion
                        )
                    }",

                color = HistorialGris,

                fontSize = 12.sp
            )

            Text(

                text = "Intentos: ${envio.intentos}",

                color = HistorialGris,

                fontSize = 12.sp
            )

            TextButton(
                onClick = onClick
            ) {

                Text(

                    text = "Ver detalle",

                    color = HistorialNaranja
                )
            }
        }
    }
}

// ==========================================
// ETIQUETA DE ESTADO
// ==========================================

@Composable
private fun EtiquetaEstadoHistorial(
    envio: HistorialEnvio
) {

    val color = when (envio.estado) {

        "enviado" -> HistorialVerde

        "fallido" -> HistorialRojo

        "pendiente" -> HistorialNaranja

        "procesando" -> HistorialNaranja

        else -> HistorialGris
    }

    Box(

        modifier = Modifier
            .background(
                color = color.copy(alpha = 0.12f),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(
                horizontal = 10.dp,
                vertical = 6.dp
            )

    ) {

        Text(

            text = envio.estadoVisible,

            color = color,

            fontSize = 11.sp,

            fontWeight = FontWeight.Bold
        )
    }
}

// ==========================================
// DETALLE DEL ENVIO
// ==========================================

@Composable
private fun DialogoDetalleHistorial(

    envio: HistorialEnvio,

    onCerrar: () -> Unit

) {

    AlertDialog(

        onDismissRequest = onCerrar,

        containerColor = Color.White,

        title = {

            Text(

                text = "Detalle del envío",

                color = HistorialCafe,

                fontWeight = FontWeight.Bold
            )
        },

        text = {

            Column(

                modifier = Modifier
                    .heightIn(max = 450.dp)
                    .verticalScroll(
                        rememberScrollState()
                    ),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)

            ) {

                EtiquetaEstadoHistorial(envio)

                CampoDetalleHistorial(
                    "ID del envío",
                    envio.id_envio.toString()
                )

                CampoDetalleHistorial(
                    "ID de promoción",
                    envio.id_promocion.toString()
                )

                CampoDetalleHistorial(
                    "Promoción actual",
                    envio.promocionVisible
                )

                CampoDetalleHistorial(
                    "ID del cliente",
                    envio.id_usuario.toString()
                )

                CampoDetalleHistorial(
                    "Nombre actual del cliente",
                    envio.nombreVisible
                )

                CampoDetalleHistorial(
                    "Correo de destino",
                    envio.correo_destino
                )

                CampoDetalleHistorial(
                    "Asunto enviado",
                    envio.asunto
                )

                CampoDetalleHistorial(
                    "Intentos",
                    envio.intentos.toString()
                )

                CampoDetalleHistorial(

                    "Fecha de envío",

                    FormatearFechaHistorial(
                        envio.fecha_envio
                    )
                )

                CampoDetalleHistorial(

                    "Último intento",

                    FormatearFechaHistorial(
                        envio.ultimo_intento
                    )
                )

                CampoDetalleHistorial(

                    "Fecha de creación",

                    FormatearFechaHistorial(
                        envio.fecha_creacion
                    )
                )

                CampoDetalleHistorial(

                    "Última actualización",

                    FormatearFechaHistorial(
                        envio.fecha_actualizacion
                    )
                )

                if (
                    !envio.mensaje_error.isNullOrBlank()
                ) {

                    Text(

                        text = "Información del error",

                        fontWeight = FontWeight.Bold,

                        color = HistorialRojo
                    )

                    Text(

                        text =
                            envio.mensaje_error.orEmpty(),

                        color = HistorialRojo,

                        fontSize = 13.sp
                    )
                }

                if (envio.esEnviado) {

                    Text(

                        text =
                            "El servidor SMTP aceptó el correo. Esto no confirma que el destinatario lo haya leído.",

                        fontSize = 12.sp,

                        color = HistorialGris
                    )
                }

                if (
                    envio.esFallido ||
                    envio.esProcesando
                ) {

                    Text(

                        text =
                            "Revisa el resultado antes de considerar otro envío. No se realizan reintentos automáticos.",

                        fontSize = 12.sp,

                        color = HistorialGris
                    )
                }
            }
        },

        confirmButton = {

            Button(

                onClick = onCerrar,

                colors = ButtonDefaults.buttonColors(
                    containerColor =
                        HistorialNaranja
                )

            ) {

                Text("Cerrar")
            }
        }
    )
}

@Composable
private fun CampoDetalleHistorial(

    etiqueta: String,

    valor: String

) {

    Column {

        Text(

            text = etiqueta,

            fontSize = 12.sp,

            color = HistorialGris
        )

        Spacer(
            modifier = Modifier.height(3.dp)
        )

        Text(

            text = valor,

            fontSize = 14.sp,

            fontWeight = FontWeight.Medium,

            color = HistorialCafe
        )
    }
}

// ==========================================
// PAGINACION
// ==========================================

@Composable
private fun PaginacionHistorial(
    vm: HistorialEnviosViewModel
) {

    Row(

        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.SpaceBetween,

        verticalAlignment =
            Alignment.CenterVertically

    ) {

        OutlinedButton(

            enabled = vm.tienePaginaAnterior,

            onClick = {

                vm.paginaAnterior()
            }

        ) {

            Text("Anterior")
        }

        Text(

            text =
                "${vm.paginaActual} / ${vm.totalPaginas}",

            fontWeight = FontWeight.Bold,

            color = HistorialCafe
        )

        OutlinedButton(

            enabled = vm.tienePaginaSiguiente,

            onClick = {

                vm.paginaSiguiente()
            }

        ) {

            Text("Siguiente")
        }
    }
}

// ==========================================
// ESTADO DE CARGA
// ==========================================

@Composable
private fun EstadoCargaHistorial() {

    Column(

        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally

    ) {

        CircularProgressIndicator(
            color = HistorialNaranja
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Text(

            text = "Consultando historial...",

            color = HistorialGris
        )
    }
}

// ==========================================
// ESTADOS VACIOS Y ERRORES
// ==========================================

@Composable
private fun EstadoMensajeHistorial(

    titulo: String,

    mensaje: String,

    textoBoton: String,

    onAccion: () -> Unit

) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(18.dp),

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

                imageVector = Icons.Default.Email,

                contentDescription = null,

                tint = HistorialNaranja,

                modifier = Modifier.size(42.dp)
            )

            Text(

                text = titulo,

                fontSize = 18.sp,

                fontWeight = FontWeight.Bold,

                color = HistorialCafe
            )

            Text(

                text = mensaje,

                fontSize = 14.sp,

                color = HistorialGris,

                textAlign =
                    androidx.compose.ui.text.style
                        .TextAlign.Center
            )

            Button(

                onClick = onAccion,

                colors = ButtonDefaults.buttonColors(
                    containerColor =
                        HistorialNaranja
                )

            ) {

                Text(textoBoton)
            }
        }
    }
}

// ==========================================
// FORMATEAR FECHAS
// ==========================================

private fun FormatearFechaHistorial(
    fecha: String?
): String {

    if (fecha.isNullOrBlank()) {

        return "No registrada"
    }

    return try {

        val zonaHoraria = TimeZone.getTimeZone(
            "America/El_Salvador"
        )

        val formatoEntrada = SimpleDateFormat(
            "yyyy-MM-dd HH:mm:ss",
            Locale.US
        ).apply {

            timeZone = zonaHoraria

            isLenient = false
        }

        val formatoSalida = SimpleDateFormat(
            "dd/MM/yyyy HH:mm:ss",
            Locale.getDefault()
        ).apply {

            timeZone = zonaHoraria
        }

        val fechaConvertida =
            formatoEntrada.parse(fecha)

        if (fechaConvertida != null) {

            formatoSalida.format(
                fechaConvertida
            )

        } else {

            fecha
        }

    } catch (e: Exception) {

        fecha
    }
}