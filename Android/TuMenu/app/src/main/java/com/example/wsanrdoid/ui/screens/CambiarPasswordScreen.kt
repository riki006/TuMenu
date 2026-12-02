package com.example.wsanrdoid.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wsanrdoid.ui.viewmodel.UserViewModel

private val PasswordNaranja = Color(0xFFFF6900)
private val PasswordCrema = Color(0xFFFDF8F3)
private val PasswordCafe = Color(0xFF382419)
private val PasswordGris = Color(0xFFA88D7E)
private val PasswordVerde = Color(0xFF2E9B72)

@Composable
fun CambiarPasswordScreen(
    viewModel: UserViewModel,
    onVolver: () -> Unit,
    onCerrarSesion: () -> Unit
) {

    var passwordActual by remember {
        mutableStateOf("")
    }

    var passwordNueva by remember {
        mutableStateOf("")
    }

    var confirmarPassword by remember {
        mutableStateOf("")
    }

    var confirmarCambio by remember {
        mutableStateOf(false)
    }

    val cargando = viewModel.passwordCargando

    val cambioExitoso =
        viewModel.requiereNuevoInicioSesion

    val bloqueado = cargando || cambioExitoso

    BackHandler {
        if (!bloqueado) {
            viewModel.limpiarCambioPassword()
            onVolver()
        }
    }

    LaunchedEffect(cambioExitoso) {
        if (cambioExitoso) {
            passwordActual = ""
            passwordNueva = ""
            confirmarPassword = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PasswordCrema)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        EncabezadoCuenta(
            titulo = "Cambiar contraseña",
            habilitado = !bloqueado,
            onVolver = {
                viewModel.limpiarCambioPassword()
                onVolver()
            }
        )

        IconoCuenta(
            icono = Icons.Default.Lock
        )

        Text(
            text = "Seguridad de tu cuenta",
            color = PasswordCafe,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif
        )

        Text(
            text = "Mantén protegida tu cuenta de Tu Menú.",
            color = PasswordGris,
            fontSize = 14.sp
        )

        CampoCuenta(
            valor = passwordActual,
            onChange = {
                passwordActual = it
            },
            titulo = "Contraseña actual",
            icono = Icons.Default.Lock,
            esPassword = true,
            habilitado = !bloqueado
        )

        HorizontalDivider(
            color = Color(0xFFEADCD3)
        )

        CampoCuenta(
            valor = passwordNueva,
            onChange = {
                passwordNueva = it
            },
            titulo = "Nueva contraseña",
            icono = Icons.Default.Lock,
            esPassword = true,
            habilitado = !bloqueado
        )

        CampoCuenta(
            valor = confirmarPassword,
            onChange = {
                confirmarPassword = it
            },
            titulo = "Confirmar nueva contraseña",
            icono = Icons.Default.Lock,
            esPassword = true,
            habilitado = !bloqueado
        )

        Text(
            text = "Requisitos de la contraseña",
            color = PasswordCafe,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )

        RequisitoPassword(
            texto = "Al menos 8 caracteres",
            cumplido = passwordNueva.codePointCount(
                0,
                passwordNueva.length
            ) >= 8
        )

        RequisitoPassword(
            texto = "Diferente de la contraseña actual",
            cumplido = passwordNueva.isNotEmpty() &&
                    passwordNueva != passwordActual
        )

        RequisitoPassword(
            texto = "Las nuevas contraseñas coinciden",
            cumplido = passwordNueva.isNotEmpty() &&
                    passwordNueva == confirmarPassword
        )

        AvisoCuenta(
            mensaje = "Después de cambiar tu contraseña, deberás iniciar sesión nuevamente."
        )

        viewModel.passwordError?.let {
            AvisoCuenta(
                mensaje = it,
                esError = true
            )
        }

        BotonGuardarCuenta(
            titulo = "Actualizar contraseña",
            cargando = cargando,
            habilitado = !viewModel.cuentaOcupada &&
                    !cambioExitoso,
            onClick = {
                confirmarCambio = true
            }
        )

        TextButton(
            onClick = {
                viewModel.limpiarCambioPassword()
                onVolver()
            },
            enabled = !bloqueado,
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        ) {
            Text(
                text = "Cancelar",
                color = PasswordNaranja
            )
        }
    }

    // ==========================================
    // CONFIRMAR CAMBIO DE CONTRASENA
    // ==========================================

    if (confirmarCambio) {

        AlertDialog(
            onDismissRequest = {
                confirmarCambio = false
            },
            containerColor = PasswordCrema,

            icon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = PasswordNaranja
                )
            },

            title = {
                Text(
                    text = "Cambiar contraseña",
                    color = PasswordCafe,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {
                Text(
                    text = "¿Deseas actualizar tu contraseña? Tendrás que iniciar sesión nuevamente.",
                    color = PasswordCafe
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {

                        confirmarCambio = false

                        viewModel.cambiarPassword(
                            passwordActual = passwordActual,
                            passwordNueva = passwordNueva,
                            confirmarPassword = confirmarPassword
                        )
                    }
                ) {
                    Text(
                        text = "Confirmar",
                        color = PasswordNaranja
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        confirmarCambio = false
                    }
                ) {
                    Text(
                        text = "Cancelar",
                        color = PasswordGris
                    )
                }
            }
        )
    }

    // ==========================================
    // CAMBIO EXITOSO
    // ==========================================

    if (cambioExitoso && !cargando) {

        AlertDialog(
            onDismissRequest = {},
            containerColor = PasswordCrema,

            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = PasswordVerde,
                    modifier = Modifier.size(48.dp)
                )
            },

            title = {
                Text(
                    text = "Contraseña actualizada",
                    color = PasswordCafe,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {
                Text(
                    text = viewModel.passwordMensaje
                        ?: "Tu contraseña fue actualizada correctamente. Inicia sesión nuevamente.",
                    color = PasswordCafe
                )
            },

            confirmButton = {
                Button(
                    onClick = {
                        viewModel.finalizarCambioPassword()
                        onCerrarSesion()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PasswordNaranja,
                        contentColor = Color.White
                    )
                ) {
                    Text("Iniciar sesión")
                }
            }
        )
    }
}

@Composable
private fun RequisitoPassword(
    texto: String,
    cumplido: Boolean
) {

    val color = if (cumplido) {
        PasswordVerde
    } else {
        PasswordGris
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = if (cumplido) {
                Icons.Default.CheckCircle
            } else {
                Icons.Default.RadioButtonUnchecked
            },
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(20.dp)
        )

        Spacer(Modifier.width(10.dp))

        Text(
            text = texto,
            color = color,
            fontSize = 13.sp
        )
    }
}
