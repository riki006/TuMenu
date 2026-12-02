package com.example.wsanrdoid.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.wsanrdoid.data.model.ActualizarCategoriaRequest
import com.example.wsanrdoid.data.model.Categoria
import com.example.wsanrdoid.data.model.CrearCategoriaRequest
import com.example.wsanrdoid.data.model.EliminarCategoriaRequest
import com.example.wsanrdoid.data.network.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.Response

private val FondoCategorias = Color(0xFFFDF8F3)
private val NaranjaCategorias = Color(0xFFFF6900)
private val CafeCategorias = Color(0xFF382419)
private val GrisCategorias = Color(0xFF85766E)
private val RojoCategorias = Color(0xFFD84335)
private val NaranjaClaroCategorias = Color(0xFFFFEDDF)
private val VerdeCategorias = Color(0xFF2E9B72)

private const val URL_CATEGORIAS =
    "http://10.103.237.126/tu_menu/"

// ==========================================
// OBTENER URL DE LA IMAGEN
// ==========================================

private fun urlImagenCategoria(imagen: String?): String? {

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
            URL_CATEGORIAS.removeSuffix("/tu_menu/") + ruta

        ruta.startsWith("tu_menu/") ->
            URL_CATEGORIAS.removeSuffix("tu_menu/") + ruta

        else ->
            URL_CATEGORIAS + ruta.trimStart('/')
    }
}

// ==========================================
// LEER ERRORES DEL SERVIDOR
// ==========================================

private fun errorRespuestaCategoria(
    respuesta: Response<*>,
    mensajePredeterminado: String
): String {

    val mensajeServidor = try {

        val contenido = respuesta.errorBody()?.string()

        if (!contenido.isNullOrBlank()) {

            JSONObject(contenido)
                .optString("message")
                .takeIf { it.isNotBlank() }

        } else {
            null
        }

    } catch (e: Exception) {
        null
    }

    return mensajeServidor ?: when (respuesta.code()) {

        400 -> "Los datos enviados no son válidos."

        401 -> "Tu sesión ha expirado."

        403 -> "No tienes permisos de administrador."

        404 -> "La categoría no existe."

        409 -> "Existe un conflicto con los datos registrados."

        413 -> "La imagen supera el tamaño permitido."

        415 -> "Formato de imagen no permitido."

        else -> mensajePredeterminado
    }
}

// ==========================================
// GESTION DE CATEGORIAS
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionCategoriasScreen(
    token: String,
    onVolver: () -> Unit
) {

    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()

    var categorias by remember {
        mutableStateOf<List<Categoria>>(emptyList())
    }

    var cargando by remember {
        mutableStateOf(true)
    }

    var procesando by remember {
        mutableStateOf(false)
    }

    var subiendoImagen by remember {
        mutableStateOf(false)
    }

    var errorListado by remember {
        mutableStateOf<String?>(null)
    }

    var mensaje by remember {
        mutableStateOf<String?>(null)
    }

    var mensajeEsError by remember {
        mutableStateOf(false)
    }

    var recargar by remember {
        mutableIntStateOf(0)
    }

    var mostrarFormulario by remember {
        mutableStateOf(false)
    }

    var categoriaParaEditar by remember {
        mutableStateOf<Categoria?>(null)
    }

    var categoriaParaEliminar by remember {
        mutableStateOf<Categoria?>(null)
    }

    var nombre by remember {
        mutableStateOf("")
    }

    var descripcion by remember {
        mutableStateOf("")
    }

    var imagen by remember {
        mutableStateOf("")
    }

    var imagenSeleccionada by remember {
        mutableStateOf<Uri?>(null)
    }

    var errorFormulario by remember {
        mutableStateOf<String?>(null)
    }

    // ==========================================
    // SELECTOR DE IMAGENES DEL TELEFONO
    // ==========================================

    val selectorImagen =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri ->

            if (
                uri != null &&
                mostrarFormulario &&
                !procesando
            ) {

                imagenSeleccionada = uri

                errorFormulario = null
            }
        }

    // ==========================================
    // CARGAR CATEGORIAS
    // ==========================================

    LaunchedEffect(recargar, token) {

        cargando = true
        errorListado = null

        try {

            val respuesta =
                RetrofitClient.api.listarCategorias()

            if (
                respuesta.isSuccessful &&
                respuesta.body()?.status == "success"
            ) {

                categorias =
                    respuesta.body()?.categorias.orEmpty()

            } else {

                errorListado =
                    respuesta.body()?.message
                        ?: errorRespuestaCategoria(
                            respuesta,
                            "No se pudieron cargar las categorías."
                        )
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            errorListado =
                "No se pudo conectar con el servidor."

        } finally {

            cargando = false
        }
    }

    // ==========================================
    // ABRIR FORMULARIO DE CREACION
    // ==========================================

    fun abrirAgregar() {

        if (procesando) return

        categoriaParaEditar = null

        nombre = ""
        descripcion = ""
        imagen = ""

        imagenSeleccionada = null
        errorFormulario = null
        mensaje = null

        mostrarFormulario = true
    }

    // ==========================================
    // ABRIR FORMULARIO DE EDICION
    // ==========================================

    fun abrirEditar(categoria: Categoria) {

        if (procesando) return

        categoriaParaEditar = categoria

        nombre = categoria.nombre

        descripcion =
            categoria.descripcion.orEmpty()

        imagen =
            categoria.imagen.orEmpty()

        imagenSeleccionada = null
        errorFormulario = null
        mensaje = null

        mostrarFormulario = true
    }

    // ==========================================
    // CERRAR FORMULARIO
    // ==========================================

    fun cerrarFormulario() {

        if (procesando) return

        mostrarFormulario = false
        categoriaParaEditar = null
        imagenSeleccionada = null
        errorFormulario = null
    }

    // ==========================================
    // CONTROLAR BOTON FISICO DE RETROCESO
    // ==========================================

    BackHandler(enabled = true) {

        if (!procesando) {

            when {

                mostrarFormulario -> {
                    cerrarFormulario()
                }

                categoriaParaEliminar != null -> {
                    categoriaParaEliminar = null
                }

                else -> {
                    onVolver()
                }
            }
        }
    }

    // ==========================================
    // GUARDAR CATEGORIA
    // ==========================================

    fun guardarCategoria() {

        if (procesando) return

        val nombreGuardar = nombre.trim()

        val descripcionGuardar = descripcion.trim()

        if (nombreGuardar.isBlank()) {

            errorFormulario =
                "Ingresa el nombre de la categoría."

            return
        }

        if (nombreGuardar.length > 100) {

            errorFormulario =
                "El nombre no puede superar los 100 caracteres."

            return
        }

        val categoriaEditada = categoriaParaEditar

        val uriSeleccionada = imagenSeleccionada

        procesando = true
        errorFormulario = null

        scope.launch {

            try {

                var imagenGuardar = imagen.trim()

                // SUBIR LA NUEVA IMAGEN

                if (uriSeleccionada != null) {

                    subiendoImagen = true

                    val archivoImagen =
                        prepararImagenPlatillo(
                            context = contexto,
                            uri = uriSeleccionada
                        )

                    val respuestaImagen =
                        RetrofitClient.api.subirImagenCategoria(
                            token = token,
                            imagen = archivoImagen
                        )

                    val cuerpoImagen =
                        respuestaImagen.body()

                    val rutaImagen =
                        cuerpoImagen?.imagen

                    if (
                        !respuestaImagen.isSuccessful ||
                        cuerpoImagen?.status != "success" ||
                        rutaImagen.isNullOrBlank()
                    ) {

                        errorFormulario =
                            cuerpoImagen?.message
                                ?: errorRespuestaCategoria(
                                    respuestaImagen,
                                    "No se pudo subir la fotografía."
                                )

                        return@launch
                    }

                    imagenGuardar = rutaImagen

                    // CONSERVAR LA RUTA SI GUARDAR FALLA
                    // PARA EVITAR SUBIRLA NUEVAMENTE

                    imagen = rutaImagen

                    imagenSeleccionada = null

                    subiendoImagen = false
                }

                // CREAR O ACTUALIZAR CATEGORIA

                val respuesta =
                    if (categoriaEditada == null) {

                        RetrofitClient.api.crearCategoria(
                            token = token,
                            request = CrearCategoriaRequest(
                                nombre = nombreGuardar,
                                descripcion = descripcionGuardar,
                                imagen = imagenGuardar
                            )
                        )

                    } else {

                        RetrofitClient.api.actualizarCategoria(
                            token = token,
                            request = ActualizarCategoriaRequest(
                                id_categoria =
                                    categoriaEditada.id_categoria,
                                nombre = nombreGuardar,
                                descripcion = descripcionGuardar,
                                imagen = imagenGuardar
                            )
                        )
                    }

                if (
                    respuesta.isSuccessful &&
                    respuesta.body()?.status == "success"
                ) {

                    mostrarFormulario = false

                    categoriaParaEditar = null

                    imagenSeleccionada = null

                    mensajeEsError = false

                    mensaje =
                        if (categoriaEditada == null) {

                            "Categoría agregada correctamente."

                        } else {

                            "Categoría actualizada correctamente."
                        }

                    recargar++

                } else {

                    errorFormulario =
                        respuesta.body()?.message
                            ?: errorRespuestaCategoria(
                                respuesta,
                                "No se pudo guardar la categoría."
                            )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IllegalArgumentException) {

                errorFormulario =
                    e.message
                        ?: "La imagen seleccionada no es válida."

            } catch (e: Exception) {

                errorFormulario =
                    "No se pudo completar la operación. Comprueba la conexión con el servidor."

            } finally {

                subiendoImagen = false

                procesando = false
            }
        }
    }

    // ==========================================
    // ELIMINAR CATEGORIA
    // ==========================================

    fun eliminarCategoria(categoria: Categoria) {

        if (procesando) return

        procesando = true
        mensaje = null

        scope.launch {

            try {

                val respuesta =
                    RetrofitClient.api.eliminarCategoria(
                        token = token,
                        request = EliminarCategoriaRequest(
                            id_categoria =
                                categoria.id_categoria
                        )
                    )

                if (
                    respuesta.isSuccessful &&
                    respuesta.body()?.status == "success"
                ) {

                    categoriaParaEliminar = null

                    mensajeEsError = false

                    mensaje =
                        "Categoría eliminada correctamente."

                    recargar++

                } else {

                    categoriaParaEliminar = null

                    mensajeEsError = true

                    mensaje =
                        respuesta.body()?.message
                            ?: errorRespuestaCategoria(
                                respuesta,
                                if (respuesta.code() == 409) {
                                    "No se puede eliminar una categoría que contiene platillos."
                                } else {
                                    "No se pudo eliminar la categoría."
                                }
                            )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                categoriaParaEliminar = null

                mensajeEsError = true

                mensaje =
                    "No se pudo conectar con el servidor."

            } finally {

                procesando = false
            }
        }
    }

    // ==========================================
    // FORMULARIO DE CATEGORIA
    // ==========================================

    if (mostrarFormulario) {

        FormularioCategoriaAdmin(
            editando = categoriaParaEditar != null,
            nombre = nombre,
            descripcion = descripcion,
            imagen = imagen,
            imagenSeleccionada = imagenSeleccionada,
            procesando = procesando,
            subiendoImagen = subiendoImagen,
            error = errorFormulario,
            onNombre = {
                nombre = it
                errorFormulario = null
            },
            onDescripcion = {
                descripcion = it
            },
            onSeleccionarImagen = {

                selectorImagen.launch("image/*")
            },
            onEliminarImagen = {

                imagenSeleccionada = null

                imagen = ""

                errorFormulario = null
            },
            onGuardar = {
                guardarCategoria()
            },
            onVolver = {
                cerrarFormulario()
            }
        )

        return
    }

    // ==========================================
    // LISTADO PRINCIPAL
    // ==========================================

    Scaffold(
        containerColor = FondoCategorias,

        topBar = {

            TopAppBar(
                title = {

                    Text(
                        text = "Gestionar categorías",
                        color = CafeCategorias,
                        fontWeight = FontWeight.Bold
                    )
                },

                navigationIcon = {

                    IconButton(
                        onClick = onVolver,
                        enabled = !procesando
                    ) {

                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = CafeCategorias
                        )
                    }
                },

                actions = {

                    IconButton(
                        onClick = {

                            mensaje = null

                            recargar++
                        },
                        enabled = !procesando && !cargando
                    ) {

                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar",
                            tint = NaranjaCategorias
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = FondoCategorias
                )
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // BOTON AGREGAR CATEGORIA

            Button(
                onClick = {
                    abrirAgregar()
                },
                enabled = !procesando && !cargando,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 10.dp
                    )
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NaranjaCategorias,
                    contentColor = Color.White
                )
            ) {

                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = "Agregar categoría",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            // MENSAJES DE OPERACIONES

            mensaje?.let { texto ->

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = if (mensajeEsError) {
                        Color(0xFFFFE9E5)
                    } else {
                        Color(0xFFE5F5EC)
                    }
                ) {

                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector =
                                if (mensajeEsError) {
                                    Icons.Default.Error
                                } else {
                                    Icons.Default.CheckCircle
                                },
                            contentDescription = null,
                            tint = if (mensajeEsError) {
                                RojoCategorias
                            } else {
                                VerdeCategorias
                            }
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            text = texto,
                            color = if (mensajeEsError) {
                                RojoCategorias
                            } else {
                                VerdeCategorias
                            },
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = {
                                mensaje = null
                            }
                        ) {

                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cerrar mensaje"
                            )
                        }
                    }
                }
            }

            // ERROR DEL LISTADO

            errorListado?.let { error ->

                Text(
                    text = error,
                    color = RojoCategorias,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }

            // CONTENIDO

            when {

                cargando -> {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            color = NaranjaCategorias
                        )
                    }
                }

                errorListado != null &&
                        categorias.isEmpty() -> {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {

                        Button(
                            onClick = {
                                recargar++
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NaranjaCategorias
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
                            bottom = 24.dp
                        ),
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        item {

                            Text(
                                text =
                                    "${categorias.size} categorías registradas",
                                color = GrisCategorias,
                                fontSize = 14.sp
                            )
                        }

                        if (categorias.isEmpty()) {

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
                                            Icons.Default.Category,
                                        contentDescription = null,
                                        tint = NaranjaCategorias,
                                        modifier = Modifier.size(60.dp)
                                    )

                                    Spacer(Modifier.height(12.dp))

                                    Text(
                                        text =
                                            "No hay categorías registradas.",
                                        color = GrisCategorias,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        items(
                            items = categorias,
                            key = { it.id_categoria }
                        ) { categoria ->

                            TarjetaCategoriaAdmin(
                                categoria = categoria,
                                habilitado = !procesando,
                                onEditar = {

                                    abrirEditar(categoria)
                                },
                                onEliminar = {

                                    categoriaParaEliminar =
                                        categoria
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // ==========================================
    // CONFIRMAR ELIMINACION
    // ==========================================

    val categoriaEliminar = categoriaParaEliminar

    if (categoriaEliminar != null) {

        AlertDialog(
            onDismissRequest = {

                if (!procesando) {

                    categoriaParaEliminar = null
                }
            },

            title = {

                Text(
                    text = "¿Eliminar categoría?",
                    color = CafeCategorias,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Column {

                    Text(
                        text = "¿Deseas eliminar la categoría?",
                        color = CafeCategorias
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = categoriaEliminar.nombre,
                        color = NaranjaCategorias,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = "No se puede eliminar una categoría que contiene platillos.",
                        color = RojoCategorias,
                        fontSize = 13.sp
                    )
                }
            },

            confirmButton = {

                Button(
                    onClick = {

                        eliminarCategoria(categoriaEliminar)
                    },
                    enabled = !procesando,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RojoCategorias
                    )
                ) {

                    if (procesando) {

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

                        categoriaParaEliminar = null
                    },
                    enabled = !procesando
                ) {

                    Text(
                        text = "Cancelar",
                        color = GrisCategorias
                    )
                }
            },

            containerColor = FondoCategorias
        )
    }
}

// ==========================================
// FORMULARIO AGREGAR Y EDITAR CATEGORIA
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormularioCategoriaAdmin(
    editando: Boolean,
    nombre: String,
    descripcion: String,
    imagen: String,
    imagenSeleccionada: Uri?,
    procesando: Boolean,
    subiendoImagen: Boolean,
    error: String?,
    onNombre: (String) -> Unit,
    onDescripcion: (String) -> Unit,
    onSeleccionarImagen: () -> Unit,
    onEliminarImagen: () -> Unit,
    onGuardar: () -> Unit,
    onVolver: () -> Unit
) {

    val modeloImagen: Any? =
        imagenSeleccionada
            ?: urlImagenCategoria(imagen)

    val tieneImagen = modeloImagen != null

    Scaffold(
        containerColor = FondoCategorias,

        topBar = {

            TopAppBar(
                title = {

                    Text(
                        text = if (editando) {
                            "Editar categoría"
                        } else {
                            "Agregar categoría"
                        },
                        color = CafeCategorias,
                        fontWeight = FontWeight.Bold
                    )
                },

                navigationIcon = {

                    IconButton(
                        onClick = onVolver,
                        enabled = !procesando
                    ) {

                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = CafeCategorias
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = FondoCategorias
                )
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // TITULO DE IMAGEN

            Text(
                text = "Imagen de la categoría",
                color = CafeCategorias,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            // VISTA PREVIA

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(NaranjaClaroCategorias),
                contentAlignment = Alignment.Center
            ) {

                ImagenCategoriaAdmin(
                    modelo = modeloImagen,
                    descripcion = "Imagen de la categoría",
                    modifier = Modifier.fillMaxSize(),
                    tamanoIcono = 60
                )

                if (subiendoImagen) {

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Color.Black.copy(alpha = 0.45f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {

                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            CircularProgressIndicator(
                                color = Color.White
                            )

                            Spacer(Modifier.height(10.dp))

                            Text(
                                text = "Subiendo imagen...",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // ELEGIR IMAGEN DESDE SAMSUNG

            OutlinedButton(
                onClick = onSeleccionarImagen,
                enabled = !procesando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = NaranjaCategorias
                )
            ) {

                Icon(
                    imageVector = Icons.Default.PhotoLibrary,
                    contentDescription = null
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = if (tieneImagen) {
                        "Cambiar imagen"
                    } else {
                        "Elegir de la galería"
                    },
                    fontWeight = FontWeight.Bold
                )
            }

            // ELIMINAR IMAGEN

            if (tieneImagen) {

                TextButton(
                    onClick = onEliminarImagen,
                    enabled = !procesando
                ) {

                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        tint = RojoCategorias
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(
                        text = "Eliminar imagen",
                        color = RojoCategorias
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Formatos JPG, PNG o WEBP. Máximo 5 MB.",
                color = GrisCategorias,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )

            if (imagenSeleccionada != null) {

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "Imagen seleccionada. Se subirá al guardar.",
                    color = VerdeCategorias,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(26.dp))

            // NOMBRE

            OutlinedTextField(
                value = nombre,
                onValueChange = onNombre,
                label = {
                    Text("Nombre de la categoría")
                },
                placeholder = {
                    Text("Ej. Bebidas")
                },
                singleLine = true,
                enabled = !procesando,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NaranjaCategorias,
                    focusedLabelColor = NaranjaCategorias,
                    cursorColor = NaranjaCategorias,
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White
                )
            )

            Spacer(Modifier.height(16.dp))

            // DESCRIPCION

            OutlinedTextField(
                value = descripcion,
                onValueChange = onDescripcion,
                label = {
                    Text("Descripción")
                },
                placeholder = {
                    Text("Escribe una descripción...")
                },
                minLines = 3,
                maxLines = 5,
                enabled = !procesando,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NaranjaCategorias,
                    focusedLabelColor = NaranjaCategorias,
                    cursorColor = NaranjaCategorias,
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White
                )
            )

            // MENSAJES DE ERROR

            if (error != null) {

                Spacer(Modifier.height(14.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFE9E5)
                ) {

                    Text(
                        text = error,
                        color = RojoCategorias,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // GUARDAR CATEGORIA

            Button(
                onClick = onGuardar,
                enabled = !procesando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NaranjaCategorias,
                    contentColor = Color.White
                )
            ) {

                if (procesando) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )

                    Spacer(Modifier.width(10.dp))

                    Text(
                        text = if (subiendoImagen) {
                            "Subiendo imagen..."
                        } else {
                            "Guardando..."
                        }
                    )

                } else {

                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = if (editando) {
                            "Guardar cambios"
                        } else {
                            "Guardar categoría"
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            TextButton(
                onClick = onVolver,
                enabled = !procesando
            ) {

                Text(
                    text = "Cancelar",
                    color = NaranjaCategorias
                )
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

// ==========================================
// IMAGEN CON ICONO PREDETERMINADO
// ==========================================

@Composable
private fun ImagenCategoriaAdmin(
    modelo: Any?,
    descripcion: String,
    modifier: Modifier = Modifier,
    tamanoIcono: Int = 36
) {

    var imagenCargada by remember(modelo) {
        mutableStateOf(false)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(NaranjaClaroCategorias),
        contentAlignment = Alignment.Center
    ) {

        if (!imagenCargada) {

            Icon(
                imageVector = Icons.Default.Image,
                contentDescription = "Sin imagen",
                tint = NaranjaCategorias,
                modifier = Modifier.size(tamanoIcono.dp)
            )
        }

        if (modelo != null) {

            AsyncImage(
                model = modelo,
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
                }
            )
        }
    }
}

// ==========================================
// TARJETA DE CATEGORIA
// ==========================================

@Composable
private fun TarjetaCategoriaAdmin(
    categoria: Categoria,
    habilitado: Boolean,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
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

                ImagenCategoriaAdmin(
                    modelo = urlImagenCategoria(
                        categoria.imagen
                    ),
                    descripcion = categoria.nombre,
                    modifier = Modifier.size(90.dp),
                    tamanoIcono = 36
                )

                Spacer(Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = categoria.nombre,
                        color = CafeCategorias,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = categoria.descripcion
                            ?.takeIf { it.isNotBlank() }
                            ?: "Sin descripción",
                        color = GrisCategorias,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // ==========================================
            // BOTONES IGUALES A GESTION DE PLATILLOS
            // ==========================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                // BOTON EDITAR

                OutlinedButton(
                    onClick = onEditar,
                    enabled = habilitado,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = NaranjaCategorias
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

                // BOTON ELIMINAR

                OutlinedButton(
                    onClick = onEliminar,
                    enabled = habilitado,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = RojoCategorias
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
