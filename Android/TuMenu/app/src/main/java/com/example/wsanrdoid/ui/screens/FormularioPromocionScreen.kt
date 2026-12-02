package com.example.wsanrdoid.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.wsanrdoid.data.model.Platillo
import com.example.wsanrdoid.data.model.Promocion
import com.example.wsanrdoid.ui.viewmodel.PromocionesViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

// =====================================================
// COLORES DEL FORMULARIO
// =====================================================

private val FondoFormularioPromocion =
    Color(0xFFFDF8F3)

private val NaranjaFormularioPromocion =
    Color(0xFFFF6900)

private val CafeFormularioPromocion =
    Color(0xFF382419)

private val GrisFormularioPromocion =
    Color(0xFF85766E)

private val NaranjaClaroFormularioPromocion =
    Color(0xFFFFEDDF)

private val VerdeFormularioPromocion =
    Color(0xFF2E9B72)

private val RojoFormularioPromocion =
    Color(0xFFD84335)

private const val URL_FORMULARIO_PROMOCION =
    "http://10.103.237.126/tu_menu/"

// =====================================================
// ZONA HORARIA
// =====================================================

private val ZonaFormularioPromocion: TimeZone
    get() = TimeZone.getTimeZone(
        "America/El_Salvador"
    )

// =====================================================
// FORMATO DE FECHAS
// =====================================================

private fun formatoFechaFormularioPromocion():
        SimpleDateFormat {

    return SimpleDateFormat(
        "yyyy-MM-dd HH:mm:ss",
        Locale.US
    ).apply {

        isLenient = false

        timeZone = ZonaFormularioPromocion
    }
}

private fun fechaPredeterminadaPromocion(
    diasAdicionales: Int = 0
): String {

    val calendario = Calendar.getInstance(
        ZonaFormularioPromocion
    )

    calendario.add(
        Calendar.DAY_OF_MONTH,
        diasAdicionales
    )

    return formatoFechaFormularioPromocion()
        .format(calendario.time)
}

private fun calendarioFormularioPromocion(
    fecha: String
): Calendar {

    val calendario = Calendar.getInstance(
        ZonaFormularioPromocion
    )

    try {

        val valor =
            formatoFechaFormularioPromocion()
                .parse(fecha)

        if (valor != null) {

            calendario.time = valor
        }

    } catch (_: Exception) {

        // Conservar fecha actual.
    }

    return calendario
}

private fun fechaVisibleFormularioPromocion(
    fecha: String
): String {

    return try {

        val valor =
            formatoFechaFormularioPromocion()
                .parse(fecha)

        if (valor != null) {

            SimpleDateFormat(
                "dd/MM/yyyy",
                Locale.US
            ).apply {

                timeZone =
                    ZonaFormularioPromocion

            }.format(valor)

        } else {

            "Seleccionar"
        }

    } catch (_: Exception) {

        "Seleccionar"
    }
}

private fun horaVisibleFormularioPromocion(
    fecha: String
): String {

    return try {

        val valor =
            formatoFechaFormularioPromocion()
                .parse(fecha)

        if (valor != null) {

            SimpleDateFormat(
                "HH:mm",
                Locale.US
            ).apply {

                timeZone =
                    ZonaFormularioPromocion

            }.format(valor)

        } else {

            "Seleccionar"
        }

    } catch (_: Exception) {

        "Seleccionar"
    }
}

// =====================================================
// OBTENER URL DE IMAGEN
// =====================================================

private fun urlImagenFormularioPromocion(
    imagen: String?
): String? {

    val ruta = imagen?.trim()

    if (
        ruta.isNullOrBlank() ||
        ruta.equals(
            "null",
            ignoreCase = true
        )
    ) {
        return null
    }

    return when {

        ruta.startsWith("http://") ||
                ruta.startsWith("https://") -> {

            ruta
        }

        ruta.startsWith("/tu_menu/") -> {

            URL_FORMULARIO_PROMOCION
                .removeSuffix("/tu_menu/") + ruta
        }

        ruta.startsWith("tu_menu/") -> {

            URL_FORMULARIO_PROMOCION
                .removeSuffix("tu_menu/") + ruta
        }

        else -> {

            URL_FORMULARIO_PROMOCION +
                    ruta.trimStart('/')
        }
    }
}

// =====================================================
// FORMULARIO PRINCIPAL
// =====================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioPromocionScreen(
    token: String,
    promocion: Promocion? = null,
    onVolver: () -> Unit,
    onGuardado: () -> Unit,
    promocionesViewModel: PromocionesViewModel =
        viewModel()
) {

    val vm = promocionesViewModel

    val context = LocalContext.current

    val esEdicion = promocion != null

    val idPromocion =
        promocion?.id_promocion ?: 0

    // ==========================================
    // CAMPOS DEL FORMULARIO
    // ==========================================

    var titulo by rememberSaveable(idPromocion) {

        mutableStateOf(
            promocion?.titulo.orEmpty()
        )
    }

    var descripcion by rememberSaveable(
        idPromocion
    ) {

        mutableStateOf(
            promocion?.descripcion.orEmpty()
        )
    }

    var idPlatillo by rememberSaveable(
        idPromocion
    ) {

        mutableStateOf<Int?>(
            promocion?.id_platillo
        )
    }

    var imagen by rememberSaveable(
        idPromocion
    ) {

        mutableStateOf<String?>(
            promocion?.imagen
        )
    }

    var codigoPromocional by rememberSaveable(
        idPromocion
    ) {

        mutableStateOf(
            promocion?.codigo_promocional
                .orEmpty()
        )
    }

    var condiciones by rememberSaveable(
        idPromocion
    ) {

        mutableStateOf(
            promocion?.condiciones.orEmpty()
        )
    }

    var fechaInicio by rememberSaveable(
        idPromocion
    ) {

        mutableStateOf(
            promocion?.fecha_inicio
                ?: fechaPredeterminadaPromocion()
        )
    }

    var fechaFin by rememberSaveable(
        idPromocion
    ) {

        mutableStateOf(
            promocion?.fecha_fin
                ?: fechaPredeterminadaPromocion(7)
        )
    }

    var exclusiva by rememberSaveable(
        idPromocion
    ) {

        mutableStateOf(
            promocion?.exclusiva ?: 0
        )
    }

    var activa by rememberSaveable(
        idPromocion
    ) {

        mutableStateOf(
            promocion?.activa ?: 1
        )
    }

    // ==========================================
    // ESTADOS DE LA PANTALLA
    // ==========================================

    var mostrarConfirmacionSalida by remember {
        mutableStateOf(false)
    }

    var mostrarConfirmacionImagen by remember {
        mutableStateOf(false)
    }

    var mostrarConfirmacionGuardar by remember {
        mutableStateOf(false)
    }

    var errorLocal by rememberSaveable(
        idPromocion
    ) {
        mutableStateOf<String?>(null)
    }

    var formularioModificado by rememberSaveable(
        idPromocion
    ) {
        mutableStateOf(false)
    }

    var salidaProcesada by remember {
        mutableStateOf(false)
    }

    val guardando =
        vm.guardandoPromocion

    val validandoImagen =
        vm.validandoImagen

    val subiendoImagen =
        vm.subiendoImagen

    val imagenLocal =
        vm.imagenLocal

    val habilitado =
        !guardando &&
                !validandoImagen &&
                !vm.requiereIniciarSesion &&
                !vm.guardadoExitoso &&
                !vm.guardadoSinConfirmar

    val tieneImagen =
        imagenLocal != null ||
                !imagen.isNullOrBlank()

    // ==========================================
    // CONFIGURAR SESION
    // ==========================================

    LaunchedEffect(
        token,
        idPromocion
    ) {

        vm.configurarSesion(
            token = token,
            esAdministrador = true
        )

        if (
            !vm.guardandoPromocion &&
            !vm.guardadoExitoso &&
            !vm.guardadoSinConfirmar
        ) {

            if (vm.imagenLocal == null) {

                vm.prepararFormulario()

            } else if (
                !vm.platillosCargados
            ) {

                vm.cargarPlatillos()
            }
        }
    }

    // ==========================================
    // REGISTRAR CAMBIOS
    // ==========================================

    fun registrarCambio() {

        formularioModificado = true

        errorLocal = null

        vm.limpiarErrorFormulario()
    }

    // ==========================================
    // SELECTOR DE IMAGEN
    // ==========================================

    val selectorImagen =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.GetContent()
        ) { uri ->

            if (uri != null) {

                registrarCambio()

                vm.seleccionarImagen(
                    context = context,
                    uri = uri
                )
            }
        }

    // ==========================================
    // CONTROLAR SALIDA
    // ==========================================

    fun solicitarSalida() {

        if (
            guardando ||
            validandoImagen ||
            salidaProcesada
        ) {
            return
        }

        if (vm.guardadoExitoso) {

            salidaProcesada = true

            onGuardado()

        } else if (
            vm.requiereIniciarSesion ||
            vm.guardadoSinConfirmar
        ) {

            salidaProcesada = true

            vm.limpiarFormulario()

            onVolver()

        } else if (formularioModificado) {

            mostrarConfirmacionSalida = true

        } else {

            salidaProcesada = true

            vm.limpiarFormulario()

            onVolver()
        }
    }

    // ==========================================
    // VALIDAR ANTES DE GUARDAR
    // ==========================================

    fun solicitarGuardado() {

        if (
            !habilitado ||
            vm.ocupado ||
            !vm.promocionesCargadas
        ) {
            return
        }

        val error = vm.validarFormulario(
            titulo = titulo,
            descripcion = descripcion,
            idPlatillo = idPlatillo,
            imagen = imagen,
            codigoPromocional = codigoPromocional,
            condiciones = condiciones,
            fechaInicio = fechaInicio,
            fechaFin = fechaFin,
            exclusiva = exclusiva,
            activa = activa,
            esEdicion = esEdicion
        )

        if (error != null) {

            errorLocal = error

            return
        }

        errorLocal = null

        mostrarConfirmacionGuardar = true
    }

    // ==========================================
    // GUARDAR PROMOCION
    // ==========================================

    fun guardarPromocion() {

        mostrarConfirmacionGuardar = false

        if (
            !habilitado ||
            vm.ocupado ||
            !vm.promocionesCargadas
        ) {
            return
        }

        if (esEdicion) {

            vm.actualizarPromocion(
                idPromocion = idPromocion,
                titulo = titulo,
                descripcion = descripcion,
                idPlatillo = idPlatillo,
                imagen = imagen,
                codigoPromocional = codigoPromocional,
                condiciones = condiciones,
                fechaInicio = fechaInicio,
                fechaFin = fechaFin,
                exclusiva = exclusiva,
                activa = activa
            )

        } else {

            vm.crearPromocion(
                titulo = titulo,
                descripcion = descripcion,
                idPlatillo = idPlatillo,
                imagen = imagen,
                codigoPromocional = codigoPromocional,
                condiciones = condiciones,
                fechaInicio = fechaInicio,
                fechaFin = fechaFin,
                exclusiva = exclusiva,
                activa = activa
            )
        }
    }

    // ==========================================
    // BOTON FISICO DE RETROCESO
    // ==========================================

    BackHandler(enabled = true) {

        solicitarSalida()
    }

    // ==========================================
    // PANTALLA PRINCIPAL
    // ==========================================

    Scaffold(
        containerColor =
            FondoFormularioPromocion,
        topBar = {

            TopAppBar(
                title = {

                    Text(
                        text = if (esEdicion) {

                            "Editar promoción"

                        } else {

                            "Nueva promoción"
                        },
                        color =
                            CafeFormularioPromocion,
                        fontSize = 20.sp,
                        fontWeight =
                            FontWeight.Bold
                    )
                },
                navigationIcon = {

                    IconButton(
                        onClick = {
                            solicitarSalida()
                        },
                        enabled =
                            !guardando &&
                                    !validandoImagen
                    ) {

                        Icon(
                            imageVector =
                                Icons.AutoMirrored
                                    .Filled.ArrowBack,
                            contentDescription =
                                "Volver",
                            tint =
                                CafeFormularioPromocion
                        )
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor =
                            FondoFormularioPromocion
                    )
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(
                    rememberScrollState()
                )
                .imePadding()
                .padding(
                    horizontal = 16.dp,
                    vertical = 12.dp
                ),
            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            // ======================================
            // ENCABEZADO
            // ======================================

            Card(
                modifier =
                    Modifier.fillMaxWidth(),
                shape =
                    RoundedCornerShape(18.dp),
                colors =
                    CardDefaults.cardColors(
                        containerColor =
                            NaranjaClaroFormularioPromocion
                    )
            ) {

                Row(
                    modifier =
                        Modifier.padding(16.dp),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.LocalOffer,
                        contentDescription = null,
                        tint =
                            NaranjaFormularioPromocion,
                        modifier =
                            Modifier.size(42.dp)
                    )

                    Spacer(
                        Modifier.width(12.dp)
                    )

                    Column(
                        modifier =
                            Modifier.weight(1f)
                    ) {

                        Text(
                            text = if (esEdicion) {

                                "Actualizar promoción"

                            } else {

                                "Registrar promoción"
                            },
                            color =
                                CafeFormularioPromocion,
                            fontSize = 18.sp,
                            fontWeight =
                                FontWeight.Bold
                        )

                        Spacer(
                            Modifier.height(4.dp)
                        )

                        Text(
                            text = if (esEdicion) {

                                "Modifica la información de esta oferta."

                            } else {

                                "Crea una nueva oferta para los clientes del restaurante."
                            },
                            color =
                                GrisFormularioPromocion,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // ======================================
            // SESION NO DISPONIBLE
            // ======================================

            if (vm.requiereIniciarSesion) {

                MensajeFormularioPromocion(
                    mensaje =
                        "Tu sesión no está disponible. Regresa al panel e inicia sesión nuevamente.",
                    esError = true
                )

                Button(
                    onClick = {
                        solicitarSalida()
                    },
                    modifier =
                        Modifier.fillMaxWidth(),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor =
                                NaranjaFormularioPromocion
                        )
                ) {

                    Text("Regresar")
                }

            } else {

                // ==================================
                // ESTADO DEL LISTADO
                // ==================================

                if (vm.cargando) {

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),
                        verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.Center
                    ) {

                        CircularProgressIndicator(
                            modifier =
                                Modifier.size(22.dp),
                            color =
                                NaranjaFormularioPromocion,
                            strokeWidth = 2.dp
                        )

                        Spacer(
                            Modifier.width(10.dp)
                        )

                        Text(
                            text =
                                "Consultando promociones...",
                            color =
                                GrisFormularioPromocion,
                            fontSize = 13.sp
                        )
                    }

                } else if (
                    !vm.promocionesCargadas &&
                    !vm.guardadoExitoso &&
                    !vm.guardadoSinConfirmar
                ) {

                    MensajeFormularioPromocion(
                        mensaje =
                            vm.mensajeError
                                ?: "No se pudo confirmar el listado de promociones.",
                        esError = true
                    )

                    OutlinedButton(
                        onClick = {
                            vm.actualizarPromociones()
                        },
                        enabled = !vm.ocupado,
                        modifier =
                            Modifier.fillMaxWidth()
                    ) {

                        Text("Reintentar consulta")
                    }
                }

                // ==================================
                // MENSAJES DE ERROR
                // ==================================

                val errorVisible =
                    errorLocal
                        ?: vm.errorFormulario

                errorVisible?.let {

                    MensajeFormularioPromocion(
                        mensaje = it,
                        esError = true
                    )
                }

                // ==================================
                // MENSAJE DE EXITO
                // ==================================

                if (vm.guardadoExitoso) {

                    MensajeFormularioPromocion(
                        mensaje =
                            vm.mensajeFormulario
                                ?: "Promoción guardada correctamente.",
                        esError = false
                    )
                }

                // ==================================
                // IMAGEN PROMOCIONAL
                // ==================================

                SeccionFormularioPromocion(
                    titulo = "Imagen promocional"
                ) {

                    VistaImagenFormularioPromocion(
                        imagen = imagen,
                        imagenLocal = imagenLocal
                    )

                    when {

                        validandoImagen -> {

                            LinearProgressIndicator(
                                modifier =
                                    Modifier.fillMaxWidth(),
                                color =
                                    NaranjaFormularioPromocion
                            )

                            Text(
                                text =
                                    "Validando imagen seleccionada...",
                                color =
                                    GrisFormularioPromocion,
                                fontSize = 13.sp
                            )
                        }

                        subiendoImagen -> {

                            LinearProgressIndicator(
                                modifier =
                                    Modifier.fillMaxWidth(),
                                color =
                                    NaranjaFormularioPromocion
                            )

                            Text(
                                text =
                                    "Subiendo imagen al servidor...",
                                color =
                                    NaranjaFormularioPromocion,
                                fontSize = 13.sp,
                                fontWeight =
                                    FontWeight.Medium
                            )
                        }

                        imagenLocal != null -> {

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint =
                                        VerdeFormularioPromocion,
                                    modifier =
                                        Modifier.size(20.dp)
                                )

                                Spacer(
                                    Modifier.width(8.dp)
                                )

                                Text(
                                    text =
                                        "Imagen seleccionada correctamente",
                                    color =
                                        VerdeFormularioPromocion,
                                    fontSize = 13.sp,
                                    fontWeight =
                                        FontWeight.Medium
                                )
                            }

                            vm.informacionImagen?.let {

                                Text(
                                    text = it,
                                    color =
                                        GrisFormularioPromocion,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        !imagen.isNullOrBlank() -> {

                            Text(
                                text =
                                    "Se conservará la imagen actual al guardar los cambios.",
                                color =
                                    GrisFormularioPromocion,
                                fontSize = 13.sp
                            )
                        }

                        else -> {

                            Text(
                                text =
                                    "Esta promoción no tiene una imagen asignada.",
                                color =
                                    GrisFormularioPromocion,
                                fontSize = 13.sp
                            )
                        }
                    }

                    vm.errorImagen?.let {

                        MensajeFormularioPromocion(
                            mensaje = it,
                            esError = true
                        )
                    }

                    // ==============================
                    // SELECCIONAR O CAMBIAR IMAGEN
                    // ==============================

                    Button(
                        onClick = {

                            vm.limpiarErrorImagen()

                            selectorImagen.launch(
                                "image/*"
                            )
                        },
                        enabled = habilitado,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape =
                            RoundedCornerShape(12.dp),
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor =
                                    NaranjaFormularioPromocion,
                                contentColor =
                                    Color.White
                            )
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Image,
                            contentDescription = null
                        )

                        Spacer(
                            Modifier.width(8.dp)
                        )

                        Text(
                            text = if (tieneImagen) {

                                "Cambiar imagen"

                            } else {

                                "Seleccionar imagen"
                            },
                            fontWeight =
                                FontWeight.Medium
                        )
                    }

                    // ==============================
                    // CONSERVAR IMAGEN ANTERIOR
                    // ==============================

                    if (
                        imagenLocal != null &&
                        !imagen.isNullOrBlank()
                    ) {

                        OutlinedButton(
                            onClick = {

                                vm.quitarImagenSeleccionada()

                                registrarCambio()
                            },
                            enabled = habilitado,
                            modifier =
                                Modifier.fillMaxWidth(),
                            colors =
                                ButtonDefaults.outlinedButtonColors(
                                    contentColor =
                                        NaranjaFormularioPromocion
                                )
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.Refresh,
                                contentDescription = null
                            )

                            Spacer(
                                Modifier.width(8.dp)
                            )

                            Text(
                                "Conservar imagen anterior"
                            )
                        }
                    }

                    // ==============================
                    // QUITAR IMAGEN
                    // ==============================

                    if (tieneImagen) {

                        OutlinedButton(
                            onClick = {

                                mostrarConfirmacionImagen =
                                    true
                            },
                            enabled = habilitado,
                            modifier =
                                Modifier.fillMaxWidth(),
                            colors =
                                ButtonDefaults.outlinedButtonColors(
                                    contentColor =
                                        RojoFormularioPromocion
                                )
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.Delete,
                                contentDescription = null
                            )

                            Spacer(
                                Modifier.width(8.dp)
                            )

                            Text("Quitar imagen")
                        }
                    }

                    Text(
                        text =
                            "Formatos permitidos: JPG, PNG y WEBP.",
                        color =
                            GrisFormularioPromocion,
                        fontSize = 12.sp
                    )

                    Text(
                        text =
                            "Tamaño máximo: 5 MB. Dimensiones máximas: 6000 × 6000 píxeles.",
                        color =
                            GrisFormularioPromocion,
                        fontSize = 12.sp
                    )

                    Text(
                        text =
                            "La imagen se subirá al servidor cuando confirmes el guardado de la promoción.",
                        color =
                            GrisFormularioPromocion,
                        fontSize = 12.sp
                    )
                }

                // ==================================
                // INFORMACION GENERAL
                // ==================================

                SeccionFormularioPromocion(
                    titulo = "Información general"
                ) {

                    CampoFormularioPromocion(
                        valor = titulo,
                        onCambio = {

                            if (it.length <= 150) {

                                titulo = it

                                registrarCambio()
                            }
                        },
                        etiqueta =
                            "Título de la promoción *",
                        ejemplo =
                            "Ej. Super promoción 2x1",
                        habilitado = habilitado,
                        maximo = 150
                    )

                    CampoFormularioPromocion(
                        valor = descripcion,
                        onCambio = {

                            if (it.length <= 10000) {

                                descripcion = it

                                registrarCambio()
                            }
                        },
                        etiqueta =
                            "Descripción *",
                        ejemplo =
                            "Describe la oferta del restaurante",
                        habilitado = habilitado,
                        maximo = 10000,
                        multilinea = true
                    )

                    SelectorPlatilloPromocion(
                        platillos = vm.platillos,
                        idSeleccionado = idPlatillo,
                        nombreOriginal =
                            promocion?.nombre_platillo,
                        cargando =
                            vm.cargandoPlatillos,
                        cargados =
                            vm.platillosCargados,
                        error =
                            vm.errorPlatillos,
                        habilitado = habilitado,
                        onSeleccionar = {

                            idPlatillo = it

                            registrarCambio()
                        },
                        onReintentar = {

                            vm.cargarPlatillos()
                        }
                    )

                    CampoFormularioPromocion(
                        valor = codigoPromocional,
                        onCambio = {

                            if (it.length <= 50) {

                                codigoPromocional = it

                                registrarCambio()
                            }
                        },
                        etiqueta =
                            "Código promocional",
                        ejemplo =
                            "Ej. SUPER2X1",
                        habilitado = habilitado,
                        maximo = 50
                    )

                    CampoFormularioPromocion(
                        valor = condiciones,
                        onCambio = {

                            if (it.length <= 10000) {

                                condiciones = it

                                registrarCambio()
                            }
                        },
                        etiqueta =
                            "Condiciones",
                        ejemplo =
                            "Escribe las condiciones de la oferta",
                        habilitado = habilitado,
                        maximo = 10000,
                        multilinea = true
                    )
                }

                // ==================================
                // FECHAS DE VIGENCIA
                // ==================================

                SeccionFormularioPromocion(
                    titulo = "Periodo de vigencia"
                ) {

                    SelectorFechaHoraPromocion(
                        titulo =
                            "Fecha y hora de inicio *",
                        fecha = fechaInicio,
                        habilitado = habilitado,
                        onCambio = {

                            fechaInicio = it

                            registrarCambio()
                        }
                    )

                    HorizontalDivider(
                        color =
                            NaranjaClaroFormularioPromocion
                    )

                    SelectorFechaHoraPromocion(
                        titulo =
                            "Fecha y hora de finalización *",
                        fecha = fechaFin,
                        habilitado = habilitado,
                        onCambio = {

                            fechaFin = it

                            registrarCambio()
                        }
                    )

                    Text(
                        text =
                            "La fecha final debe ser posterior a la fecha inicial. Horario de El Salvador.",
                        color =
                            GrisFormularioPromocion,
                        fontSize = 12.sp
                    )
                }

                // ==================================
                // TIPO DE PROMOCION
                // ==================================

                SeccionFormularioPromocion(
                    titulo = "Tipo de promoción"
                ) {

                    OpcionTipoFormularioPromocion(
                        titulo = "Pública",
                        descripcion =
                            "Visible para invitados y clientes registrados.",
                        seleccionado =
                            exclusiva == 0,
                        habilitado = habilitado,
                        onSeleccionar = {

                            exclusiva = 0

                            registrarCambio()
                        }
                    )

                    HorizontalDivider(
                        color =
                            NaranjaClaroFormularioPromocion
                    )

                    OpcionTipoFormularioPromocion(
                        titulo = "Exclusiva",
                        descripcion =
                            "Visible únicamente para clientes registrados.",
                        seleccionado =
                            exclusiva == 1,
                        habilitado = habilitado,
                        onSeleccionar = {

                            exclusiva = 1

                            registrarCambio()
                        }
                    )
                }

                // ==================================
                // ESTADO DE ACTIVACION
                // ==================================

                SeccionFormularioPromocion(
                    titulo = "Estado de la promoción"
                ) {

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Column(
                            modifier =
                                Modifier.weight(1f)
                        ) {

                            Text(
                                text =
                                    "Promoción activa",
                                color =
                                    CafeFormularioPromocion,
                                fontWeight =
                                    FontWeight.Bold,
                                fontSize = 15.sp
                            )

                            Spacer(
                                Modifier.height(5.dp)
                            )

                            Text(
                                text = if (activa == 1) {

                                    "La promoción será visible durante su periodo de vigencia."

                                } else {

                                    "La promoción permanecerá oculta para los clientes."
                                },
                                color =
                                    GrisFormularioPromocion,
                                fontSize = 13.sp
                            )
                        }

                        Spacer(
                            Modifier.width(10.dp)
                        )

                        Switch(
                            checked =
                                activa == 1,
                            onCheckedChange = {

                                activa =
                                    if (it) 1 else 0

                                registrarCambio()
                            },
                            enabled = habilitado,
                            colors =
                                SwitchDefaults.colors(
                                    checkedThumbColor =
                                        Color.White,
                                    checkedTrackColor =
                                        NaranjaFormularioPromocion
                                )
                        )
                    }
                }

                Text(
                    text =
                        "* Campos obligatorios",
                    color =
                        GrisFormularioPromocion,
                    fontSize = 12.sp
                )

                // ==================================
                // ERROR JUNTO AL BOTON
                // ==================================

                errorVisible?.let {

                    MensajeFormularioPromocion(
                        mensaje = it,
                        esError = true
                    )
                }

                // ==================================
                // BOTONES DEL FORMULARIO
                // ==================================

                if (vm.guardadoExitoso) {

                    Button(
                        onClick = {

                            solicitarSalida()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape =
                            RoundedCornerShape(14.dp),
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor =
                                    VerdeFormularioPromocion
                            )
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Check,
                            contentDescription = null
                        )

                        Spacer(
                            Modifier.width(8.dp)
                        )

                        Text(
                            text =
                                "Volver a promociones",
                            fontWeight =
                                FontWeight.Bold
                        )
                    }

                } else if (
                    vm.guardadoSinConfirmar
                ) {

                    Button(
                        onClick = {

                            solicitarSalida()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor =
                                    NaranjaFormularioPromocion
                            )
                    ) {

                        Text(
                            "Regresar y revisar listado"
                        )
                    }

                } else {

                    Button(
                        onClick = {

                            solicitarGuardado()
                        },
                        enabled =
                            habilitado &&
                                    !vm.ocupado &&
                                    vm.promocionesCargadas,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape =
                            RoundedCornerShape(14.dp),
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor =
                                    NaranjaFormularioPromocion,
                                contentColor =
                                    Color.White
                            )
                    ) {

                        if (
                            guardando ||
                            validandoImagen
                        ) {

                            CircularProgressIndicator(
                                modifier =
                                    Modifier.size(22.dp),
                                color =
                                    NaranjaFormularioPromocion,
                                strokeWidth = 2.dp
                            )

                            Spacer(
                                Modifier.width(10.dp)
                            )

                            Text(
                                when {

                                    validandoImagen ->
                                        "Validando imagen..."

                                    subiendoImagen ->
                                        "Subiendo imagen..."

                                    else ->
                                        "Guardando..."
                                }
                            )

                        } else {

                            Icon(
                                imageVector =
                                    Icons.Default.Save,
                                contentDescription = null
                            )

                            Spacer(
                                Modifier.width(8.dp)
                            )

                            Text(
                                text = if (esEdicion) {

                                    "Guardar cambios"

                                } else {

                                    "Guardar promoción"
                                },
                                fontSize = 16.sp,
                                fontWeight =
                                    FontWeight.Bold
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {

                            solicitarSalida()
                        },
                        enabled =
                            !guardando &&
                                    !validandoImagen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape =
                            RoundedCornerShape(14.dp),
                        colors =
                            ButtonDefaults.outlinedButtonColors(
                                contentColor =
                                    NaranjaFormularioPromocion
                            )
                    ) {

                        Text("Cancelar")
                    }
                }
            }

            Spacer(
                Modifier.height(20.dp)
            )
        }
    }

    // ==========================================
    // CONFIRMAR SALIDA
    // ==========================================

    if (mostrarConfirmacionSalida) {

        AlertDialog(
            onDismissRequest = {

                mostrarConfirmacionSalida = false
            },
            icon = {

                Icon(
                    imageVector =
                        Icons.Default.Warning,
                    contentDescription = null,
                    tint =
                        NaranjaFormularioPromocion
                )
            },
            title = {

                Text("¿Descartar cambios?")
            },
            text = {

                Text(
                    "Los cambios que no hayas guardado se perderán."
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        mostrarConfirmacionSalida =
                            false

                        salidaProcesada = true

                        vm.limpiarFormulario()

                        onVolver()
                    }
                ) {

                    Text(
                        text = "Descartar",
                        color =
                            RojoFormularioPromocion
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {

                        mostrarConfirmacionSalida =
                            false
                    }
                ) {

                    Text(
                        text =
                            "Seguir editando",
                        color =
                            NaranjaFormularioPromocion
                    )
                }
            },
            containerColor = Color.White
        )
    }

    // ==========================================
    // CONFIRMAR ELIMINACION DE IMAGEN
    // ==========================================

    if (mostrarConfirmacionImagen) {

        AlertDialog(
            onDismissRequest = {

                mostrarConfirmacionImagen =
                    false
            },
            title = {

                Text("¿Quitar imagen?")
            },
            text = {

                Text(
                    "La promoción quedará sin imagen cuando guardes los cambios."
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        vm.quitarImagenSeleccionada()

                        imagen = null

                        registrarCambio()

                        mostrarConfirmacionImagen =
                            false
                    }
                ) {

                    Text(
                        text = "Quitar",
                        color =
                            RojoFormularioPromocion
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {

                        mostrarConfirmacionImagen =
                            false
                    }
                ) {

                    Text("Cancelar")
                }
            },
            containerColor = Color.White
        )
    }

    // ==========================================
    // CONFIRMAR GUARDADO
    // ==========================================

    if (mostrarConfirmacionGuardar) {

        AlertDialog(
            onDismissRequest = {

                mostrarConfirmacionGuardar =
                    false
            },
            icon = {

                Icon(
                    imageVector =
                        Icons.Default.Save,
                    contentDescription = null,
                    tint =
                        NaranjaFormularioPromocion
                )
            },
            title = {

                Text(
                    if (esEdicion) {

                        "¿Guardar cambios?"

                    } else {

                        "¿Registrar promoción?"
                    }
                )
            },
            text = {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        text = titulo.trim(),
                        fontWeight =
                            FontWeight.Bold
                    )

                    Text(
                        text = if (exclusiva == 1) {

                            "Tipo: Exclusiva"

                        } else {

                            "Tipo: Pública"
                        }
                    )

                    Text(
                        text = if (activa == 1) {

                            "Estado: Activa"

                        } else {

                            "Estado: Inactiva"
                        }
                    )

                    Text(
                        text =
                            "Inicio: " +
                                    fechaVisibleFormularioPromocion(
                                        fechaInicio
                                    ) +
                                    " " +
                                    horaVisibleFormularioPromocion(
                                        fechaInicio
                                    )
                    )

                    Text(
                        text =
                            "Finalización: " +
                                    fechaVisibleFormularioPromocion(
                                        fechaFin
                                    ) +
                                    " " +
                                    horaVisibleFormularioPromocion(
                                        fechaFin
                                    )
                    )

                    Text(
                        text = when {

                            imagenLocal != null ->
                                "Imagen: Se subirá una nueva fotografía."

                            !imagen.isNullOrBlank() ->
                                "Imagen: Se conservará la fotografía actual."

                            else ->
                                "Imagen: Sin fotografía."
                        },
                        color =
                            GrisFormularioPromocion,
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {

                Button(
                    onClick = {

                        guardarPromocion()
                    },
                    enabled =
                        habilitado &&
                                !vm.ocupado,
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor =
                                NaranjaFormularioPromocion
                        )
                ) {

                    Text("Confirmar")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {

                        mostrarConfirmacionGuardar =
                            false
                    }
                ) {

                    Text("Cancelar")
                }
            },
            containerColor = Color.White
        )
    }
}

// =====================================================
// SECCION REUTILIZABLE
// =====================================================

@Composable
private fun SeccionFormularioPromocion(
    titulo: String,
    contenido: @Composable ColumnScope.() -> Unit
) {

    Card(
        modifier =
            Modifier.fillMaxWidth(),
        shape =
            RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor =
                    Color.White
            )
    ) {

        Column(
            modifier =
                Modifier.padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(14.dp)
        ) {

            Text(
                text = titulo,
                color =
                    CafeFormularioPromocion,
                fontSize = 18.sp,
                fontWeight =
                    FontWeight.Bold
            )

            contenido()
        }
    }
}

// =====================================================
// CAMPO DE TEXTO REUTILIZABLE
// =====================================================

@Composable
private fun CampoFormularioPromocion(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    ejemplo: String,
    habilitado: Boolean,
    maximo: Int,
    multilinea: Boolean = false
) {

    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        modifier =
            Modifier.fillMaxWidth(),
        enabled = habilitado,
        label = {

            Text(etiqueta)
        },
        placeholder = {

            Text(
                text = ejemplo,
                fontSize = 13.sp
            )
        },
        singleLine = !multilinea,
        minLines =
            if (multilinea) 3 else 1,
        maxLines =
            if (multilinea) 6 else 1,
        supportingText = {

            Text(
                text =
                    "${valor.length}/$maximo",
                modifier =
                    Modifier.fillMaxWidth(),
                textAlign =
                    TextAlign.End,
                fontSize = 11.sp
            )
        },
        shape =
            RoundedCornerShape(12.dp),
        colors =
            OutlinedTextFieldDefaults.colors(
                focusedBorderColor =
                    NaranjaFormularioPromocion,
                focusedLabelColor =
                    NaranjaFormularioPromocion,
                unfocusedBorderColor =
                    GrisFormularioPromocion,
                cursorColor =
                    NaranjaFormularioPromocion,
                focusedTextColor =
                    CafeFormularioPromocion,
                unfocusedTextColor =
                    CafeFormularioPromocion
            )
    )
}

// =====================================================
// SELECTOR DE PLATILLOS
// =====================================================

@Composable
private fun SelectorPlatilloPromocion(
    platillos: List<Platillo>,
    idSeleccionado: Int?,
    nombreOriginal: String?,
    cargando: Boolean,
    cargados: Boolean,
    error: String?,
    habilitado: Boolean,
    onSeleccionar: (Int?) -> Unit,
    onReintentar: () -> Unit
) {

    var expandido by remember {

        mutableStateOf(false)
    }

    val platilloSeleccionado =
        platillos.firstOrNull {

            it.id_platillo ==
                    idSeleccionado
        }

    val nombreVisible = when {

        idSeleccionado == null -> {

            "Sin platillo asociado"
        }

        platilloSeleccionado != null -> {

            platilloSeleccionado.nombre
        }

        !cargados &&
                !nombreOriginal.isNullOrBlank() -> {

            nombreOriginal
        }

        else -> {

            "Platillo ID: $idSeleccionado"
        }
    }

    Column(
        verticalArrangement =
            Arrangement.spacedBy(8.dp)
    ) {

        Text(
            text =
                "Platillo asociado (opcional)",
            color =
                CafeFormularioPromocion,
            fontWeight =
                FontWeight.Medium,
            fontSize = 14.sp
        )

        Box(
            modifier =
                Modifier.fillMaxWidth()
        ) {

            OutlinedButton(
                onClick = {

                    expandido = true
                },
                enabled =
                    habilitado &&
                            !cargando &&
                            cargados,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp),
                shape =
                    RoundedCornerShape(12.dp),
                colors =
                    ButtonDefaults.outlinedButtonColors(
                        contentColor =
                            CafeFormularioPromocion
                    )
            ) {

                Icon(
                    imageVector =
                        Icons.Default.RestaurantMenu,
                    contentDescription = null,
                    tint =
                        NaranjaFormularioPromocion
                )

                Spacer(
                    Modifier.width(8.dp)
                )

                Text(
                    text = if (cargando) {

                        "Cargando platillos..."

                    } else {

                        nombreVisible
                    },
                    modifier =
                        Modifier.weight(1f)
                )

                Icon(
                    imageVector =
                        Icons.Default.ArrowDropDown,
                    contentDescription =
                        "Seleccionar platillo"
                )
            }

            DropdownMenu(
                expanded =
                    expandido &&
                            habilitado,
                onDismissRequest = {

                    expandido = false
                },
                modifier =
                    Modifier.heightIn(
                        max = 320.dp
                    )
            ) {

                DropdownMenuItem(
                    text = {

                        Text(
                            "Sin platillo asociado"
                        )
                    },
                    onClick = {

                        onSeleccionar(null)

                        expandido = false
                    }
                )

                if (platillos.isNotEmpty()) {

                    HorizontalDivider()
                }

                platillos.forEach { platillo ->

                    DropdownMenuItem(
                        text = {

                            Column {

                                Text(
                                    platillo.nombre
                                )

                                Text(
                                    text = if (
                                        platillo.disponible == 1
                                    ) {

                                        "Disponible"

                                    } else {

                                        "No disponible"
                                    },
                                    color =
                                        GrisFormularioPromocion,
                                    fontSize = 12.sp
                                )
                            }
                        },
                        onClick = {

                            onSeleccionar(
                                platillo.id_platillo
                            )

                            expandido = false
                        }
                    )
                }
            }
        }

        if (cargando) {

            LinearProgressIndicator(
                modifier =
                    Modifier.fillMaxWidth(),
                color =
                    NaranjaFormularioPromocion
            )
        }

        if (error != null) {

            Text(
                text = error,
                color =
                    RojoFormularioPromocion,
                fontSize = 12.sp
            )

            TextButton(
                onClick = onReintentar,
                enabled =
                    habilitado &&
                            !cargando
            ) {

                Text(
                    text =
                        "Reintentar cargar platillos",
                    color =
                        NaranjaFormularioPromocion
                )
            }
        }

        if (
            idSeleccionado != null &&
            cargados &&
            platilloSeleccionado == null
        ) {

            Text(
                text =
                    "El platillo asociado ya no existe en el listado. Selecciona otro o quita la asociación.",
                color =
                    RojoFormularioPromocion,
                fontSize = 12.sp
            )
        }

        if (
            idSeleccionado != null &&
            habilitado
        ) {

            TextButton(
                onClick = {

                    onSeleccionar(null)
                }
            ) {

                Text(
                    text =
                        "Quitar platillo asociado",
                    color =
                        NaranjaFormularioPromocion
                )
            }
        }

        Text(
            text =
                "Puedes asociar la oferta a un platillo o crear una promoción general.",
            color =
                GrisFormularioPromocion,
            fontSize = 12.sp
        )
    }
}

// =====================================================
// SELECTOR DE FECHA Y HORA
// =====================================================

@Composable
private fun SelectorFechaHoraPromocion(
    titulo: String,
    fecha: String,
    habilitado: Boolean,
    onCambio: (String) -> Unit
) {

    val context = LocalContext.current

    Column(
        verticalArrangement =
            Arrangement.spacedBy(8.dp)
    ) {

        Text(
            text = titulo,
            color =
                CafeFormularioPromocion,
            fontWeight =
                FontWeight.Medium,
            fontSize = 14.sp
        )

        Row(
            modifier =
                Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            // ==================================
            // SELECTOR DE FECHA
            // ==================================

            OutlinedButton(
                onClick = {

                    val calendario =
                        calendarioFormularioPromocion(
                            fecha
                        )

                    DatePickerDialog(
                        context,
                        { _, anio, mes, dia ->

                            calendario.set(
                                Calendar.YEAR,
                                anio
                            )

                            calendario.set(
                                Calendar.MONTH,
                                mes
                            )

                            calendario.set(
                                Calendar.DAY_OF_MONTH,
                                dia
                            )

                            onCambio(
                                formatoFechaFormularioPromocion()
                                    .format(
                                        calendario.time
                                    )
                            )
                        },
                        calendario.get(
                            Calendar.YEAR
                        ),
                        calendario.get(
                            Calendar.MONTH
                        ),
                        calendario.get(
                            Calendar.DAY_OF_MONTH
                        )
                    ).show()
                },
                enabled = habilitado,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp),
                shape =
                    RoundedCornerShape(12.dp),
                colors =
                    ButtonDefaults.outlinedButtonColors(
                        contentColor =
                            CafeFormularioPromocion
                    ),
                contentPadding =
                    PaddingValues(8.dp)
            ) {

                Icon(
                    imageVector =
                        Icons.Default.DateRange,
                    contentDescription = null,
                    tint =
                        NaranjaFormularioPromocion,
                    modifier =
                        Modifier.size(20.dp)
                )

                Spacer(
                    Modifier.width(6.dp)
                )

                Text(
                    text =
                        fechaVisibleFormularioPromocion(
                            fecha
                        ),
                    fontSize = 13.sp
                )
            }

            // ==================================
            // SELECTOR DE HORA
            // ==================================

            OutlinedButton(
                onClick = {

                    val calendario =
                        calendarioFormularioPromocion(
                            fecha
                        )

                    TimePickerDialog(
                        context,
                        { _, hora, minuto ->

                            calendario.set(
                                Calendar.HOUR_OF_DAY,
                                hora
                            )

                            calendario.set(
                                Calendar.MINUTE,
                                minuto
                            )

                            calendario.set(
                                Calendar.SECOND,
                                0
                            )

                            calendario.set(
                                Calendar.MILLISECOND,
                                0
                            )

                            onCambio(
                                formatoFechaFormularioPromocion()
                                    .format(
                                        calendario.time
                                    )
                            )
                        },
                        calendario.get(
                            Calendar.HOUR_OF_DAY
                        ),
                        calendario.get(
                            Calendar.MINUTE
                        ),
                        true
                    ).show()
                },
                enabled = habilitado,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp),
                shape =
                    RoundedCornerShape(12.dp),
                colors =
                    ButtonDefaults.outlinedButtonColors(
                        contentColor =
                            CafeFormularioPromocion
                    ),
                contentPadding =
                    PaddingValues(8.dp)
            ) {

                Icon(
                    imageVector =
                        Icons.Default.AccessTime,
                    contentDescription = null,
                    tint =
                        NaranjaFormularioPromocion,
                    modifier =
                        Modifier.size(20.dp)
                )

                Spacer(
                    Modifier.width(6.dp)
                )

                Text(
                    text =
                        horaVisibleFormularioPromocion(
                            fecha
                        ),
                    fontSize = 13.sp
                )
            }
        }
    }
}

// =====================================================
// OPCIONES PUBLICA Y EXCLUSIVA
// =====================================================

@Composable
private fun OpcionTipoFormularioPromocion(
    titulo: String,
    descripcion: String,
    seleccionado: Boolean,
    habilitado: Boolean,
    onSeleccionar: () -> Unit
) {

    Row(
        modifier =
            Modifier.fillMaxWidth(),
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        RadioButton(
            selected = seleccionado,
            onClick = onSeleccionar,
            enabled = habilitado,
            colors =
                RadioButtonDefaults.colors(
                    selectedColor =
                        NaranjaFormularioPromocion,
                    unselectedColor =
                        GrisFormularioPromocion
                )
        )

        Column(
            modifier =
                Modifier.weight(1f)
        ) {

            Text(
                text = titulo,
                color =
                    CafeFormularioPromocion,
                fontWeight =
                    FontWeight.Bold,
                fontSize = 15.sp
            )

            Spacer(
                Modifier.height(4.dp)
            )

            Text(
                text = descripcion,
                color =
                    GrisFormularioPromocion,
                fontSize = 13.sp
            )
        }
    }
}

// =====================================================
// VISTA PREVIA DE IMAGEN
// =====================================================

@Composable
private fun VistaImagenFormularioPromocion(
    imagen: String?,
    imagenLocal: Uri? = null
) {

    val modeloImagen: Any? =
        imagenLocal
            ?: urlImagenFormularioPromocion(
                imagen
            )

    var errorImagen by remember(modeloImagen) {

        mutableStateOf(false)
    }

    var cargandoImagen by remember(modeloImagen) {

        mutableStateOf(
            modeloImagen != null
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(
                RoundedCornerShape(14.dp)
            )
            .background(
                NaranjaClaroFormularioPromocion
            ),
        contentAlignment =
            Alignment.Center
    ) {

        if (
            modeloImagen != null &&
            !errorImagen
        ) {

            AsyncImage(
                model = modeloImagen,
                contentDescription =
                    "Imagen promocional",
                modifier =
                    Modifier.fillMaxSize(),
                contentScale =
                    ContentScale.Crop,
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
                    color =
                        NaranjaFormularioPromocion
                )
            }

        } else {

            Column(
                modifier =
                    Modifier.padding(16.dp),
                horizontalAlignment =
                    Alignment.CenterHorizontally,
                verticalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                Icon(
                    imageVector = if (
                        errorImagen
                    ) {

                        Icons.Default.ErrorOutline

                    } else {

                        Icons.Default.Image
                    },
                    contentDescription = null,
                    tint =
                        NaranjaFormularioPromocion,
                    modifier =
                        Modifier.size(60.dp)
                )

                Text(
                    text = if (errorImagen) {

                        "No se pudo cargar la imagen"

                    } else {

                        "Sin imagen promocional"
                    },
                    color =
                        GrisFormularioPromocion,
                    fontSize = 14.sp,
                    textAlign =
                        TextAlign.Center
                )

                if (!errorImagen) {

                    Text(
                        text =
                            "Selecciona una fotografía de tu galería.",
                        color =
                            GrisFormularioPromocion,
                        fontSize = 12.sp,
                        textAlign =
                            TextAlign.Center
                    )
                }
            }
        }
    }
}

// =====================================================
// MENSAJES DE EXITO Y ERROR
// =====================================================

@Composable
private fun MensajeFormularioPromocion(
    mensaje: String,
    esError: Boolean
) {

    val color = if (esError) {

        RojoFormularioPromocion

    } else {

        VerdeFormularioPromocion
    }

    val fondo = if (esError) {

        Color(0xFFFFE9E6)

    } else {

        Color(0xFFE5F5EC)
    }

    Card(
        modifier =
            Modifier.fillMaxWidth(),
        shape =
            RoundedCornerShape(12.dp),
        colors =
            CardDefaults.cardColors(
                containerColor =
                    fondo
            )
    ) {

        Row(
            modifier =
                Modifier.padding(14.dp),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Icon(
                imageVector = if (esError) {

                    Icons.Default.ErrorOutline

                } else {

                    Icons.Default.CheckCircle
                },
                contentDescription = null,
                tint = color,
                modifier =
                    Modifier.size(24.dp)
            )

            Spacer(
                Modifier.width(10.dp)
            )

            Text(
                text = mensaje,
                color = color,
                fontSize = 14.sp,
                modifier =
                    Modifier.weight(1f)
            )
        }
    }
}