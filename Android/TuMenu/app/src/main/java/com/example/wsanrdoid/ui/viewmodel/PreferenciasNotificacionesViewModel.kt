package com.example.wsanrdoid.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wsanrdoid.data.model.ActualizarPreferenciasNotificacionesRequest
import com.example.wsanrdoid.data.model.PreferenciasNotificaciones
import com.example.wsanrdoid.data.network.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.IOException

/**
 * ============================================================
 * TU MENU
 * VIEWMODEL DE PREFERENCIAS DE NOTIFICACIONES
 * ============================================================
 *
 * Gestiona las preferencias de suscripcion a promociones
 * por correo electronico de los clientes registrados.
 *
 * Responsabilidades:
 *
 * - Consultar preferencias.
 * - Activar suscripcion.
 * - Desactivar suscripcion.
 * - Validar respuestas del servidor.
 * - Gestionar errores de conexion.
 * - Gestionar sesiones expiradas.
 * - Evitar solicitudes simultaneas.
 * - Proteger los datos entre diferentes sesiones.
 * - Sincronizar el estado con MariaDB.
 *
 * ============================================================
 */

class PreferenciasNotificacionesViewModel : ViewModel() {

    // ========================================================
    // API RETROFIT
    // ========================================================

    private val api = RetrofitClient.api

    // ========================================================
    // CONFIGURACION DE SESION
    // ========================================================

    private var tokenActual: String? = null

    private var idUsuarioActual: Int? = null

    private var sesionConfigurada = false

    private var versionSesion: Long = 0L

    // ========================================================
    // CONTROL DE CORRUTINAS
    // ========================================================

    private var consultaJob: Job? = null

    private var actualizacionJob: Job? = null

    // ========================================================
    // ESTADOS DE PREFERENCIAS
    // ========================================================

    var preferencias by mutableStateOf<PreferenciasNotificaciones?>(null)
        private set

    var preferenciasCargadas by mutableStateOf(false)
        private set

    // ========================================================
    // ESTADOS DE CARGA
    // ========================================================

    var cargando by mutableStateOf(false)
        private set

    var actualizando by mutableStateOf(false)
        private set

    // ========================================================
    // ESTADOS DE MENSAJES
    // ========================================================

    var mensajeError by mutableStateOf<String?>(null)
        private set

    var mensaje by mutableStateOf<String?>(null)
        private set

    // ========================================================
    // ESTADOS DE SEGURIDAD
    // ========================================================

    var requiereIniciarSesion by mutableStateOf(false)
        private set

    var accesoDenegado by mutableStateOf(false)
        private set

    // ========================================================
    // ESTADO DE ACTUALIZACION SIN CONFIRMAR
    // ========================================================
    //
    // Si ocurre un error de conexion durante una
    // actualizacion, es posible que el servidor haya
    // guardado el cambio antes de perderse la respuesta.
    //
    // En ese caso se debe consultar nuevamente la API.
    //
    // ========================================================

    var actualizacionSinConfirmar by mutableStateOf(false)
        private set

    // ========================================================
    // PROPIEDADES AUXILIARES
    // ========================================================

    val estaSuscrito: Boolean
        get() = preferencias?.estaSuscrito == true

    val tieneConsentimiento: Boolean
        get() = preferencias?.tieneConsentimiento == true

    val fechaConsentimiento: String?
        get() = preferencias?.fecha_consentimiento

    val fechaCancelacion: String?
        get() = preferencias?.fecha_cancelacion

    val ocupado: Boolean
        get() = cargando || actualizando

    val tieneSesionCliente: Boolean
        get() = sesionConfigurada &&
                !tokenActual.isNullOrBlank() &&
                idUsuarioActual != null &&
                !requiereIniciarSesion &&
                !accesoDenegado

    val puedeActualizar: Boolean
        get() = tieneSesionCliente &&
                preferenciasCargadas &&
                preferencias != null &&
                !ocupado &&
                !actualizacionSinConfirmar

    val estadoVisible: String
        get() = when {

            requiereIniciarSesion ->
                "Sesión expirada"

            accesoDenegado ->
                "Acceso no permitido"

            actualizando ->
                "Guardando preferencias..."

            cargando ->
                "Consultando preferencias..."

            actualizacionSinConfirmar ->
                "Actualización pendiente de confirmar"

            !preferenciasCargadas ->
                "Preferencias no disponibles"

            preferencias == null ->
                "Preferencias no disponibles"

            estaSuscrito ->
                "Suscripción activada"

            else ->
                "Suscripción desactivada"
        }

    // ========================================================
    // CONFIGURAR SESION
    // ========================================================

    fun configurarSesion(
        token: String?,
        idUsuario: Int?,
        rol: String?,
        esInvitado: Boolean = false
    ) {

        // Los invitados y administradores no pueden
        // gestionar preferencias personales de clientes.

        if (
            esInvitado ||
            rol != "cliente"
        ) {

            limpiarPreferencias()

            return
        }

        val tokenNormalizado = normalizarToken(token)

        // Validar que exista una sesion de cliente.

        if (
            tokenNormalizado == null ||
            idUsuario == null ||
            idUsuario <= 0
        ) {

            limpiarPreferencias()

            requiereIniciarSesion = true

            mensajeError =
                "Debes iniciar sesión para gestionar tus notificaciones."

            return
        }

        // Evitar reiniciar innecesariamente una sesion
        // que ya fue configurada.

        val mismaSesion =
            sesionConfigurada &&
                    tokenActual == tokenNormalizado &&
                    idUsuarioActual == idUsuario

        if (mismaSesion) {

            // No volver a utilizar una sesion expirada
            // ni una sesion cuyo acceso fue denegado.

            if (
                requiereIniciarSesion ||
                accesoDenegado
            ) {

                return
            }

            if (
                !preferenciasCargadas &&
                !ocupado
            ) {

                cargarPreferencias()
            }

            return
        }

        // Eliminar datos de cualquier cuenta anterior.

        limpiarPreferencias()

        // Configurar la nueva sesion.

        tokenActual = tokenNormalizado

        idUsuarioActual = idUsuario

        sesionConfigurada = true

        // Consultar las preferencias del cliente.

        cargarPreferencias()
    }

    // ========================================================
    // NORMALIZAR TOKEN DE AUTENTICACION
    // ========================================================

    private fun normalizarToken(
        token: String?
    ): String? {

        val valor = token?.trim()
            ?: return null

        if (valor.isBlank()) {

            return null
        }

        val tokenLimpio = if (
            valor.startsWith(
                "Bearer ",
                ignoreCase = true
            )
        ) {

            valor.substring(7).trim()

        } else {

            valor
        }

        // Los tokens generados por auth.php contienen
        // 64 caracteres hexadecimales.

        val formatoValido =
            Regex("^[a-fA-F0-9]{64}$")

        if (!formatoValido.matches(tokenLimpio)) {

            return null
        }

        return "Bearer $tokenLimpio"
    }

    // ========================================================
    // CONSULTAR PREFERENCIAS
    // ========================================================

    fun cargarPreferencias() {

        if (
            !tieneSesionCliente ||
            ocupado
        ) {

            return
        }

        val token = tokenActual
            ?: return

        val idUsuario = idUsuarioActual
            ?: return

        val versionActual = versionSesion

        // Deshabilitar controles mientras se consulta
        // el estado real almacenado en MariaDB.

        cargando = true

        preferenciasCargadas = false

        mensajeError = null

        mensaje = null

        consultaJob = viewModelScope.launch {

            try {

                val respuesta =
                    api.obtenerPreferenciasNotificaciones(
                        token = token
                    )

                // Ignorar respuestas de sesiones anteriores.

                if (
                    !esSesionActual(
                        version = versionActual,
                        token = token,
                        idUsuario = idUsuario
                    )
                ) {

                    return@launch
                }

                if (respuesta.isSuccessful) {

                    val cuerpo = respuesta.body()

                    val datos = cuerpo?.preferencias

                    if (
                        cuerpo?.esExitosa == true &&
                        datos != null &&
                        validarPreferencias(
                            datos = datos,
                            idUsuarioEsperado = idUsuario
                        )
                    ) {

                        preferencias = datos

                        preferenciasCargadas = true

                        actualizacionSinConfirmar = false

                        mensajeError = null

                    } else {

                        preferencias = null

                        preferenciasCargadas = false

                        mensajeError =
                            "El servidor devolvió preferencias no válidas."
                    }

                } else {

                    procesarErrorConsulta(
                        codigoHttp = respuesta.code()
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                if (
                    esSesionActual(
                        version = versionActual,
                        token = token,
                        idUsuario = idUsuario
                    )
                ) {

                    preferencias = null

                    preferenciasCargadas = false

                    mensajeError =
                        "No se pudo conectar con el servidor. " +
                                "Verifica tu conexión e inténtalo nuevamente."
                }

            } catch (e: Exception) {

                if (
                    esSesionActual(
                        version = versionActual,
                        token = token,
                        idUsuario = idUsuario
                    )
                ) {

                    preferencias = null

                    preferenciasCargadas = false

                    mensajeError =
                        "Ocurrió un error al consultar las preferencias."
                }

            } finally {

                if (
                    versionActual == versionSesion
                ) {

                    cargando = false

                    consultaJob = null
                }
            }
        }
    }

    // ========================================================
    // RECARGAR PREFERENCIAS
    // ========================================================

    fun recargarPreferencias() {

        if (
            ocupado ||
            !tieneSesionCliente
        ) {

            return
        }

        limpiarMensajes()

        cargarPreferencias()
    }

    // ========================================================
    // ACTIVAR SUSCRIPCION
    // ========================================================

    fun activarSuscripcion() {

        actualizarPreferencias(
            recibirPromociones = true
        )
    }

    // ========================================================
    // DESACTIVAR SUSCRIPCION
    // ========================================================

    fun desactivarSuscripcion() {

        actualizarPreferencias(
            recibirPromociones = false
        )
    }

    // ========================================================
    // ACTUALIZAR PREFERENCIAS
    // ========================================================

    fun actualizarPreferencias(
        recibirPromociones: Boolean
    ) {

        // Evitar actualizaciones simultaneas,
        // sesiones invalidas o estados sin confirmar.

        if (!puedeActualizar) {

            return
        }

        val token = tokenActual
            ?: return

        val idUsuario = idUsuarioActual
            ?: return

        val preferenciasAnteriores = preferencias
            ?: return

        // Si el estado solicitado es igual al actual,
        // no es necesario realizar otra solicitud.

        if (
            preferenciasAnteriores.estaSuscrito ==
            recibirPromociones
        ) {

            return
        }

        val versionActual = versionSesion

        val solicitud =
            ActualizarPreferenciasNotificacionesRequest
                .desdeEstado(
                    activado = recibirPromociones
                )

        val estadoEsperado = if (
            recibirPromociones
        ) {

            1

        } else {

            0
        }

        // No modificar localmente el interruptor
        // hasta recibir la confirmacion del servidor.

        actualizando = true

        mensajeError = null

        mensaje = null

        actualizacionSinConfirmar = false

        actualizacionJob = viewModelScope.launch {

            try {

                val respuesta =
                    api.actualizarPreferenciasNotificaciones(
                        token = token,
                        request = solicitud
                    )

                // Verificar que la respuesta pertenezca
                // a la sesion que inicio la operacion.

                if (
                    !esSesionActual(
                        version = versionActual,
                        token = token,
                        idUsuario = idUsuario
                    )
                ) {

                    return@launch
                }

                if (respuesta.isSuccessful) {

                    val cuerpo = respuesta.body()

                    val datos = cuerpo?.preferencias

                    if (
                        cuerpo?.esExitosa == true &&
                        datos != null &&
                        validarPreferencias(
                            datos = datos,
                            idUsuarioEsperado = idUsuario
                        ) &&
                        datos.recibir_promociones ==
                        estadoEsperado
                    ) {

                        // Confirmar el nuevo estado
                        // utilizando la respuesta de PHP.

                        preferencias = datos

                        preferenciasCargadas = true

                        actualizacionSinConfirmar = false

                        mensajeError = null

                        mensaje = if (
                            recibirPromociones
                        ) {

                            "Suscripción a promociones activada correctamente."

                        } else {

                            "Suscripción a promociones desactivada correctamente."
                        }

                    } else {

                        marcarActualizacionSinConfirmar(
                            detalle =
                                "No se pudo confirmar el cambio de preferencias."
                        )
                    }

                } else {

                    procesarErrorActualizacion(
                        codigoHttp = respuesta.code()
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                if (
                    esSesionActual(
                        version = versionActual,
                        token = token,
                        idUsuario = idUsuario
                    )
                ) {

                    marcarActualizacionSinConfirmar(
                        detalle =
                            "Se perdió la conexión durante la actualización."
                    )
                }

            } catch (e: Exception) {

                if (
                    esSesionActual(
                        version = versionActual,
                        token = token,
                        idUsuario = idUsuario
                    )
                ) {

                    marcarActualizacionSinConfirmar(
                        detalle =
                            "Ocurrió un error durante la actualización."
                    )
                }

            } finally {

                if (
                    versionActual == versionSesion
                ) {

                    actualizando = false

                    actualizacionJob = null
                }
            }
        }
    }

    // ========================================================
    // VALIDAR PREFERENCIAS RECIBIDAS
    // ========================================================

    private fun validarPreferencias(
        datos: PreferenciasNotificaciones,
        idUsuarioEsperado: Int
    ): Boolean {

        // Verificar que los datos pertenezcan
        // al cliente autenticado.

        if (
            datos.id_usuario <= 0 ||
            datos.id_usuario != idUsuarioEsperado
        ) {

            return false
        }

        // Solo se permiten los valores 0 y 1.

        if (!datos.estadoValido) {

            return false
        }

        // Una suscripcion activa debe tener una fecha
        // de consentimiento y ninguna cancelacion.

        if (
            datos.estaSuscrito &&
            !datos.tieneSuscripcionActiva
        ) {

            return false
        }

        // Una cancelacion debe corresponder a un
        // consentimiento previamente registrado.

        if (
            datos.tieneCancelacion &&
            !datos.tieneConsentimiento
        ) {

            return false
        }

        // Si existe consentimiento y la suscripcion
        // esta desactivada, debe existir cancelacion.

        if (
            datos.estaDesuscrito &&
            datos.tieneConsentimiento &&
            !datos.tieneCancelacion
        ) {

            return false
        }

        return true
    }

    // ========================================================
    // VERIFICAR SESION ACTUAL
    // ========================================================

    private fun esSesionActual(
        version: Long,
        token: String,
        idUsuario: Int
    ): Boolean {

        return version == versionSesion &&
                sesionConfigurada &&
                tokenActual == token &&
                idUsuarioActual == idUsuario &&
                !requiereIniciarSesion &&
                !accesoDenegado
    }

    // ========================================================
    // ERROR AL CONSULTAR PREFERENCIAS
    // ========================================================

    private fun procesarErrorConsulta(
        codigoHttp: Int
    ) {

        preferencias = null

        preferenciasCargadas = false

        when (codigoHttp) {

            401 -> {

                invalidarSesion()
            }

            403 -> {

                bloquearAcceso()
            }

            404 -> {

                mensajeError =
                    "No se encontró el servicio de preferencias."
            }

            405 -> {

                mensajeError =
                    "El método de consulta no está permitido."
            }

            429 -> {

                mensajeError =
                    "Demasiadas solicitudes. Inténtalo más tarde."
            }

            in 500..599 -> {

                mensajeError =
                    "El servidor no pudo consultar las preferencias."
            }

            else -> {

                mensajeError =
                    "No se pudieron obtener las preferencias. " +
                            "Código HTTP: $codigoHttp."
            }
        }
    }

    // ========================================================
    // ERROR AL ACTUALIZAR PREFERENCIAS
    // ========================================================

    private fun procesarErrorActualizacion(
        codigoHttp: Int
    ) {

        when (codigoHttp) {

            400 -> {

                mensajeError =
                    "Los datos de la suscripción no son válidos."
            }

            401 -> {

                invalidarSesion()
            }

            403 -> {

                bloquearAcceso()
            }

            404 -> {

                mensajeError =
                    "No se encontró el servicio de actualización."
            }

            405 -> {

                mensajeError =
                    "El método de actualización no está permitido."
            }

            429 -> {

                mensajeError =
                    "Demasiadas solicitudes. Inténtalo más tarde."
            }

            in 500..599 -> {

                marcarActualizacionSinConfirmar(
                    detalle =
                        "El servidor presentó un error durante la actualización."
                )
            }

            else -> {

                marcarActualizacionSinConfirmar(
                    detalle =
                        "No se pudo confirmar la actualización. " +
                                "Código HTTP: $codigoHttp."
                )
            }
        }
    }

    // ========================================================
    // ACTUALIZACION SIN CONFIRMAR
    // ========================================================

    private fun marcarActualizacionSinConfirmar(
        detalle: String
    ) {

        // No presentar el estado anterior como si
        // estuviera confirmado por el servidor.

        preferencias = null

        preferenciasCargadas = false

        actualizacionSinConfirmar = true

        mensaje = null

        mensajeError =
            "$detalle Consulta nuevamente tus preferencias " +
                    "antes de realizar otro cambio."
    }

    // ========================================================
    // INVALIDAR SESION EXPIRADA
    // ========================================================

    private fun invalidarSesion() {

        // Se conserva internamente la identidad de la
        // sesion bloqueada para evitar que una nueva
        // composicion reutilice el mismo token expirado.

        versionSesion++

        consultaJob?.cancel()

        actualizacionJob?.cancel()

        consultaJob = null

        actualizacionJob = null

        preferencias = null

        preferenciasCargadas = false

        cargando = false

        actualizando = false

        actualizacionSinConfirmar = false

        requiereIniciarSesion = true

        accesoDenegado = false

        mensaje = null

        mensajeError =
            "Tu sesión ha expirado. Inicia sesión nuevamente."
    }

    // ========================================================
    // BLOQUEAR ACCESO NO AUTORIZADO
    // ========================================================

    private fun bloquearAcceso() {

        versionSesion++

        consultaJob?.cancel()

        actualizacionJob?.cancel()

        consultaJob = null

        actualizacionJob = null

        preferencias = null

        preferenciasCargadas = false

        cargando = false

        actualizando = false

        actualizacionSinConfirmar = false

        requiereIniciarSesion = false

        accesoDenegado = true

        mensaje = null

        mensajeError =
            "No tienes permisos para gestionar estas preferencias."
    }

    // ========================================================
    // LIMPIAR MENSAJE DE EXITO
    // ========================================================

    fun limpiarMensaje() {

        mensaje = null
    }

    // ========================================================
    // LIMPIAR MENSAJE DE ERROR
    // ========================================================

    fun limpiarError() {

        mensajeError = null
    }

    // ========================================================
    // LIMPIAR TODOS LOS MENSAJES
    // ========================================================

    fun limpiarMensajes() {

        mensaje = null

        mensajeError = null
    }

    // ========================================================
    // LIMPIAR PREFERENCIAS Y SESION
    // ========================================================

    fun limpiarPreferencias() {

        // Invalidar cualquier respuesta pendiente.

        versionSesion++

        // Cancelar las operaciones activas.

        consultaJob?.cancel()

        actualizacionJob?.cancel()

        consultaJob = null

        actualizacionJob = null

        // Eliminar informacion de la sesion.

        tokenActual = null

        idUsuarioActual = null

        sesionConfigurada = false

        // Eliminar preferencias almacenadas en memoria.

        preferencias = null

        preferenciasCargadas = false

        // Restablecer estados de carga.

        cargando = false

        actualizando = false

        // Restablecer estados de seguridad.

        requiereIniciarSesion = false

        accesoDenegado = false

        actualizacionSinConfirmar = false

        // Eliminar mensajes anteriores.

        mensajeError = null

        mensaje = null
    }

    // ========================================================
    // LIBERAR RECURSOS DEL VIEWMODEL
    // ========================================================

    override fun onCleared() {

        limpiarPreferencias()

        super.onCleared()
    }
}