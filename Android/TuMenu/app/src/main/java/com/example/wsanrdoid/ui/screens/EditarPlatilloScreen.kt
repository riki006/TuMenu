package com.example.wsanrdoid.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.wsanrdoid.data.model.ActualizarPlatilloRequest
import com.example.wsanrdoid.data.model.Categoria
import com.example.wsanrdoid.data.model.Platillo
import com.example.wsanrdoid.data.network.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val FondoEditar = Color(0xFFFDF8F3)
private val NaranjaEditar = Color(0xFFFF6900)
private val CafeEditar = Color(0xFF382419)

private const val URL_IMAGEN_EDITAR =
    "http://10.103.237.126/tu_menu/"

private fun obtenerImagenEditar(rutaOriginal: String?): String? {

    val ruta = rutaOriginal?.trim()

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
            URL_IMAGEN_EDITAR.removeSuffix("/tu_menu/") + ruta

        ruta.startsWith("tu_menu/") ->
            URL_IMAGEN_EDITAR.removeSuffix("tu_menu/") + ruta

        else ->
            URL_IMAGEN_EDITAR + ruta.trimStart('/')
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarPlatilloScreen(
    platillo: Platillo,
    token: String,
    onVolver: () -> Unit,
    onGuardado: () -> Unit
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var categorias by remember {
        mutableStateOf<List<Categoria>>(emptyList())
    }

    var categoriaSeleccionada by remember {
        mutableStateOf<Categoria?>(null)
    }

    var menuExpandido by remember {
        mutableStateOf(false)
    }

    var nombre by remember(platillo.id_platillo) {
        mutableStateOf(platillo.nombre)
    }

    var descripcion by remember(platillo.id_platillo) {
        mutableStateOf(platillo.descripcion.orEmpty())
    }

    var precio by remember(platillo.id_platillo) {
        mutableStateOf(platillo.precio)
    }

    var imagen by remember(platillo.id_platillo) {
        mutableStateOf(platillo.imagen.orEmpty())
    }

    var imagenSeleccionada by remember(platillo.id_platillo) {
        mutableStateOf<Uri?>(null)
    }

    var disponible by remember(platillo.id_platillo) {
        mutableStateOf(platillo.disponible == 1)
    }

    var destacado by remember(platillo.id_platillo) {
        mutableStateOf(platillo.destacado == 1)
    }

    var cargandoCategorias by remember {
        mutableStateOf(true)
    }

    var guardando by remember {
        mutableStateOf(false)
    }

    var mensajeError by remember {
        mutableStateOf<String?>(null)
    }

    var estadoGuardado by remember {
        mutableStateOf("")
    }

    val selectorImagen = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->

        if (uri != null) {
            imagenSeleccionada = uri
            mensajeError = null
        }
    }

    LaunchedEffect(platillo.id_categoria) {

        cargandoCategorias = true

        try {

            val respuesta =
                RetrofitClient.api.listarCategorias()

            if (
                respuesta.isSuccessful &&
                respuesta.body()?.status == "success"
            ) {

                categorias =
                    respuesta.body()?.categorias.orEmpty()

                categoriaSeleccionada =
                    categorias.firstOrNull {
                        it.id_categoria == platillo.id_categoria
                    }

                if (categoriaSeleccionada == null) {
                    mensajeError =
                        "La categoría original no está disponible."
                }

            } else {

                mensajeError =
                    "No se pudieron cargar las categorías."
            }

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {

            mensajeError =
                "No se pudo conectar con el servidor: ${e.message}"

        } finally {
            cargandoCategorias = false
        }
    }

    fun guardarCambios() {

        if (guardando) return

        val categoria = categoriaSeleccionada

        val precioNumero = precio.trim()
            .replace(',', '.')
            .toDoubleOrNull()

        if (categoria == null) {
            mensajeError = "Selecciona una categoría."
            return
        }

        if (nombre.isBlank()) {
            mensajeError = "Ingresa el nombre del platillo."
            return
        }

        if (descripcion.isBlank()) {
            mensajeError = "Ingresa la descripción."
            return
        }

        if (
            precioNumero == null ||
            !precioNumero.isFinite() ||
            precioNumero <= 0.0
        ) {
            mensajeError = "Ingresa un precio válido."
            return
        }

        scope.launch {

            guardando = true
            mensajeError = null
            estadoGuardado = ""

            try {

                var rutaImagen: String? =
                    imagen.trim().ifBlank { null }

                val uri = imagenSeleccionada

                if (uri != null) {

                    estadoGuardado = "Subiendo fotografía..."

                    val archivo = prepararImagenPlatillo(
                        context = context,
                        uri = uri
                    )

                    val respuestaImagen =
                        RetrofitClient.api.subirImagenPlatillo(
                            token = token,
                            imagen = archivo
                        )

                    val cuerpoImagen = respuestaImagen.body()

                    if (
                        !respuestaImagen.isSuccessful ||
                        cuerpoImagen?.status != "success" ||
                        cuerpoImagen.imagen.isNullOrBlank()
                    ) {

                        mensajeError = when (
                            respuestaImagen.code()
                        ) {
                            401 -> "Tu sesión ha expirado."
                            403 -> "No tienes permisos de administrador."
                            413 -> "La fotografía es demasiado grande."
                            else -> cuerpoImagen?.message
                                ?: "No se pudo subir la fotografía. Código: ${respuestaImagen.code()}"
                        }

                        return@launch
                    }

                    rutaImagen = cuerpoImagen.imagen
                }

                estadoGuardado = "Guardando cambios..."

                val solicitud = ActualizarPlatilloRequest(
                    id_platillo = platillo.id_platillo,
                    id_categoria = categoria.id_categoria,
                    nombre = nombre.trim(),
                    descripcion = descripcion.trim(),
                    precio = precioNumero,
                    imagen = rutaImagen,
                    disponible = if (disponible) 1 else 0,
                    destacado = if (destacado) 1 else 0
                )

                val respuesta =
                    RetrofitClient.api.actualizarPlatillo(
                        token = token,
                        request = solicitud
                    )

                val cuerpo = respuesta.body()

                if (
                    respuesta.isSuccessful &&
                    cuerpo?.status == "success"
                ) {

                    onGuardado()

                } else {

                    mensajeError = when (respuesta.code()) {

                        400 -> "Verifica los datos ingresados."

                        401 -> "Tu sesión ha expirado."

                        403 -> "No tienes permisos de administrador."

                        404 -> "El platillo ya no existe."

                        409 -> "Verifica la categoría seleccionada."

                        else -> cuerpo?.message
                            ?: "Error del servidor: ${respuesta.code()}"
                    }
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {

                mensajeError =
                    "No se pudo guardar: ${e.message}"

            } finally {
                guardando = false
                estadoGuardado = ""
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoEditar)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        TextButton(
            onClick = onVolver,
            enabled = !guardando
        ) {
            Text(
                text = "← Volver",
                color = NaranjaEditar
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Editar platillo",
            color = CafeEditar,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Modifica los datos y la fotografía del platillo.",
            color = Color.Gray
        )

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre del platillo") },
            singleLine = true,
            enabled = !guardando,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción") },
            minLines = 3,
            enabled = !guardando,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = precio,
            onValueChange = { precio = it },
            label = { Text("Precio ($)") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            singleLine = true,
            enabled = !guardando,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))

        ExposedDropdownMenuBox(
            expanded = menuExpandido,
            onExpandedChange = {
                if (!cargandoCategorias && !guardando) {
                    menuExpandido = !menuExpandido
                }
            }
        ) {

            OutlinedTextField(
                value = categoriaSeleccionada?.nombre
                    ?: "Seleccionar categoría",
                onValueChange = {},
                readOnly = true,
                enabled = !cargandoCategorias && !guardando,
                label = { Text("Categoría") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = menuExpandido
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )

            ExposedDropdownMenu(
                expanded = menuExpandido,
                onDismissRequest = {
                    menuExpandido = false
                }
            ) {

                categorias.forEach { categoria ->

                    DropdownMenuItem(
                        text = { Text(categoria.nombre) },
                        onClick = {
                            categoriaSeleccionada = categoria
                            menuExpandido = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Fotografía del platillo",
            color = CafeEditar,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Selecciona una nueva fotografía para reemplazar la actual.",
            color = Color.Gray,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(12.dp))

        val imagenParaMostrar: Any? =
            imagenSeleccionada ?: obtenerImagenEditar(imagen)

        if (imagenParaMostrar != null) {

            AsyncImage(
                model = imagenParaMostrar,
                contentDescription = "Fotografía del platillo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(
                        Color(0xFFFFF0E5),
                        RoundedCornerShape(14.dp)
                    )
            )

            Spacer(Modifier.height(12.dp))
        }

        OutlinedButton(
            onClick = {
                selectorImagen.launch("image/*")
            },
            enabled = !guardando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (imagenSeleccionada == null)
                    "Seleccionar nueva fotografía"
                else
                    "Cambiar fotografía seleccionada"
            )
        }

        if (imagenSeleccionada != null) {

            Spacer(Modifier.height(8.dp))

            TextButton(
                onClick = {
                    imagenSeleccionada = null
                },
                enabled = !guardando
            ) {
                Text(
                    text = "Cancelar cambio de fotografía",
                    color = NaranjaEditar
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = imagen,
            onValueChange = { imagen = it },
            label = { Text("Ruta manual de imagen (opcional)") },
            placeholder = {
                Text("uploads/platillos/pizza.jpeg")
            },
            enabled = !guardando &&
                    imagenSeleccionada == null,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Si no seleccionas otra fotografía ni cambias la ruta, se conservará la imagen actual. Si borras la ruta, el platillo quedará sin imagen.",
            color = Color.Gray,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Disponible",
                color = CafeEditar,
                modifier = Modifier.weight(1f)
            )

            Switch(
                checked = disponible,
                onCheckedChange = { disponible = it },
                enabled = !guardando
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Platillo destacado",
                color = CafeEditar,
                modifier = Modifier.weight(1f)
            )

            Switch(
                checked = destacado,
                onCheckedChange = { destacado = it },
                enabled = !guardando
            )
        }

        if (mensajeError != null) {

            Spacer(Modifier.height(12.dp))

            Text(
                text = mensajeError.orEmpty(),
                color = MaterialTheme.colorScheme.error
            )
        }

        if (guardando) {

            Spacer(Modifier.height(12.dp))

            Text(
                text = estadoGuardado,
                color = NaranjaEditar,
                fontSize = 14.sp
            )
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = { guardarCambios() },
            enabled = !guardando &&
                    !cargandoCategorias &&
                    categoriaSeleccionada != null,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NaranjaEditar
            ),
            shape = RoundedCornerShape(14.dp)
        ) {

            if (guardando) {

                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )

            } else {

                Text(
                    text = "Guardar cambios",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}
