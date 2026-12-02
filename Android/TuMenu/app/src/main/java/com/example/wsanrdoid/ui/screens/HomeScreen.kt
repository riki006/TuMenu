package com.example.wsanrdoid.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.wsanrdoid.data.model.Categoria
import com.example.wsanrdoid.data.model.Platillo
import com.example.wsanrdoid.ui.viewmodel.MenuViewModel
import com.example.wsanrdoid.ui.viewmodel.UserViewModel
import com.example.wsanrdoid.ui.viewmodel.FavoritosViewModel
import com.example.wsanrdoid.data.model.Promocion
import com.example.wsanrdoid.ui.viewmodel.PromocionesViewModel
import java.util.Locale

private val MenuNaranja = Color(0xFFFF6900)
private val MenuCrema = Color(0xFFFDF8F3)
private val MenuCafe = Color(0xFF382419)
private val MenuGris = Color(0xFFA88D7E)
private val MenuNaranjaClaro = Color(0xFFFFEDDF)

private const val SERVIDOR_MENU =
    "http://10.103.237.126/tu_menu/"

// ==================================================
// PANTALLA PRINCIPAL
// ==================================================

@Composable
fun HomeScreen(viewModel: UserViewModel) {

    val menuViewModel: MenuViewModel = viewModel()

    val favoritosViewModel: FavoritosViewModel = viewModel()

    val promocionesViewModel: PromocionesViewModel = viewModel(key = "promociones_cliente")

    var pantalla by rememberSaveable {
        mutableStateOf("inicio")
    }

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val nombre = if (viewModel.esInvitado) {
        "Invitado"
    } else {
        viewModel.usuario?.nombre ?: "Cliente"
    }

    val detalle = menuViewModel.platilloSeleccionado

    val esInvitado = viewModel.esInvitado

    val token = viewModel.token

    val idUsuario = viewModel.usuario?.id_usuario

    val rol = viewModel.usuario?.rol

    val invitadoPromociones = esInvitado || rol != "cliente"
    val tokenPromociones = if (invitadoPromociones) null else token
    var detallePromocion by remember(token, idUsuario, rol, esInvitado) {
        mutableStateOf<Promocion?>(null)
    }

    DisposableEffect(promocionesViewModel, token, idUsuario, rol, esInvitado) {
        onDispose { promocionesViewModel.limpiarPromociones() }
    }

    val cuentaOcupada =
        viewModel.cuentaOcupada ||
                viewModel.requiereNuevoInicioSesion

    // ==========================================
    // CARGAR MENU
    // ==========================================

    LaunchedEffect(Unit) {

        menuViewModel.cargarMenu()
    }

    // ==========================================
    // CONFIGURAR FAVORITOS SEGUN LA SESION
    // ==========================================

    LaunchedEffect(token, esInvitado, idUsuario, rol) {

        favoritosViewModel.configurarSesion(
            token = if (rol == "cliente") token else null,
            esInvitado = esInvitado || rol != "cliente"
        )
    }

    // ==========================================
    // LIMPIAR FAVORITOS AL SALIR DE HOME
    // ==========================================

    DisposableEffect(favoritosViewModel) {

        onDispose {

            favoritosViewModel.limpiarFavoritos()
        }
    }

    // ==========================================
    // MOSTRAR MENSAJES DE FAVORITOS
    // ==========================================

    val mensajeFavorito = favoritosViewModel.mensaje

    val errorFavorito = favoritosViewModel.mensajeError

    LaunchedEffect(
        mensajeFavorito,
        errorFavorito,
        pantalla
    ) {

        val aviso = errorFavorito ?: mensajeFavorito

        if (
            !aviso.isNullOrBlank() &&
            !favoritosViewModel.requiereIniciarSesion
        ) {

            if (
                pantalla != "favoritos" ||
                errorFavorito == null
            ) {

                snackbarHostState.showSnackbar(
                    message = aviso,
                    duration = SnackbarDuration.Short
                )

                if (
                    favoritosViewModel.mensaje == mensajeFavorito &&
                    favoritosViewModel.mensajeError == errorFavorito &&
                    errorFavorito == null
                ) {

                    favoritosViewModel.limpiarMensajes()
                }
            }
        }
    }

    // ==========================================
    // CERRAR SESION
    // ==========================================

    val cerrarSesion: () -> Unit = {

        favoritosViewModel.limpiarFavoritos()
        promocionesViewModel.limpiarPromociones()
        detallePromocion = null

        menuViewModel.limpiarFiltros()

        menuViewModel.cerrarDetalle()

        pantalla = "inicio"

        viewModel.cerrarSesion()
    }

    // ==========================================
    // BOTON ATRAS
    // ==========================================

    BackHandler(
        enabled =
            detallePromocion != null || detalle != null ||
                    pantalla != "inicio" ||
                    cuentaOcupada
    ) {

        if (!cuentaOcupada) {

            if (detallePromocion != null) {
                promocionesViewModel.cerrarDetalle()
                detallePromocion = null
            } else if (detalle != null) {

                menuViewModel.cerrarDetalle()

            } else {

                pantalla = "inicio"

                menuViewModel.limpiarFiltros()
            }
        }
    }

    // ==========================================
    // AVISO DE INICIO DE SESION
    // ==========================================

    if (favoritosViewModel.requiereIniciarSesion) {

        AvisoSesionFavoritos(
            onIniciarSesion = {

                if (!cuentaOcupada) {

                    cerrarSesion()
                }
            },
            onCerrar = {

                favoritosViewModel.cerrarAvisoInicioSesion()
            }
        )
    }

    // ==========================================
    // ESTRUCTURA PRINCIPAL
    // ==========================================

    Scaffold(
        containerColor = MenuCrema,

        snackbarHost = {

            SnackbarHost(
                hostState = snackbarHostState
            ) { datos ->

                Snackbar(
                    snackbarData = datos,
                    containerColor = MenuCafe,
                    contentColor = Color.White,
                    actionColor = MenuNaranjaClaro
                )
            }
        },

        bottomBar = {

            if (detalle == null && detallePromocion == null) {

                NavigationBar(
                    containerColor = Color.White
                ) {

                    // INICIO

                    NavigationBarItem(
                        selected = pantalla == "inicio",
                        enabled = !cuentaOcupada,
                        onClick = {

                            pantalla = "inicio"

                            menuViewModel.limpiarFiltros()
                        },
                        icon = {

                            Icon(
                                Icons.Default.Home,
                                contentDescription = "Inicio"
                            )
                        },
                        label = {

                            Text(
                                text = "Inicio",
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        },
                        colors = coloresNavegacionMenu()
                    )

                    // CATEGORIAS

                    NavigationBarItem(
                        selected = pantalla == "categorias",
                        enabled = !cuentaOcupada,
                        onClick = {

                            pantalla = "categorias"

                            menuViewModel.limpiarFiltros()
                        },
                        icon = {

                            Icon(
                                Icons.Default.GridView,
                                contentDescription = "Categorías"
                            )
                        },
                        label = {

                            Text(
                                text = "Categorías",
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        },
                        colors = coloresNavegacionMenu()
                    )

                    NavigationBarItem(
                        selected = pantalla == "promociones",
                        enabled = !cuentaOcupada,
                        onClick = { pantalla = "promociones" },
                        icon = { Icon(Icons.Default.Star, contentDescription = "Promociones") },
                        label = { Text("Promociones", fontSize = 10.sp, maxLines = 1) },
                        colors = coloresNavegacionMenu()
                    )

                    // FAVORITOS

                    NavigationBarItem(
                        selected = pantalla == "favoritos",
                        enabled = !cuentaOcupada,
                        onClick = {

                            pantalla = "favoritos"

                            if (!esInvitado) {

                                favoritosViewModel.cargarFavoritos()
                            }
                        },
                        icon = {

                            BadgedBox(
                                badge = {

                                    if (
                                        !esInvitado &&
                                        favoritosViewModel.totalFavoritos > 0
                                    ) {

                                        Badge(
                                            containerColor = MenuNaranja,
                                            contentColor = Color.White
                                        ) {

                                            Text(
                                                text =
                                                    if (
                                                        favoritosViewModel.totalFavoritos > 99
                                                    ) {
                                                        "99+"
                                                    } else {
                                                        favoritosViewModel.totalFavoritos.toString()
                                                    }
                                            )
                                        }
                                    }
                                }
                            ) {

                                Icon(
                                    imageVector =
                                        if (pantalla == "favoritos") {
                                            Icons.Default.Favorite
                                        } else {
                                            Icons.Default.FavoriteBorder
                                        },
                                    contentDescription = "Favoritos"
                                )
                            }
                        },
                        label = {

                            Text(
                                text = "Favoritos",
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        },
                        colors = coloresNavegacionMenu()
                    )

                    // PERFIL

                    NavigationBarItem(
                        selected = pantalla == "perfil",
                        enabled = !cuentaOcupada,
                        onClick = {

                            pantalla = "perfil"
                        },
                        icon = {

                            Icon(
                                Icons.Default.Person,
                                contentDescription = "Perfil"
                            )
                        },
                        label = {

                            Text(
                                text = "Perfil",
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        },
                        colors = coloresNavegacionMenu()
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

            val promocionActual = detallePromocion
            if (pantalla == "promociones" && promocionActual != null) {
                DetallePromocionScreen(
                    promocion = promocionActual,
                    token = tokenPromociones,
                    esInvitado = invitadoPromociones,
                    onVolver = { detallePromocion = null },
                    onIniciarSesion = { if (!cuentaOcupada) cerrarSesion() },
                    promocionesViewModel = promocionesViewModel
                )
            } else if (detalle != null) {

                DetalleMenu(
                    platillo = detalle,
                    cargando = menuViewModel.cargandoDetalle,
                    favoritosViewModel = favoritosViewModel,
                    onVolver = {

                        menuViewModel.cerrarDetalle()
                    }
                )

            } else {

                when (pantalla) {

                    "inicio" -> {

                        ContenidoInicio(
                            nombre = nombre,
                            menu = menuViewModel,
                            favoritosViewModel = favoritosViewModel,
                            onPerfil = {

                                pantalla = "perfil"
                            },
                            onAcerca = { pantalla = "acerca" },
                            onCategorias = {

                                pantalla = "categorias"
                            }
                        )
                    }

                    "categorias" -> {

                        ContenidoCategorias(
                            menu = menuViewModel,
                            favoritosViewModel = favoritosViewModel
                        )
                    }

                    "promociones" -> {
                        if (promocionesViewModel.requiereIniciarSesion) {
                            Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Tu sesión ha expirado", color = MenuCafe)
                                Button(onClick = cerrarSesion, enabled = !cuentaOcupada) { Text("Iniciar sesión") }
                            }
                        } else PromocionesScreen(
                            token = tokenPromociones,
                            esInvitado = invitadoPromociones,
                            onVerDetalle = { detallePromocion = it },
                            onIniciarSesion = { if (!cuentaOcupada) cerrarSesion() },
                            promocionesViewModel = promocionesViewModel
                        )
                    }

                    "favoritos" -> {

                        FavoritosScreen(
                            favoritosViewModel = favoritosViewModel,
                            esInvitado = esInvitado,
                            onAbrirDetalle = { platillo ->

                                menuViewModel.abrirDetalle(
                                    platillo
                                )
                            },
                            onExplorarMenu = {

                                menuViewModel.limpiarFiltros()

                                pantalla = "inicio"
                            },
                            onIniciarSesion = {

                                if (!cuentaOcupada) {

                                    cerrarSesion()
                                }
                            }
                        )
                    }

                    "acerca" -> {

                        AcercaRestauranteScreen()
                    }

                    "perfil" -> {

                        PerfilClienteScreen(
                            usuarioViewModel = viewModel,
                            alCerrarSesion = cerrarSesion
                        )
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
private fun coloresNavegacionMenu():
        NavigationBarItemColors {

    return NavigationBarItemDefaults.colors(
        selectedIconColor = MenuNaranja,
        selectedTextColor = MenuNaranja,
        indicatorColor = MenuNaranjaClaro,
        unselectedIconColor = MenuGris,
        unselectedTextColor = MenuGris
    )
}

// ==================================================
// INICIO
// ==================================================

@Composable
private fun ContenidoInicio(
    nombre: String,
    menu: MenuViewModel,
    favoritosViewModel: FavoritosViewModel,
    onPerfil: () -> Unit,
    onCategorias: () -> Unit,
    onAcerca: () -> Unit
) {

    val hayFiltros =
        menu.busqueda.isNotBlank() ||
                menu.categoriaSeleccionada != null

    val platillosFiltrados =
        menu.platillosFiltrados.distinctBy {
            it.id_platillo
        }

    val destacados = platillosFiltrados.filter {
        it.destacado == 1
    }

    val otrosPlatillos = if (hayFiltros) {

        platillosFiltrados

    } else {

        platillosFiltrados.filter {
            it.destacado != 1
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "¡Bienvenido, $nombre!",
                        color = MenuGris,
                        fontSize = 14.sp
                    )

                    Text(
                        text = "Tu Menú",
                        fontSize = 32.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = MenuCafe
                    )
                }

                IconButton(
                    onClick = onPerfil,
                    modifier = Modifier.background(
                        MenuNaranjaClaro,
                        CircleShape
                    )
                ) {

                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Perfil",
                        tint = MenuNaranja
                    )
                }
            }
        }

        item {
            OutlinedButton(onClick = onAcerca, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Info, contentDescription = null, tint = MenuNaranja)
                Spacer(Modifier.width(8.dp))
                Text("Acerca del restaurante", color = MenuNaranja)
            }
        }

        item {

            Text(
                text = "¿Qué se te antoja hoy?",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = MenuCafe
            )
        }

        item {

            BuscadorMenu(
                texto = menu.busqueda,
                onChange = {

                    menu.actualizarBusqueda(it)
                }
            )
        }

        if (!hayFiltros) {

            item {

                BannerMenu(
                    platillo = destacados.firstOrNull()
                        ?: platillosFiltrados.firstOrNull()
                )
            }
        }

        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                TituloMenu(
                    texto = "Categorías",
                    modifier = Modifier.weight(1f)
                )

                TextButton(
                    onClick = onCategorias
                ) {

                    Text(
                        text = "Ver todas",
                        color = MenuNaranja
                    )
                }
            }
        }

        item {

            LazyRow(
                horizontalArrangement =
                    Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                item {

                    FilterChip(
                        selected =
                            menu.categoriaSeleccionada == null,
                        onClick = {

                            menu.seleccionarCategoria(null)
                        },
                        label = {

                            Text("Todos")
                        },
                        colors = coloresFiltroMenu()
                    )
                }

                items(
                    items = menu.categorias.distinctBy {
                        it.id_categoria
                    },
                    key = { it.id_categoria }
                ) { categoria ->

                    TarjetaCategoria(
                        categoria = categoria,
                        seleccionada =
                            menu.categoriaSeleccionada ==
                                    categoria.id_categoria,
                        onClick = {

                            val nuevoId =
                                if (
                                    menu.categoriaSeleccionada ==
                                    categoria.id_categoria
                                ) {

                                    null

                                } else {

                                    categoria.id_categoria
                                }

                            menu.seleccionarCategoria(nuevoId)
                        }
                    )
                }
            }
        }

        if (menu.cargando) {

            item {

                CargandoMenu()
            }
        }

        menu.mensajeError?.let { error ->

            item {

                ErrorMenu(
                    mensaje = error,
                    onReintentar = {

                        menu.cargarMenu()
                    }
                )
            }
        }

        // PLATILLOS DESTACADOS

        if (!hayFiltros && destacados.isNotEmpty()) {

            item {

                TituloMenu("Platillos destacados")
            }

            items(
                destacados.chunked(2)
            ) { fila ->

                FilaPlatillos(
                    platillos = fila,
                    favoritosViewModel = favoritosViewModel,
                    onClick = {

                        menu.abrirDetalle(it)
                    }
                )
            }
        }

        // RESTO DE PLATILLOS

        if (otrosPlatillos.isNotEmpty() || hayFiltros) {

            item {

                TituloMenu(
                    if (hayFiltros) {
                        "Resultados"
                    } else {
                        "Nuestro menú"
                    }
                )
            }

            items(
                otrosPlatillos.chunked(2)
            ) { fila ->

                FilaPlatillos(
                    platillos = fila,
                    favoritosViewModel = favoritosViewModel,
                    onClick = {

                        menu.abrirDetalle(it)
                    }
                )
            }
        }

        if (
            !menu.cargando &&
            platillosFiltrados.isEmpty() &&
            menu.mensajeError == null
        ) {

            item {

                SinResultados()
            }
        }

        item {

            Spacer(Modifier.height(8.dp))
        }
    }
}

// ==================================================
// BUSCADOR
// ==================================================

@Composable
private fun BuscadorMenu(
    texto: String,
    onChange: (String) -> Unit
) {

    OutlinedTextField(
        value = texto,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = {

            Text(
                "Buscar platillos...",
                color = MenuGris
            )
        },
        leadingIcon = {

            Icon(
                Icons.Default.Search,
                contentDescription = null,
                tint = MenuGris
            )
        },
        trailingIcon = {

            if (texto.isNotEmpty()) {

                IconButton(
                    onClick = {

                        onChange("")
                    }
                ) {

                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Limpiar búsqueda"
                    )
                }
            }
        },
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MenuNaranja,
            unfocusedBorderColor = Color(0xFFEADCD3),
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedTextColor = MenuCafe,
            unfocusedTextColor = MenuCafe,
            cursorColor = MenuNaranja
        )
    )
}

// ==================================================
// BANNER
// ==================================================

@Composable
private fun BannerMenu(
    platillo: Platillo?
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(MenuCafe)
    ) {

        if (!platillo?.imagen.isNullOrBlank()) {

            ImagenMenu(
                imagen = platillo?.imagen,
                descripcion = "Platillo destacado",
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Color.Black.copy(alpha = 0.5f)
                    )
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(20.dp)
        ) {

            Text(
                text = "ESPECIALIDADES",
                color = Color(0xFFFFBD86),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Descubre nuestros\nsabores",
                color = Color.White,
                fontSize = 28.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Encuentra tu platillo favorito",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 13.sp
            )
        }
    }
}

// ==================================================
// TARJETA DE CATEGORIA
// ==================================================

@Composable
private fun TarjetaCategoria(
    categoria: Categoria,
    seleccionada: Boolean,
    onClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .width(100.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (seleccionada) {
                    MenuNaranjaClaro
                } else {
                    Color.White
                }
            )
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        ImagenMenu(
            imagen = categoria.imagen,
            descripcion = categoria.nombre,
            modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(14.dp))
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = categoria.nombre,
            color = if (seleccionada) {
                MenuNaranja
            } else {
                MenuCafe
            },
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ==================================================
// FILAS DE PLATILLOS
// ==================================================

@Composable
private fun FilaPlatillos(
    platillos: List<Platillo>,
    favoritosViewModel: FavoritosViewModel,
    onClick: (Platillo) -> Unit
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        platillos.forEach { platillo ->

            key(platillo.id_platillo) {

                TarjetaPlatillo(
                    platillo = platillo,
                    favoritosViewModel = favoritosViewModel,
                    modifier = Modifier.weight(1f),
                    onClick = {

                        onClick(platillo)
                    }
                )
            }
        }

        if (platillos.size == 1) {

            Spacer(
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// ==================================================
// TARJETA DE PLATILLO
// ==================================================

@Composable
private fun TarjetaPlatillo(
    platillo: Platillo,
    favoritosViewModel: FavoritosViewModel,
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

        Box {

            ImagenMenu(
                imagen = platillo.imagen,
                descripcion = platillo.nombre,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(125.dp)
            )

            // ETIQUETA DESTACADO

            if (platillo.destacado == 1) {

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    color = MenuNaranja,
                    shape = RoundedCornerShape(8.dp)
                ) {

                    Text(
                        text = "Destacado",
                        color = Color.White,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(
                            horizontal = 8.dp,
                            vertical = 4.dp
                        )
                    )
                }
            }

            // CORAZON DE FAVORITOS

            BotonFavorito(
                idPlatillo = platillo.id_platillo,
                favoritosViewModel = favoritosViewModel,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            )
        }

        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            Text(
                text = platillo.nombre,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MenuCafe,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(5.dp))

            Text(
                text = platillo.descripcion.orEmpty(),
                fontSize = 12.sp,
                color = MenuGris,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = FormatearPrecio(platillo.precio),
                    color = MenuNaranja,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.weight(1f))

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            MenuNaranjaClaro,
                            RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        Icons.Default.KeyboardArrowRight,
                        contentDescription = "Ver detalle",
                        tint = MenuNaranja
                    )
                }
            }
        }
    }
}

// ==================================================
// PANTALLA DE CATEGORIAS
// ==================================================

@Composable
private fun ContenidoCategorias(
    menu: MenuViewModel,
    favoritosViewModel: FavoritosViewModel
) {

    val platillosFiltrados =
        menu.platillosFiltrados.distinctBy {
            it.id_platillo
        }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {

            TituloMenu("Categorías")

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Explora nuestro menú por categorías",
                color = MenuGris,
                fontSize = 14.sp
            )
        }

        item {

            BuscadorMenu(
                texto = menu.busqueda,
                onChange = {

                    menu.actualizarBusqueda(it)
                }
            )
        }

        item {

            LazyRow(
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                item {

                    FilterChip(
                        selected =
                            menu.categoriaSeleccionada == null,
                        onClick = {

                            menu.seleccionarCategoria(null)
                        },
                        label = {

                            Text("Todos")
                        },
                        colors = coloresFiltroMenu()
                    )
                }

                items(
                    items = menu.categorias.distinctBy {
                        it.id_categoria
                    },
                    key = { it.id_categoria }
                ) { categoria ->

                    FilterChip(
                        selected =
                            menu.categoriaSeleccionada ==
                                    categoria.id_categoria,
                        onClick = {

                            menu.seleccionarCategoria(
                                categoria.id_categoria
                            )
                        },
                        label = {

                            Text(categoria.nombre)
                        },
                        colors = coloresFiltroMenu()
                    )
                }
            }
        }

        if (menu.cargando) {

            item {

                CargandoMenu()
            }
        }

        menu.mensajeError?.let { error ->

            item {

                ErrorMenu(
                    mensaje = error,
                    onReintentar = {

                        menu.cargarMenu()
                    }
                )
            }
        }

        item {

            val categoria = menu.categorias
                .firstOrNull {

                    it.id_categoria ==
                            menu.categoriaSeleccionada
                }

            TituloMenu(
                categoria?.nombre ?: "Todos los platillos"
            )
        }

        if (
            !menu.cargando &&
            platillosFiltrados.isEmpty() &&
            menu.mensajeError == null
        ) {

            item {

                SinResultados()
            }
        }

        items(
            platillosFiltrados.chunked(2)
        ) { fila ->

            FilaPlatillos(
                platillos = fila,
                favoritosViewModel = favoritosViewModel,
                onClick = {

                    menu.abrirDetalle(it)
                }
            )
        }
    }
}

// ==================================================
// COLORES DE FILTROS
// ==================================================

@Composable
private fun coloresFiltroMenu(): SelectableChipColors {

    return FilterChipDefaults.filterChipColors(
        selectedContainerColor = MenuNaranjaClaro,
        selectedLabelColor = MenuNaranja
    )
}

// ==================================================
// DETALLE DEL PLATILLO
// ==================================================

@Composable
private fun DetalleMenu(
    platillo: Platillo,
    cargando: Boolean,
    favoritosViewModel: FavoritosViewModel,
    onVolver: () -> Unit
) {

    val esFavorito =
        favoritosViewModel.esFavorito(
            platillo.id_platillo
        )

    val procesandoFavorito =
        favoritosViewModel.estaProcesando(
            platillo.id_platillo
        )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {

                ImagenMenu(
                    imagen = platillo.imagen,
                    descripcion = platillo.nombre,
                    modifier = Modifier.fillMaxSize()
                )

                // BOTON VOLVER

                IconButton(
                    onClick = onVolver,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp)
                        .background(
                            Color.White,
                            CircleShape
                        )
                ) {

                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Volver",
                        tint = MenuCafe
                    )
                }

                // CORAZON EN EL DETALLE

                BotonFavorito(
                    idPlatillo = platillo.id_platillo,
                    favoritosViewModel = favoritosViewModel,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                )
            }
        }

        item {

            Column(
                modifier = Modifier.padding(
                    horizontal = 24.dp
                )
            ) {

                Text(
                    text = platillo.categoria.orEmpty(),
                    color = MenuNaranja,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = platillo.nombre,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = MenuCafe
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = FormatearPrecio(
                        platillo.precio
                    ),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = MenuNaranja
                )

                Spacer(Modifier.height(16.dp))

                if (cargando) {

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = MenuNaranja
                    )

                    Spacer(Modifier.height(16.dp))
                }

                HorizontalDivider(
                    color = Color(0xFFEADCD3)
                )

                Spacer(Modifier.height(20.dp))

                TituloMenu("Descripción")

                Spacer(Modifier.height(12.dp))

                Text(
                    text = platillo.descripcion
                        ?: "Sin descripción disponible",
                    fontSize = 16.sp,
                    lineHeight = 25.sp,
                    color = MenuCafe
                )

                Spacer(Modifier.height(24.dp))

                // DISPONIBILIDAD

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector =
                            if (platillo.disponible == 1) {
                                Icons.Default.CheckCircle
                            } else {
                                Icons.Default.Close
                            },
                        contentDescription = null,
                        tint = if (platillo.disponible == 1) {
                            Color(0xFF2E9B72)
                        } else {
                            Color.Red
                        }
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = if (platillo.disponible == 1) {
                            "Disponible"
                        } else {
                            "No disponible"
                        },
                        color = if (platillo.disponible == 1) {
                            Color(0xFF2E9B72)
                        } else {
                            Color.Red
                        },
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(24.dp))

                // BOTON AGREGAR O QUITAR FAVORITO

                Button(
                    onClick = {

                        favoritosViewModel.alternarFavorito(
                            platillo.id_platillo
                        )
                    },
                    enabled =
                        !favoritosViewModel.procesando &&
                                !favoritosViewModel.cargando,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor =
                            if (esFavorito) {
                                MenuNaranjaClaro
                            } else {
                                MenuNaranja
                            },
                        contentColor =
                            if (esFavorito) {
                                MenuNaranja
                            } else {
                                Color.White
                            }
                    )
                ) {

                    if (procesandoFavorito) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MenuNaranja,
                            strokeWidth = 2.dp
                        )

                    } else {

                        Icon(
                            imageVector =
                                if (esFavorito) {
                                    Icons.Default.Favorite
                                } else {
                                    Icons.Default.FavoriteBorder
                                },
                            contentDescription = null
                        )
                    }

                    Spacer(Modifier.width(10.dp))

                    Text(
                        text =
                            if (procesandoFavorito) {
                                "Actualizando..."
                            } else if (esFavorito) {
                                "Quitar de favoritos"
                            } else {
                                "Agregar a favoritos"
                            },
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(12.dp))

                // VOLVER AL MENU

                OutlinedButton(
                    onClick = onVolver,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {

                    Text(
                        text = "Volver al menú",
                        color = MenuNaranja
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

// ==================================================
// IMAGENES
// ==================================================

@Composable
private fun ImagenMenu(
    imagen: String?,
    descripcion: String,
    modifier: Modifier = Modifier
) {

    val url = ObtenerUrlImagen(imagen)

    var imagenCargada by remember(url) {
        mutableStateOf(false)
    }

    Box(
        modifier = modifier.background(
            MenuNaranjaClaro
        ),
        contentAlignment = Alignment.Center
    ) {

        if (!imagenCargada) {

            Icon(
                Icons.Default.Restaurant,
                contentDescription = null,
                tint = MenuNaranja,
                modifier = Modifier.size(38.dp)
            )
        }

        if (url != null) {

            AsyncImage(
                model = url,
                contentDescription = descripcion,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                onLoading = {

                    imagenCargada = false
                },
                onSuccess = {

                    imagenCargada = true
                },
                onError = {

                    imagenCargada = false

                    android.util.Log.e(
                        "ImagenMenu",
                        "Error cargando imagen: $url",
                        it.result.throwable
                    )
                }
            )
        }
    }
}

// ==================================================
// CONSTRUIR URL DE IMAGENES
// ==================================================

private fun ObtenerUrlImagen(
    imagen: String?
): String? {

    val ruta = imagen?.trim()

    if (
        ruta.isNullOrEmpty() ||
        ruta.equals("null", ignoreCase = true)
    ) {

        return null
    }

    return when {

        ruta.startsWith("http://") ||
                ruta.startsWith("https://") -> {

            ruta
        }

        ruta.startsWith("/tu_menu/") -> {

            "http://10.103.237.126$ruta"
        }

        ruta.startsWith("tu_menu/") -> {

            "http://10.103.237.126/$ruta"
        }

        else -> {

            SERVIDOR_MENU + ruta.trimStart('/')
        }
    }
}

// ==================================================
// PRECIO
// ==================================================

private fun FormatearPrecio(
    precio: String
): String {

    val numero = precio.toDoubleOrNull()

    return if (numero != null) {

        "$" + String.format(
            Locale.US,
            "%.2f",
            numero
        )

    } else {

        "$" + precio
    }
}

// ==================================================
// TITULOS
// ==================================================

@Composable
private fun TituloMenu(
    texto: String,
    modifier: Modifier = Modifier
) {

    Text(
        text = texto,
        modifier = modifier,
        fontSize = 23.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Serif,
        color = MenuCafe
    )
}

// ==================================================
// CARGANDO
// ==================================================

@Composable
private fun CargandoMenu() {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        CircularProgressIndicator(
            color = MenuNaranja
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Cargando menú...",
            color = MenuGris
        )
    }
}

// ==================================================
// ERROR
// ==================================================

@Composable
private fun ErrorMenu(
    mensaje: String,
    onReintentar: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color(0xFFFFE9E5),
                RoundedCornerShape(16.dp)
            )
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = mensaje,
            color = Color(0xFFD84335),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(14.dp))

        Button(
            onClick = onReintentar,
            colors = ButtonDefaults.buttonColors(
                containerColor = MenuNaranja
            )
        ) {

            Text("Reintentar")
        }
    }
}

// ==================================================
// SIN RESULTADOS
// ==================================================

@Composable
private fun SinResultados() {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Icon(
            Icons.Default.Search,
            contentDescription = null,
            tint = MenuGris,
            modifier = Modifier.size(48.dp)
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "No se encontraron platillos",
            fontWeight = FontWeight.Bold,
            color = MenuCafe,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Prueba con otra búsqueda o categoría.",
            color = MenuGris,
            textAlign = TextAlign.Center
        )
    }
}
