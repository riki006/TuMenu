
package com.example.wsanrdoid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wsanrdoid.ui.screens.*
import com.example.wsanrdoid.ui.theme.TuMenuTheme
import com.example.wsanrdoid.ui.viewmodel.UserViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            TuMenuTheme {

                val userViewModel: UserViewModel = viewModel()

                TuMenuApp(userViewModel)
            }
        }
    }
}

@Composable
fun TuMenuApp(viewModel: UserViewModel) {

    var mostrarRegistro by rememberSaveable {
        mutableStateOf(false)
    }

    when {

        // SESION INICIADA

        viewModel.sesionIniciada -> {

            if (viewModel.esAdmin) {

                AdminScreen(
                    viewModel = viewModel
                )

            } else {

                HomeScreen(
                    viewModel = viewModel
                )
            }
        }


        // PANTALLA DE REGISTRO

        mostrarRegistro -> {

            RegisterScreen(
                viewModel = viewModel,
                onVolver = {

                    viewModel.limpiarRegistro()
                    mostrarRegistro = false
                }
            )
        }


        // INICIO DE SESION

        else -> {

            LoginScreen(
                viewModel = viewModel,
                onCrearCuenta = {

                    viewModel.limpiarError()
                    viewModel.limpiarRegistro()

                    mostrarRegistro = true
                }
            )
        }
    }
}
