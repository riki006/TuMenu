package com.example.wsanrdoid.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wsanrdoid.data.model.EnviarPromocionRequest
import com.example.wsanrdoid.data.model.EnviarPromocionResponse
import com.example.wsanrdoid.data.model.Promocion
import com.example.wsanrdoid.data.model.ResumenEnvioPromocion
import com.example.wsanrdoid.data.network.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.IOException

class EnvioPromocionViewModel : ViewModel() {

    // ==========================================
    // ESTADOS PRINCIPALES
    // ==========================================

    var promocionSeleccionada by mutableStateOf<Promocion?>(null)
        private set

    var resumen by mutableStateOf<ResumenEnvioPromocion?>(null)
        private set

    var resultadoEnvio by mutableStateOf<EnviarPromocionResponse?>(null)
        private set

    var simulando by mutableStateOf(false)
        private set

    var enviando by mutableStateOf(false)
        private set

    var simulacionConfirmada by mutableStateOf(false)
        private set

    var mostrarConfirmacion by mutableStateOf(false)
        private set

    var envioSinConfirmar by mutableStateOf(false)
        private set

    var requiereIniciarSesion by mutableStateOf(false)
        private set

    var accesoDenegado by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    var mensaje by mutableStateOf<String?>(null)
        private set

    var limite by mutableStateOf(1)
        private set

    // ==========================================
    // CONTROL INTERNO
    // ==========================================

    private var tokenActual: String? = null

    private var trabajo: Job? = null

    private var versionOperacion = 0L

    // ==========================================
    // PROPIEDADES CALCULADAS
    // ==========================================

    val ocupado: Boolean
        get() = simulando || enviando

    val totalSuscritos: Int
        get() = resumen?.total_suscritos ?: 0

    val disponibles: Int
        get() = resumen?.disponibles ?: 0

    val enviadosPreviamente: Int
        get() = resumen?.enviados_previamente ?: 0

    val fallidosPreviamente: Int
        get() = resumen?.fallidos_previamente ?: 0

    val pendientesRevision: Int
        get() = resumen?.pendientes_revision ?: 0

    val cantidadLote: Int
        get() = minOf(disponibles, limite)

    val puedeSimular: Boolean
        get() =
            !ocupado &&
                    !requiereIniciarSesion &&
                    !accesoDenegado &&
                    !tokenActual.isNullOrBlank() &&
                    promocionSeleccionada != null

    val puedeEnviar: Boolean
        get() =
            puedeSimular &&
                    simulacionConfirmada &&
                    !envioSinConfirmar &&
                    disponibles > 0

    // ==========================================
    // CONFIGURAR SESION
    // ==========================================

    fun configurarSesion(token: String?) {

        val limpio = token
            ?.trim()
            ?.replace(
                Regex("^Bearer\\s+", RegexOption.IGNORE_CASE),
                ""
            )
            ?.trim()

        val normalizado = limpio?.takeIf {
            it.matches(Regex("^[a-fA-F0-9]{64}$"))
        }

        if (
            normalizado != null &&
            normalizado == tokenActual
        ) {
            return
        }

        limpiarTodo()

        tokenActual = normalizado

        if (normalizado == null) {
            requiereIniciarSesion = true
            mensajeError = "La sesión no es válida."
        }
    }

    // ==========================================
    // PREPARAR PROMOCION
    // ==========================================

    fun prepararEnvio(promocion: Promocion) {

        if (ocupado) return

        if (
            tokenActual.isNullOrBlank() ||
            requiereIniciarSesion ||
            accesoDenegado
        ) {
            mensajeError =
                "Debes iniciar sesión como administrador."
            return
        }

        if (
            !promocion.estaActiva ||
            !promocion.estaVigente
        ) {
            mensajeError =
                "Solo puedes enviar promociones activas y vigentes."
            return
        }

        limpiarOperacion()

        promocionSeleccionada = promocion

        limite = 1

        simularEnvio()
    }

    // ==========================================
    // CAMBIAR LIMITE
    // ==========================================

    fun cambiarLimite(nuevoLimite: Int) {

        if (
            ocupado ||
            nuevoLimite !in 1..5 ||
            nuevoLimite == limite
        ) {
            return
        }

        limite = nuevoLimite

        mostrarConfirmacion = false

        simulacionConfirmada = false

        resumen = null

        resultadoEnvio = null

        mensaje = null

        mensajeError = null

        simularEnvio()
    }

    // ==========================================
    // SIMULAR ENVIO
    // ==========================================

    fun simularEnvio() {

        if (!puedeSimular) return

        ejecutarSolicitud(
            confirmarEnvio = false
        )
    }

    // ==========================================
    // SOLICITAR CONFIRMACION
    // ==========================================

    fun solicitarConfirmacion() {

        if (!puedeEnviar) return

        mostrarConfirmacion = true
    }

    fun cancelarConfirmacion() {

        if (enviando) return

        mostrarConfirmacion = false
    }

    // ==========================================
    // CONFIRMAR ENVIO REAL
    // ==========================================

    fun confirmarEnvio() {

        if (
            !mostrarConfirmacion ||
            !puedeEnviar
        ) {
            return
        }

        mostrarConfirmacion = false

        ejecutarSolicitud(
            confirmarEnvio = true
        )
    }

    // ==========================================
    // SOLICITUD RETROFIT
    // ==========================================

    private fun ejecutarSolicitud(
        confirmarEnvio: Boolean
    ) {

        if (ocupado) return

        val token = tokenActual ?: return

        val promocion =
            promocionSeleccionada ?: return

        val version = ++versionOperacion

        val limiteSolicitud = limite

        mensajeError = null

        mensaje = null

        mostrarConfirmacion = false

        simulacionConfirmada = false

        if (confirmarEnvio) {

            enviando = true

            resultadoEnvio = null

            // Hasta recibir una respuesta valida,
            // no se considera confirmado el envio.

            envioSinConfirmar = true

        } else {

            simulando = true

            resumen = null
        }

        trabajo = viewModelScope.launch {

            try {

                val respuesta =
                    RetrofitClient.api.enviarPromocion(

                        token = "Bearer $token",

                        request = EnviarPromocionRequest(
                            id_promocion =
                                promocion.id_promocion,

                            confirmar_envio =
                                confirmarEnvio,

                            limite =
                                limiteSolicitud
                        )
                    )

                if (
                    !operacionVigente(
                        version,
                        token,
                        promocion.id_promocion
                    )
                ) {
                    return@launch
                }

                if (respuesta.isSuccessful) {

                    val cuerpo = respuesta.body()

                    if (
                        cuerpo == null ||
                        !respuestaValida(
                            cuerpo,
                            promocion.id_promocion,
                            confirmarEnvio
                        )
                    ) {

                        registrarErrorSolicitud(
                            confirmarEnvio,
                            "La respuesta del servidor no es válida."
                        )

                        return@launch
                    }

                    resumen = cuerpo.resumen

                    if (confirmarEnvio) {

                        resultadoEnvio = cuerpo

                        envioSinConfirmar = false

                        simulacionConfirmada = false

                        mensaje = when {

                            cuerpo.interrumpido ->
                                "El lote fue interrumpido. Revisa los resultados antes de continuar."

                            cuerpo.fallidos > 0 ->
                                "Existen envíos que requieren revisión."

                            cuerpo.enviados > 0 ->
                                "${cuerpo.enviados} correo(s) aceptado(s) por SMTP."

                            cuerpo.cancelados > 0 ->
                                "Se cancelaron envíos porque cambiaron sus condiciones."

                            else ->
                                "No existen nuevos destinatarios disponibles."
                        }

                    } else {

                        simulacionConfirmada = true

                        envioSinConfirmar = false

                        mensaje = if (
                            (cuerpo.resumen?.disponibles ?: 0) > 0
                        ) {
                            "Simulación realizada correctamente."
                        } else {
                            "No hay nuevos destinatarios disponibles."
                        }
                    }

                } else {

                    val codigo = respuesta.code()

                    val detalle = obtenerMensajeError(
                        respuesta.errorBody()?.string()
                    )

                    when (codigo) {

                        401 -> {

                            requiereIniciarSesion = true

                            resumen = null

                            mensajeError =
                                "Tu sesión ha expirado. Inicia sesión nuevamente."
                        }

                        403 -> {

                            accesoDenegado = true

                            resumen = null

                            mensajeError =
                                "No tienes permisos para enviar promociones."
                        }

                        400, 404, 405, 409 -> {

                            resumen = null

                            mensajeError = detalle
                                ?: "La solicitud no pudo realizarse. HTTP $codigo."
                        }

                        else -> {

                            registrarErrorSolicitud(
                                confirmarEnvio,
                                detalle
                                    ?: "Error del servidor. HTTP $codigo."
                            )
                        }
                    }

                    if (
                        confirmarEnvio &&
                        codigo in listOf(
                            400, 401, 403, 404, 405, 409
                        )
                    ) {
                        envioSinConfirmar = false
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                if (
                    operacionVigente(
                        version,
                        token,
                        promocion.id_promocion
                    )
                ) {

                    registrarErrorSolicitud(
                        confirmarEnvio,
                        "No se pudo completar la comunicación con el servidor."
                    )
                }

            } catch (e: Exception) {

                if (
                    operacionVigente(
                        version,
                        token,
                        promocion.id_promocion
                    )
                ) {

                    registrarErrorSolicitud(
                        confirmarEnvio,
                        "Ocurrió un error al procesar la solicitud."
                    )
                }

            } finally {

                if (version == versionOperacion) {

                    simulando = false

                    enviando = false

                    trabajo = null
                }
            }
        }
    }

    // ==========================================
    // VALIDAR RESPUESTA DEL SERVIDOR
    // ==========================================

    private fun respuestaValida(
        respuesta: EnviarPromocionResponse,
        idPromocion: Int,
        confirmarEnvio: Boolean
    ): Boolean {

        if (!respuesta.esExitosa) return false

        if (
            respuesta.id_promocion != idPromocion
        ) {
            return false
        }

        if (
            confirmarEnvio &&
            !respuesta.esEnvio
        ) {
            return false
        }

        if (
            !confirmarEnvio &&
            !respuesta.esSimulacion
        ) {
            return false
        }

        val datos = respuesta.resumen ?: return false

        val cantidades = listOf(
            datos.total_suscritos,
            datos.disponibles,
            datos.enviados_previamente,
            datos.fallidos_previamente,
            datos.pendientes_revision,
            datos.cancelados_previamente,
            respuesta.procesados,
            respuesta.enviados,
            respuesta.fallidos,
            respuesta.cancelados,
            respuesta.omitidos
        )

        if (cantidades.any { it < 0 }) {

            return false
        }

        val totalClasificado =
            datos.disponibles.toLong() +
                    datos.enviados_previamente +
                    datos.fallidos_previamente +
                    datos.pendientes_revision +
                    datos.cancelados_previamente

        if (
            totalClasificado !=
            datos.total_suscritos.toLong()
        ) {
            return false
        }

        if (
            respuesta.procesados.toLong() !=
            respuesta.enviados.toLong() +
            respuesta.fallidos +
            respuesta.cancelados
        ) {
            return false
        }

        if (
            !confirmarEnvio &&
            respuesta.procesados != 0
        ) {
            return false
        }

        if (
            confirmarEnvio &&
            respuesta.procesados > limite
        ) {
            return false
        }

        return true
    }

    // ==========================================
    // CONTROL DE OPERACIONES ANTIGUAS
    // ==========================================

    private fun operacionVigente(
        version: Long,
        token: String,
        idPromocion: Int
    ): Boolean {

        return version == versionOperacion &&
                tokenActual == token &&
                promocionSeleccionada?.id_promocion ==
                idPromocion
    }

    // ==========================================
    // ERRORES
    // ==========================================

    private fun obtenerMensajeError(
        contenido: String?
    ): String? {

        if (contenido.isNullOrBlank()) {

            return null
        }

        return try {

            JSONObject(contenido)
                .optString("message")
                .takeIf { it.isNotBlank() }

        } catch (e: Exception) {

            null
        }
    }

    private fun registrarErrorSolicitud(
        eraEnvio: Boolean,
        detalle: String
    ) {

        simulacionConfirmada = false

        mostrarConfirmacion = false

        resumen = null

        if (eraEnvio) {

            envioSinConfirmar = true

            mensajeError =
                "$detalle No se puede confirmar el resultado del envío. " +
                        "Consulta nuevamente el estado antes de continuar."

        } else {

            mensajeError = detalle
        }
    }

    // ==========================================
    // ACTUALIZAR ESTADO
    // ==========================================

    fun actualizarEstado() {

        if (!puedeSimular) return

        resultadoEnvio = null

        simularEnvio()
    }

    // ==========================================
    // LIMPIAR MENSAJES
    // ==========================================

    fun limpiarMensaje() {

        mensaje = null
    }

    fun limpiarError() {

        mensajeError = null
    }

    // ==========================================
    // CERRAR PANEL DE ENVIO
    // ==========================================

    fun cerrarEnvio() {

        if (ocupado) return

        limpiarOperacion()
    }

    // ==========================================
    // LIMPIAR OPERACION
    // ==========================================

    private fun limpiarOperacion() {

        versionOperacion++

        trabajo?.cancel()

        trabajo = null

        promocionSeleccionada = null

        resumen = null

        resultadoEnvio = null

        simulando = false

        enviando = false

        simulacionConfirmada = false

        mostrarConfirmacion = false

        envioSinConfirmar = false

        mensajeError = null

        mensaje = null

        limite = 1
    }

    // ==========================================
    // LIMPIAR SESION COMPLETA
    // ==========================================

    fun limpiarTodo() {

        limpiarOperacion()

        tokenActual = null

        requiereIniciarSesion = false

        accesoDenegado = false
    }

    override fun onCleared() {

        limpiarTodo()

        super.onCleared()
    }
}