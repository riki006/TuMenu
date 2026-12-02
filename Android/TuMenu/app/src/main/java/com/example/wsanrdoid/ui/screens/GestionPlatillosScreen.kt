package com.example.wsanrdoid.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.wsanrdoid.data.model.EliminarPlatilloRequest
import com.example.wsanrdoid.data.model.Platillo
import com.example.wsanrdoid.data.network.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val FondoGestion = Color(0xFFFDF8F3)
private val NaranjaGestion = Color(0xFFFF6900)
private val CafeGestion = Color(0xFF382419)
private val GrisGestion = Color(0xFF85766E)
private val RojoGestion = Color(0xFFD84335)

private const val URL_SERVIDOR_GESTION =
    "http://10.103.237.126/tu_menu/"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionPlatillosScreen(
    token: String,
    onVolver: () -> Unit,
    onAgregar: () -> Unit,
    onEditar: (Platillo) -> Unit
) {

    var platillos by remember {
        mutableStateOf<List<Platillo>>(emptyList())
    }

    var cargando by remember {
        mutableStateOf(true)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    var mensajeExito by remember {
        mutableStateOf<String?>(null)
    }

    var recargar by remember {
        mutableIntStateOf(0)
    }

    var platilloParaEliminar by remember {
        mutableStateOf<Platillo?>(null)
    }

    var eliminando by remember {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()

    LaunchedEffect(recargar, token) {

        cargando = true
        error = null

        try {

            val respuesta = RetrofitClient.api.listarPlatillos(
                admin = 1,
                token = token
            )

            if (respuesta.isSuccessful) {

                val cuerpo = respuesta.body()

                if (cuerpo?.status == "success") {
                    platillos = cuerpo.platillos.orEmpty()
                } else {
                    error = cuerpo?.message
                        ?: "No se pudieron cargar los platillos."
                }

            } else {

                error = when (respuesta.code()) {
                    401 -> "Sesión inválida o expirada."
                    403 -> "No tienes permisos de administrador."
                    else -> "Error del servidor: ${respuesta.code()}"
                }
            }

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {

            error = "No se pudo conectar con el servidor: ${e.message}"

        } finally {
            cargando = false
        }
    }

    fun confirmarEliminacion(platillo: Platillo) {

        if (eliminando) return

        platilloParaEliminar = platillo
    }

    fun eliminarPlatillo(platillo: Platillo) {

        if (eliminando) return

        scope.launch {

            eliminando = true
            error = null
            mensajeExito = null

            try {

                val respuesta =
                    RetrofitClient.api.eliminarPlatillo(
                        token = token,
                        request = EliminarPlatilloRequest(
                            id_platillo = platillo.id_platillo
                        )
                    )

                if (
                    respuesta.isSuccessful &&
                    respuesta.body()?.status == "success"
                ) {

                    platilloParaEliminar = null

                    mensajeExito =
                        "Platillo eliminado correctamente."

                    recargar++

                } else {

                    error = when (respuesta.code()) {

                        400 -> "El platillo seleccionado no es válido."

                        401 -> "Tu sesión ha expirado. Inicia sesión nuevamente."

                        403 -> "No tienes permisos de administrador."

                        404 -> "El platillo ya no existe."

                        else -> respuesta.body()?.message
                            ?: "Error del servidor: ${respuesta.code()}"
                    }

                    platilloParaEliminar = null
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {

                error =
                    "No se pudo eliminar el platillo: ${e.message}"

                platilloParaEliminar = null

            } finally {
                eliminando = false
            }
        }
    }

    Scaffold(
        containerColor = FondoGestion,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Gestionar platillos",
                        color = CafeGestion,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onVolver,
                        enabled = !eliminando
                    ) {
                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            mensajeExito = null
                            recargar++
                        },
                        enabled = !eliminando
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = FondoGestion
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAgregar,
                containerColor = NaranjaGestion,
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar platillo"
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            if (mensajeExito != null) {

                Text(
                    text = mensajeExito.orEmpty(),
                    color = Color(0xFF21865B),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(
                        horizontal = 18.dp,
                        vertical = 8.dp
                    )
                )
            }

            if (error != null) {

                Text(
                    text = error.orEmpty(),
                    color = RojoGestion,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(
                        horizontal = 18.dp,
                        vertical = 8.dp
                    )
                )
            }

            when {

                cargando -> {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            color = NaranjaGestion
                        )
                    }
                }

                error != null && platillos.isEmpty() -> {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        Text(
                            text = "No se pudieron cargar los platillos.",
                            color = CafeGestion
                        )

                        Spacer(Modifier.height(16.dp))

                        Button(
                            onClick = { recargar++ },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NaranjaGestion
                            )
                        ) {
                            Text("Reintentar")
                        }
                    }
                }

                else -> {

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 12.dp,
                            bottom = 90.dp
                        ),
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        item {

                            Text(
                                text = "${platillos.size} platillos registrados",
                                color = GrisGestion,
                                fontSize = 14.sp
                            )

                            Spacer(Modifier.height(8.dp))
                        }

                        if (platillos.isEmpty()) {

                            item {
                                Text(
                                    text = "No hay platillos registrados.",
                                    color = GrisGestion
                                )
                            }
                        }

                        items(
                            items = platillos,
                            key = { it.id_platillo }
                        ) { platillo ->

                            TarjetaPlatilloGestion(
                                platillo = platillo,
                                onEditar = {
                                    onEditar(platillo)
                                },
                                onEliminar = {
                                    confirmarEliminacion(platillo)
                                },
                                accionesHabilitadas = !eliminando
                            )
                        }
                    }
                }
            }
        }
    }

    val seleccionado = platilloParaEliminar

    if (seleccionado != null) {

        AlertDialog(
            onDismissRequest = {
                if (!eliminando) {
                    platilloParaEliminar = null
                }
            },
            title = {
                Text(
                    text = "¿Eliminar platillo?",
                    color = CafeGestion,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {

                Column {

                    Text(
                        text = "¿Estás seguro de que deseas eliminar este platillo?",
                        color = CafeGestion
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = seleccionado.nombre,
                        color = NaranjaGestion,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = "Esta acción no se puede deshacer.",
                        color = RojoGestion,
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {

                Button(
                    onClick = {
                        eliminarPlatillo(seleccionado)
                    },
                    enabled = !eliminando,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RojoGestion
                    )
                ) {

                    if (eliminando) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )

                    } else {

                        Text("Eliminar")
                    }
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        platilloParaEliminar = null
                    },
                    enabled = !eliminando
                ) {
                    Text(
                        text = "Cancelar",
                        color = CafeGestion
                    )
                }
            },
            containerColor = FondoGestion
        )
    }
}

@Composable
private fun TarjetaPlatilloGestion(
    platillo: Platillo,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    accionesHabilitadas: Boolean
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
            modifier = Modifier.padding(12.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                AsyncImage(
                    model = obtenerUrlImagenGestion(
                        platillo.imagen
                    ),
                    contentDescription = platillo.nombre,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(90.dp)
                        .background(
                            color = Color(0xFFFFF0E5),
                            shape = RoundedCornerShape(12.dp)
                        )
                )

                Spacer(Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = platillo.nombre,
                        color = CafeGestion,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = platillo.categoria
                            ?: "Sin categoría",
                        color = GrisGestion,
                        fontSize = 12.sp
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = "$${platillo.precio}",
                        color = NaranjaGestion,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = if (platillo.disponible == 1)
                            "Disponible"
                        else
                            "No disponible",
                        color = if (platillo.disponible == 1)
                            Color(0xFF21865B)
                        else
                            RojoGestion,
                        fontSize = 12.sp
                    )

                    if (platillo.destacado == 1) {

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = "★ Destacado",
                            color = NaranjaGestion,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                OutlinedButton(
                    onClick = onEditar,
                    enabled = accionesHabilitadas,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = NaranjaGestion
                    )
                ) {

                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )

                    Spacer(Modifier.width(5.dp))

                    Text(
                        text = "Editar",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedButton(
                    onClick = onEliminar,
                    enabled = accionesHabilitadas,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = RojoGestion
                    )
                ) {

                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )

                    Spacer(Modifier.width(5.dp))

                    Text(
                        text = "Eliminar",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

private fun obtenerUrlImagenGestion(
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
                ruta.startsWith("https://") -> ruta

        ruta.startsWith("/tu_menu/") ->
            URL_SERVIDOR_GESTION
                .removeSuffix("/tu_menu/") + ruta

        ruta.startsWith("tu_menu/") ->
            URL_SERVIDOR_GESTION
                .removeSuffix("tu_menu/") + ruta

        else ->
            URL_SERVIDOR_GESTION + ruta.trimStart('/')
    }
}
