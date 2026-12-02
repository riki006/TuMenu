package com.example.wsanrdoid.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel as composeViewModel
import coil.compose.AsyncImage
import com.example.wsanrdoid.data.model.Platillo
import com.example.wsanrdoid.ui.viewmodel.EstadisticasAdminViewModel
import com.example.wsanrdoid.ui.viewmodel.UserViewModel
import com.example.wsanrdoid.ui.viewmodel.PromocionesViewModel

// ==================================================
// COLORES DEL ADMINISTRADOR
// ==================================================

private val FondoAdmin = Color(0xFFFDF8F3)
private val NaranjaAdmin = Color(0xFFFF6900)
private val CafeAdmin = Color(0xFF382419)
private val GrisAdmin = Color(0xFFA88D7E)
private val NaranjaClaroAdmin = Color(0xFFFFEDDF)
private val VerdeAdmin = Color(0xFF2E9B72)
private val RojoAdmin = Color(0xFFD84335)

private const val ServidorAdmin =
    "http://10.103.237.126/tu_menu/"

// ==================================================
// PANTALLA PRINCIPAL DEL ADMINISTRADOR
// ==================================================

@Composable
fun AdminScreen(viewModel: UserViewModel) {

    val estadisticas: EstadisticasAdminViewModel =
        composeViewModel()

    var pantallaActual by rememberSaveable {
        mutableStateOf("panel")
    }

    var pantallaOrigen by rememberSaveable {
        mutableStateOf("panel")
    }

    var platilloSeleccionado by remember {
        mutableStateOf<Platillo?>(null)
    }

    val tokenAdministrador = viewModel.token
        ?.takeIf { it.isNotBlank() }
        ?.let {
            if (it.startsWith("Bearer ", ignoreCase = true)) {
                it
            } else {
                "Bearer $it"
            }
        }

    val nombre =
        viewModel.usuario?.nombre ?: "Administrador"

    val mostrarNavegacion = pantallaActual in listOf(
        "panel",
        "usuarios",
        "perfil"
    )

    val cuentaOcupada =
        viewModel.cuentaOcupada ||
                viewModel.requiereNuevoInicioSesion

    // CARGAR ESTADISTICAS

    LaunchedEffect(
        pantallaActual,
        tokenAdministrador
    ) {
        if (
            pantallaActual == "panel" &&
            viewModel.esAdmin &&
            tokenAdministrador != null
        ) {
            estadisticas.cargarEstadisticas(
                tokenAdministrador
            )
        }
    }

    // LIMPIAR ESTADISTICAS AL SALIR

    DisposableEffect(estadisticas) {
        onDispose {
            estadisticas.limpiarEstadisticas()
        }
    }

    // BOTON FISICO DE RETROCESO

    BackHandler(
        enabled = pantallaActual != "panel" && pantallaActual != "promociones" && pantallaActual != "historial_envios"
    ) {
        if (!cuentaOcupada) {
            pantallaActual = when (pantallaActual) {
                "agregar", "editar" -> "platillos"
                "configuracion" -> pantallaOrigen
                else -> "panel"
            }
        }
    }

    // VERIFICAR PERMISOS

    if (!viewModel.esAdmin || tokenAdministrador == null) {
        PantallaSinPermisosAdmin(
            onVolver = {
                viewModel.cerrarSesion()
            }
        )
        return
    }

    Scaffold(
        containerColor = FondoAdmin,
        bottomBar = {

            if (mostrarNavegacion) {

                NavigationBar(
                    containerColor = Color.White
                ) {

                    NavigationBarItem(
                        selected = pantallaActual == "panel",
                        enabled = !cuentaOcupada,
                        onClick = {
                            pantallaActual = "panel"
                        },
                        icon = {
                            Icon(
                                Icons.Default.Home,
                                contentDescription = "Inicio"
                            )
                        },
                        label = {
                            Text("Inicio")
                        },
                        colors = ColoresNavegacionAdmin()
                    )

                    NavigationBarItem(
                        selected = pantallaActual == "usuarios",
                        enabled = !cuentaOcupada,
                        onClick = {
                            pantallaActual = "usuarios"
                        },
                        icon = {
                            Icon(
                                Icons.Default.People,
                                contentDescription = "Usuarios"
                            )
                        },
                        label = {
                            Text("Usuarios")
                        },
                        colors = ColoresNavegacionAdmin()
                    )

                    NavigationBarItem(
                        selected = pantallaActual == "perfil",
                        enabled = !cuentaOcupada,
                        onClick = {
                            pantallaActual = "perfil"
                        },
                        icon = {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = "Perfil"
                            )
                        },
                        label = {
                            Text("Perfil")
                        },
                        colors = ColoresNavegacionAdmin()
                    )
                }
            }
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            when (pantallaActual) {

                // PANEL PRINCIPAL

                "panel" -> {

                    PanelPrincipalAdmin(
                        nombre = nombre,
                        foto = viewModel.fotoPerfil,
                        estadisticas = estadisticas,
                        onActualizar = {
                            estadisticas.cargarEstadisticas(
                                tokenAdministrador
                            )
                        },
                        onPerfil = {
                            pantallaActual = "perfil"
                        },
                        onPlatillos = {
                            pantallaActual = "platillos"
                        },
                        onCategorias = {
                            pantallaActual = "categorias"
                        },

                        // NUEVO ACCESO A PROMOCIONES

                        onPromociones = {
                            pantallaActual = "promociones"
                        },

                        onHistorialEnvios = {
                            pantallaActual = "historial_envios"
                        },
                        onUsuarios = {
                            pantallaActual = "usuarios"
                        },
                        onConfiguracion = {
                            pantallaOrigen = "panel"
                            pantallaActual = "configuracion"
                        },
                        onVistaCliente = {
                            pantallaActual = "vista_cliente"
                        }
                    )
                }

                // GESTION DE PLATILLOS

                "platillos" -> {

                    GestionPlatillosScreen(
                        token = tokenAdministrador,
                        onVolver = {
                            pantallaActual = "panel"
                        },
                        onAgregar = {
                            pantallaActual = "agregar"
                        },
                        onEditar = { platillo ->
                            platilloSeleccionado = platillo
                            pantallaActual = "editar"
                        }
                    )
                }

                // AGREGAR PLATILLO

                "agregar" -> {

                    AgregarPlatilloScreen(
                        token = tokenAdministrador,
                        onVolver = {
                            pantallaActual = "platillos"
                        },
                        onGuardado = {
                            pantallaActual = "platillos"
                        }
                    )
                }

                // EDITAR PLATILLO

                "editar" -> {

                    val platillo = platilloSeleccionado

                    if (platillo != null) {

                        EditarPlatilloScreen(
                            platillo = platillo,
                            token = tokenAdministrador,
                            onVolver = {
                                pantallaActual = "platillos"
                            },
                            onGuardado = {
                                platilloSeleccionado = null
                                pantallaActual = "platillos"
                            }
                        )

                    } else {

                        LaunchedEffect(Unit) {
                            pantallaActual = "platillos"
                        }
                    }
                }

                // GESTION DE CATEGORIAS

                "categorias" -> {

                    GestionCategoriasScreen(
                        token = tokenAdministrador,
                        onVolver = {
                            pantallaActual = "panel"
                        }
                    )
                }

                // ======================================
                // NUEVA GESTION DE PROMOCIONES
                // ======================================

                "promociones" -> {

                    key(tokenAdministrador) {
                        FlujoPromocionesAdmin(
                            token = tokenAdministrador,
                            onVolver = { pantallaActual = "panel" }
                        )
                    }
                }

                "historial_envios" -> {
                    key(tokenAdministrador) {
                        HistorialEnviosScreen(
                            token = tokenAdministrador,
                            onVolver = { pantallaActual = "panel" }
                        )
                    }
                }

                // GESTION DE USUARIOS

                "usuarios" -> {

                    GestionUsuariosScreen(
                        token = tokenAdministrador,
                        onVolver = {
                            pantallaActual = "panel"
                        }
                    )
                }

                // CONFIGURACION DEL RESTAURANTE

                "configuracion" -> {

                    ConfiguracionRestauranteScreen(
                        token = tokenAdministrador,
                        onVolver = {
                            pantallaActual = pantallaOrigen
                        }
                    )
                }

                // PERFIL DEL ADMINISTRADOR

                "perfil" -> {

                    PerfilAdministrador(
                        viewModel = viewModel,
                        onConfiguracion = {
                            pantallaOrigen = "perfil"
                            pantallaActual = "configuracion"
                        },
                        onCerrarSesion = {
                            estadisticas.limpiarEstadisticas()
                            pantallaActual = "panel"
                            viewModel.cerrarSesion()
                        }
                    )
                }

                // VISTA PREVIA DEL CLIENTE

                "vista_cliente" -> {

                    VistaClienteAdmin(
                        onVolver = {
                            pantallaActual = "panel"
                        }
                    )
                }

                else -> {

                    LaunchedEffect(Unit) {
                        pantallaActual = "panel"
                    }
                }
            }
        }
    }
}

// ==================================================
// COLORES DE NAVEGACION
// ==================================================

@Composable
private fun ColoresNavegacionAdmin():
        NavigationBarItemColors {

    return NavigationBarItemDefaults.colors(
        selectedIconColor = NaranjaAdmin,
        selectedTextColor = NaranjaAdmin,
        indicatorColor = NaranjaClaroAdmin,
        unselectedIconColor = GrisAdmin,
        unselectedTextColor = GrisAdmin
    )
}

// ==================================================
// PANEL PRINCIPAL DEL ADMINISTRADOR
// ==================================================

@Composable
private fun PanelPrincipalAdmin(
    nombre: String,
    foto: String?,
    estadisticas: EstadisticasAdminViewModel,
    onActualizar: () -> Unit,
    onPerfil: () -> Unit,
    onPlatillos: () -> Unit,
    onCategorias: () -> Unit,
    onPromociones: () -> Unit,
    onHistorialEnvios: () -> Unit,
    onUsuarios: () -> Unit,
    onConfiguracion: () -> Unit,
    onVistaCliente: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoAdmin)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // ENCABEZADO

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "¡Bienvenido, $nombre!",
                    color = GrisAdmin,
                    fontSize = 14.sp
                )

                Text(
                    text = "Tu Menú",
                    color = CafeAdmin,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
            }

            IconButton(
                onClick = onPerfil
            ) {

                AvatarAdministrador(
                    foto = foto,
                    tamano = 48
                )
            }
        }

        // BANNER PRINCIPAL

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = CafeAdmin
            )
        ) {

            Column(
                modifier = Modifier.padding(22.dp)
            ) {

                Text(
                    text = "ADMINISTRACIÓN",
                    color = Color(0xFFFFBD86),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "Panel de control",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Gestiona tu restaurante desde un solo lugar.",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp,
                    lineHeight = 21.sp
                )
            }
        }

        // ENCABEZADO DE ESTADISTICAS

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            TituloAdministrador(
                texto = "Resumen general",
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = onActualizar,
                enabled = !estadisticas.cargando
            ) {

                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Actualizar estadísticas",
                    tint = if (estadisticas.cargando) {
                        GrisAdmin
                    } else {
                        NaranjaAdmin
                    }
                )
            }
        }

        if (estadisticas.cargando) {

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = NaranjaAdmin,
                trackColor = NaranjaClaroAdmin
            )
        }

        estadisticas.mensajeError?.let { mensaje ->

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFE9E5)
                )
            ) {

                Column(
                    modifier = Modifier.padding(14.dp)
                ) {

                    Text(
                        text = mensaje,
                        color = RojoAdmin,
                        fontSize = 13.sp
                    )

                    TextButton(
                        onClick = onActualizar,
                        enabled = !estadisticas.cargando
                    ) {

                        Text(
                            text = "Reintentar",
                            color = NaranjaAdmin
                        )
                    }
                }
            }
        }

        // ESTADISTICAS REALES

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            TarjetaEstadisticaAdmin(
                titulo = "Platillos",
                cantidad = estadisticas.totalPlatillos
                    ?.toString() ?: "—",
                icono = Icons.Default.RestaurantMenu,
                modifier = Modifier.weight(1f),
                onClick = onPlatillos
            )

            TarjetaEstadisticaAdmin(
                titulo = "Categorías",
                cantidad = estadisticas.totalCategorias
                    ?.toString() ?: "—",
                icono = Icons.Default.Category,
                modifier = Modifier.weight(1f),
                onClick = onCategorias
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            TarjetaEstadisticaAdmin(
                titulo = "Usuarios",
                cantidad = estadisticas.totalUsuarios
                    ?.toString() ?: "—",
                icono = Icons.Default.People,
                modifier = Modifier.weight(1f),
                onClick = onUsuarios
            )

            TarjetaEstadisticaAdmin(
                titulo = "Disponibles",
                cantidad = estadisticas.totalDisponibles
                    ?.toString() ?: "—",
                icono = Icons.Default.CheckCircle,
                modifier = Modifier.weight(1f),
                onClick = onPlatillos
            )
        }

        Spacer(Modifier.height(4.dp))

        TituloAdministrador("Gestionar restaurante")

        // GESTIONAR PLATILLOS

        TarjetaAdmin(
            titulo = "Gestionar platillos",
            descripcion = "Agregar, editar y eliminar",
            icono = Icons.Default.RestaurantMenu,
            onClick = onPlatillos
        )

        // GESTIONAR CATEGORIAS

        TarjetaAdmin(
            titulo = "Gestionar categorías",
            descripcion = "Organiza el menú",
            icono = Icons.Default.Category,
            onClick = onCategorias
        )

        // ======================================
        // NUEVA TARJETA DE PROMOCIONES
        // ======================================

        TarjetaAdmin(
            titulo = "Gestionar promociones",
            descripcion = "Administra las ofertas del restaurante",
            icono = Icons.Default.LocalOffer,
            onClick = onPromociones
        )

        TarjetaAdmin(
            titulo = "Historial de envíos",
            descripcion = "Consulta los correos promocionales enviados",
            icono = Icons.Default.Email,
            onClick = onHistorialEnvios
        )

        // GESTIONAR USUARIOS

        TarjetaAdmin(
            titulo = "Gestionar usuarios",
            descripcion = "Consulta las cuentas registradas",
            icono = Icons.Default.People,
            onClick = onUsuarios
        )

        // CONFIGURACION

        TarjetaAdmin(
            titulo = "Configuración",
            descripcion = "Información del restaurante",
            icono = Icons.Default.Settings,
            onClick = onConfiguracion
        )

        // VISTA DEL CLIENTE

        TarjetaAdmin(
            titulo = "Vista del cliente",
            descripcion = "Visualiza el menú del restaurante",
            icono = Icons.Default.Visibility,
            onClick = onVistaCliente
        )

        Spacer(Modifier.height(12.dp))
    }
}

// ==================================================
// TARJETA DE ESTADISTICAS
// ==================================================

@Composable
private fun TarjetaEstadisticaAdmin(
    titulo: String,
    cantidad: String,
    icono: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {

            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = NaranjaAdmin,
                modifier = Modifier.size(30.dp)
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = cantidad,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = CafeAdmin
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = titulo,
                fontSize = 14.sp,
                color = GrisAdmin
            )
        }
    }
}

// ==================================================
// TARJETAS DE ADMINISTRACION
// ==================================================

@Composable
private fun TarjetaAdmin(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
    habilitado: Boolean = true,
    onClick: () -> Unit
) {

    Card(
        onClick = onClick,
        enabled = habilitado,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(
                        NaranjaClaroAdmin,
                        RoundedCornerShape(13.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = NaranjaAdmin,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = titulo,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = CafeAdmin
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    text = descripcion,
                    fontSize = 12.sp,
                    color = GrisAdmin,
                    lineHeight = 17.sp
                )
            }

            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = "Abrir $titulo",
                tint = NaranjaAdmin,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

// ==================================================
// PERFIL COMPLETO DEL ADMINISTRADOR
// ==================================================

@Composable
private fun PerfilAdministrador(
    viewModel: UserViewModel,
    onConfiguracion: () -> Unit,
    onCerrarSesion: () -> Unit
) {

    val contexto = LocalContext.current

    val usuario = viewModel.usuario

    val foto = viewModel.fotoPerfil

    val tieneFoto =
        !foto.isNullOrBlank() &&
                !foto.equals("null", ignoreCase = true)

    val ocupado =
        viewModel.cuentaOcupada ||
                viewModel.requiereNuevoInicioSesion

    var mostrarOpcionesFoto by remember {
        mutableStateOf(false)
    }

    var confirmarEliminarFoto by remember {
        mutableStateOf(false)
    }

    var confirmarSalida by remember {
        mutableStateOf(false)
    }

    // OPCIONES DE EDICION

    var mostrarEditarPerfil by rememberSaveable(
        viewModel.token
    ) {
        mutableStateOf(false)
    }

    var mostrarCambiarPassword by rememberSaveable(
        viewModel.token
    ) {
        mutableStateOf(false)
    }

    // SELECTOR DE IMAGENES

    val selectorImagen =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri ->

            if (uri != null) {

                viewModel.subirFotoPerfil(
                    context = contexto,
                    uri = uri
                )
            }
        }

    // CONSULTAR PERFIL

    LaunchedEffect(viewModel.token) {
        viewModel.limpiarMensajesPerfil()
        viewModel.cargarPerfil()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoAdmin)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        TituloAdministrador("Mi perfil")

        Spacer(Modifier.height(30.dp))

        // AVATAR CON BOTON DE CAMARA

        Box(
            modifier = Modifier.size(134.dp),
            contentAlignment = Alignment.Center
        ) {

            AvatarAdministrador(
                foto = foto,
                tamano = 116
            )

            if (viewModel.fotoCargando) {

                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .background(
                            Color.Black.copy(alpha = 0.40f)
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(35.dp),
                        strokeWidth = 3.dp
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(43.dp),
                color = FondoAdmin,
                shape = CircleShape
            ) {

                Box(
                    modifier = Modifier.padding(3.dp)
                ) {

                    FilledIconButton(
                        onClick = {
                            viewModel.limpiarMensajesPerfil()
                            mostrarOpcionesFoto = true
                        },
                        enabled = !ocupado,
                        modifier = Modifier.fillMaxSize(),
                        colors = IconButtonDefaults
                            .filledIconButtonColors(
                                containerColor = NaranjaAdmin,
                                contentColor = Color.White,
                                disabledContainerColor = GrisAdmin,
                                disabledContentColor = Color.White
                            )
                    ) {

                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = "Cambiar fotografía",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // NOMBRE DEL ADMINISTRADOR

        Text(
            text = usuario?.nombre ?: "Administrador",
            color = CafeAdmin,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        // CORREO ELECTRONICO

        Text(
            text = usuario?.correo.orEmpty(),
            color = GrisAdmin,
            fontSize = 15.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(14.dp))

        // IDENTIFICADOR DEL ADMINISTRADOR

        Surface(
            color = NaranjaClaroAdmin,
            shape = RoundedCornerShape(30.dp)
        ) {

            Row(
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 9.dp
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = null,
                    tint = NaranjaAdmin,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(Modifier.width(7.dp))

                Text(
                    text = "Administrador",
                    color = NaranjaAdmin,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // AGREGAR O CAMBIAR FOTO

        TextButton(
            onClick = {
                viewModel.limpiarMensajesPerfil()
                mostrarOpcionesFoto = true
            },
            enabled = !ocupado
        ) {

            Text(
                text = if (tieneFoto) {
                    "Cambiar foto de perfil"
                } else {
                    "Agregar foto de perfil"
                },
                color = if (ocupado) {
                    GrisAdmin
                } else {
                    NaranjaAdmin
                },
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
        }

        // ESTADOS DE CARGA

        if (viewModel.perfilCargando) {

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = NaranjaAdmin,
                trackColor = NaranjaClaroAdmin
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Cargando perfil...",
                color = GrisAdmin,
                fontSize = 13.sp
            )
        }

        if (viewModel.fotoCargando) {

            Text(
                text = "Actualizando fotografía...",
                color = GrisAdmin,
                fontSize = 13.sp
            )
        }

        // MENSAJES DE ERROR

        viewModel.perfilError?.let { error ->

            Spacer(Modifier.height(8.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFFFE9E5),
                shape = RoundedCornerShape(12.dp)
            ) {

                Text(
                    text = error,
                    color = RojoAdmin,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(12.dp)
                )
            }

            TextButton(
                onClick = {
                    viewModel.cargarPerfil()
                },
                enabled = !ocupado
            ) {

                Text(
                    text = "Actualizar perfil",
                    color = NaranjaAdmin
                )
            }
        }

        // MENSAJES DE EXITO

        viewModel.perfilMensaje?.let { mensaje ->

            Spacer(Modifier.height(8.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFE5F5EC),
                shape = RoundedCornerShape(12.dp)
            ) {

                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = VerdeAdmin,
                        modifier = Modifier.size(22.dp)
                    )

                    Spacer(Modifier.width(10.dp))

                    Text(
                        text = mensaje,
                        color = VerdeAdmin,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = {
                            viewModel.limpiarMensajesPerfil()
                        },
                        modifier = Modifier.size(32.dp)
                    ) {

                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar mensaje",
                            tint = VerdeAdmin,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // INFORMACION DE LA CUENTA

        TituloAdministrador(
            texto = "Información de la cuenta",
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                FilaInformacionAdmin(
                    icono = Icons.Default.AdminPanelSettings,
                    titulo = "Tipo de usuario",
                    valor = "Administrador"
                )

                SeparadorPerfilAdmin()

                FilaInformacionAdmin(
                    icono = Icons.Default.Badge,
                    titulo = "Nombre completo",
                    valor = usuario?.nombre.orEmpty()
                )

                SeparadorPerfilAdmin()

                FilaInformacionAdmin(
                    icono = Icons.Default.Email,
                    titulo = "Correo electrónico",
                    valor = usuario?.correo.orEmpty()
                )

                SeparadorPerfilAdmin()

                FilaInformacionAdmin(
                    icono = Icons.Default.CalendarToday,
                    titulo = "Fecha de registro",
                    valor = if (viewModel.perfilCargando) {
                        "Cargando..."
                    } else {
                        FormatearFechaRegistroAdmin(
                            viewModel.fechaRegistro
                        )
                    }
                )
            }
        }

        // CONFIGURACION DE LA CUENTA

        Spacer(Modifier.height(24.dp))

        TituloAdministrador(
            texto = "Configuración de la cuenta",
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))

        TarjetaAdmin(
            titulo = "Editar información personal",
            descripcion = "Cambia tu nombre y correo",
            icono = Icons.Default.Edit,
            habilitado = !ocupado,
            onClick = {
                viewModel.limpiarMensajesPerfil()
                viewModel.limpiarEdicionPerfil()
                mostrarEditarPerfil = true
            }
        )

        Spacer(Modifier.height(12.dp))

        TarjetaAdmin(
            titulo = "Cambiar contraseña",
            descripcion = "Protege tu cuenta",
            icono = Icons.Default.Lock,
            habilitado = !ocupado,
            onClick = {
                viewModel.limpiarMensajesPerfil()
                viewModel.limpiarCambioPassword()
                mostrarCambiarPassword = true
            }
        )

        Spacer(Modifier.height(12.dp))

        TarjetaAdmin(
            titulo = "Configuración del restaurante",
            descripcion = "Administrar información del negocio",
            icono = Icons.Default.Settings,
            habilitado = !ocupado,
            onClick = onConfiguracion
        )

        Spacer(Modifier.height(25.dp))

        // CERRAR SESION

        Button(
            onClick = {
                confirmarSalida = true
            },
            enabled = !ocupado,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NaranjaAdmin,
                contentColor = Color.White
            )
        ) {

            Icon(
                imageVector = Icons.Default.ExitToApp,
                contentDescription = null
            )

            Spacer(Modifier.width(10.dp))

            Text(
                text = "Cerrar sesión",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(20.dp))
    }

    // ==================================================
    // EDITAR NOMBRE Y CORREO ELECTRONICO
    // ==================================================

    if (mostrarEditarPerfil) {

        Dialog(
            onDismissRequest = {

                if (!viewModel.editarPerfilCargando) {
                    viewModel.limpiarEdicionPerfil()
                    mostrarEditarPerfil = false
                }
            },
            properties = DialogProperties(
                dismissOnBackPress =
                    !viewModel.editarPerfilCargando,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            )
        ) {

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = FondoAdmin
            ) {

                EditarPerfilScreen(
                    viewModel = viewModel,
                    onVolver = {
                        mostrarEditarPerfil = false
                    }
                )
            }
        }
    }

    // ==================================================
    // CAMBIAR CONTRASENA DEL ADMINISTRADOR
    // ==================================================

    if (
        mostrarCambiarPassword ||
        viewModel.requiereNuevoInicioSesion
    ) {

        Dialog(
            onDismissRequest = {

                if (
                    !viewModel.passwordCargando &&
                    !viewModel.requiereNuevoInicioSesion
                ) {
                    viewModel.limpiarCambioPassword()
                    mostrarCambiarPassword = false
                }
            },
            properties = DialogProperties(
                dismissOnBackPress =
                    !viewModel.passwordCargando &&
                            !viewModel.requiereNuevoInicioSesion,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            )
        ) {

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = FondoAdmin
            ) {

                CambiarPasswordScreen(
                    viewModel = viewModel,
                    onVolver = {
                        mostrarCambiarPassword = false
                    },
                    onCerrarSesion = {
                        mostrarCambiarPassword = false
                        onCerrarSesion()
                    }
                )
            }
        }
    }

    // ==================================================
    // DIALOGO DE OPCIONES DE FOTO
    // ==================================================

    if (mostrarOpcionesFoto) {

        AlertDialog(
            onDismissRequest = {
                mostrarOpcionesFoto = false
            },
            containerColor = FondoAdmin,

            title = {

                Text(
                    text = "Foto de perfil",
                    color = CafeAdmin,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    TarjetaAdmin(
                        titulo = "Elegir de la galería",
                        descripcion = "Selecciona una fotografía",
                        icono = Icons.Default.PhotoLibrary,
                        habilitado = !ocupado,
                        onClick = {
                            mostrarOpcionesFoto = false
                            selectorImagen.launch("image/*")
                        }
                    )

                    if (tieneFoto) {

                        OutlinedButton(
                            onClick = {
                                mostrarOpcionesFoto = false
                                confirmarEliminarFoto = true
                            },
                            enabled = !ocupado,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults
                                .outlinedButtonColors(
                                    contentColor = RojoAdmin
                                )
                        ) {

                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null
                            )

                            Spacer(Modifier.width(8.dp))

                            Text("Eliminar fotografía")
                        }
                    }

                    Text(
                        text = "Formatos JPG, PNG o WEBP. Máximo 5 MB.",
                        fontSize = 12.sp,
                        color = GrisAdmin
                    )
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        mostrarOpcionesFoto = false
                    }
                ) {

                    Text(
                        text = "Cancelar",
                        color = NaranjaAdmin
                    )
                }
            }
        )
    }

    // ==================================================
    // CONFIRMAR ELIMINACION DE FOTO
    // ==================================================

    if (confirmarEliminarFoto) {

        AlertDialog(
            onDismissRequest = {
                confirmarEliminarFoto = false
            },
            containerColor = FondoAdmin,

            title = {

                Text(
                    text = "Eliminar fotografía",
                    color = CafeAdmin,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Text(
                    text = "¿Deseas eliminar tu foto de perfil? Se mostrará nuevamente el icono predeterminado.",
                    color = CafeAdmin
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        confirmarEliminarFoto = false
                        viewModel.eliminarFotoPerfil()
                    },
                    enabled = !ocupado
                ) {

                    Text(
                        text = "Eliminar",
                        color = RojoAdmin
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        confirmarEliminarFoto = false
                    }
                ) {

                    Text(
                        text = "Cancelar",
                        color = GrisAdmin
                    )
                }
            }
        )
    }

    // ==================================================
    // CONFIRMAR CIERRE DE SESION
    // ==================================================

    if (confirmarSalida) {

        AlertDialog(
            onDismissRequest = {
                confirmarSalida = false
            },
            containerColor = FondoAdmin,

            title = {

                Text(
                    text = "Cerrar sesión",
                    color = CafeAdmin,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Text(
                    text = "¿Deseas cerrar tu sesión de administrador?",
                    color = CafeAdmin
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        confirmarSalida = false
                        onCerrarSesion()
                    },
                    enabled = !ocupado
                ) {

                    Text(
                        text = "Confirmar",
                        color = NaranjaAdmin
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        confirmarSalida = false
                    }
                ) {

                    Text(
                        text = "Cancelar",
                        color = GrisAdmin
                    )
                }
            }
        )
    }
}

// ==================================================
// SEPARADOR DE INFORMACION
// ==================================================

@Composable
private fun SeparadorPerfilAdmin() {

    Spacer(Modifier.height(16.dp))

    HorizontalDivider(
        color = Color(0xFFEADCD3)
    )

    Spacer(Modifier.height(16.dp))
}

// ==================================================
// INFORMACION DEL ADMINISTRADOR
// ==================================================

@Composable
private fun FilaInformacionAdmin(
    icono: ImageVector,
    titulo: String,
    valor: String
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = NaranjaAdmin,
            modifier = Modifier.size(26.dp)
        )

        Spacer(Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = titulo,
                color = GrisAdmin,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = valor.ifBlank {
                    "No disponible"
                },
                color = CafeAdmin,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ==================================================
// FORMATEAR FECHA DE REGISTRO
// ==================================================

private fun FormatearFechaRegistroAdmin(
    fecha: String?
): String {

    if (
        fecha.isNullOrBlank() ||
        fecha.equals("null", ignoreCase = true)
    ) {
        return "No disponible"
    }

    val fechaLimpia = fecha
        .substringBefore(" ")
        .substringBefore("T")

    val partes = fechaLimpia.split("-")

    return if (
        partes.size == 3 &&
        partes[0].length == 4 &&
        partes.all { parte ->
            parte.isNotEmpty() &&
                    parte.all { caracter ->
                        caracter.isDigit()
                    }
        }
    ) {

        "${partes[2]}/${partes[1]}/${partes[0]}"

    } else {

        fechaLimpia
    }
}

// ==================================================
// AVATAR DEL ADMINISTRADOR
// ==================================================

@Composable
private fun AvatarAdministrador(
    foto: String?,
    tamano: Int
) {

    val ruta = foto?.trim()

    val url = when {

        ruta.isNullOrBlank() -> null

        ruta.equals("null", ignoreCase = true) -> null

        ruta.startsWith("http://") ||
                ruta.startsWith("https://") -> ruta

        ruta.startsWith("/tu_menu/") ->
            "http://10.103.237.126$ruta"

        ruta.startsWith("tu_menu/") ->
            "http://10.103.237.126/$ruta"

        else -> ServidorAdmin + ruta.trimStart('/')
    }

    var imagenCargada by remember(url) {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier
            .size(tamano.dp)
            .clip(CircleShape)
            .background(NaranjaClaroAdmin),
        contentAlignment = Alignment.Center
    ) {

        if (!imagenCargada) {

            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Administrador",
                tint = NaranjaAdmin,
                modifier = Modifier.size(
                    (tamano * 0.54f).dp
                )
            )
        }

        if (url != null) {

            AsyncImage(
                model = url,
                contentDescription = "Foto del administrador",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onLoading = {
                    imagenCargada = false
                },
                onSuccess = {
                    imagenCargada = true
                },
                onError = {
                    imagenCargada = false
                }
            )
        }
    }
}

// ==================================================
// VISTA PREVIA DEL CLIENTE
// ==================================================

@Composable
private fun VistaClienteAdmin(
    onVolver: () -> Unit
) {

    val propietarioVistaPrevia = remember {

        object : ViewModelStoreOwner {

            override val viewModelStore =
                ViewModelStore()
        }
    }

    DisposableEffect(propietarioVistaPrevia) {

        onDispose {

            propietarioVistaPrevia
                .viewModelStore
                .clear()
        }
    }

    CompositionLocalProvider(
        LocalViewModelStoreOwner provides
                propietarioVistaPrevia
    ) {

        val vistaPreviaViewModel: UserViewModel =
            composeViewModel()

        var inicializado by remember {
            mutableStateOf(false)
        }

        LaunchedEffect(Unit) {
            vistaPreviaViewModel.entrarComoInvitado()
            inicializado = true
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FondoAdmin)
        ) {

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = CafeAdmin
            ) {

                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    IconButton(
                        onClick = onVolver
                    ) {

                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription =
                                "Volver al administrador",
                            tint = Color.White
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "Vista del cliente",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )

                        Text(
                            text = "Modo de vista previa",
                            color = Color(0xFFFFBD86),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Box(
                modifier = Modifier.weight(1f)
            ) {

                if (!inicializado) {

                    CircularProgressIndicator(
                        modifier = Modifier.align(
                            Alignment.Center
                        ),
                        color = NaranjaAdmin
                    )

                } else if (
                    vistaPreviaViewModel.sesionIniciada
                ) {

                    HomeScreen(
                        viewModel = vistaPreviaViewModel
                    )

                } else {

                    LaunchedEffect(Unit) {
                        onVolver()
                    }
                }
            }
        }
    }
}

// ==================================================
// TITULOS
// ==================================================

@Composable
private fun TituloAdministrador(
    texto: String,
    modifier: Modifier = Modifier
) {

    Text(
        text = texto,
        modifier = modifier,
        color = CafeAdmin,
        fontSize = 23.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Serif
    )
}

// ==================================================
// PANTALLA SIN PERMISOS
// ==================================================

@Composable
private fun PantallaSinPermisosAdmin(
    onVolver: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoAdmin)
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = null,
            tint = NaranjaAdmin,
            modifier = Modifier.size(60.dp)
        )

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Acceso no disponible",
            color = CafeAdmin,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = "No se encontró una sesión o información válida.",
            color = GrisAdmin,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = onVolver,
            colors = ButtonDefaults.buttonColors(
                containerColor = NaranjaAdmin
            )
        ) {

            Text("Volver")
        }
    }
}

@Composable
private fun FlujoPromocionesAdmin(token: String, onVolver: () -> Unit) {
    val vm: PromocionesViewModel = composeViewModel(key = "promociones_administrador")
    var ruta by rememberSaveable { mutableStateOf("listado") }
    var idEdicion by rememberSaveable { mutableStateOf<Int?>(null) }
    LaunchedEffect(token) { vm.configurarSesion(token, esAdministrador = true) }
    DisposableEffect(vm, token) { onDispose { vm.limpiarPromociones() } }
    val regresar: () -> Unit = {
        if (!vm.guardandoPromocion) {
            vm.limpiarFormulario()
            idEdicion = null
            ruta = "listado"
        }
    }
    when (ruta) {
        "listado" -> GestionPromocionesScreen(
            token = token,
            onVolver = onVolver,
            onAgregar = {
                if (!vm.ocupado && !vm.requiereIniciarSesion) {
                    vm.limpiarFormulario()
                    idEdicion = null
                    ruta = "crear"
                }
            },
            onEditar = {
                if (!vm.ocupado && !vm.requiereIniciarSesion) {
                    vm.limpiarFormulario()
                    idEdicion = it.id_promocion
                    ruta = "editar"
                }
            },
            promocionesViewModel = vm
        )
        "crear", "editar" -> {
            val promocion = vm.promociones.firstOrNull { it.id_promocion == idEdicion }
            if (ruta == "crear" || promocion != null) {
                FormularioPromocionScreen(
                    token = token,
                    promocion = promocion,
                    onVolver = regresar,
                    onGuardado = { vm.limpiarFiltros(); regresar() },
                    promocionesViewModel = vm
                )
            } else {
                BackHandler { regresar() }
                Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (vm.cargando) CircularProgressIndicator()
                    else Text(vm.mensajeError ?: "Promoción no disponible")
                    Button(onClick = regresar) { Text("Volver") }
                }
            }
        }
    }
}
