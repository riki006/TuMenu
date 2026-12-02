package com.example.wsanrdoid.ui.screens



import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wsanrdoid.data.model.ActualizarConfiguracionRequest
import com.example.wsanrdoid.data.network.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val FondoConfiguracion = Color(0xFFFDF8F3)
private val NaranjaConfiguracion = Color(0xFFFF6900)
private val CafeConfiguracion = Color(0xFF382419)
private val GrisConfiguracion = Color(0xFF85766E)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfiguracionRestauranteScreen(
    token: String,
    onVolver: () -> Unit
) {

    val scope = rememberCoroutineScope()

    var nombre by remember {
        mutableStateOf("")
    }

    var telefono by remember {
        mutableStateOf("")
    }

    var direccion by remember {
        mutableStateOf("")
    }

    var horario by remember {
        mutableStateOf("")
    }

    var descripcion by remember {
        mutableStateOf("")
    }

    var cargando by remember {
        mutableStateOf(true)
    }

    var guardando by remember {
        mutableStateOf(false)
    }

    var datosCargados by remember {
        mutableStateOf(false)
    }

    var mensajeError by remember {
        mutableStateOf<String?>(null)
    }

    var mensajeExito by remember {
        mutableStateOf<String?>(null)
    }

    var recargar by remember {
        mutableIntStateOf(0)
    }

    LaunchedEffect(recargar) {

        cargando = true
        datosCargados = false
        mensajeError = null
        mensajeExito = null

        try {

            val respuesta =
                RetrofitClient.api.obtenerConfiguracion()

            val cuerpo = respuesta.body()

            if (
                respuesta.isSuccessful &&
                cuerpo?.status == "success" &&
                cuerpo.configuracion != null
            ) {

                val configuracion = cuerpo.configuracion

                nombre = configuracion.nombre
                telefono = configuracion.telefono.orEmpty()
                direccion = configuracion.direccion.orEmpty()
                horario = configuracion.horario.orEmpty()
                descripcion = configuracion.descripcion.orEmpty()

                datosCargados = true

            } else {

                mensajeError = when (respuesta.code()) {

                    404 -> "No se encontró la configuración del restaurante."

                    else -> cuerpo?.message
                        ?: "No se pudo cargar la configuración. Código: ${respuesta.code()}"
                }
            }

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {

            mensajeError =
                "No se pudo conectar con el servidor: ${e.message}"

        } finally {
            cargando = false
        }
    }

    fun guardarConfiguracion() {

        if (guardando || cargando || !datosCargados) {
            return
        }

        val nombreGuardar = nombre.trim()
        val telefonoGuardar = telefono.trim()
        val direccionGuardar = direccion.trim()
        val horarioGuardar = horario.trim()
        val descripcionGuardar = descripcion.trim()

        if (nombreGuardar.isBlank()) {
            mensajeError =
                "El nombre del restaurante es obligatorio."
            mensajeExito = null
            return
        }

        if (nombreGuardar.length > 150) {
            mensajeError =
                "El nombre no puede superar 150 caracteres."
            mensajeExito = null
            return
        }

        if (telefonoGuardar.length > 30) {
            mensajeError =
                "El teléfono no puede superar 30 caracteres."
            mensajeExito = null
            return
        }

        if (direccionGuardar.length > 255) {
            mensajeError =
                "La dirección no puede superar 255 caracteres."
            mensajeExito = null
            return
        }

        if (horarioGuardar.length > 255) {
            mensajeError =
                "El horario no puede superar 255 caracteres."
            mensajeExito = null
            return
        }

        scope.launch {

            guardando = true
            mensajeError = null
            mensajeExito = null

            try {

                val solicitud =
                    ActualizarConfiguracionRequest(
                        nombre = nombreGuardar,
                        telefono = telefonoGuardar,
                        direccion = direccionGuardar,
                        horario = horarioGuardar,
                        descripcion = descripcionGuardar
                    )

                val respuesta =
                    RetrofitClient.api.actualizarConfiguracion(
                        token = token,
                        request = solicitud
                    )

                val cuerpo = respuesta.body()

                if (
                    respuesta.isSuccessful &&
                    cuerpo?.status == "success"
                ) {

                    mensajeExito =
                        "¡Configuración guardada correctamente!"

                } else {

                    mensajeError = when (respuesta.code()) {

                        400 -> "Revisa los datos ingresados."

                        401 -> "Tu sesión ha expirado. Inicia sesión nuevamente."

                        403 -> "No tienes permisos de administrador."

                        404 -> "No se encontró la configuración del restaurante."

                        else -> cuerpo?.message
                            ?: "Error del servidor: ${respuesta.code()}"
                    }
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {

                mensajeError =
                    "No se pudo guardar la configuración: ${e.message}"

            } finally {
                guardando = false
            }
        }
    }

    Scaffold(
        containerColor = FondoConfiguracion,
        topBar = {

            TopAppBar(
                title = {

                    Text(
                        text = "Configuración",
                        color = CafeConfiguracion,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {

                    IconButton(
                        onClick = onVolver,
                        enabled = !guardando
                    ) {

                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                actions = {

                    IconButton(
                        onClick = {
                            recargar++
                        },
                        enabled = !cargando && !guardando
                    ) {

                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Recargar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = FondoConfiguracion
                )
            )
        }
    ) { padding ->

        if (cargando) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator(
                    color = NaranjaConfiguracion
                )
            }

        } else if (!datosCargados) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Text(
                    text = mensajeError
                        ?: "No se pudo cargar la configuración.",
                    color = MaterialTheme.colorScheme.error
                )

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        recargar++
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NaranjaConfiguracion
                    )
                ) {

                    Text("Reintentar")
                }
            }

        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {

                Text(
                    text = "Datos del restaurante",
                    color = CafeConfiguracion,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Actualiza la información general de tu restaurante.",
                    color = GrisConfiguracion,
                    fontSize = 14.sp
                )

                Spacer(Modifier.height(24.dp))

                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                        mensajeExito = null
                    },
                    label = {
                        Text("Nombre del restaurante")
                    },
                    singleLine = true,
                    enabled = !guardando,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = telefono,
                    onValueChange = {
                        telefono = it
                        mensajeExito = null
                    },
                    label = {
                        Text("Teléfono")
                    },
                    placeholder = {
                        Text("Ejemplo: 2222-2222")
                    },
                    singleLine = true,
                    enabled = !guardando,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = direccion,
                    onValueChange = {
                        direccion = it
                        mensajeExito = null
                    },
                    label = {
                        Text("Dirección")
                    },
                    minLines = 2,
                    enabled = !guardando,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = horario,
                    onValueChange = {
                        horario = it
                        mensajeExito = null
                    },
                    label = {
                        Text("Horario de atención")
                    },
                    placeholder = {
                        Text("Lunes a domingo, 9:00 a. m. - 8:00 p. m.")
                    },
                    minLines = 2,
                    enabled = !guardando,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = {
                        descripcion = it
                        mensajeExito = null
                    },
                    label = {
                        Text("Descripción del restaurante")
                    },
                    minLines = 3,
                    enabled = !guardando,
                    modifier = Modifier.fillMaxWidth()
                )

                if (mensajeError != null) {

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = mensajeError.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 14.sp
                    )
                }

                if (mensajeExito != null) {

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = mensajeExito.orEmpty(),
                        color = Color(0xFF237A43),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.height(28.dp))

                Button(
                    onClick = {
                        guardarConfiguracion()
                    },
                    enabled = !guardando,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NaranjaConfiguracion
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
                            text = "Guardar configuración",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
