package com.example.wsanrdoid.ui.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wsanrdoid.data.model.*
import com.example.wsanrdoid.data.network.RetrofitClient
import com.example.wsanrdoid.ui.screens.prepararImagenPlatillo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.json.JSONObject

class UserViewModel : ViewModel() {

    // ==========================================
    // ESTADOS DEL INICIO DE SESION
    // ==========================================

    var usuario by mutableStateOf<User?>(null)
        private set

    var token by mutableStateOf<String?>(null)
        private set

    var cargando by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    var esInvitado by mutableStateOf(false)
        private set

    // ==========================================
    // ESTADOS DEL REGISTRO
    // ==========================================

    var registroCargando by mutableStateOf(false)
        private set

    var registroError by mutableStateOf<String?>(null)
        private set

    var registroExitoso by mutableStateOf(false)
        private set

    // ==========================================
    // ESTADOS DEL PERFIL
    // ==========================================

    var perfilCargando by mutableStateOf(false)
        private set

    var fotoCargando by mutableStateOf(false)
        private set

    var perfilError by mutableStateOf<String?>(null)
        private set

    var perfilMensaje by mutableStateOf<String?>(null)
        private set

    private var trabajoPerfil: Job? = null

    private var trabajoFoto: Job? = null

    val fotoPerfil: String?
        get() = usuario?.foto_perfil

    val fechaRegistro: String?
        get() = usuario?.fecha_registro

    // ==========================================
    // ESTADOS DE EDICION DEL PERFIL
    // ==========================================

    var editarPerfilCargando by mutableStateOf(false)
        private set

    var editarPerfilError by mutableStateOf<String?>(null)
        private set

    var editarPerfilMensaje by mutableStateOf<String?>(null)
        private set

    var editarPerfilExitoso by mutableStateOf(false)
        private set

    private var trabajoEditarPerfil: Job? = null

    // ==========================================
    // ESTADOS DEL CAMBIO DE CONTRASENA
    // ==========================================

    var passwordCargando by mutableStateOf(false)
        private set

    var passwordError by mutableStateOf<String?>(null)
        private set

    var passwordMensaje by mutableStateOf<String?>(null)
        private set

    var passwordExitoso by mutableStateOf(false)
        private set

    var requiereNuevoInicioSesion by mutableStateOf(false)
        private set

    private var trabajoPassword: Job? = null

    // ==========================================
    // VERIFICAR OPERACIONES DE CUENTA
    // ==========================================

    val cuentaOcupada: Boolean
        get() = perfilCargando ||
                fotoCargando ||
                editarPerfilCargando ||
                passwordCargando

    // ==========================================
    // VERIFICAR SESION
    // ==========================================

    val sesionIniciada: Boolean
        get() = usuario != null || esInvitado

    // ==========================================
    // VERIFICAR ADMINISTRADOR
    // ==========================================

    val esAdmin: Boolean
        get() = usuario?.rol == "admin"

    // ==========================================
    // INICIAR SESION
    // ==========================================

    fun login(
        correo: String,
        password: String
    ) {

        if (cargando || sesionIniciada) return

        mensajeError = null

        if (
            correo.isBlank() ||
            password.isBlank()
        ) {

            mensajeError = "Complete todos los campos"
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(
                correo.trim()
            ).matches()
        ) {

            mensajeError = "Ingrese un correo válido"
            return
        }

        cargando = true

        viewModelScope.launch {

            try {

                val request = LoginRequest(
                    correo = correo.trim(),
                    password = password
                )

                val response =
                    RetrofitClient.api.login(request)

                val resultado = response.body()

                if (
                    response.isSuccessful &&
                    resultado?.status == "success" &&
                    resultado.user != null &&
                    !resultado.token.isNullOrBlank()
                ) {

                    limpiarEstadosPerfil()

                    usuario = resultado.user
                    token = resultado.token
                    esInvitado = false
                    mensajeError = null

                } else {

                    mensajeError = resultado?.message
                        ?: obtenerMensajeApi(
                            response.errorBody()?.string(),
                            "No se pudo iniciar sesión"
                        )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                mensajeError =
                    "No se pudo conectar con el servidor"

            } finally {

                cargando = false
            }
        }
    }

    // ==========================================
    // REGISTRAR NUEVO CLIENTE
    // ==========================================

    fun registrar(
        nombre: String,
        correo: String,
        password: String,
        confirmarPassword: String
    ) {

        if (registroCargando) return

        registroError = null
        registroExitoso = false

        // VALIDAR CAMPOS VACIOS

        if (
            nombre.isBlank() ||
            correo.isBlank() ||
            password.isBlank() ||
            confirmarPassword.isBlank()
        ) {

            registroError =
                "Complete todos los campos"

            return
        }

        // VALIDAR NOMBRE

        if (
            nombre.trim().codePointCount(
                0,
                nombre.trim().length
            ) > 100
        ) {

            registroError =
                "El nombre no puede superar los 100 caracteres"

            return
        }

        // VALIDAR CORREO

        if (
            correo.trim().length > 150 ||
            !Patterns.EMAIL_ADDRESS.matcher(
                correo.trim()
            ).matches()
        ) {

            registroError =
                "Ingrese un correo válido"

            return
        }

        // VALIDAR CONTRASENA

        if (password.length < 6) {

            registroError =
                "La contraseña debe tener mínimo 6 caracteres"

            return
        }

        if (
            password.toByteArray(Charsets.UTF_8).size > 72 ||
            password.contains('\u0000')
        ) {

            registroError =
                "La contraseña es demasiado larga o contiene caracteres no válidos"

            return
        }

        // CONFIRMAR CONTRASENA

        if (password != confirmarPassword) {

            registroError =
                "Las contraseñas no coinciden"

            return
        }

        // ENVIAR DATOS AL SERVIDOR

        registroCargando = true

        viewModelScope.launch {

            try {

                val request = RegisterRequest(
                    nombre = nombre.trim(),
                    correo = correo.trim(),
                    password = password
                )

                val response =
                    RetrofitClient.api.registrarUsuario(
                        request
                    )

                val resultado = response.body()

                if (
                    response.isSuccessful &&
                    resultado?.status == "success"
                ) {

                    registroExitoso = true
                    registroError = null

                } else {

                    registroError = resultado?.message
                        ?: obtenerMensajeApi(
                            response.errorBody()?.string(),
                            "No se pudo registrar el usuario"
                        )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                registroError =
                    "No se pudo conectar con el servidor"

            } finally {

                registroCargando = false
            }
        }
    }

    // ==========================================
    // CONSULTAR PERFIL DEL USUARIO
    // ==========================================

    fun cargarPerfil() {

        if (
            esInvitado ||
            usuario == null ||
            cuentaOcupada ||
            requiereNuevoInicioSesion
        ) return

        val tokenActual = token ?: return

        perfilCargando = true
        perfilError = null

        trabajoPerfil = viewModelScope.launch {

            try {

                val response =
                    RetrofitClient.api.obtenerPerfil(
                        "Bearer $tokenActual"
                    )

                val resultado = response.body()

                if (token != tokenActual) return@launch

                if (
                    response.isSuccessful &&
                    resultado?.status == "success" &&
                    resultado.user != null
                ) {

                    usuario = resultado.user

                } else {

                    perfilError = resultado?.message
                        ?: obtenerMensajeApi(
                            response.errorBody()?.string(),
                            "No se pudo consultar el perfil"
                        )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                if (token == tokenActual) {

                    perfilError =
                        "No se pudo conectar con el servidor"
                }

            } finally {

                if (token == tokenActual) {

                    perfilCargando = false
                }
            }
        }
    }

    // ==========================================
    // SUBIR O CAMBIAR FOTO DE PERFIL
    // CLIENTES Y ADMINISTRADORES
    // ==========================================

    fun subirFotoPerfil(
        context: Context,
        uri: Uri
    ) {

        if (
            esInvitado ||
            usuario == null ||
            cuentaOcupada ||
            requiereNuevoInicioSesion
        ) return

        val tokenActual = token ?: return

        val contexto = context.applicationContext

        fotoCargando = true
        perfilError = null
        perfilMensaje = null

        trabajoFoto = viewModelScope.launch {

            try {

                val imagen = prepararImagenPlatillo(
                    context = contexto,
                    uri = uri
                )

                val response =
                    RetrofitClient.api.subirFotoPerfil(
                        token = "Bearer $tokenActual",
                        imagen = imagen
                    )

                val resultado = response.body()

                if (token != tokenActual) return@launch

                if (
                    response.isSuccessful &&
                    resultado?.status == "success" &&
                    !resultado.foto_perfil.isNullOrBlank()
                ) {

                    usuario = usuario?.copy(
                        foto_perfil = resultado.foto_perfil
                    )

                    perfilMensaje =
                        "Foto de perfil actualizada correctamente"

                    perfilError = null

                } else {

                    perfilError = resultado?.message
                        ?: obtenerMensajeApi(
                            response.errorBody()?.string(),
                            "No se pudo actualizar la fotografía"
                        )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IllegalArgumentException) {

                if (token == tokenActual) {

                    perfilError = e.message
                        ?: "La imagen seleccionada no es válida"
                }

            } catch (e: Exception) {

                if (token == tokenActual) {

                    perfilError =
                        "No se pudo subir la fotografía"
                }

            } finally {

                if (token == tokenActual) {

                    fotoCargando = false
                }
            }
        }
    }

    // ==========================================
    // ELIMINAR FOTO DE PERFIL
    // CLIENTES Y ADMINISTRADORES
    // ==========================================

    fun eliminarFotoPerfil() {

        if (
            esInvitado ||
            usuario == null ||
            cuentaOcupada ||
            requiereNuevoInicioSesion
        ) return

        val tokenActual = token ?: return

        fotoCargando = true
        perfilError = null
        perfilMensaje = null

        trabajoFoto = viewModelScope.launch {

            try {

                val response =
                    RetrofitClient.api.eliminarFotoPerfil(
                        "Bearer $tokenActual"
                    )

                val resultado = response.body()

                if (token != tokenActual) return@launch

                if (
                    response.isSuccessful &&
                    resultado?.status == "success"
                ) {

                    usuario = usuario?.copy(
                        foto_perfil = null
                    )

                    perfilMensaje =
                        "Foto de perfil eliminada correctamente"

                    perfilError = null

                } else {

                    perfilError = resultado?.message
                        ?: obtenerMensajeApi(
                            response.errorBody()?.string(),
                            "No se pudo eliminar la fotografía"
                        )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                if (token == tokenActual) {

                    perfilError =
                        "No se pudo eliminar la fotografía"
                }

            } finally {

                if (token == tokenActual) {

                    fotoCargando = false
                }
            }
        }
    }

    // ==========================================
    // ACTUALIZAR INFORMACION PERSONAL
    // CLIENTES Y ADMINISTRADORES
    // ==========================================

    fun actualizarPerfil(
        nombre: String,
        correo: String,
        passwordActual: String
    ) {

        if (
            esInvitado ||
            usuario == null ||
            cuentaOcupada ||
            requiereNuevoInicioSesion
        ) return

        editarPerfilError = null
        editarPerfilMensaje = null
        editarPerfilExitoso = false

        val tokenActual = token ?: run {

            editarPerfilError =
                "No se encontró una sesión válida"

            return
        }

        val nombreLimpio = nombre.trim()

        val correoLimpio = correo.trim()

        // VALIDAR CAMPOS VACIOS

        if (
            nombreLimpio.isBlank() ||
            correoLimpio.isBlank() ||
            passwordActual.isEmpty()
        ) {

            editarPerfilError =
                "Complete todos los campos"

            return
        }

        // VALIDAR NOMBRE

        val longitudNombre =
            nombreLimpio.codePointCount(
                0,
                nombreLimpio.length
            )

        if (longitudNombre !in 2..100) {

            editarPerfilError =
                "El nombre debe tener entre 2 y 100 caracteres"

            return
        }

        // VALIDAR CORREO ELECTRONICO

        if (
            correoLimpio.length > 150 ||
            !Patterns.EMAIL_ADDRESS.matcher(
                correoLimpio
            ).matches()
        ) {

            editarPerfilError =
                "Ingrese un correo electrónico válido"

            return
        }

        // VALIDAR CONTRASENA ACTUAL

        if (
            passwordActual.toByteArray(Charsets.UTF_8).size > 72 ||
            passwordActual.contains('\u0000')
        ) {

            editarPerfilError =
                "La contraseña actual no es válida"

            return
        }

        // VERIFICAR SI EXISTEN CAMBIOS

        if (
            nombreLimpio == usuario?.nombre &&
            correoLimpio == usuario?.correo
        ) {

            editarPerfilError =
                "No has realizado ningún cambio"

            return
        }

        // ENVIAR INFORMACION AL SERVIDOR

        editarPerfilCargando = true

        trabajoEditarPerfil = viewModelScope.launch {

            try {

                val request = ActualizarPerfilRequest(

                    nombre = nombreLimpio,

                    correo = correoLimpio,

                    password_actual = passwordActual
                )

                val response =
                    RetrofitClient.api.actualizarPerfil(

                        token = "Bearer $tokenActual",

                        request = request
                    )

                val resultado = response.body()

                if (token != tokenActual) return@launch

                if (
                    response.isSuccessful &&
                    resultado?.status == "success" &&
                    resultado.user != null
                ) {

                    // ACTUALIZAR USUARIO LOCAL

                    usuario = resultado.user

                    editarPerfilMensaje =
                        resultado.message
                            ?: "Información personal actualizada correctamente"

                    editarPerfilError = null

                    editarPerfilExitoso = true

                    // MOSTRAR MENSAJE EN EL PERFIL

                    perfilMensaje =
                        editarPerfilMensaje

                    perfilError = null

                } else {

                    editarPerfilError =
                        resultado?.message
                            ?: obtenerMensajeApi(
                                response.errorBody()?.string(),
                                "No se pudo actualizar la información personal"
                            )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                if (token == tokenActual) {

                    editarPerfilError =
                        "No se pudo conectar con el servidor"
                }

            } finally {

                if (token == tokenActual) {

                    editarPerfilCargando = false
                }
            }
        }
    }

    // ==========================================
    // CAMBIAR CONTRASENA
    // CLIENTES Y ADMINISTRADORES
    // ==========================================

    fun cambiarPassword(
        passwordActual: String,
        passwordNueva: String,
        confirmarPassword: String
    ) {

        if (
            esInvitado ||
            usuario == null ||
            cuentaOcupada ||
            requiereNuevoInicioSesion
        ) return

        passwordError = null
        passwordMensaje = null
        passwordExitoso = false

        val tokenActual = token ?: run {

            passwordError =
                "No se encontró una sesión válida"

            return
        }

        // VALIDAR CAMPOS VACIOS

        if (
            passwordActual.isEmpty() ||
            passwordNueva.isEmpty() ||
            confirmarPassword.isEmpty()
        ) {

            passwordError =
                "Complete todos los campos"

            return
        }

        // VALIDAR CONTRASENA ACTUAL

        if (
            passwordActual.toByteArray(Charsets.UTF_8).size > 72 ||
            passwordActual.contains('\u0000')
        ) {

            passwordError =
                "La contraseña actual no es válida"

            return
        }

        // VALIDAR LONGITUD DE NUEVA CONTRASENA

        val longitudPassword =
            passwordNueva.codePointCount(
                0,
                passwordNueva.length
            )

        if (longitudPassword < 8) {

            passwordError =
                "La nueva contraseña debe tener al menos 8 caracteres"

            return
        }

        // VALIDAR TAMANO MAXIMO

        if (
            passwordNueva.toByteArray(Charsets.UTF_8).size > 72 ||
            passwordNueva.contains('\u0000')
        ) {

            passwordError =
                "La nueva contraseña es demasiado larga o contiene caracteres no válidos"

            return
        }

        // EVITAR CONTRASENAS CON SOLO ESPACIOS

        if (passwordNueva.isBlank()) {

            passwordError =
                "La contraseña no puede contener solamente espacios"

            return
        }

        // VERIFICAR QUE LAS CONTRASENAS COINCIDAN

        if (passwordNueva != confirmarPassword) {

            passwordError =
                "Las nuevas contraseñas no coinciden"

            return
        }

        // EVITAR USAR LA MISMA CONTRASENA

        if (passwordActual == passwordNueva) {

            passwordError =
                "La nueva contraseña debe ser diferente a la actual"

            return
        }

        // ENVIAR SOLICITUD AL SERVIDOR

        passwordCargando = true

        trabajoPassword = viewModelScope.launch {

            try {

                val request = CambiarPasswordRequest(

                    password_actual = passwordActual,

                    password_nueva = passwordNueva,

                    confirmar_password = confirmarPassword
                )

                val response =
                    RetrofitClient.api.cambiarPassword(

                        token = "Bearer $tokenActual",

                        request = request
                    )

                val resultado = response.body()

                if (token != tokenActual) return@launch

                if (
                    response.isSuccessful &&
                    resultado?.status == "success"
                ) {

                    passwordMensaje =
                        resultado.message
                            ?: "Contraseña actualizada correctamente. Inicia sesión nuevamente."

                    passwordError = null

                    passwordExitoso = true

                    // EL SERVIDOR INVALIDO LAS SESIONES
                    // LA INTERFAZ MOSTRARA LA CONFIRMACION
                    // Y REGRESARA AL INICIO DE SESION

                    requiereNuevoInicioSesion = true

                } else {

                    passwordError =
                        resultado?.message
                            ?: obtenerMensajeApi(
                                response.errorBody()?.string(),
                                "No se pudo cambiar la contraseña"
                            )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                if (token == tokenActual) {

                    passwordError =
                        "No se pudo confirmar el cambio de contraseña. Comprueba tu conexión."
                }

            } finally {

                if (token == tokenActual) {

                    passwordCargando = false
                }
            }
        }
    }

    // ==========================================
    // FINALIZAR CAMBIO DE CONTRASENA
    // ==========================================

    fun finalizarCambioPassword() {

        if (
            requiereNuevoInicioSesion &&
            !passwordCargando
        ) {

            cerrarSesion()
        }
    }

    // ==========================================
    // LIMPIAR ESTADOS DE EDICION DEL PERFIL
    // ==========================================

    fun limpiarEdicionPerfil() {

        if (editarPerfilCargando) return

        editarPerfilError = null
        editarPerfilMensaje = null
        editarPerfilExitoso = false
    }

    // ==========================================
    // LIMPIAR ESTADOS DEL CAMBIO DE CONTRASENA
    // ==========================================

    fun limpiarCambioPassword() {

        if (
            passwordCargando ||
            requiereNuevoInicioSesion
        ) return

        passwordError = null
        passwordMensaje = null
        passwordExitoso = false
    }

    // ==========================================
    // OBTENER MENSAJE DE ERROR DE LA API
    // ==========================================

    private fun obtenerMensajeApi(
        contenido: String?,
        mensajePredeterminado: String
    ): String {

        if (contenido.isNullOrBlank()) {

            return mensajePredeterminado
        }

        return try {

            JSONObject(contenido).optString(
                "message",
                mensajePredeterminado
            ).ifBlank {

                mensajePredeterminado
            }

        } catch (e: Exception) {

            mensajePredeterminado
        }
    }

    // ==========================================
    // LIMPIAR MENSAJES DEL PERFIL
    // ==========================================

    fun limpiarMensajesPerfil() {

        perfilError = null
        perfilMensaje = null
    }

    // ==========================================
    // LIMPIAR TODOS LOS ESTADOS DEL PERFIL
    // ==========================================

    private fun limpiarEstadosPerfil() {

        // CANCELAR OPERACIONES PENDIENTES

        trabajoPerfil?.cancel()

        trabajoFoto?.cancel()

        trabajoEditarPerfil?.cancel()

        trabajoPassword?.cancel()

        trabajoPerfil = null

        trabajoFoto = null

        trabajoEditarPerfil = null

        trabajoPassword = null

        // ESTADOS DEL PERFIL

        perfilCargando = false

        fotoCargando = false

        perfilError = null

        perfilMensaje = null

        // ESTADOS DE EDICION

        editarPerfilCargando = false

        editarPerfilError = null

        editarPerfilMensaje = null

        editarPerfilExitoso = false

        // ESTADOS DE CONTRASENA

        passwordCargando = false

        passwordError = null

        passwordMensaje = null

        passwordExitoso = false

        requiereNuevoInicioSesion = false
    }

    // ==========================================
    // ACCESO COMO INVITADO
    // ==========================================

    fun entrarComoInvitado() {

        if (cargando) return

        limpiarEstadosPerfil()

        usuario = null

        token = null

        mensajeError = null

        esInvitado = true
    }

    // ==========================================
    // CERRAR SESION LOCAL
    // ==========================================

    fun cerrarSesion() {

        if (cargando) return

        limpiarEstadosPerfil()

        usuario = null

        token = null

        esInvitado = false

        mensajeError = null
    }

    // ==========================================
    // LIMPIAR ERROR DEL LOGIN
    // ==========================================

    fun limpiarError() {

        mensajeError = null
    }

    // ==========================================
    // LIMPIAR ESTADOS DEL REGISTRO
    // ==========================================

    fun limpiarRegistro() {

        registroError = null

        registroExitoso = false
    }
}
