package com.example.wsanrdoid.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wsanrdoid.data.model.ConfiguracionRestaurante
import com.example.wsanrdoid.data.network.RetrofitClient
import kotlinx.coroutines.CancellationException

private val FondoAcerca = Color(0xFFFDF8F3)
private val NaranjaAcerca = Color(0xFFFF6900)
private val CafeAcerca = Color(0xFF382419)
private val GrisAcerca = Color(0xFF85766E)

@Composable
fun AcercaRestauranteScreen() {

    var configuracion by remember {
        mutableStateOf<ConfiguracionRestaurante?>(null)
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

    LaunchedEffect(recargar) {

        cargando = true
        mensajeError = null

        try {

            val respuesta =
                RetrofitClient.api.obtenerConfiguracion()

            val cuerpo = respuesta.body()

            if (
                respuesta.isSuccessful &&
                cuerpo?.status == "success" &&
                cuerpo.configuracion != null
            ) {

                configuracion = cuerpo.configuracion

            } else {

                configuracion = null

                mensajeError = when (respuesta.code()) {

                    404 ->
                        "No se encontró la información del restaurante."

                    else ->
                        cuerpo?.message
                            ?: "No se pudo consultar la información. Código: ${respuesta.code()}"
                }
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            configuracion = null

            mensajeError =
                "No se pudo conectar con el servidor: ${e.message}"

        } finally {

            cargando = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoAcerca)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Acerca del restaurante",
                modifier = Modifier.weight(1f),
                color = CafeAcerca,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            IconButton(
                onClick = {
                    recargar++
                },
                enabled = !cargando
            ) {

                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Actualizar información",
                    tint = NaranjaAcerca
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        when {

            cargando -> {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator(
                        color = NaranjaAcerca
                    )
                }
            }

            mensajeError != null -> {

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = mensajeError.orEmpty(),
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(Modifier.height(16.dp))

                        Button(
                            onClick = {
                                recargar++
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NaranjaAcerca
                            )
                        ) {

                            Text("Reintentar")
                        }
                    }
                }
            }

            configuracion != null -> {

                val datos = configuracion!!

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

                    Column(
                        modifier = Modifier.padding(22.dp)
                    ) {

                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .background(
                                    Color(0xFFFFEDDF),
                                    RoundedCornerShape(16.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {

                            Icon(
                                imageVector = Icons.Default.Store,
                                contentDescription = null,
                                tint = NaranjaAcerca,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        Text(
                            text = datos.nombre,
                            color = CafeAcerca,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )

                        if (!datos.descripcion.isNullOrBlank()) {

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = datos.descripcion,
                                color = GrisAcerca,
                                fontSize = 15.sp,
                                lineHeight = 23.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "Información y contacto",
                    color = CafeAcerca,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                InformacionRestaurante(
                    titulo = "Horario de atención",
                    contenido = datos.horario,
                    icono = {

                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = NaranjaAcerca
                        )
                    }
                )

                Spacer(Modifier.height(12.dp))

                InformacionRestaurante(
                    titulo = "Dirección",
                    contenido = datos.direccion,
                    icono = {

                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = NaranjaAcerca
                        )
                    }
                )

                Spacer(Modifier.height(12.dp))

                InformacionRestaurante(
                    titulo = "Teléfono",
                    contenido = datos.telefono,
                    icono = {

                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = null,
                            tint = NaranjaAcerca
                        )
                    }
                )

                Spacer(Modifier.height(20.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = GrisAcerca,
                        modifier = Modifier.size(17.dp)
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = "Información proporcionada por el restaurante.",
                        color = GrisAcerca,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}

// ==================================================
// TARJETA DE INFORMACIÓN
// ==================================================

@Composable
private fun InformacionRestaurante(
    titulo: String,
    contenido: String?,
    icono: @Composable () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.Top
        ) {

            icono()

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = titulo,
                    color = CafeAcerca,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = contenido?.takeIf {
                        it.isNotBlank()
                    } ?: "Información no disponible",
                    color = GrisAcerca,
                    fontSize = 14.sp,
                    lineHeight = 21.sp
                )
            }
        }
    }
}
