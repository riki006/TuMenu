package com.example.wsanrdoid.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wsanrdoid.ui.viewmodel.UserViewModel

private val CuentaNaranja = Color(0xFFFF6900)
private val CuentaCrema = Color(0xFFFDF8F3)
private val CuentaCafe = Color(0xFF382419)
private val CuentaGris = Color(0xFFA88D7E)
private val CuentaClaro = Color(0xFFFFEDDF)

@Composable
fun EditarPerfilScreen(
    viewModel: UserViewModel,
    onVolver: () -> Unit
) {
    val usuario = viewModel.usuario

    var nombre by remember {
        mutableStateOf(usuario?.nombre.orEmpty())
    }

    var correo by remember {
        mutableStateOf(usuario?.correo.orEmpty())
    }

    var passwordActual by remember {
        mutableStateOf("")
    }

    val cargando = viewModel.editarPerfilCargando

    BackHandler {
        if (!cargando) {
            viewModel.limpiarEdicionPerfil()
            onVolver()
        }
    }

    LaunchedEffect(
        viewModel.editarPerfilExitoso,
        cargando
    ) {
        if (
            viewModel.editarPerfilExitoso &&
            !cargando
        ) {
            passwordActual = ""
            viewModel.limpiarEdicionPerfil()
            onVolver()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CuentaCrema)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        EncabezadoCuenta(
            titulo = "Editar perfil",
            habilitado = !cargando,
            onVolver = {
                viewModel.limpiarEdicionPerfil()
                onVolver()
            }
        )

        IconoCuenta(
            icono = Icons.Default.Person
        )

        Text(
            text = "Información personal",
            color = CuentaCafe,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif
        )

        Text(
            text = "Actualiza tu nombre y correo electrónico.",
            color = CuentaGris,
            fontSize = 14.sp
        )

        CampoCuenta(
            valor = nombre,
            onChange = { nombre = it },
            titulo = "Nombre completo",
            icono = Icons.Default.Person,
            habilitado = !cargando
        )

        CampoCuenta(
            valor = correo,
            onChange = { correo = it },
            titulo = "Correo electrónico",
            icono = Icons.Default.Email,
            tipoTeclado = KeyboardType.Email,
            habilitado = !cargando
        )

        HorizontalDivider(
            color = Color(0xFFEADCD3)
        )

        Text(
            text = "Confirmar identidad",
            color = CuentaCafe,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        CampoCuenta(
            valor = passwordActual,
            onChange = { passwordActual = it },
            titulo = "Contraseña actual",
            icono = Icons.Default.Lock,
            esPassword = true,
            habilitado = !cargando
        )

        AvisoCuenta(
            mensaje = "Por seguridad, confirma tu contraseña actual para guardar los cambios."
        )

        viewModel.editarPerfilError?.let {
            AvisoCuenta(
                mensaje = it,
                esError = true
            )
        }

        BotonGuardarCuenta(
            titulo = "Guardar cambios",
            cargando = cargando,
            habilitado = !viewModel.cuentaOcupada,
            onClick = {
                viewModel.actualizarPerfil(
                    nombre = nombre,
                    correo = correo,
                    passwordActual = passwordActual
                )
            }
        )

        TextButton(
            onClick = {
                viewModel.limpiarEdicionPerfil()
                onVolver()
            },
            enabled = !cargando,
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        ) {
            Text(
                text = "Cancelar",
                color = CuentaNaranja
            )
        }
    }
}

// ==========================================
// COMPONENTES COMPARTIDOS DE LA CUENTA
// ==========================================

@Composable
internal fun EncabezadoCuenta(
    titulo: String,
    habilitado: Boolean,
    onVolver: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onVolver,
            enabled = habilitado
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Volver",
                tint = CuentaCafe
            )
        }

        Text(
            text = titulo,
            modifier = Modifier.weight(1f),
            color = CuentaCafe,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif
        )
    }
}

@Composable
internal fun IconoCuenta(
    icono: ImageVector
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(
                    CuentaClaro,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = CuentaNaranja,
                modifier = Modifier.size(46.dp)
            )
        }
    }
}

@Composable
internal fun CampoCuenta(
    valor: String,
    onChange: (String) -> Unit,
    titulo: String,
    icono: ImageVector,
    tipoTeclado: KeyboardType = KeyboardType.Text,
    esPassword: Boolean = false,
    habilitado: Boolean = true
) {

    var visible by remember {
        mutableStateOf(false)
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {

        Text(
            text = titulo,
            color = CuentaCafe,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp
        )

        OutlinedTextField(
            value = valor,
            onValueChange = onChange,
            enabled = habilitado,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),

            leadingIcon = {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = CuentaNaranja
                )
            },

            trailingIcon = {
                if (esPassword) {
                    IconButton(
                        onClick = {
                            visible = !visible
                        }
                    ) {
                        Icon(
                            imageVector = if (visible) {
                                Icons.Default.VisibilityOff
                            } else {
                                Icons.Default.Visibility
                            },
                            contentDescription = if (visible) {
                                "Ocultar contraseña"
                            } else {
                                "Mostrar contraseña"
                            },
                            tint = CuentaGris
                        )
                    }
                }
            },

            visualTransformation =
                if (esPassword && !visible) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                },

            keyboardOptions = KeyboardOptions(
                keyboardType = if (esPassword) {
                    KeyboardType.Password
                } else {
                    tipoTeclado
                }
            ),

            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CuentaNaranja,
                unfocusedBorderColor = Color(0xFFEADCD3),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.White,
                focusedTextColor = CuentaCafe,
                unfocusedTextColor = CuentaCafe,
                cursorColor = CuentaNaranja
            )
        )
    }
}

@Composable
internal fun AvisoCuenta(
    mensaje: String,
    esError: Boolean = false
) {
    val colorTexto = if (esError) {
        Color(0xFFD84335)
    } else {
        CuentaCafe
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (esError) {
            Color(0xFFFFE9E5)
        } else {
            CuentaClaro
        }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (esError) {
                    Icons.Default.ErrorOutline
                } else {
                    Icons.Default.Info
                },
                contentDescription = null,
                tint = if (esError) {
                    colorTexto
                } else {
                    CuentaNaranja
                }
            )

            Spacer(Modifier.width(10.dp))

            Text(
                text = mensaje,
                modifier = Modifier.weight(1f),
                color = colorTexto,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }
    }
}

@Composable
internal fun BotonGuardarCuenta(
    titulo: String,
    cargando: Boolean,
    habilitado: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = habilitado && !cargando,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CuentaNaranja,
            contentColor = Color.White
        )
    ) {
        if (cargando) {

            CircularProgressIndicator(
                modifier = Modifier.size(23.dp),
                color = CuentaNaranja,
                strokeWidth = 2.dp
            )

            Spacer(Modifier.width(10.dp))

            Text("Guardando...")

        } else {

            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null
            )

            Spacer(Modifier.width(8.dp))

            Text(
                text = titulo,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
