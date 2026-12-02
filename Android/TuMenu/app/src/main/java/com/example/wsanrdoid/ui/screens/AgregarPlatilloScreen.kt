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
import com.example.wsanrdoid.data.model.Categoria
import com.example.wsanrdoid.data.model.CrearPlatilloRequest
import com.example.wsanrdoid.data.network.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val FondoAgregar = Color(0xFFFDF8F3)
private val NaranjaAgregar = Color(0xFFFF6900)
private val CafeAgregar = Color(0xFF382419)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarPlatilloScreen(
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

    var nombre by remember {
        mutableStateOf("")
    }

    var descripcion by remember {
        mutableStateOf("")
    }

    var precio by remember {
        mutableStateOf("")
    }

    var imagen by remember {
        mutableStateOf("")
    }

    var imagenSeleccionada by remember {
        mutableStateOf<Uri?>(null)
    }

    var disponible by remember {
        mutableStateOf(true)
    }

    var destacado by remember {
        mutableStateOf(false)
    }

    var guardando by remember {
        mutableStateOf(false)
    }

    var cargandoCategorias by remember {
        mutableStateOf(true)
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

    LaunchedEffect(Unit) {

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
            } else {
                mensajeError =
                    "No se pudieron cargar las categorías."
            }

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            mensajeError =
                "Error al conectar con el servidor: ${e.message}"
        } finally {
            cargandoCategorias = false
        }
    }

    fun guardarPlatillo() {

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

                estadoGuardado = "Guardando platillo..."

                val solicitud = CrearPlatilloRequest(
                    id_categoria = categoria.id_categoria,
                    nombre = nombre.trim(),
                    descripcion = descripcion.trim(),
                    precio = precioNumero,
                    imagen = rutaImagen,
                    disponible = if (disponible) 1 else 0,
                    destacado = if (destacado) 1 else 0
                )

                val respuesta =
                    RetrofitClient.api.crearPlatillo(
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
            .background(FondoAgregar)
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
                color = NaranjaAgregar
            )
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Agregar platillo",
            color = CafeAgregar,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Registra un nuevo platillo en el menú.",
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
            color = CafeAgregar,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Selecciona una fotografía JPG, PNG o WEBP de hasta 5 MB.",
            color = Color.Gray,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                selectorImagen.launch("image/*")
            },
            enabled = !guardando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (imagenSeleccionada == null)
                    "Seleccionar fotografía"
                else
                    "Cambiar fotografía"
            )
        }

        if (imagenSeleccionada != null) {

            Spacer(Modifier.height(12.dp))

            AsyncImage(
                model = imagenSeleccionada,
                contentDescription = "Vista previa de la fotografía",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(
                        Color(0xFFFFF0E5),
                        RoundedCornerShape(14.dp)
                    )
            )

            Spacer(Modifier.height(8.dp))

            TextButton(
                onClick = {
                    imagenSeleccionada = null
                },
                enabled = !guardando
            ) {
                Text(
                    text = "Quitar selección",
                    color = NaranjaAgregar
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
            text = "Si seleccionas una fotografía, se subirá automáticamente y reemplazará la ruta manual.",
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
                color = CafeAgregar,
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
                color = CafeAgregar,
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
                color = NaranjaAgregar,
                fontSize = 14.sp
            )
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = { guardarPlatillo() },
            enabled = !guardando &&
                    !cargandoCategorias &&
                    categorias.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NaranjaAgregar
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
                    text = "Guardar platillo",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}
