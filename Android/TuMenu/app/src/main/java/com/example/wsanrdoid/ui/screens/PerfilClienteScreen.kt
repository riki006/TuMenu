package com.example.wsanrdoid.ui.screens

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
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.wsanrdoid.ui.viewmodel.UserViewModel
import com.example.wsanrdoid.ui.viewmodel.PreferenciasNotificacionesViewModel

// ==========================================
// COLORES DEL PERFIL
// ==========================================

private val PerfilNaranja = Color(0xFFFF6900)
private val PerfilCrema = Color(0xFFFDF8F3)
private val PerfilCafe = Color(0xFF382419)
private val PerfilGris = Color(0xFFA88D7E)
private val PerfilNaranjaClaro = Color(0xFFFFEDDF)
private val PerfilVerde = Color(0xFF2E9B72)
private val PerfilRojo = Color(0xFFD84335)

private const val SERVIDOR_PERFIL =
    "http://10.103.237.126/tu_menu/"

// ==========================================
// PANTALLA PRINCIPAL DEL PERFIL
// ==========================================

@Composable
fun PerfilClienteScreen(
    usuarioViewModel: UserViewModel,
    alCerrarSesion: () -> Unit
) {

    val contexto = LocalContext.current

    val invitado = usuarioViewModel.esInvitado

    val usuario = usuarioViewModel.usuario

    val foto = usuarioViewModel.fotoPerfil

    val token = usuarioViewModel.token

    val idUsuario = usuario?.id_usuario

    val rol = usuario?.rol

    // ==========================================
    // VIEWMODEL DE NOTIFICACIONES
    // ==========================================

    val preferenciasViewModel:
            PreferenciasNotificacionesViewModel =
        viewModel(key = "preferencias_notificaciones_cliente")

    val puedeEditar =
        !invitado &&
                !usuarioViewModel.esAdmin &&
                usuario != null

    val esClienteRegistrado =
        !invitado &&
                rol == "cliente" &&
                idUsuario != null

    var preferenciasPreparadas by remember(
        token,
        idUsuario,
        rol,
        invitado
    ) {
        mutableStateOf(false)
    }

    val ocupado =
        usuarioViewModel.cuentaOcupada ||
                usuarioViewModel.requiereNuevoInicioSesion ||
                preferenciasViewModel.actualizando

    // ==========================================
    // CONFIGURAR SESION DE NOTIFICACIONES
    // ==========================================

    LaunchedEffect(
        preferenciasViewModel,
        token,
        idUsuario,
        rol,
        invitado
    ) {

        preferenciasPreparadas = false

        preferenciasViewModel.configurarSesion(
            token = token,
            idUsuario = idUsuario,
            rol = rol,
            esInvitado = invitado
        )

        preferenciasPreparadas = esClienteRegistrado
    }

    // Limpiar datos cuando se abandona el perfil.

    DisposableEffect(preferenciasViewModel) {

        onDispose {

            preferenciasViewModel.limpiarPreferencias()
        }
    }

    // ==========================================
    // CIERRE SEGURO DE SESION
    // ==========================================

    val cerrarSesionSeguro: () -> Unit = {

        preferenciasViewModel.limpiarPreferencias()

        preferenciasPreparadas = false

        alCerrarSesion()
    }

    val tipoUsuario = when {

        invitado -> "Invitado"

        usuarioViewModel.esAdmin -> "Administrador"

        else -> "Cliente"
    }

    val urlFoto = remember(foto) {

        ObtenerUrlFotoPerfil(foto)
    }

    var mostrarOpcionesFoto by remember(token) {

        mutableStateOf(false)
    }

    var confirmarEliminarFoto by remember(token) {

        mutableStateOf(false)
    }

    var confirmarSalida by remember(token) {

        mutableStateOf(false)
    }

    var mostrarEditarPerfil by rememberSaveable(token) {

        mutableStateOf(false)
    }

    var mostrarCambiarPassword by rememberSaveable(token) {

        mutableStateOf(false)
    }

    // ==========================================
    // SELECTOR DE IMAGENES
    // ==========================================

    val selectorImagen =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri ->

            if (uri != null && puedeEditar && !ocupado) {

                usuarioViewModel.subirFotoPerfil(
                    context = contexto,
                    uri = uri
                )
            }
        }

    // ==========================================
    // CONSULTAR PERFIL
    // ==========================================

    LaunchedEffect(token) {

        if (!invitado && usuario != null) {

            usuarioViewModel.limpiarMensajesPerfil()

            usuarioViewModel.cargarPerfil()
        }
    }

    // ==========================================
    // CONTENIDO PRINCIPAL
    // ==========================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PerfilCrema)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        TituloPerfilCliente("Mi perfil")

        Spacer(Modifier.height(30.dp))

        // ==========================================
        // FOTO DE PERFIL
        // ==========================================

        Box(
            modifier = Modifier.size(134.dp),
            contentAlignment = Alignment.Center
        ) {

            AvatarPerfilCliente(
                urlFoto = urlFoto,
                tamano = 116
            )

            if (usuarioViewModel.fotoCargando) {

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
                        modifier = Modifier.size(35.dp),
                        color = Color.White,
                        strokeWidth = 3.dp
                    )
                }
            }

            if (puedeEditar) {

                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(43.dp),
                    color = PerfilCrema,
                    shape = CircleShape
                ) {

                    Box(
                        modifier = Modifier.padding(3.dp)
                    ) {

                        FilledIconButton(
                            onClick = {

                                usuarioViewModel
                                    .limpiarMensajesPerfil()

                                mostrarOpcionesFoto = true
                            },
                            enabled = !ocupado,
                            modifier = Modifier.fillMaxSize(),
                            colors = IconButtonDefaults
                                .filledIconButtonColors(
                                    containerColor = PerfilNaranja,
                                    contentColor = Color.White,
                                    disabledContainerColor = PerfilGris,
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
        }

        Spacer(Modifier.height(16.dp))

        // ==========================================
        // NOMBRE DEL USUARIO
        // ==========================================

        Text(
            text = if (invitado) {
                "Invitado"
            } else {
                usuario?.nombre ?: "Cliente"
            },
            color = PerfilCafe,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        // ==========================================
        // CORREO ELECTRONICO
        // ==========================================

        Text(
            text = if (invitado) {
                "Navegando sin una cuenta"
            } else {
                usuario?.correo.orEmpty()
            },
            color = PerfilGris,
            fontSize = 15.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(14.dp))

        // ==========================================
        // TIPO DE USUARIO
        // ==========================================

        Surface(
            color = PerfilNaranjaClaro,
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
                    imageVector = if (usuarioViewModel.esAdmin) {
                        Icons.Default.AdminPanelSettings
                    } else {
                        Icons.Default.Person
                    },
                    contentDescription = null,
                    tint = PerfilNaranja,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(Modifier.width(7.dp))

                Text(
                    text = tipoUsuario,
                    color = PerfilNaranja,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // ==========================================
        // CAMBIAR FOTO
        // ==========================================

        if (puedeEditar) {

            TextButton(
                onClick = {

                    usuarioViewModel
                        .limpiarMensajesPerfil()

                    mostrarOpcionesFoto = true
                },
                enabled = !ocupado
            ) {

                Text(
                    text = if (urlFoto == null) {
                        "Agregar foto de perfil"
                    } else {
                        "Cambiar foto de perfil"
                    },
                    color = if (ocupado) {
                        PerfilGris
                    } else {
                        PerfilNaranja
                    },
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
            }
        }

        // ==========================================
        // INDICADORES DE CARGA
        // ==========================================

        if (usuarioViewModel.perfilCargando) {

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = PerfilNaranja,
                trackColor = PerfilNaranjaClaro
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Cargando perfil...",
                color = PerfilGris,
                fontSize = 13.sp
            )
        }

        if (usuarioViewModel.fotoCargando) {

            Text(
                text = "Actualizando fotografía...",
                color = PerfilGris,
                fontSize = 13.sp
            )
        }

        // ==========================================
        // MENSAJES DE ERROR
        // ==========================================

        usuarioViewModel.perfilError?.let { error ->

            Spacer(Modifier.height(12.dp))

            MensajePerfilCliente(
                mensaje = error,
                esError = true,
                onCerrar = {

                    usuarioViewModel
                        .limpiarMensajesPerfil()
                }
            )

            if (!invitado) {

                TextButton(
                    onClick = {
                        usuarioViewModel.cargarPerfil()
                    },
                    enabled = !ocupado
                ) {

                    Text(
                        text = "Actualizar perfil",
                        color = PerfilNaranja
                    )
                }
            }
        }

        // ==========================================
        // MENSAJES DE EXITO
        // ==========================================

        usuarioViewModel.perfilMensaje?.let { mensaje ->

            Spacer(Modifier.height(12.dp))

            MensajePerfilCliente(
                mensaje = mensaje,
                esError = false,
                onCerrar = {

                    usuarioViewModel
                        .limpiarMensajesPerfil()
                }
            )
        }

        Spacer(Modifier.height(24.dp))

        // ==========================================
        // INFORMACION DE LA CUENTA
        // ==========================================

        TituloPerfilCliente(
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

                FilaInformacionCliente(
                    icono = Icons.Default.Person,
                    titulo = "Tipo de usuario",
                    valor = tipoUsuario
                )

                if (!invitado) {

                    SeparadorPerfilCliente()

                    FilaInformacionCliente(
                        icono = Icons.Default.Badge,
                        titulo = "Nombre completo",
                        valor = usuario?.nombre.orEmpty()
                    )

                    SeparadorPerfilCliente()

                    FilaInformacionCliente(
                        icono = Icons.Default.Email,
                        titulo = "Correo electrónico",
                        valor = usuario?.correo.orEmpty()
                    )

                    SeparadorPerfilCliente()

                    FilaInformacionCliente(
                        icono = Icons.Default.CalendarToday,
                        titulo = "Fecha de registro",
                        valor = if (
                            usuarioViewModel.perfilCargando
                        ) {
                            "Cargando..."
                        } else {
                            FormatearFechaPerfilCliente(
                                usuarioViewModel.fechaRegistro
                            )
                        }
                    )

                } else {

                    SeparadorPerfilCliente()

                    FilaInformacionCliente(
                        icono = Icons.Default.Info,
                        titulo = "Estado de la cuenta",
                        valor = "Sin cuenta registrada"
                    )
                }
            }
        }

        // ==========================================
        // CONFIGURACION DE LA CUENTA
        // ==========================================

        if (puedeEditar) {

            Spacer(Modifier.height(24.dp))

            TituloPerfilCliente(
                texto = "Configuración de la cuenta",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(14.dp))

            TarjetaOpcionPerfilCliente(
                titulo = "Editar información personal",
                descripcion = "Cambia tu nombre y correo",
                icono = Icons.Default.Edit,
                habilitado = !ocupado,
                onClick = {

                    usuarioViewModel.limpiarMensajesPerfil()

                    usuarioViewModel.limpiarEdicionPerfil()

                    mostrarEditarPerfil = true
                }
            )

            Spacer(Modifier.height(12.dp))

            TarjetaOpcionPerfilCliente(
                titulo = "Cambiar contraseña",
                descripcion = "Protege tu cuenta",
                icono = Icons.Default.Lock,
                habilitado = !ocupado,
                onClick = {

                    usuarioViewModel.limpiarMensajesPerfil()

                    usuarioViewModel.limpiarCambioPassword()

                    mostrarCambiarPassword = true
                }
            )
        }

        // ==========================================
        // NUEVA SECCION DE NOTIFICACIONES
        // ==========================================

        if (esClienteRegistrado) {

            Spacer(Modifier.height(24.dp))

            TituloPerfilCliente(
                texto = "Notificaciones",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(14.dp))

            key(token, idUsuario) {

                TarjetaNotificacionesPerfilCliente(
                    preferenciasViewModel = preferenciasViewModel,
                    correo = usuario?.correo.orEmpty(),
                    sesionPreparada = preferenciasPreparadas,
                    cuentaOcupada = ocupado,
                    onIniciarSesion = {

                        if (!ocupado) {

                            cerrarSesionSeguro()
                        }
                    }
                )
            }
        }

        // ==========================================
        // INFORMACION PARA INVITADOS
        // ==========================================

        if (invitado) {

            Spacer(Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = PerfilNaranjaClaro
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = null,
                        tint = PerfilNaranja,
                        modifier = Modifier.size(32.dp)
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = "Personaliza tu experiencia",
                        color = PerfilCafe,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "Inicia sesión o crea una cuenta " +
                                "para personalizar tu perfil y " +
                                "agregar una fotografía.",
                        color = PerfilCafe,
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(25.dp))

        // ==========================================
        // CERRAR SESION
        // ==========================================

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
                containerColor = PerfilNaranja,
                contentColor = Color.White
            )
        ) {

            Icon(
                imageVector = if (invitado) {
                    Icons.Default.Login
                } else {
                    Icons.Default.ExitToApp
                },
                contentDescription = null
            )

            Spacer(Modifier.width(10.dp))

            Text(
                text = if (invitado) {
                    "Iniciar sesión"
                } else {
                    "Cerrar sesión"
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(20.dp))
    }

    // ==========================================
    // PANTALLA EDITAR INFORMACION PERSONAL
    // ==========================================

    if (mostrarEditarPerfil && puedeEditar) {

        Dialog(
            onDismissRequest = {

                if (!usuarioViewModel.editarPerfilCargando) {

                    usuarioViewModel.limpiarEdicionPerfil()

                    mostrarEditarPerfil = false
                }
            },
            properties = DialogProperties(
                dismissOnBackPress =
                    !usuarioViewModel.editarPerfilCargando,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            )
        ) {

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = PerfilCrema
            ) {

                EditarPerfilScreen(
                    viewModel = usuarioViewModel,
                    onVolver = {
                        mostrarEditarPerfil = false
                    }
                )
            }
        }
    }

    // ==========================================
    // PANTALLA CAMBIAR CONTRASENA
    // ==========================================

    if (mostrarCambiarPassword && puedeEditar) {

        Dialog(
            onDismissRequest = {

                if (
                    !usuarioViewModel.passwordCargando &&
                    !usuarioViewModel.requiereNuevoInicioSesion
                ) {

                    usuarioViewModel.limpiarCambioPassword()

                    mostrarCambiarPassword = false
                }
            },
            properties = DialogProperties(
                dismissOnBackPress =
                    !usuarioViewModel.passwordCargando &&
                            !usuarioViewModel.requiereNuevoInicioSesion,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            )
        ) {

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = PerfilCrema
            ) {

                CambiarPasswordScreen(
                    viewModel = usuarioViewModel,
                    onVolver = {
                        mostrarCambiarPassword = false
                    },
                    onCerrarSesion = {

                        mostrarCambiarPassword = false

                        cerrarSesionSeguro()
                    }
                )
            }
        }
    }

    // ==========================================
    // OPCIONES DE FOTOGRAFIA
    // ==========================================

    if (mostrarOpcionesFoto && puedeEditar) {

        AlertDialog(
            onDismissRequest = {
                mostrarOpcionesFoto = false
            },
            containerColor = PerfilCrema,
            title = {

                Text(
                    text = "Foto de perfil",
                    color = PerfilCafe,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    TarjetaOpcionPerfilCliente(
                        titulo = "Elegir de la galería",
                        descripcion = "Selecciona una fotografía",
                        icono = Icons.Default.PhotoLibrary,
                        habilitado = !ocupado,
                        onClick = {

                            mostrarOpcionesFoto = false

                            selectorImagen.launch("image/*")
                        }
                    )

                    if (urlFoto != null) {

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
                                    contentColor = PerfilRojo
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
                        color = PerfilGris,
                        fontSize = 12.sp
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
                        color = PerfilNaranja
                    )
                }
            }
        )
    }

    // ==========================================
    // CONFIRMAR ELIMINACION DE FOTO
    // ==========================================

    if (confirmarEliminarFoto && puedeEditar) {

        AlertDialog(
            onDismissRequest = {
                confirmarEliminarFoto = false
            },
            containerColor = PerfilCrema,
            title = {

                Text(
                    text = "Eliminar fotografía",
                    color = PerfilCafe,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {

                Text(
                    text = "¿Deseas eliminar tu foto de perfil? " +
                            "Se mostrará nuevamente el icono predeterminado.",
                    color = PerfilCafe
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        confirmarEliminarFoto = false

                        usuarioViewModel.eliminarFotoPerfil()
                    },
                    enabled = !ocupado
                ) {

                    Text(
                        text = "Eliminar",
                        color = PerfilRojo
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
                        color = PerfilGris
                    )
                }
            }
        )
    }

    // ==========================================
    // CONFIRMAR CIERRE DE SESION
    // ==========================================

    if (confirmarSalida) {

        AlertDialog(
            onDismissRequest = {
                confirmarSalida = false
            },
            containerColor = PerfilCrema,
            title = {

                Text(
                    text = if (invitado) {
                        "Iniciar sesión"
                    } else {
                        "Cerrar sesión"
                    },
                    color = PerfilCafe,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {

                Text(
                    text = if (invitado) {
                        "¿Deseas regresar a la pantalla de inicio de sesión?"
                    } else {
                        "¿Deseas cerrar tu sesión de Tu Menú?"
                    },
                    color = PerfilCafe
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        confirmarSalida = false

                        cerrarSesionSeguro()
                    },
                    enabled = !ocupado
                ) {

                    Text(
                        text = "Confirmar",
                        color = PerfilNaranja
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
                        color = PerfilGris
                    )
                }
            }
        )
    }
}

// ==========================================
// TARJETA DE NOTIFICACIONES
// ==========================================

@Composable
private fun TarjetaNotificacionesPerfilCliente(
    preferenciasViewModel: PreferenciasNotificacionesViewModel,
    correo: String,
    sesionPreparada: Boolean,
    cuentaOcupada: Boolean,
    onIniciarSesion: () -> Unit
) {

    val vm = preferenciasViewModel

    var confirmarActivacion by remember {

        mutableStateOf(false)
    }

    val cargando =
        !sesionPreparada || vm.cargando

    val actualizando =
        sesionPreparada && vm.actualizando

    val sesionExpirada =
        sesionPreparada && vm.requiereIniciarSesion

    val accesoDenegado =
        sesionPreparada && vm.accesoDenegado

    val sinConfirmar =
        sesionPreparada && vm.actualizacionSinConfirmar

    val estadoConfirmado =
        sesionPreparada &&
                vm.preferenciasCargadas &&
                vm.preferencias != null &&
                !sesionExpirada &&
                !accesoDenegado &&
                !sinConfirmar

    val suscrito =
        estadoConfirmado && vm.estaSuscrito

    val habilitado =
        sesionPreparada &&
                estadoConfirmado &&
                vm.puedeActualizar &&
                !cuentaOcupada

    LaunchedEffect(habilitado) {

        if (!habilitado) {

            confirmarActivacion = false
        }
    }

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

            // ==========================================
            // ENCABEZADO
            // ==========================================

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            PerfilNaranjaClaro,
                            RoundedCornerShape(13.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = PerfilNaranja,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Promociones por correo",
                        color = PerfilCafe,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "Ofertas y beneficios de Tu Menú",
                        color = PerfilGris,
                        fontSize = 12.sp
                    )
                }
            }

            SeparadorPerfilCliente()

            // ==========================================
            // DESCRIPCION
            // ==========================================

            Text(
                text = "Activa esta opción si deseas recibir " +
                        "promociones, descuentos y beneficios " +
                        "del restaurante por correo electrónico.",
                color = PerfilCafe,
                fontSize = 13.sp,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(16.dp))

            // ==========================================
            // INTERRUPTOR DE SUSCRIPCION
            // ==========================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Recibir promociones",
                        color = PerfilCafe,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        text = if (estadoConfirmado) {

                            if (suscrito) {
                                "Activado"
                            } else {
                                "Desactivado"
                            }

                        } else {

                            "Estado no confirmado"
                        },
                        color = if (suscrito) {
                            PerfilVerde
                        } else {
                            PerfilGris
                        },
                        fontSize = 12.sp
                    )
                }

                Spacer(Modifier.width(12.dp))

                if (estadoConfirmado) {

                    Switch(
                        checked = suscrito,
                        onCheckedChange = { nuevoEstado ->

                            if (habilitado) {

                                if (nuevoEstado) {

                                    confirmarActivacion = true

                                } else {

                                    vm.desactivarSuscripcion()
                                }
                            }
                        },
                        enabled = habilitado,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = PerfilNaranja,
                            checkedBorderColor = PerfilNaranja,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = PerfilGris,
                            uncheckedBorderColor = PerfilGris
                        )
                    )

                } else if (cargando) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(25.dp),
                        color = PerfilNaranja,
                        strokeWidth = 2.dp
                    )

                } else {

                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Estado no disponible",
                        tint = PerfilGris,
                        modifier = Modifier.size(25.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // ==========================================
            // ESTADOS DE CARGA Y SUSCRIPCION
            // ==========================================

            when {

                cargando -> {

                    EstadoNotificacionesPerfilCliente(
                        texto = "Consultando preferencias...",
                        icono = Icons.Default.Refresh,
                        color = PerfilNaranja,
                        fondo = PerfilNaranjaClaro
                    )
                }

                actualizando -> {

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = PerfilNaranja,
                        trackColor = PerfilNaranjaClaro
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "Guardando preferencias...",
                        color = PerfilNaranja,
                        fontSize = 13.sp
                    )
                }

                sesionExpirada -> {

                    EstadoNotificacionesPerfilCliente(
                        texto = "Tu sesión ha expirado.",
                        icono = Icons.Default.Lock,
                        color = PerfilRojo,
                        fondo = Color(0xFFFFE9E5)
                    )

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = onIniciarSesion,
                        enabled = !cuentaOcupada,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PerfilNaranja,
                            contentColor = Color.White
                        )
                    ) {

                        Text("Iniciar sesión nuevamente")
                    }
                }

                accesoDenegado -> {

                    EstadoNotificacionesPerfilCliente(
                        texto = "No tienes permisos para gestionar " +
                                "estas preferencias.",
                        icono = Icons.Default.Lock,
                        color = PerfilRojo,
                        fondo = Color(0xFFFFE9E5)
                    )
                }

                sinConfirmar -> {

                    EstadoNotificacionesPerfilCliente(
                        texto = "No se pudo confirmar el cambio. " +
                                "Consulta nuevamente tus preferencias.",
                        icono = Icons.Default.Info,
                        color = PerfilRojo,
                        fondo = Color(0xFFFFE9E5)
                    )
                }

                estadoConfirmado && suscrito -> {

                    EstadoNotificacionesPerfilCliente(
                        texto = "Suscripción activada",
                        icono = Icons.Default.CheckCircle,
                        color = PerfilVerde,
                        fondo = Color(0xFFE5F5EC)
                    )
                }

                estadoConfirmado -> {

                    EstadoNotificacionesPerfilCliente(
                        texto = "Suscripción desactivada",
                        icono = Icons.Default.NotificationsOff,
                        color = PerfilCafe,
                        fondo = PerfilCrema
                    )
                }

                else -> {

                    EstadoNotificacionesPerfilCliente(
                        texto = "Preferencias no disponibles",
                        icono = Icons.Default.Info,
                        color = PerfilRojo,
                        fondo = Color(0xFFFFE9E5)
                    )
                }
            }

            // ==========================================
            // CORREO DE DESTINO
            // ==========================================

            if (estadoConfirmado && suscrito) {

                Spacer(Modifier.height(16.dp))

                FilaInformacionCliente(
                    icono = Icons.Default.Email,
                    titulo = "Correo de destino",
                    valor = correo
                )
            }

            // ==========================================
            // FECHA DE CONSENTIMIENTO
            // ==========================================

            if (estadoConfirmado) {

                vm.fechaConsentimiento
                    ?.takeIf { it.isNotBlank() }
                    ?.let { fecha ->

                        Spacer(Modifier.height(14.dp))

                        FilaInformacionCliente(
                            icono = Icons.Default.CalendarToday,
                            titulo = "Último consentimiento",
                            valor = FormatearFechaNotificacionesPerfil(
                                fecha
                            )
                        )
                    }

                // ==========================================
                // FECHA DE CANCELACION
                // ==========================================

                if (!suscrito) {

                    vm.fechaCancelacion
                        ?.takeIf { it.isNotBlank() }
                        ?.let { fecha ->

                            Spacer(Modifier.height(14.dp))

                            FilaInformacionCliente(
                                icono = Icons.Default.CalendarToday,
                                titulo = "Fecha de cancelación",
                                valor = FormatearFechaNotificacionesPerfil(
                                    fecha
                                )
                            )
                        }
                }
            }

            // ==========================================
            // MENSAJES DEL VIEWMODEL
            // ==========================================

            if (sesionPreparada) {

                vm.mensajeError?.let { error ->

                    if (!sesionExpirada && !accesoDenegado) {

                        Spacer(Modifier.height(12.dp))

                        MensajePerfilCliente(
                            mensaje = error,
                            esError = true,
                            onCerrar = {
                                vm.limpiarError()
                            }
                        )
                    }
                }

                vm.mensaje?.let { mensaje ->

                    Spacer(Modifier.height(12.dp))

                    MensajePerfilCliente(
                        mensaje = mensaje,
                        esError = false,
                        onCerrar = {
                            vm.limpiarMensaje()
                        }
                    )
                }
            }

            // ==========================================
            // REINTENTAR CONSULTA
            // ==========================================

            if (
                sesionPreparada &&
                !estadoConfirmado &&
                !cargando &&
                !actualizando &&
                !sesionExpirada &&
                !accesoDenegado &&
                vm.tieneSesionCliente
            ) {

                Spacer(Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {

                        vm.recargarPreferencias()
                    },
                    enabled = !cuentaOcupada && !vm.ocupado,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = PerfilNaranja
                    )
                ) {

                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(Modifier.width(8.dp))

                    Text("Reintentar consulta")
                }
            }

            // ==========================================
            // ACTUALIZAR ESTADO MANUALMENTE
            // ==========================================

            if (
                estadoConfirmado &&
                !actualizando &&
                !cargando
            ) {

                TextButton(
                    onClick = {

                        vm.recargarPreferencias()
                    },
                    enabled = !cuentaOcupada && !vm.ocupado,
                    modifier = Modifier.align(Alignment.End)
                ) {

                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = PerfilNaranja,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(
                        text = "Actualizar estado",
                        color = PerfilNaranja,
                        fontSize = 12.sp
                    )
                }
            }

            SeparadorPerfilCliente()

            // ==========================================
            // INFORMACION DE CONSENTIMIENTO
            // ==========================================

            Row(
                verticalAlignment = Alignment.Top
            ) {

                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = PerfilNaranja,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = "La suscripción es voluntaria. " +
                            "Puedes desactivarla en cualquier momento " +
                            "desde tu perfil. No es necesario suscribirte " +
                            "para utilizar Tu Menú.",
                    color = PerfilGris,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }

    // ==========================================
    // CONFIRMAR CONSENTIMIENTO
    // ==========================================

    if (confirmarActivacion && habilitado) {

        AlertDialog(
            onDismissRequest = {

                confirmarActivacion = false
            },
            containerColor = PerfilCrema,
            icon = {

                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = PerfilNaranja,
                    modifier = Modifier.size(34.dp)
                )
            },
            title = {

                Text(
                    text = "Activar promociones",
                    color = PerfilCafe,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {

                Column {

                    Text(
                        text = "Al confirmar, autorizas a Tu Menú " +
                                "a enviarte promociones, descuentos " +
                                "y beneficios por correo electrónico.",
                        color = PerfilCafe,
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    )

                    if (correo.isNotBlank()) {

                        Spacer(Modifier.height(14.dp))

                        Surface(
                            color = PerfilNaranjaClaro,
                            shape = RoundedCornerShape(12.dp)
                        ) {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = null,
                                    tint = PerfilNaranja
                                )

                                Spacer(Modifier.width(10.dp))

                                Text(
                                    text = correo,
                                    modifier = Modifier.weight(1f),
                                    color = PerfilCafe,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = "Podrás cancelar tu suscripción " +
                                "en cualquier momento.",
                        color = PerfilGris,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            },
            confirmButton = {

                Button(
                    onClick = {

                        confirmarActivacion = false

                        if (habilitado) {

                            vm.activarSuscripcion()
                        }
                    },
                    enabled = habilitado,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PerfilNaranja,
                        contentColor = Color.White
                    )
                ) {

                    Text("Aceptar y activar")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {

                        confirmarActivacion = false
                    }
                ) {

                    Text(
                        text = "Cancelar",
                        color = PerfilGris
                    )
                }
            }
        )
    }
}

// ==========================================
// ESTADO VISUAL DE NOTIFICACIONES
// ==========================================

@Composable
private fun EstadoNotificacionesPerfilCliente(
    texto: String,
    icono: ImageVector,
    color: Color,
    fondo: Color
) {

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = fondo,
        shape = RoundedCornerShape(12.dp)
    ) {

        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(21.dp)
            )

            Spacer(Modifier.width(10.dp))

            Text(
                text = texto,
                modifier = Modifier.weight(1f),
                color = color,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 19.sp
            )
        }
    }
}

// ==========================================
// TITULOS DEL PERFIL
// ==========================================

@Composable
private fun TituloPerfilCliente(
    texto: String,
    modifier: Modifier = Modifier
) {

    Text(
        text = texto,
        modifier = modifier,
        color = PerfilCafe,
        fontSize = 23.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Serif
    )
}

// ==========================================
// AVATAR DEL CLIENTE
// ==========================================

@Composable
private fun AvatarPerfilCliente(
    urlFoto: String?,
    tamano: Int
) {

    var imagenCargada by remember(urlFoto) {

        mutableStateOf(false)
    }

    Box(
        modifier = Modifier
            .size(tamano.dp)
            .clip(CircleShape)
            .background(PerfilNaranjaClaro),
        contentAlignment = Alignment.Center
    ) {

        if (!imagenCargada) {

            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Foto de perfil",
                tint = PerfilNaranja,
                modifier = Modifier.size(
                    (tamano * 0.54f).dp
                )
            )
        }

        if (urlFoto != null) {

            AsyncImage(
                model = urlFoto,
                contentDescription = "Foto del cliente",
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

// ==========================================
// FILAS DE INFORMACION
// ==========================================

@Composable
private fun FilaInformacionCliente(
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
            tint = PerfilNaranja,
            modifier = Modifier.size(26.dp)
        )

        Spacer(Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = titulo,
                color = PerfilGris,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = valor.ifBlank {
                    "No disponible"
                },
                color = PerfilCafe,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ==========================================
// SEPARADOR
// ==========================================

@Composable
private fun SeparadorPerfilCliente() {

    Spacer(Modifier.height(16.dp))

    HorizontalDivider(
        color = Color(0xFFEADCD3)
    )

    Spacer(Modifier.height(16.dp))
}

// ==========================================
// TARJETAS DE OPCIONES
// ==========================================

@Composable
private fun TarjetaOpcionPerfilCliente(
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
                    .size(48.dp)
                    .background(
                        PerfilNaranjaClaro,
                        RoundedCornerShape(13.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = PerfilNaranja,
                    modifier = Modifier.size(25.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = titulo,
                    color = PerfilCafe,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    text = descripcion,
                    color = PerfilGris,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }

            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = PerfilNaranja
            )
        }
    }
}

// ==========================================
// MENSAJES DE ERROR Y EXITO
// ==========================================

@Composable
private fun MensajePerfilCliente(
    mensaje: String,
    esError: Boolean,
    onCerrar: () -> Unit
) {

    val colorMensaje = if (esError) {
        PerfilRojo
    } else {
        PerfilVerde
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (esError) {
            Color(0xFFFFE9E5)
        } else {
            Color(0xFFE5F5EC)
        },
        shape = RoundedCornerShape(12.dp)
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
                tint = colorMensaje,
                modifier = Modifier.size(22.dp)
            )

            Spacer(Modifier.width(10.dp))

            Text(
                text = mensaje,
                modifier = Modifier.weight(1f),
                color = colorMensaje,
                fontSize = 13.sp
            )

            IconButton(
                onClick = onCerrar,
                modifier = Modifier.size(32.dp)
            ) {

                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Cerrar mensaje",
                    tint = colorMensaje,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// ==========================================
// URL DE LA FOTO
// ==========================================

private fun ObtenerUrlFotoPerfil(
    foto: String?
): String? {

    val ruta = foto?.trim()

    return when {

        ruta.isNullOrBlank() -> null

        ruta.equals(
            "null",
            ignoreCase = true
        ) -> null

        ruta.startsWith("http://") ||
                ruta.startsWith("https://") -> ruta

        ruta.startsWith("/tu_menu/") ->
            "http://10.103.237.126$ruta"

        ruta.startsWith("tu_menu/") ->
            "http://10.103.237.126/$ruta"

        else ->
            SERVIDOR_PERFIL + ruta.trimStart('/')
    }
}

// ==========================================
// FORMATEAR FECHA DE REGISTRO
// ==========================================

private fun FormatearFechaPerfilCliente(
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

// ==========================================
// FORMATEAR FECHA DE NOTIFICACIONES
// ==========================================

private fun FormatearFechaNotificacionesPerfil(
    fecha: String?
): String {

    if (
        fecha.isNullOrBlank() ||
        fecha.equals("null", ignoreCase = true)
    ) {

        return "No disponible"
    }

    val valor = fecha.trim().replace("T", " ")

    val fechaFormateada =
        FormatearFechaPerfilCliente(valor)

    val hora = valor
        .substringAfter(" ", "")
        .take(8)

    return if (hora.isNotBlank()) {

        "$fechaFormateada $hora"

    } else {

        fechaFormateada
    }
}