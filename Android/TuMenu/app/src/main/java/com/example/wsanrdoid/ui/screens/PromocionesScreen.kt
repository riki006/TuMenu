package com.example.wsanrdoid.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.wsanrdoid.data.model.Promocion
import com.example.wsanrdoid.ui.viewmodel.PromocionesViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

// ==========================================
// COLORES DE TU MENU
// ==========================================

private val FondoPromocionesCliente =
    Color(0xFFFDF8F3)

private val NaranjaPromocionesCliente =
    Color(0xFFFF6900)

private val MarronPromocionesCliente =
    Color(0xFF382419)

private val NaranjaClaroPromocionesCliente =
    Color(0xFFFFEDDF)

private val GrisPromocionesCliente =
    Color(0xFF85766E)

private val VerdePromocionesCliente =
    Color(0xFF2E9B72)

private val RojoPromocionesCliente =
    Color(0xFFD84335)

private val VerdeClaroPromocionesCliente =
    Color(0xFFE5F5EC)

private val RojoClaroPromocionesCliente =
    Color(0xFFFFEBEE)

// ==========================================
// CONFIGURACION DEL SERVIDOR
// ==========================================

private const val URL_PROMOCIONES_CLIENTE =
    "http://10.103.237.126/tu_menu/"

private val PatronImagenPromocionesCliente = Regex(
    "^fotos_promociones/[a-f0-9]{32}\\.(jpg|png|webp)$"
)

// ==========================================
// PANTALLA PRINCIPAL DE PROMOCIONES
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromocionesScreen(
    token: String?,
    esInvitado: Boolean,
    onVerDetalle: (Promocion) -> Unit,
    onIniciarSesion: () -> Unit,
    promocionesViewModel: PromocionesViewModel =
        viewModel(key = "promociones_cliente")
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
        !esInvitado && !tokenCliente.isNullOrBlank()

    var sesionPreparada by remember(
        tokenCliente,
        esInvitado
    ) {
        mutableStateOf(false)
    }

    // ==========================================
    // CONFIGURAR SESION
    // ==========================================

    LaunchedEffect(
        vm,
        tokenCliente,
        esInvitado
    ) {

        sesionPreparada = false

        vm.limpiarPromociones()

        if (esInvitado || clienteRegistrado) {

            vm.configurarSesion(
                token = tokenCliente,
                esAdministrador = false
            )

            vm.cambiarFiltroEstado("vigente")

            sesionPreparada = true
        }
    }

    // ==========================================
    // FILTRAR PROMOCIONES PERMITIDAS
    // ==========================================

    val promocionesPermitidas = if (
        sesionPreparada &&
        !vm.requiereIniciarSesion &&
        vm.promocionesCargadas
    ) {

        vm.promociones.filter { promocion ->

            promocion.estaActiva &&
                    promocion.estaVigente &&
                    (
                            promocion.esPublica ||
                                    (
                                            clienteRegistrado &&
                                                    promocion.esExclusiva
                                            )
                            )
        }

    } else {

        emptyList()
    }

    val promocionesVisibles = if (
        sesionPreparada &&
        !vm.requiereIniciarSesion &&
        vm.promocionesCargadas
    ) {

        vm.promocionesFiltradas.filter { promocion ->

            promocion.estaActiva &&
                    promocion.estaVigente &&
                    (
                            promocion.esPublica ||
                                    (
                                            clienteRegistrado &&
                                                    promocion.esExclusiva
                                            )
                            )
        }

    } else {

        emptyList()
    }

    val totalPublicas =
        promocionesPermitidas.count {
            it.esPublica
        }

    val totalExclusivas =
        promocionesPermitidas.count {
            it.esExclusiva
        }

    val requiereSesion =
        vm.requiereIniciarSesion ||
                (!esInvitado && !clienteRegistrado)

    val controlesHabilitados =
        sesionPreparada &&
                !requiereSesion &&
                !vm.ocupado

    // ==========================================
    // CONTENIDO PRINCIPAL
    // ==========================================

    Scaffold(
        containerColor = FondoPromocionesCliente,
        topBar = {

            TopAppBar(
                title = {

                    Text(
                        text = "Promociones",
                        color = MarronPromocionesCliente,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp
                    )
                },
                actions = {

                    IconButton(
                        onClick = {
                            vm.actualizarPromociones()
                        },
                        enabled = controlesHabilitados
                    ) {

                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription =
                                "Actualizar promociones",
                            tint = if (
                                controlesHabilitados
                            ) {
                                NaranjaPromocionesCliente
                            } else {
                                GrisPromocionesCliente
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor =
                        FondoPromocionesCliente
                )
            )
        }
    ) { paddingInterno ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingInterno),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 24.dp
            ),
            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            // ==========================================
            // ENCABEZADO
            // ==========================================

            item {

                Column {

                    Text(
                        text = "Ofertas y beneficios",
                        color = MarronPromocionesCliente,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text = "Descubre nuestras mejores " +
                                "promociones y disfruta tus " +
                                "platillos favoritos.",
                        color = GrisPromocionesCliente,
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    )
                }
            }

            // ==========================================
            // SESION EXPIRADA
            // ==========================================

            if (requiereSesion) {

                item {

                    EstadoPromocionesCliente(
                        titulo = "Inicia sesión nuevamente",
                        descripcion = vm.mensajeError
                            ?: "Necesitas iniciar sesión " +
                            "para consultar tus beneficios.",
                        esError = true,
                        textoBoton = "Iniciar sesión",
                        onAccion = onIniciarSesion
                    )
                }

            } else {

                // ==========================================
                // BENEFICIOS SEGUN EL USUARIO
                // ==========================================

                item {

                    BannerPromocionesCliente(
                        esInvitado = esInvitado,
                        onIniciarSesion = onIniciarSesion
                    )
                }

                // ==========================================
                // BUSCADOR
                // ==========================================

                item {

                    OutlinedTextField(
                        value = vm.busqueda,
                        onValueChange = {
                            vm.cambiarBusqueda(it)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = sesionPreparada,
                        singleLine = true,
                        placeholder = {

                            Text(
                                text = "Buscar promociones...",
                                color = GrisPromocionesCliente,
                                fontSize = 14.sp
                            )
                        },
                        leadingIcon = {

                            Icon(
                                imageVector =
                                    Icons.Default.Search,
                                contentDescription = null,
                                tint =
                                    NaranjaPromocionesCliente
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
                                            "Limpiar búsqueda",
                                        tint =
                                            GrisPromocionesCliente
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors =
                            OutlinedTextFieldDefaults.colors(
                                focusedBorderColor =
                                    NaranjaPromocionesCliente,
                                unfocusedBorderColor =
                                    Color(0xFFE5D8CF),
                                focusedContainerColor =
                                    Color.White,
                                unfocusedContainerColor =
                                    Color.White,
                                cursorColor =
                                    NaranjaPromocionesCliente,
                                focusedTextColor =
                                    MarronPromocionesCliente,
                                unfocusedTextColor =
                                    MarronPromocionesCliente
                            )
                    )
                }

                // ==========================================
                // FILTROS PARA CLIENTES
                // ==========================================

                if (clienteRegistrado) {

                    item {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(
                                    rememberScrollState()
                                ),
                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            FiltroPromocionesCliente(
                                texto = "Todas",
                                seleccionado =
                                    vm.filtroTipo == "todas",
                                habilitado =
                                    sesionPreparada,
                                onClick = {
                                    vm.cambiarFiltroTipo(
                                        "todas"
                                    )
                                }
                            )

                            FiltroPromocionesCliente(
                                texto = "Públicas",
                                seleccionado =
                                    vm.filtroTipo == "publicas",
                                habilitado =
                                    sesionPreparada,
                                onClick = {
                                    vm.cambiarFiltroTipo(
                                        "publicas"
                                    )
                                }
                            )

                            FiltroPromocionesCliente(
                                texto = "Exclusivas",
                                seleccionado =
                                    vm.filtroTipo ==
                                            "exclusivas",
                                habilitado =
                                    sesionPreparada,
                                onClick = {
                                    vm.cambiarFiltroTipo(
                                        "exclusivas"
                                    )
                                }
                            )
                        }
                    }
                }

                // ==========================================
                // ESTADISTICAS
                // ==========================================

                if (
                    sesionPreparada &&
                    vm.promocionesCargadas
                ) {

                    item {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            ResumenPromocionesCliente(
                                titulo = "Públicas",
                                cantidad = totalPublicas,
                                modifier = Modifier.weight(1f)
                            )

                            if (clienteRegistrado) {

                                ResumenPromocionesCliente(
                                    titulo = "Exclusivas",
                                    cantidad = totalExclusivas,
                                    modifier =
                                        Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // ==========================================
                // ESTADOS DEL LISTADO
                // ==========================================

                when {

                    !sesionPreparada || vm.cargando -> {

                        item {

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                horizontalAlignment =
                                    Alignment.CenterHorizontally
                            ) {

                                CircularProgressIndicator(
                                    color =
                                        NaranjaPromocionesCliente
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(16.dp)
                                )

                                Text(
                                    text =
                                        "Cargando promociones...",
                                    color =
                                        GrisPromocionesCliente,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    vm.mensajeError != null -> {

                        item {

                            EstadoPromocionesCliente(
                                titulo =
                                    "No se pudieron cargar " +
                                            "las promociones",
                                descripcion =
                                    vm.mensajeError.orEmpty(),
                                esError = true,
                                textoBoton = "Reintentar",
                                onAccion = {
                                    vm.actualizarPromociones()
                                }
                            )
                        }
                    }

                    !vm.promocionesCargadas -> {

                        item {

                            EstadoPromocionesCliente(
                                titulo =
                                    "Promociones no disponibles",
                                descripcion =
                                    "Actualiza el listado " +
                                            "para consultar " +
                                            "las promociones.",
                                textoBoton = "Actualizar",
                                onAccion = {
                                    vm.actualizarPromociones()
                                }
                            )
                        }
                    }

                    promocionesPermitidas.isEmpty() -> {

                        item {

                            EstadoPromocionesCliente(
                                titulo =
                                    "No hay promociones vigentes",
                                descripcion =
                                    "Pronto tendremos nuevas " +
                                            "ofertas para ti.",
                                textoBoton = "Actualizar",
                                onAccion = {
                                    vm.actualizarPromociones()
                                }
                            )
                        }
                    }

                    promocionesVisibles.isEmpty() -> {

                        item {

                            EstadoPromocionesCliente(
                                titulo =
                                    "No se encontraron " +
                                            "promociones",
                                descripcion =
                                    "Prueba con otra búsqueda " +
                                            "o cambia los filtros.",
                                textoBoton = "Limpiar filtros",
                                onAccion = {

                                    vm.limpiarFiltros()

                                    vm.cambiarFiltroEstado(
                                        "vigente"
                                    )
                                }
                            )
                        }
                    }

                    else -> {

                        // ==========================================
                        // CANTIDAD DE RESULTADOS
                        // ==========================================

                        item {

                            Row(
                                modifier =
                                    Modifier.fillMaxWidth(),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Text(
                                    text =
                                        "Promociones disponibles",
                                    color =
                                        MarronPromocionesCliente,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier =
                                        Modifier.weight(1f)
                                )

                                Text(
                                    text =
                                        "${promocionesVisibles.size}",
                                    color =
                                        NaranjaPromocionesCliente,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                )
                            }
                        }

                        // ==========================================
                        // TARJETAS DE PROMOCIONES
                        // ==========================================

                        items(
                            items = promocionesVisibles,
                            key = {
                                it.id_promocion
                            }
                        ) { promocion ->

                            TarjetaPromocionCliente(
                                promocion = promocion,
                                habilitado =
                                    controlesHabilitados,
                                onVerDetalle = {

                                    if (
                                        controlesHabilitados
                                    ) {

                                        onVerDetalle(promocion)
                                    }
                                }
                            )
                        }

                        // ==========================================
                        // INFORMACION FINAL
                        // ==========================================

                        item {

                            Text(
                                text =
                                    "Promociones sujetas a " +
                                            "vigencia, condiciones " +
                                            "y disponibilidad " +
                                            "del restaurante.",
                                color =
                                    GrisPromocionesCliente,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// BANNER DE BENEFICIOS
// ==========================================

@Composable
private fun BannerPromocionesCliente(
    esInvitado: Boolean,
    onIniciarSesion: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                NaranjaClaroPromocionesCliente
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = NaranjaPromocionesCliente,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(
                    modifier = Modifier.width(12.dp)
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = if (esInvitado) {
                            "¡Obtén beneficios exclusivos!"
                        } else {
                            "Beneficios para clientes"
                        },
                        color = MarronPromocionesCliente,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(5.dp)
                    )

                    Text(
                        text = if (esInvitado) {
                            "Inicia sesión para descubrir " +
                                    "promociones exclusivas."
                        } else {
                            "Disfruta ofertas especiales " +
                                    "por formar parte de Tu Menú."
                        },
                        color = GrisPromocionesCliente,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            }

            if (esInvitado) {

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                Button(
                    onClick = onIniciarSesion,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor =
                            NaranjaPromocionesCliente,
                        contentColor = Color.White
                    )
                ) {

                    Text(
                        text = "Iniciar sesión",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// ==========================================
// FILTRO DE PROMOCIONES
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FiltroPromocionesCliente(
    texto: String,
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
                text = texto,
                fontWeight = if (seleccionado) {
                    FontWeight.SemiBold
                } else {
                    FontWeight.Normal
                }
            )
        },
        shape = RoundedCornerShape(20.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor =
                NaranjaClaroPromocionesCliente,
            labelColor =
                NaranjaPromocionesCliente,
            selectedContainerColor =
                NaranjaPromocionesCliente,
            selectedLabelColor = Color.White
        ),
        border = null
    )
}

// ==========================================
// RESUMEN DE PROMOCIONES
// ==========================================

@Composable
private fun ResumenPromocionesCliente(
    titulo: String,
    cantidad: Int,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {

        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        NaranjaClaroPromocionesCliente
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = if (
                        titulo == "Exclusivas"
                    ) {
                        Icons.Default.Star
                    } else {
                        Icons.Default.Info
                    },
                    contentDescription = null,
                    tint = NaranjaPromocionesCliente,
                    modifier = Modifier.size(23.dp)
                )
            }

            Spacer(
                modifier = Modifier.width(10.dp)
            )

            Column {

                Text(
                    text = cantidad.toString(),
                    color = MarronPromocionesCliente,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = titulo,
                    color = GrisPromocionesCliente,
                    fontSize = 12.sp
                )
            }
        }
    }
}

// ==========================================
// TARJETA DE PROMOCION
// ==========================================

@Composable
private fun TarjetaPromocionCliente(
    promocion: Promocion,
    habilitado: Boolean,
    onVerDetalle: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column {

            // ==========================================
            // IMAGEN
            // ==========================================

            ImagenPromocionCliente(
                imagen = promocion.imagen,
                titulo = promocion.titulo
            )

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                // ==========================================
                // ETIQUETAS
                // ==========================================

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween,
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    EtiquetaPromocionCliente(
                        texto = "Vigente",
                        fondo =
                            VerdeClaroPromocionesCliente,
                        colorTexto =
                            VerdePromocionesCliente
                    )

                    EtiquetaPromocionCliente(
                        texto = if (
                            promocion.esExclusiva
                        ) {
                            "Exclusiva"
                        } else {
                            "Pública"
                        },
                        fondo =
                            NaranjaClaroPromocionesCliente,
                        colorTexto =
                            NaranjaPromocionesCliente
                    )
                }

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                // ==========================================
                // TITULO
                // ==========================================

                Text(
                    text = promocion.titulo,
                    color = MarronPromocionesCliente,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 26.sp
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                // ==========================================
                // DESCRIPCION
                // ==========================================

                Text(
                    text = promocion.descripcion,
                    color = GrisPromocionesCliente,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                // ==========================================
                // PLATILLO ASOCIADO
                // ==========================================

                if (
                    !promocion.nombre_platillo
                        .isNullOrBlank()
                ) {

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint =
                                NaranjaPromocionesCliente,
                            modifier =
                                Modifier.size(18.dp)
                        )

                        Spacer(
                            modifier = Modifier.width(7.dp)
                        )

                        Text(
                            text =
                                promocion.nombre_platillo
                                    .orEmpty(),
                            color =
                                MarronPromocionesCliente,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // ==========================================
                // CODIGO PROMOCIONAL
                // ==========================================

                if (
                    !promocion.codigo_promocional
                        .isNullOrBlank()
                ) {

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                NaranjaClaroPromocionesCliente
                            )
                            .padding(12.dp)
                    ) {

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.Star,
                                contentDescription = null,
                                tint =
                                    NaranjaPromocionesCliente,
                                modifier =
                                    Modifier.size(25.dp)
                            )

                            Spacer(
                                modifier =
                                    Modifier.width(10.dp)
                            )

                            Column {

                                Text(
                                    text =
                                        "Código promocional",
                                    color =
                                        GrisPromocionesCliente,
                                    fontSize = 11.sp
                                )

                                Text(
                                    text =
                                        promocion
                                            .codigo_promocional
                                            .orEmpty(),
                                    color =
                                        NaranjaPromocionesCliente,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                // ==========================================
                // FECHA DE VIGENCIA
                // ==========================================

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = GrisPromocionesCliente,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(
                        modifier = Modifier.width(7.dp)
                    )

                    Text(
                        text = "Válida hasta: " +
                                formatearFechaPromocionCliente(
                                    promocion.fecha_fin
                                ),
                        color = GrisPromocionesCliente,
                        fontSize = 12.sp
                    )
                }

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                // ==========================================
                // BOTON DE DETALLES
                // ==========================================

                Button(
                    onClick = onVerDetalle,
                    enabled = habilitado,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor =
                            NaranjaPromocionesCliente,
                        contentColor = Color.White
                    )
                ) {

                    Text(
                        text = "Ver detalles",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Icon(
                        imageVector =
                            Icons.Default.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

// ==========================================
// IMAGEN DE PROMOCION
// ==========================================

@Composable
private fun ImagenPromocionCliente(
    imagen: String?,
    titulo: String
) {

    val ruta = imagen?.trim()?.takeIf {
        PatronImagenPromocionesCliente.matches(it)
    }

    val url = ruta?.let {
        URL_PROMOCIONES_CLIENTE + it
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
                    125.dp
                } else {
                    200.dp
                }
            )
            .background(
                NaranjaClaroPromocionesCliente
            ),
        contentAlignment = Alignment.Center
    ) {

        // Imagen alternativa mientras carga
        // o cuando no existe una fotografia.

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
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = NaranjaPromocionesCliente,
                    modifier = Modifier.size(46.dp)
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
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
                    color = GrisPromocionesCliente,
                    fontSize = 12.sp
                )
            }
        }

        if (url != null && !errorImagen) {

            AsyncImage(
                model = url,
                contentDescription = titulo,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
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
// ETIQUETAS
// ==========================================

@Composable
private fun EtiquetaPromocionCliente(
    texto: String,
    fondo: Color,
    colorTexto: Color
) {

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(fondo)
            .padding(
                horizontal = 12.dp,
                vertical = 6.dp
            )
    ) {

        Text(
            text = texto,
            color = colorTexto,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ==========================================
// ESTADOS VACIOS Y ERRORES
// ==========================================

@Composable
private fun EstadoPromocionesCliente(
    titulo: String,
    descripcion: String,
    esError: Boolean = false,
    textoBoton: String? = null,
    onAccion: (() -> Unit)? = null
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        if (esError) {
                            RojoClaroPromocionesCliente
                        } else {
                            NaranjaClaroPromocionesCliente
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = if (esError) {
                        Icons.Default.Warning
                    } else {
                        Icons.Default.Search
                    },
                    contentDescription = null,
                    tint = if (esError) {
                        RojoPromocionesCliente
                    } else {
                        NaranjaPromocionesCliente
                    },
                    modifier = Modifier.size(38.dp)
                )
            }

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            Text(
                text = titulo,
                color = MarronPromocionesCliente,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            Text(
                text = descripcion,
                color = GrisPromocionesCliente,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                textAlign = TextAlign.Center
            )

            if (
                textoBoton != null &&
                onAccion != null
            ) {

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                Button(
                    onClick = onAccion,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor =
                            NaranjaPromocionesCliente,
                        contentColor = Color.White
                    )
                ) {

                    Text(
                        text = textoBoton,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// ==========================================
// FORMATEAR FECHA
// ==========================================

private fun formatearFechaPromocionCliente(
    fecha: String
): String {

    return try {

        val zonaHoraria =
            TimeZone.getTimeZone(
                "America/El_Salvador"
            )

        val formatoEntrada = SimpleDateFormat(
            "yyyy-MM-dd HH:mm:ss",
            Locale.US
        ).apply {

            isLenient = false

            timeZone = zonaHoraria
        }

        val formatoSalida = SimpleDateFormat(
            "dd/MM/yyyy HH:mm",
            Locale("es", "SV")
        ).apply {

            timeZone = zonaHoraria
        }

        val fechaConvertida =
            formatoEntrada.parse(fecha)

        if (fechaConvertida != null) {

            formatoSalida.format(fechaConvertida)

        } else {

            fecha
        }

    } catch (e: Exception) {

        fecha
    }
}