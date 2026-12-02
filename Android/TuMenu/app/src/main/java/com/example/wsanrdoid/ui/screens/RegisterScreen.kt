package com.example.wsanrdoid.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wsanrdoid.ui.viewmodel.UserViewModel

@Composable
fun RegisterScreen(
    viewModel: UserViewModel,
    onVolver: () -> Unit
) {

    val naranja = Color(0xFFFF6900)
    val fondo = Color(0xFFFDF8F3)
    val cafe = Color(0xFF382419)
    val secundario = Color(0xFFA88D7E)

    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmarPassword by remember { mutableStateOf("") }

    val regresar: () -> Unit = {
        if (!viewModel.registroCargando) {
            viewModel.limpiarRegistro()
            onVolver()
        }
    }

    BackHandler {
        regresar()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondo)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // ENCABEZADO

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {

            IconButton(
                onClick = regresar,
                enabled = !viewModel.registroCargando,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .background(
                        Color.White,
                        RoundedCornerShape(14.dp)
                    )
            ) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Regresar",
                    tint = cafe
                )
            }

            Text(
                text = "Crear cuenta",
                fontSize = 23.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = cafe,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // ICONO PRINCIPAL

        Box(
            modifier = Modifier
                .size(66.dp)
                .background(
                    Color(0xFFFFEDDF),
                    RoundedCornerShape(22.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PersonAdd,
                contentDescription = null,
                tint = naranja,
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Únete a Tu Menú",
            fontSize = 29.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            color = cafe
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Crea tu perfil en menos de un minuto.",
            fontSize = 14.sp,
            color = secundario,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        // NOMBRE COMPLETO

        CampoRegistro(
            titulo = "Nombre completo",
            valor = nombre,
            onValueChange = { nombre = it },
            placeholder = "Ej. María López",
            icono = Icons.Default.Person,
            habilitado = !viewModel.registroCargando
        )

        Spacer(modifier = Modifier.height(16.dp))

        // CORREO ELECTRONICO

        CampoRegistro(
            titulo = "Correo electrónico",
            valor = correo,
            onValueChange = { correo = it },
            placeholder = "tu@correo.com",
            icono = Icons.Default.Email,
            keyboardType = KeyboardType.Email,
            habilitado = !viewModel.registroCargando
        )

        Spacer(modifier = Modifier.height(16.dp))

        // CONTRASENA

        CampoRegistro(
            titulo = "Contraseña",
            valor = password,
            onValueChange = { password = it },
            placeholder = "Mínimo 6 caracteres",
            icono = Icons.Default.Lock,
            keyboardType = KeyboardType.Password,
            esPassword = true,
            habilitado = !viewModel.registroCargando
        )

        Spacer(modifier = Modifier.height(16.dp))

        // CONFIRMAR CONTRASENA

        CampoRegistro(
            titulo = "Confirmar contraseña",
            valor = confirmarPassword,
            onValueChange = { confirmarPassword = it },
            placeholder = "Repite tu contraseña",
            icono = Icons.Default.Lock,
            keyboardType = KeyboardType.Password,
            esPassword = true,
            habilitado = !viewModel.registroCargando
        )

        // MENSAJE DE ERROR

        viewModel.registroError?.let { error ->

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = error,
                color = Color(0xFFD84335),
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color(0xFFFFE9E5),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // BOTON REGISTRARSE

        Button(
            onClick = {
                viewModel.registrar(
                    nombre = nombre,
                    correo = correo,
                    password = password,
                    confirmarPassword = confirmarPassword
                )
            },
            enabled = !viewModel.registroCargando &&
                    !viewModel.registroExitoso,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = naranja,
                contentColor = Color.White
            )
        ) {

            if (viewModel.registroCargando) {

                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )

            } else {

                Text(
                    text = "Registrarse",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.width(8.dp))

                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = null
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // VOLVER AL INICIO DE SESION

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "¿Ya tienes una cuenta?",
                fontSize = 13.sp,
                color = secundario
            )

            TextButton(
                onClick = regresar,
                enabled = !viewModel.registroCargando
            ) {
                Text(
                    text = "Iniciar sesión",
                    color = naranja,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // CONFIRMACION DE REGISTRO

    if (viewModel.registroExitoso) {

        AlertDialog(
            onDismissRequest = {},
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF2E9B72),
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    text = "¡Cuenta creada!",
                    fontWeight = FontWeight.Bold,
                    color = cafe
                )
            },
            text = {
                Text(
                    text = "Tu cuenta ha sido registrada correctamente. Ya puedes iniciar sesión."
                )
            },
            confirmButton = {

                Button(
                    onClick = regresar,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = naranja,
                        contentColor = Color.White
                    )
                ) {
                    Text("Iniciar sesión")
                }
            },
            containerColor = Color.White
        )
    }
}


// COMPONENTE PARA LOS CAMPOS DEL FORMULARIO

@Composable
private fun CampoRegistro(
    titulo: String,
    valor: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icono: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    esPassword: Boolean = false,
    habilitado: Boolean = true
) {

    val naranja = Color(0xFFFF6900)
    val cafe = Color(0xFF382419)
    val secundario = Color(0xFFA88D7E)

    var mostrarPassword by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = titulo,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = cafe
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = valor,
            onValueChange = onValueChange,
            enabled = habilitado,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),

            placeholder = {
                Text(
                    text = placeholder,
                    fontSize = 14.sp,
                    color = secundario
                )
            },

            leadingIcon = {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = secundario
                )
            },

            trailingIcon = {

                if (esPassword) {

                    IconButton(
                        onClick = {
                            mostrarPassword = !mostrarPassword
                        },
                        enabled = habilitado
                    ) {

                        Icon(
                            imageVector =
                                if (mostrarPassword)
                                    Icons.Default.VisibilityOff
                                else
                                    Icons.Default.Visibility,

                            contentDescription =
                                if (mostrarPassword)
                                    "Ocultar contraseña"
                                else
                                    "Mostrar contraseña",

                            tint = secundario
                        )
                    }
                }
            },

            visualTransformation =
                if (esPassword && !mostrarPassword)
                    PasswordVisualTransformation()
                else
                    VisualTransformation.None,

            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType
            ),

            shape = RoundedCornerShape(16.dp),

            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = naranja,
                unfocusedBorderColor = Color(0xFFEADCD3),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedTextColor = cafe,
                unfocusedTextColor = cafe,
                cursorColor = naranja
            )
        )
    }
}
