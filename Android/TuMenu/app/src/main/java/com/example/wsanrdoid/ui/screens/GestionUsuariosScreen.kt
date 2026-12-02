package com.example.wsanrdoid.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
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
import coil.compose.AsyncImage
import com.example.wsanrdoid.data.model.UsuarioAdmin
import com.example.wsanrdoid.data.network.RetrofitClient
import kotlinx.coroutines.CancellationException

private val FondoUsuarios = Color(0xFFFDF8F3)
private val NaranjaUsuarios = Color(0xFFFF6900)
private val CafeUsuarios = Color(0xFF382419)
private val GrisUsuarios = Color(0xFF85766E)
private val NaranjaClaroUsuarios = Color(0xFFFFEDDF)

private const val ServidorUsuarios =
    "http://10.103.237.126/tu_menu/"

// ==========================================
// PANTALLA DE GESTION DE USUARIOS
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionUsuariosScreen(
    token: String,
    onVolver: () -> Unit
) {

    var usuarios by remember {
        mutableStateOf<List<UsuarioAdmin>>(emptyList())
    }

    var cargando by remember {
        mutableStateOf(true)
    }

    var mensajeError by remember {
        mutableStateOf<String?>(null)
    }

    var recargar by remember {
        mutableIntStateOf(0)
    }

    var busqueda by remember {
        mutableStateOf("")
    }

    // ==========================================
    // FILTRAR USUARIOS
    // ==========================================

    val usuariosFiltrados = remember(
        usuarios,
        busqueda
    ) {

        val texto = busqueda.trim()

        if (texto.isBlank()) {

            usuarios

        } else {

            usuarios.filter { usuario ->

                usuario.nombre.contains(
                    texto,
                    ignoreCase = true
                ) ||

                        usuario.correo.contains(
                            texto,
                            ignoreCase = true
                        ) ||

                        usuario.id_usuario
                            .toString()
                            .contains(texto)
            }
        }
    }

    // ==========================================
    // CONSULTAR USUARIOS DESDE PHP
    // ==========================================

    LaunchedEffect(token, recargar) {

        cargando = true

        mensajeError = null

        try {

            val respuesta =
                RetrofitClient.api.listarUsuarios(
                    token = token
                )

            val cuerpo = respuesta.body()

            if (
                respuesta.isSuccessful &&
                cuerpo?.status == "success"
            ) {

                usuarios = cuerpo.usuarios.orEmpty()

            } else {

                mensajeError = when (respuesta.code()) {

                    401 ->
                        "Tu sesión ha expirado. Inicia sesión nuevamente."

                    403 ->
                        "No tienes permisos para consultar usuarios."

                    404 ->
                        "No se encontró usuario/list.php en el servidor."

                    else ->
                        cuerpo?.message
                            ?: "No se pudieron cargar los usuarios. Código: ${respuesta.code()}"
                }
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            mensajeError =
                "No se pudo conectar con el servidor. Comprueba tu conexión."

        } finally {

            cargando = false
        }
    }

    // ==========================================
    // INTERFAZ PRINCIPAL
    // ==========================================

    Scaffold(
        containerColor = FondoUsuarios,

        topBar = {

            TopAppBar(
                title = {

                    Text(
                        text = "Gestionar usuarios",
                        color = CafeUsuarios,
                        fontWeight = FontWeight.Bold
                    )
                },

                navigationIcon = {

                    IconButton(
                        onClick = onVolver
                    ) {

                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = CafeUsuarios
                        )
                    }
                },

                actions = {

                    IconButton(
                        onClick = {

                            recargar++
                        },
                        enabled = !cargando
                    ) {

                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar usuarios",
                            tint = NaranjaUsuarios
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = FondoUsuarios
                )
            )
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // ==========================================
            // BUSCADOR DE USUARIOS
            // ==========================================

            OutlinedTextField(
                value = busqueda,

                onValueChange = {

                    busqueda = it
                },

                placeholder = {

                    Text(
                        text = "Buscar usuario...",
                        color = GrisUsuarios
                    )
                },

                leadingIcon = {

                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Buscar",
                        tint = NaranjaUsuarios
                    )
                },

                trailingIcon = {

                    if (busqueda.isNotEmpty()) {

                        IconButton(
                            onClick = {

                                busqueda = ""
                            }
                        ) {

                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Limpiar búsqueda",
                                tint = GrisUsuarios
                            )
                        }
                    }
                },

                singleLine = true,

                enabled = !cargando,

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 10.dp
                    ),

                shape = RoundedCornerShape(16.dp),

                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NaranjaUsuarios,
                    unfocusedBorderColor = Color(0xFFEADCD3),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    cursorColor = NaranjaUsuarios,
                    focusedTextColor = CafeUsuarios,
                    unfocusedTextColor = CafeUsuarios
                )
            )

            // ==========================================
            // ESTADOS DE LA PANTALLA
            // ==========================================

            when {

                // CARGANDO USUARIOS

                cargando -> {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {

                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            CircularProgressIndicator(
                                color = NaranjaUsuarios
                            )

                            Spacer(Modifier.height(14.dp))

                            Text(
                                text = "Cargando usuarios...",
                                color = GrisUsuarios,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                // ERROR DE CONEXION

                mensajeError != null -> {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),

                        horizontalAlignment =
                            Alignment.CenterHorizontally,

                        verticalArrangement =
                            Arrangement.Center
                    ) {

                        Text(
                            text = mensajeError.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(16.dp))

                        Button(
                            onClick = {

                                recargar++
                            },

                            colors = ButtonDefaults.buttonColors(
                                containerColor = NaranjaUsuarios,
                                contentColor = Color.White
                            )
                        ) {

                            Text("Reintentar")
                        }
                    }
                }

                // NO HAY USUARIOS REGISTRADOS

                usuarios.isEmpty() -> {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {

                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = NaranjaUsuarios,
                                modifier = Modifier.size(65.dp)
                            )

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = "No hay usuarios registrados.",
                                color = GrisUsuarios
                            )
                        }
                    }
                }

                // LISTADO DE USUARIOS

                else -> {

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),

                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 10.dp,
                            bottom = 30.dp
                        ),

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        // CONTADOR DE USUARIOS

                        item {

                            Text(
                                text = "${usuarios.size} usuarios registrados",
                                color = GrisUsuarios,
                                fontSize = 14.sp
                            )

                            if (busqueda.isNotBlank()) {

                                Spacer(Modifier.height(5.dp))

                                Text(
                                    text = "${usuariosFiltrados.size} resultados encontrados",
                                    color = NaranjaUsuarios,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        // SIN RESULTADOS DE BUSQUEDA

                        if (usuariosFiltrados.isEmpty()) {

                            item {

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(30.dp),

                                    horizontalAlignment =
                                        Alignment.CenterHorizontally
                                ) {

                                    Icon(
                                        imageVector =
                                            Icons.Default.Search,

                                        contentDescription = null,

                                        tint = NaranjaUsuarios,

                                        modifier = Modifier.size(55.dp)
                                    )

                                    Spacer(Modifier.height(12.dp))

                                    Text(
                                        text = "No se encontraron usuarios.",
                                        color = GrisUsuarios,
                                        textAlign = TextAlign.Center
                                    )

                                    TextButton(
                                        onClick = {

                                            busqueda = ""
                                        }
                                    ) {

                                        Text(
                                            text = "Limpiar búsqueda",
                                            color = NaranjaUsuarios
                                        )
                                    }
                                }
                            }
                        }

                        // TARJETAS DE USUARIOS

                        items(
                            items = usuariosFiltrados,
                            key = { it.id_usuario }
                        ) { usuario ->

                            TarjetaUsuarioAdmin(
                                usuario = usuario
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TARJETA DE USUARIO
// ==========================================

@Composable
private fun TarjetaUsuarioAdmin(
    usuario: UsuarioAdmin
) {

    val esAdministrador = usuario.rol.equals(
        "admin",
        ignoreCase = true
    )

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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            // ==========================================
            // FOTO REAL DEL USUARIO
            // ==========================================

            FotoUsuarioAdmin(
                foto = usuario.foto_perfil,
                nombre = usuario.nombre,
                tamano = 64
            )

            Spacer(Modifier.width(14.dp))

            // ==========================================
            // INFORMACION DEL USUARIO
            // ==========================================

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = usuario.nombre,
                    color = CafeUsuarios,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    text = usuario.correo,
                    color = GrisUsuarios,
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(8.dp))

                // ROL DEL USUARIO

                Surface(
                    shape = RoundedCornerShape(8.dp),

                    color = if (esAdministrador) {

                        Color(0xFFFFE6D5)

                    } else {

                        Color(0xFFF1EDE9)
                    }
                ) {

                    Text(
                        text = when {

                            esAdministrador ->
                                "Administrador"

                            usuario.rol.equals(
                                "cliente",
                                ignoreCase = true
                            ) ->
                                "Cliente"

                            else ->
                                usuario.rol
                        },

                        color = CafeUsuarios,

                        fontSize = 12.sp,

                        fontWeight = FontWeight.SemiBold,

                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 5.dp
                        )
                    )
                }

                Spacer(Modifier.height(7.dp))

                // IDENTIFICADOR DEL USUARIO

                Text(
                    text = "ID: ${usuario.id_usuario}",
                    color = GrisUsuarios,
                    fontSize = 11.sp
                )
            }
        }
    }
}

// ==========================================
// MOSTRAR FOTO DE PERFIL DEL USUARIO
// ==========================================

@Composable
private fun FotoUsuarioAdmin(
    foto: String?,
    nombre: String,
    tamano: Int
) {

    val url = remember(foto) {

        ObtenerUrlFotoUsuarioAdmin(foto)
    }

    var imagenCargada by remember(url) {

        mutableStateOf(false)
    }

    Box(
        modifier = Modifier
            .size(tamano.dp)
            .clip(CircleShape)
            .background(NaranjaClaroUsuarios),

        contentAlignment = Alignment.Center
    ) {

        // ICONO PREDETERMINADO
        // SI EL USUARIO NO TIENE FOTO
        // O SI LA IMAGEN NO CARGA

        if (!imagenCargada) {

            Icon(
                imageVector = Icons.Default.Person,

                contentDescription =
                    "Foto predeterminada de $nombre",

                tint = NaranjaUsuarios,

                modifier = Modifier.size(
                    (tamano * 0.55f).dp
                )
            )
        }

        // MOSTRAR IMAGEN DESDE XAMPP

        if (url != null) {

            AsyncImage(
                model = url,

                contentDescription =
                    "Foto de perfil de $nombre",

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
// CONSTRUIR URL DE LA FOTO DE PERFIL
// ==========================================

private fun ObtenerUrlFotoUsuarioAdmin(
    foto: String?
): String? {

    val ruta = foto?.trim()

    if (
        ruta.isNullOrBlank() ||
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

            ServidorUsuarios
                .removeSuffix("/tu_menu/") + ruta
        }

        ruta.startsWith("tu_menu/") -> {

            ServidorUsuarios
                .removeSuffix("tu_menu/") + ruta
        }

        else -> {

            ServidorUsuarios + ruta.trimStart('/')
        }
    }
}
