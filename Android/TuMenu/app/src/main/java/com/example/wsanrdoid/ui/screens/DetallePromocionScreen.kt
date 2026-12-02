package com.example.wsanrdoid.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.wsanrdoid.data.model.Promocion
import com.example.wsanrdoid.ui.viewmodel.PromocionesViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

// ==========================================
// COLORES DE TU MENU
// ==========================================

private val FondoDetallePromocion =
    Color(0xFFFDF8F3)

private val NaranjaDetallePromocion =
    Color(0xFFFF6900)

private val MarronDetallePromocion =
    Color(0xFF382419)

private val NaranjaClaroDetallePromocion =
    Color(0xFFFFEDDF)

private val GrisDetallePromocion =
    Color(0xFF85766E)

private val VerdeDetallePromocion =
    Color(0xFF2E9B72)

private val VerdeClaroDetallePromocion =
    Color(0xFFE5F5EC)

private val RojoDetallePromocion =
    Color(0xFFD84335)

private val RojoClaroDetallePromocion =
    Color(0xFFFFEBEE)

// ==========================================
// CONFIGURACION DEL SERVIDOR
// ==========================================

private const val URL_DETALLE_PROMOCION =
    "http://10.103.237.126/tu_menu/"

private val PatronImagenDetallePromocion = Regex(
    "^fotos_promociones/[a-f0-9]{32}\\.(jpg|png|webp)$"
)

// ==========================================
// PANTALLA DE DETALLES
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetallePromocionScreen(
    promocion: Promocion,
    token: String?,
    esInvitado: Boolean,
    onVolver: () -> Unit,
    onIniciarSesion: () -> Unit,
    promocionesViewModel: PromocionesViewModel
) {

    val vm = promocionesViewModel

    val tokenCliente = if (esInvitado) {
        null
    } else {
        token?.trim()?.takeIf {
            it.isNotEmpty()
        }
    }

    val clienteRegistrado =
        !esInvitado &&
                !tokenCliente.isNullOrBlank()

    val sesionValida =
        esInvitado || clienteRegistrado

    val accesoPermitido =
        promocion.esPublica ||
                (
                        clienteRegistrado &&
                                promocion.esExclusiva
                        )

    var consultaIniciada by remember(
        promocion.id_promocion,
        tokenCliente,
        esInvitado
    ) {
        mutableStateOf(false)
    }

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val scope = rememberCoroutineScope()

    val clipboardManager =
        LocalClipboardManager.current

    // ==========================================
    // CONSULTAR DETALLE EN EL SERVIDOR
    // ==========================================

    LaunchedEffect(
        vm,
        promocion.id_promocion,
        tokenCliente,
        esInvitado
    ) {

        consultaIniciada = false

        vm.cerrarDetalle()

        if (
            sesionValida &&
            accesoPermitido &&
            !vm.requiereIniciarSesion
        ) {

            vm.configurarSesion(
                token = tokenCliente,
                esAdministrador = false
            )

            if (!vm.requiereIniciarSesion) {

                vm.abrirDetalle(promocion)

                consultaIniciada = true
            }
        }
    }

    // ==========================================
    // LIMPIAR DETALLE AL SALIR
    // ==========================================

    DisposableEffect(vm) {

        onDispose {

            vm.cerrarDetalle()
        }
    }

    // ==========================================
    // REGRESAR AL LISTADO
    // ==========================================

    fun regresar() {

        vm.cerrarDetalle()

        onVolver()
    }

    BackHandler {

        regresar()
    }

    // ==========================================
    // VALIDAR SESION Y PERMISOS
    // ==========================================

    val requiereSesion =
        vm.requiereIniciarSesion ||
                !sesionValida

    val detalleConfirmado = if (
        consultaIniciada &&
        !vm.cargandoDetalle &&
        !requiereSesion &&
        vm.errorDetalle == null &&
        accesoPermitido
    ) {

        vm.promocionSeleccionada?.takeIf {

            it.id_promocion ==
                    promocion.id_promocion &&

                    it.estaActiva &&

                    it.estaVigente &&

                    (
                            it.esPublica ||
                                    (
                                            clienteRegistrado &&
                                                    it.esExclusiva
                                            )
                            )
        }

    } else {

        null
    }

    // ==========================================
    // REINTENTAR CONSULTA
    // ==========================================

    fun reintentarConsulta() {

        if (
            sesionValida &&
            accesoPermitido &&
            !vm.requiereIniciarSesion &&
            !vm.cargandoDetalle
        ) {

            consultaIniciada = false

            vm.cerrarDetalle()

            vm.abrirDetalle(promocion)

            consultaIniciada = true
        }
    }

    // ==========================================
    // CONTENIDO PRINCIPAL
    // ==========================================

    Scaffold(
        containerColor =
            FondoDetallePromocion,

        snackbarHost = {

            SnackbarHost(
                hostState = snackbarHostState
            )
        },

        topBar = {

            TopAppBar(
                title = {

                    Text(
                        text = "Detalle de promoción",
                        color = MarronDetallePromocion,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                },

                navigationIcon = {

                    IconButton(
                        onClick = {
                            regresar()
                        }
                    ) {

                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,

                            contentDescription =
                                "Regresar",

                            tint =
                                MarronDetallePromocion
                        )
                    }
                },

                actions = {

                    IconButton(
                        onClick = {
                            reintentarConsulta()
                        },

                        enabled =
                            consultaIniciada &&
                                    !vm.cargandoDetalle &&
                                    !requiereSesion &&
                                    accesoPermitido
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Refresh,

                            contentDescription =
                                "Actualizar promoción",

                            tint =
                                NaranjaDetallePromocion
                        )
                    }
                },

                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor =
                            FondoDetallePromocion
                    )
            )
        }

    ) { paddingInterno ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingInterno)
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(
                    horizontal = 16.dp,
                    vertical = 12.dp
                ),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            when {

                // ==========================================
                // SESION EXPIRADA
                // ==========================================

                requiereSesion -> {

                    EstadoDetallePromocion(
                        titulo =
                            "Inicia sesión nuevamente",

                        descripcion =
                            vm.mensajeError
                                ?: "Tu sesión no está disponible. " +
                                "Inicia sesión para continuar.",

                        esError = true,

                        textoBoton =
                            "Iniciar sesión",

                        onAccion = {

                            vm.limpiarPromociones()

                            onIniciarSesion()
                        }
                    )
                }

                // ==========================================
                // PROMOCION EXCLUSIVA
                // ==========================================

                !accesoPermitido -> {

                    EstadoDetallePromocion(
                        titulo =
                            "Promoción exclusiva",

                        descripcion =
                            "Esta promoción está disponible " +
                                    "únicamente para clientes " +
                                    "registrados de Tu Menú.",

                        textoBoton =
                            "Iniciar sesión",

                        onAccion = {

                            vm.limpiarPromociones()

                            onIniciarSesion()
                        }
                    )
                }

                // ==========================================
                // CARGANDO DETALLE
                // ==========================================

                !consultaIniciada ||
                        vm.cargandoDetalle -> {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 65.dp),

                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        CircularProgressIndicator(
                            color =
                                NaranjaDetallePromocion
                        )

                        Spacer(
                            modifier =
                                Modifier.height(18.dp)
                        )

                        Text(
                            text =
                                "Consultando promoción...",

                            color =
                                GrisDetallePromocion,

                            fontSize = 15.sp
                        )
                    }
                }

                // ==========================================
                // ERROR DE CONSULTA
                // ==========================================

                vm.errorDetalle != null -> {

                    EstadoDetallePromocion(
                        titulo =
                            "Promoción no disponible",

                        descripcion =
                            vm.errorDetalle.orEmpty(),

                        esError = true,

                        textoBoton =
                            "Reintentar",

                        onAccion = {

                            reintentarConsulta()
                        }
                    )
                }

                // ==========================================
                // PROMOCION NO VIGENTE
                // ==========================================

                detalleConfirmado == null -> {

                    EstadoDetallePromocion(
                        titulo =
                            "Promoción no disponible",

                        descripcion =
                            "Esta promoción ya no está " +
                                    "vigente o no tienes " +
                                    "permiso para consultarla.",

                        textoBoton =
                            "Volver a promociones",

                        onAccion = {

                            regresar()
                        }
                    )
                }

                // ==========================================
                // DETALLE CONFIRMADO
                // ==========================================

                else -> {

                    ContenidoDetallePromocion(
                        promocion =
                            detalleConfirmado,

                        onCopiarCodigo = { codigo ->

                            clipboardManager.setText(
                                AnnotatedString(codigo)
                            )

                            scope.launch {

                                snackbarHostState
                                    .currentSnackbarData
                                    ?.dismiss()

                                snackbarHostState
                                    .showSnackbar(
                                        message =
                                            "Código promocional copiado",

                                        duration =
                                            SnackbarDuration.Short
                                    )
                            }
                        },

                        onVolver = {

                            regresar()
                        }
                    )
                }
            }

            // ==========================================
            // BOTON PARA REGRESAR EN ESTADOS DE ERROR
            // ==========================================

            if (
                detalleConfirmado == null &&
                (
                        requiereSesion ||
                                !accesoPermitido ||
                                vm.errorDetalle != null
                        )
            ) {

                OutlinedButton(
                    onClick = {
                        regresar()
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    shape =
                        RoundedCornerShape(12.dp),

                    colors =
                        ButtonDefaults.outlinedButtonColors(
                            contentColor =
                                NaranjaDetallePromocion
                        )
                ) {

                    Text(
                        text = "Volver a promociones",

                        fontWeight =
                            FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// ==========================================
// CONTENIDO DEL DETALLE
// ==========================================

@Composable
private fun ContenidoDetallePromocion(
    promocion: Promocion,
    onCopiarCodigo: (String) -> Unit,
    onVolver: () -> Unit
) {

    // ==========================================
    // IMAGEN Y DATOS PRINCIPALES
    // ==========================================

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(22.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column {

            ImagenDetallePromocion(
                imagen = promocion.imagen,

                titulo = promocion.titulo
            )

            Column(
                modifier = Modifier.padding(18.dp),

                verticalArrangement =
                    Arrangement.spacedBy(14.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.SpaceBetween,

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    EtiquetaDetallePromocion(
                        texto = "Vigente",

                        fondo =
                            VerdeClaroDetallePromocion,

                        colorTexto =
                            VerdeDetallePromocion
                    )

                    EtiquetaDetallePromocion(
                        texto = if (
                            promocion.esExclusiva
                        ) {
                            "Exclusiva"
                        } else {
                            "Pública"
                        },

                        fondo =
                            NaranjaClaroDetallePromocion,

                        colorTexto =
                            NaranjaDetallePromocion
                    )
                }

                Text(
                    text = promocion.titulo,

                    color =
                        MarronDetallePromocion,

                    fontSize = 26.sp,

                    lineHeight = 32.sp,

                    fontWeight =
                        FontWeight.Bold
                )

                Text(
                    text = promocion.descripcion,

                    color =
                        GrisDetallePromocion,

                    fontSize = 15.sp,

                    lineHeight = 23.sp
                )
            }
        }
    }

    // ==========================================
    // BENEFICIO EXCLUSIVO
    // ==========================================

    if (promocion.esExclusiva) {

        Card(
            modifier = Modifier.fillMaxWidth(),

            shape = RoundedCornerShape(16.dp),

            colors = CardDefaults.cardColors(
                containerColor =
                    NaranjaClaroDetallePromocion
            )
        ) {

            Row(
                modifier = Modifier.padding(16.dp),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Icon(
                    imageVector =
                        Icons.Default.Star,

                    contentDescription = null,

                    tint =
                        NaranjaDetallePromocion,

                    modifier =
                        Modifier.size(34.dp)
                )

                Spacer(
                    modifier =
                        Modifier.width(12.dp)
                )

                Column {

                    Text(
                        text =
                            "Beneficio exclusivo para clientes",

                        color =
                            MarronDetallePromocion,

                        fontSize = 16.sp,

                        fontWeight =
                            FontWeight.Bold
                    )

                    Spacer(
                        modifier =
                            Modifier.height(5.dp)
                    )

                    Text(
                        text =
                            "Disfruta esta oferta especial " +
                                    "por formar parte de Tu Menú.",

                        color =
                            GrisDetallePromocion,

                        fontSize = 13.sp,

                        lineHeight = 19.sp
                    )
                }
            }
        }
    }

    // ==========================================
    // PLATILLO ASOCIADO
    // ==========================================

    SeccionDetallePromocion(
        titulo = "Platillo asociado"
    ) {

        Row(
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(
                        RoundedCornerShape(13.dp)
                    )
                    .background(
                        NaranjaClaroDetallePromocion
                    ),

                contentAlignment =
                    Alignment.Center
            ) {

                Icon(
                    imageVector =
                        Icons.Default.Info,

                    contentDescription = null,

                    tint =
                        NaranjaDetallePromocion,

                    modifier =
                        Modifier.size(26.dp)
                )
            }

            Spacer(
                modifier =
                    Modifier.width(12.dp)
            )

            Column(
                modifier =
                    Modifier.weight(1f)
            ) {

                Text(
                    text = promocion.nombre_platillo
                        ?.takeIf {
                            it.isNotBlank()
                        }
                        ?: "Promoción general",

                    color =
                        MarronDetallePromocion,

                    fontSize = 16.sp,

                    fontWeight =
                        FontWeight.SemiBold
                )

                Text(
                    text = if (
                        promocion.id_platillo != null
                    ) {

                        "Platillo participante"

                    } else {

                        "Consulta las condiciones de la oferta"
                    },

                    color =
                        GrisDetallePromocion,

                    fontSize = 12.sp
                )
            }
        }
    }

    // ==========================================
    // CODIGO PROMOCIONAL
    // ==========================================

    val codigo = promocion.codigo_promocional
        ?.trim()
        ?.takeIf {
            it.isNotEmpty()
        }

    if (codigo != null) {

        SeccionDetallePromocion(
            titulo = "Código promocional"
        ) {

            Text(
                text =
                    "Presenta este código en el restaurante " +
                            "según las condiciones de la promoción.",

                color =
                    GrisDetallePromocion,

                fontSize = 14.sp,

                lineHeight = 21.sp
            )

            Spacer(
                modifier =
                    Modifier.height(14.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(14.dp)
                    )
                    .background(
                        NaranjaClaroDetallePromocion
                    )
                    .padding(18.dp),

                contentAlignment =
                    Alignment.Center
            ) {

                Text(
                    text = codigo,

                    color =
                        NaranjaDetallePromocion,

                    fontSize = 25.sp,

                    fontWeight =
                        FontWeight.Bold,

                    textAlign =
                        TextAlign.Center
                )
            }

            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )

            Button(
                onClick = {

                    onCopiarCodigo(codigo)
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),

                shape =
                    RoundedCornerShape(12.dp),

                colors =
                    ButtonDefaults.buttonColors(
                        containerColor =
                            NaranjaDetallePromocion,

                        contentColor =
                            Color.White
                    )
            ) {

                Icon(
                    imageVector =
                        Icons.Default.ContentCopy,

                    contentDescription = null,

                    modifier =
                        Modifier.size(19.dp)
                )

                Spacer(
                    modifier =
                        Modifier.width(8.dp)
                )

                Text(
                    text = "Copiar código",

                    fontWeight =
                        FontWeight.SemiBold
                )
            }
        }

    } else {

        SeccionDetallePromocion(
            titulo = "Código promocional"
        ) {

            Text(
                text =
                    "Esta promoción no tiene un código " +
                            "promocional asignado.",

                color =
                    GrisDetallePromocion,

                fontSize = 14.sp,

                lineHeight = 21.sp
            )
        }
    }

    // ==========================================
    // VIGENCIA
    // ==========================================

    SeccionDetallePromocion(
        titulo = "Vigencia de la promoción"
    ) {

        FilaFechaDetallePromocion(
            titulo = "Fecha de inicio",

            fecha =
                promocion.fecha_inicio
        )

        Spacer(
            modifier =
                Modifier.height(14.dp)
        )

        HorizontalDivider(
            color = Color(0xFFEDE3DB)
        )

        Spacer(
            modifier =
                Modifier.height(14.dp)
        )

        FilaFechaDetallePromocion(
            titulo = "Válida hasta",

            fecha =
                promocion.fecha_fin
        )

        Spacer(
            modifier =
                Modifier.height(16.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(
                    RoundedCornerShape(12.dp)
                )
                .background(
                    VerdeClaroDetallePromocion
                )
                .padding(12.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Icon(
                imageVector =
                    Icons.Default.CheckCircle,

                contentDescription = null,

                tint =
                    VerdeDetallePromocion,

                modifier =
                    Modifier.size(22.dp)
            )

            Spacer(
                modifier =
                    Modifier.width(9.dp)
            )

            Text(
                text =
                    "Promoción vigente al momento de la consulta",

                color =
                    VerdeDetallePromocion,

                fontSize = 13.sp,

                fontWeight =
                    FontWeight.Medium
            )
        }
    }

    // ==========================================
    // CONDICIONES
    // ==========================================

    SeccionDetallePromocion(
        titulo = "Términos y condiciones"
    ) {

        Text(
            text = promocion.condiciones
                ?.takeIf {
                    it.isNotBlank()
                }
                ?: "No se han especificado condiciones " +
                "adicionales para esta promoción.",

            color =
                GrisDetallePromocion,

            fontSize = 14.sp,

            lineHeight = 23.sp
        )
    }

    // ==========================================
    // INFORMACION SOBRE EL CANJE
    // ==========================================

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(16.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    NaranjaClaroDetallePromocion
            )
    ) {

        Row(
            modifier =
                Modifier.padding(16.dp),

            verticalAlignment =
                Alignment.Top
        ) {

            Icon(
                imageVector =
                    Icons.Default.Info,

                contentDescription = null,

                tint =
                    NaranjaDetallePromocion,

                modifier =
                    Modifier.size(25.dp)
            )

            Spacer(
                modifier =
                    Modifier.width(12.dp)
            )

            Column {

                Text(
                    text = "¿Cómo utilizar esta promoción?",

                    color =
                        MarronDetallePromocion,

                    fontSize = 15.sp,

                    fontWeight =
                        FontWeight.Bold
                )

                Spacer(
                    modifier =
                        Modifier.height(7.dp)
                )

                Text(
                    text =
                        "Consulta la promoción con el personal " +
                                "del restaurante antes de realizar " +
                                "tu consumo. Su aplicación está " +
                                "sujeta a vigencia, condiciones " +
                                "y disponibilidad.",

                    color =
                        GrisDetallePromocion,

                    fontSize = 13.sp,

                    lineHeight = 20.sp
                )
            }
        }
    }

    // ==========================================
    // VOLVER AL LISTADO
    // ==========================================

    Button(
        onClick = onVolver,

        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp),

        shape =
            RoundedCornerShape(14.dp),

        colors =
            ButtonDefaults.buttonColors(
                containerColor =
                    NaranjaDetallePromocion,

                contentColor =
                    Color.White
            )
    ) {

        Icon(
            imageVector =
                Icons.AutoMirrored.Filled.ArrowBack,

            contentDescription = null,

            modifier =
                Modifier.size(20.dp)
        )

        Spacer(
            modifier =
                Modifier.width(9.dp)
        )

        Text(
            text = "Volver a promociones",

            fontSize = 15.sp,

            fontWeight =
                FontWeight.SemiBold
        )
    }

    Spacer(
        modifier =
            Modifier.height(12.dp)
    )
}

// ==========================================
// IMAGEN PROMOCIONAL
// ==========================================

@Composable
private fun ImagenDetallePromocion(
    imagen: String?,
    titulo: String
) {

    val ruta = imagen?.trim()?.takeIf {

        PatronImagenDetallePromocion.matches(it)
    }

    val url = ruta?.let {

        URL_DETALLE_PROMOCION + it
    }

    var imagenCargada by remember(url) {

        mutableStateOf(false)
    }

    var errorImagen by remember(url) {

        mutableStateOf(false)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(
                if (url == null) {
                    175.dp
                } else {
                    250.dp
                }
            )
            .background(
                NaranjaClaroDetallePromocion
            ),

        contentAlignment =
            Alignment.Center
    ) {

        if (
            url == null ||
            !imagenCargada ||
            errorImagen
        ) {

            Column(
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Icon(
                    imageVector =
                        Icons.Default.Star,

                    contentDescription = null,

                    tint =
                        NaranjaDetallePromocion,

                    modifier =
                        Modifier.size(65.dp)
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                Text(
                    text = when {

                        url == null ->
                            "Oferta especial"

                        errorImagen ->
                            "Imagen no disponible"

                        else ->
                            "Cargando imagen..."
                    },

                    color =
                        GrisDetallePromocion,

                    fontSize = 14.sp
                )
            }
        }

        if (
            url != null &&
            !errorImagen
        ) {

            AsyncImage(
                model = url,

                contentDescription = titulo,

                modifier =
                    Modifier.fillMaxSize(),

                contentScale =
                    ContentScale.Crop,

                onLoading = {

                    imagenCargada = false

                    errorImagen = false
                },

                onSuccess = {

                    imagenCargada = true

                    errorImagen = false
                },

                onError = {

                    imagenCargada = false

                    errorImagen = true
                }
            )
        }
    }
}

// ==========================================
// SECCIONES DE INFORMACION
// ==========================================

@Composable
private fun SeccionDetallePromocion(
    titulo: String,
    contenido: @Composable ColumnScope.() -> Unit
) {

    Card(
        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(18.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    Color.White
            ),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 1.dp
            )
    ) {

        Column(
            modifier =
                Modifier.padding(18.dp)
        ) {

            Text(
                text = titulo,

                color =
                    MarronDetallePromocion,

                fontSize = 18.sp,

                fontWeight =
                    FontWeight.Bold
            )

            Spacer(
                modifier =
                    Modifier.height(14.dp)
            )

            contenido()
        }
    }
}

// ==========================================
// ETIQUETAS DE PROMOCION
// ==========================================

@Composable
private fun EtiquetaDetallePromocion(
    texto: String,
    fondo: Color,
    colorTexto: Color
) {

    Box(
        modifier = Modifier
            .clip(
                RoundedCornerShape(20.dp)
            )
            .background(fondo)
            .padding(
                horizontal = 14.dp,
                vertical = 7.dp
            )
    ) {

        Text(
            text = texto,

            color = colorTexto,

            fontSize = 13.sp,

            fontWeight =
                FontWeight.SemiBold
        )
    }
}

// ==========================================
// FILA DE FECHA
// ==========================================

@Composable
private fun FilaFechaDetallePromocion(
    titulo: String,
    fecha: String
) {

    Row(
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(
                    RoundedCornerShape(13.dp)
                )
                .background(
                    NaranjaClaroDetallePromocion
                ),

            contentAlignment =
                Alignment.Center
        ) {

            Icon(
                imageVector =
                    Icons.Default.DateRange,

                contentDescription = null,

                tint =
                    NaranjaDetallePromocion,

                modifier =
                    Modifier.size(26.dp)
            )
        }

        Spacer(
            modifier =
                Modifier.width(12.dp)
        )

        Column {

            Text(
                text = titulo,

                color =
                    GrisDetallePromocion,

                fontSize = 12.sp
            )

            Spacer(
                modifier =
                    Modifier.height(4.dp)
            )

            Text(
                text =
                    FormatearFechaDetallePromocion(
                        fecha
                    ),

                color =
                    MarronDetallePromocion,

                fontSize = 15.sp,

                fontWeight =
                    FontWeight.SemiBold
            )
        }
    }
}

// ==========================================
// ESTADOS DE ERROR Y SESION
// ==========================================

@Composable
private fun EstadoDetallePromocion(
    titulo: String,
    descripcion: String,
    esError: Boolean = false,
    textoBoton: String,
    onAccion: () -> Unit
) {

    Card(
        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(20.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    Color.White
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(25.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(
                        RoundedCornerShape(25.dp)
                    )
                    .background(
                        if (esError) {

                            RojoClaroDetallePromocion

                        } else {

                            NaranjaClaroDetallePromocion
                        }
                    ),

                contentAlignment =
                    Alignment.Center
            ) {

                Icon(
                    imageVector = if (esError) {

                        Icons.Default.Warning

                    } else {

                        Icons.Default.Info
                    },

                    contentDescription = null,

                    tint = if (esError) {

                        RojoDetallePromocion

                    } else {

                        NaranjaDetallePromocion
                    },

                    modifier =
                        Modifier.size(42.dp)
                )
            }

            Spacer(
                modifier =
                    Modifier.height(18.dp)
            )

            Text(
                text = titulo,

                color =
                    MarronDetallePromocion,

                fontSize = 21.sp,

                fontWeight =
                    FontWeight.Bold,

                textAlign =
                    TextAlign.Center
            )

            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )

            Text(
                text = descripcion,

                color =
                    GrisDetallePromocion,

                fontSize = 14.sp,

                lineHeight = 22.sp,

                textAlign =
                    TextAlign.Center
            )

            Spacer(
                modifier =
                    Modifier.height(22.dp)
            )

            Button(
                onClick = onAccion,

                modifier =
                    Modifier.fillMaxWidth(),

                shape =
                    RoundedCornerShape(12.dp),

                colors =
                    ButtonDefaults.buttonColors(
                        containerColor =
                            NaranjaDetallePromocion,

                        contentColor =
                            Color.White
                    )
            ) {

                Text(
                    text = textoBoton,

                    fontWeight =
                        FontWeight.SemiBold
                )
            }
        }
    }
}

// ==========================================
// FORMATEAR FECHAS
// ==========================================

private fun FormatearFechaDetallePromocion(
    fecha: String
): String {

    return try {

        val zonaHoraria =
            TimeZone.getTimeZone(
                "America/El_Salvador"
            )

        val formatoEntrada =
            SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.US
            ).apply {

                isLenient = false

                timeZone = zonaHoraria
            }

        val formatoSalida =
            SimpleDateFormat(
                "dd/MM/yyyy 'a las' HH:mm",
                Locale("es", "SV")
            ).apply {

                timeZone = zonaHoraria
            }

        val fechaConvertida =
            formatoEntrada.parse(fecha)

        if (
            fechaConvertida != null &&
            formatoEntrada.format(
                fechaConvertida
            ) == fecha
        ) {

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