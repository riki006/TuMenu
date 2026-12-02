
package com.example.wsanrdoid.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wsanrdoid.ui.theme.*
import com.example.wsanrdoid.ui.viewmodel.UserViewModel

@Composable
fun LoginScreen(
    viewModel: UserViewModel,
    onCrearCuenta: () -> Unit
) {

    var correo by remember { mutableStateOf("") }

    var password by remember { mutableStateOf("") }

    var mostrarPassword by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoCrema)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(18.dp))

        // LOGO DE TU MENU

        Surface(
            modifier = Modifier.size(78.dp),
            shape = RoundedCornerShape(25.dp),
            color = NaranjaPrincipal,
            shadowElevation = 6.dp
        ) {

            Box(
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = Icons.Default.Restaurant,
                    contentDescription = "Logo Tu Menú",
                    tint = Blanco,
                    modifier = Modifier.size(44.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Tu Menú",
            style = MaterialTheme.typography.displayLarge,
            color = CafeOscuro
        )

        Text(
            text = "TU RESTAURANTE, MÁS CERCA",
            color = TextoSecundario,
            fontSize = 10.sp,
            letterSpacing = 1.5.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(34.dp))

        // BIENVENIDA

        Text(
            text = "¡Qué gusto verte!",
            style = MaterialTheme.typography.headlineLarge,
            color = CafeOscuro,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Inicia sesión para descubrir algo delicioso.",
            color = TextoSecundario,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        // CORREO ELECTRONICO

        Text(
            text = "Correo electrónico",
            modifier = Modifier.fillMaxWidth(),
            color = CafeOscuro,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = correo,
            onValueChange = {
                correo = it
                viewModel.limpiarError()
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = "tu@correo.com",
                    color = TextoPlaceholder
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null,
                    tint = TextoSecundario
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            singleLine = true,
            enabled = !viewModel.cargando,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NaranjaPrincipal,
                unfocusedBorderColor = ColorBorde,
                focusedContainerColor = Blanco,
                unfocusedContainerColor = Blanco
            )
        )

        Spacer(modifier = Modifier.height(18.dp))

        // CONTRASENA

        Text(
            text = "Contraseña",
            modifier = Modifier.fillMaxWidth(),
            color = CafeOscuro,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                viewModel.limpiarError()
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = "••••••••",
                    color = TextoPlaceholder
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = TextoSecundario
                )
            },
            trailingIcon = {
                IconButton(
                    onClick = {
                        mostrarPassword = !mostrarPassword
                    }
                ) {
                    Icon(
                        imageVector = if (mostrarPassword)
                            Icons.Default.VisibilityOff
                        else
                            Icons.Default.Visibility,
                        contentDescription = if (mostrarPassword)
                            "Ocultar contraseña"
                        else
                            "Mostrar contraseña",
                        tint = TextoSecundario
                    )
                }
            },
            visualTransformation = if (mostrarPassword)
                VisualTransformation.None
            else
                PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            singleLine = true,
            enabled = !viewModel.cargando,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NaranjaPrincipal,
                unfocusedBorderColor = ColorBorde,
                focusedContainerColor = Blanco,
                unfocusedContainerColor = Blanco
            )
        )

        // MENSAJE DE ERROR

        viewModel.mensajeError?.let { mensaje ->

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = RojoSuave
            ) {

                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = null,
                        tint = RojoError
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = mensaje,
                        color = RojoError,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // BOTON INICIAR SESION

        Button(
            onClick = {
                viewModel.login(correo, password)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = !viewModel.cargando,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NaranjaPrincipal,
                contentColor = Blanco
            )
        ) {

            if (viewModel.cargando) {

                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Blanco,
                    strokeWidth = 2.dp
                )

            } else {

                Text(
                    text = "Iniciar sesión",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.width(12.dp))

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // SEPARADOR

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = ColorBorde
            )

            Text(
                text = "O continúa sin cuenta",
                modifier = Modifier.padding(horizontal = 12.dp),
                color = TextoSecundario,
                fontSize = 11.sp
            )

            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = ColorBorde
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // ACCESO COMO INVITADO

        OutlinedButton(
            onClick = {
                viewModel.entrarComoInvitado()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = !viewModel.cargando,
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                NaranjaPrincipal
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = NaranjaSuave,
                contentColor = NaranjaPrincipal
            )
        ) {

            Icon(
                imageVector = Icons.Default.PersonOutline,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Continuar como invitado",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // CREAR CUENTA

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "¿Aún no tienes cuenta?",
                color = TextoSecundario,
                fontSize = 12.sp
            )

            TextButton(
                onClick = onCrearCuenta,
                enabled = !viewModel.cargando
            ) {
                Text(
                    text = "Crear cuenta",
                    color = NaranjaPrincipal,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
