package com.example.wsanrdoid.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wsanrdoid.data.model.EstadisticasHistorialEnvios
import com.example.wsanrdoid.data.model.HistorialEnvio
import com.example.wsanrdoid.data.model.HistorialEnviosResponse
import com.example.wsanrdoid.data.model.PaginacionHistorialEnvios
import com.example.wsanrdoid.data.network.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.IOException

class HistorialEnviosViewModel : ViewModel() {

    // ==========================================
    // ESTADOS DEL HISTORIAL
    // ==========================================

    var historial by mutableStateOf<List<HistorialEnvio>>(
        emptyList()
    )
        private set

    var estadisticas by mutableStateOf<EstadisticasHistorialEnvios?>(
        null
    )
        private set

    var paginacion by mutableStateOf<PaginacionHistorialEnvios?>(
        null
    )
        private set

    var envioSeleccionado by mutableStateOf<HistorialEnvio?>(
        null
    )
        private set

    var cargando by mutableStateOf(false)
        private set

    var historialCargado by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    var requiereIniciarSesion by mutableStateOf(false)
        private set

    var accesoDenegado by mutableStateOf(false)
        private set

    // ==========================================
    // FILTROS
    // ==========================================

    var busqueda by mutableStateOf("")
        private set

    var filtroEstado by mutableStateOf("todos")
        private set

    var filtroPromocion by mutableStateOf<Int?>(null)
        private set

    var paginaActual by mutableStateOf(1)
        private set

    private val limitePagina = 20

    private val estadosPermitidos = setOf(
        "todos",
        "enviado",
        "fallido",
        "pendiente",
        "procesando",
        "cancelado"
    )

    // ==========================================
    // CONTROL INTERNO
    // ==========================================

    private var tokenActual: String? = null

    private var trabajo: Job? = null

    private var versionSolicitud = 0L

    // ==========================================
    // PROPIEDADES CALCULADAS
    // ==========================================

    val totalEnvios: Int
        get() = estadisticas?.total ?: 0

    val totalEnviados: Int
        get() = estadisticas?.enviados ?: 0

    val totalFallidos: Int
        get() = estadisticas?.fallidos ?: 0

    val totalPendientes: Int
        get() = estadisticas?.pendientes ?: 0

    val totalProcesando: Int
        get() = estadisticas?.procesando ?: 0

    val totalCancelados: Int
        get() = estadisticas?.cancelados ?: 0

    val totalIntentos: Int
        get() = estadisticas?.total_intentos ?: 0

    val totalFiltrados: Int
        get() = paginacion?.total_registros ?: 0

    val totalPaginas: Int
        get() = paginacion?.total_paginas ?: 1

    val tienePaginaAnterior: Boolean
        get() =
            historialCargado &&
                    !cargando &&
                    paginacion?.tiene_anterior == true

    val tienePaginaSiguiente: Boolean
        get() =
            historialCargado &&
                    !cargando &&
                    paginacion?.tiene_siguiente == true

    val tieneFiltros: Boolean
        get() =
            busqueda.isNotBlank() ||
                    filtroEstado != "todos" ||
                    filtroPromocion != null

    val tieneSesionValida: Boolean
        get() =
            !tokenActual.isNullOrBlank() &&
                    !requiereIniciarSesion &&
                    !accesoDenegado

    // ==========================================
    // CONFIGURAR SESION
    // ==========================================

    fun configurarSesion(token: String?) {

        val normalizado = token
            ?.trim()
            ?.replace(
                Regex(
                    "^Bearer\\s+",
                    RegexOption.IGNORE_CASE
                ),
                ""
            )
            ?.trim()
            ?.takeIf {
                it.matches(
                    Regex("^[a-fA-F0-9]{64}$")
                )
            }

        if (
            normalizado != null &&
            normalizado == tokenActual
        ) {

            if (
                tieneSesionValida &&
                !historialCargado &&
                !cargando
            ) {
                cargarHistorial()
            }

            return
        }

        limpiarHistorial()

        tokenActual = normalizado

        if (normalizado == null) {

            requiereIniciarSesion = true

            mensajeError =
                "Debes iniciar sesión como administrador."

            return
        }

        cargarHistorial()
    }

    // ==========================================
    // CARGAR HISTORIAL
    // ==========================================

    fun cargarHistorial() {

        solicitarHistorial(
            pagina = paginaActual
        )
    }

    fun actualizarHistorial() {

        if (!tieneSesionValida) return

        solicitarHistorial(
            pagina = paginaActual
        )
    }

    // ==========================================
    // CAMBIAR BUSQUEDA
    // ==========================================

    fun cambiarBusqueda(nuevaBusqueda: String) {

        if (!tieneSesionValida) return

        // El servidor admite hasta 200 bytes.
        // Limitamos también el tamaño UTF-8.

        if (
            nuevaBusqueda.toByteArray(
                Charsets.UTF_8
            ).size > 200
        ) {
            return
        }

        if (busqueda == nuevaBusqueda) return

        busqueda = nuevaBusqueda

        paginaActual = 1

        solicitarHistorial(
            pagina = 1,
            espera = 350L
        )
    }

    // ==========================================
    // FILTRAR ESTADO
    // ==========================================

    fun cambiarFiltroEstado(estado: String) {

        if (!tieneSesionValida) return

        if (estado !in estadosPermitidos) return

        if (filtroEstado == estado) return

        filtroEstado = estado

        paginaActual = 1

        solicitarHistorial(
            pagina = 1
        )
    }

    // ==========================================
    // FILTRAR PROMOCION
    // ==========================================

    fun cambiarFiltroPromocion(idPromocion: Int?) {

        if (!tieneSesionValida) return

        if (
            idPromocion != null &&
            idPromocion <= 0
        ) {
            return
        }

        if (filtroPromocion == idPromocion) return

        filtroPromocion = idPromocion

        paginaActual = 1

        solicitarHistorial(
            pagina = 1
        )
    }

    // ==========================================
    // LIMPIAR FILTROS
    // ==========================================

    fun limpiarFiltros() {

        if (!tieneSesionValida) return

        busqueda = ""

        filtroEstado = "todos"

        filtroPromocion = null

        paginaActual = 1

        solicitarHistorial(
            pagina = 1
        )
    }

    // ==========================================
    // PAGINACION
    // ==========================================

    fun paginaSiguiente() {

        if (!tienePaginaSiguiente) return

        solicitarHistorial(
            pagina = paginaActual + 1
        )
    }

    fun paginaAnterior() {

        if (!tienePaginaAnterior) return

        solicitarHistorial(
            pagina = paginaActual - 1
        )
    }

    fun irPrimeraPagina() {

        if (
            !tieneSesionValida ||
            cargando ||
            paginaActual == 1
        ) {
            return
        }

        solicitarHistorial(
            pagina = 1
        )
    }

    // ==========================================
    // SOLICITUD RETROFIT
    // ==========================================

    private fun solicitarHistorial(
        pagina: Int,
        espera: Long = 0L
    ) {

        if (!tieneSesionValida) return

        if (pagina <= 0) return

        val token = tokenActual ?: return

        val version = ++versionSolicitud

        trabajo?.cancel()

        val buscarSolicitud = busqueda.trim()

        val estadoSolicitud = filtroEstado

        val promocionSolicitud = filtroPromocion

        paginaActual = pagina

        cargando = true

        historialCargado = false

        mensajeError = null

        historial = emptyList()

        estadisticas = null

        paginacion = null

        envioSeleccionado = null

        trabajo = viewModelScope.launch {

            try {

                if (espera > 0L) {

                    delay(espera)
                }

                val respuesta =
                    RetrofitClient.api.obtenerHistorialEnvios(

                        token = "Bearer $token",

                        buscar = buscarSolicitud
                            .takeIf {
                                it.isNotBlank()
                            },

                        estado = estadoSolicitud,

                        idPromocion = promocionSolicitud,

                        pagina = pagina,

                        limite = limitePagina
                    )

                if (
                    !solicitudVigente(
                        version,
                        token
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
                            buscarSolicitud,
                            estadoSolicitud,
                            promocionSolicitud,
                            pagina
                        )
                    ) {

                        registrarError(
                            "La respuesta del historial no es válida."
                        )

                        return@launch
                    }

                    historial =
                        cuerpo.historial.orEmpty()

                    estadisticas =
                        cuerpo.estadisticas

                    paginacion =
                        cuerpo.paginacion

                    paginaActual =
                        cuerpo.paginacion?.pagina ?: 1

                    historialCargado = true

                    mensajeError = null

                } else {

                    val codigo = respuesta.code()

                    val detalle = obtenerMensajeError(
                        respuesta.errorBody()?.string()
                    )

                    when (codigo) {

                        401 -> {

                            requiereIniciarSesion = true

                            registrarError(
                                "Tu sesión ha expirado. " +
                                        "Inicia sesión nuevamente."
                            )
                        }

                        403 -> {

                            accesoDenegado = true

                            registrarError(
                                "No tienes permisos para consultar el historial."
                            )
                        }

                        else -> {

                            registrarError(
                                detalle
                                    ?: "No se pudo consultar el historial. HTTP $codigo."
                            )
                        }
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                if (
                    solicitudVigente(
                        version,
                        token
                    )
                ) {

                    registrarError(
                        "No se pudo conectar con el servidor. " +
                                "Comprueba tu conexión."
                    )
                }

            } catch (e: Exception) {

                if (
                    solicitudVigente(
                        version,
                        token
                    )
                ) {

                    registrarError(
                        "Ocurrió un error al consultar el historial."
                    )
                }

            } finally {

                if (version == versionSolicitud) {

                    cargando = false

                    trabajo = null
                }
            }
        }
    }

    // ==========================================
    // VALIDAR RESPUESTA
    // ==========================================

    private fun respuestaValida(
        respuesta: HistorialEnviosResponse,
        buscar: String,
        estado: String,
        idPromocion: Int?,
        paginaSolicitada: Int
    ): Boolean {

        if (!respuesta.esExitosa) return false

        val datos =
            respuesta.estadisticas ?: return false

        val paginas =
            respuesta.paginacion ?: return false

        val filtros =
            respuesta.filtros ?: return false

        val registros =
            respuesta.historial ?: return false

        if (
            filtros.buscar != buscar ||
            filtros.estado != estado ||
            filtros.id_promocion != idPromocion
        ) {
            return false
        }

        val cantidades = listOf(
            datos.total,
            datos.enviados,
            datos.fallidos,
            datos.pendientes,
            datos.procesando,
            datos.cancelados,
            datos.total_intentos,
            paginas.total_registros
        )

        if (cantidades.any { it < 0 }) {

            return false
        }

        val totalEstados =
            datos.enviados.toLong() +
                    datos.fallidos +
                    datos.pendientes +
                    datos.procesando +
                    datos.cancelados

        if (
            totalEstados != datos.total.toLong()
        ) {
            return false
        }

        if (
            paginas.total_registros > datos.total
        ) {
            return false
        }

        if (
            paginas.limite != limitePagina ||
            paginas.total_paginas < 1 ||
            paginas.pagina !in 1..paginas.total_paginas
        ) {
            return false
        }

        val paginasEsperadas = maxOf(
            1L,
            (
                    paginas.total_registros.toLong() +
                            limitePagina - 1
                    ) / limitePagina
        )

        if (
            paginas.total_paginas.toLong() !=
            paginasEsperadas
        ) {
            return false
        }

        if (
            paginas.pagina != minOf(
                paginaSolicitada,
                paginas.total_paginas
            )
        ) {
            return false
        }

        if (
            paginas.tiene_anterior !=
            (paginas.pagina > 1)
        ) {
            return false
        }

        if (
            paginas.tiene_siguiente !=
            (paginas.pagina < paginas.total_paginas)
        ) {
            return false
        }

        val offset =
            (paginas.pagina.toLong() - 1) *
                    limitePagina

        val cantidadEsperada = minOf(
            limitePagina.toLong(),
            maxOf(
                0L,
                paginas.total_registros.toLong() - offset
            )
        )

        if (
            registros.size.toLong() != cantidadEsperada
        ) {
            return false
        }

        val ids = mutableSetOf<Int>()

        for (registro in registros) {

            if (
                registro.id_envio <= 0 ||
                registro.id_usuario <= 0 ||
                registro.id_promocion <= 0 ||
                registro.intentos < 0
            ) {
                return false
            }

            if (!ids.add(registro.id_envio)) {

                return false
            }

            if (
                registro.estado !in estadosPermitidos ||
                registro.estado == "todos"
            ) {
                return false
            }

            if (
                estado != "todos" &&
                registro.estado != estado
            ) {
                return false
            }

            if (
                idPromocion != null &&
                registro.id_promocion != idPromocion
            ) {
                return false
            }

            if (
                registro.esEnviado &&
                registro.fecha_envio.isNullOrBlank()
            ) {
                return false
            }
        }

        return true
    }

    // ==========================================
    // CONTROL DE SOLICITUDES ANTIGUAS
    // ==========================================

    private fun solicitudVigente(
        version: Long,
        token: String
    ): Boolean {

        return version == versionSolicitud &&
                tokenActual == token
    }

    // ==========================================
    // DETALLE DEL ENVIO
    // ==========================================

    fun abrirDetalle(envio: HistorialEnvio) {

        if (
            !tieneSesionValida ||
            cargando ||
            !historialCargado
        ) {
            return
        }

        envioSeleccionado = historial.firstOrNull {

            it.id_envio == envio.id_envio
        }
    }

    fun cerrarDetalle() {

        envioSeleccionado = null
    }

    // ==========================================
    // MANEJO DE ERRORES
    // ==========================================

    private fun registrarError(mensaje: String) {

        historial = emptyList()

        estadisticas = null

        paginacion = null

        envioSeleccionado = null

        historialCargado = false

        mensajeError = mensaje
    }

    private fun obtenerMensajeError(
        contenido: String?
    ): String? {

        if (contenido.isNullOrBlank()) {

            return null
        }

        return try {

            JSONObject(contenido)
                .optString("message")
                .takeIf {
                    it.isNotBlank()
                }

        } catch (e: Exception) {

            null
        }
    }

    fun limpiarError() {

        mensajeError = null
    }

    // ==========================================
    // LIMPIAR HISTORIAL Y SESION
    // ==========================================

    fun limpiarHistorial() {

        versionSolicitud++

        trabajo?.cancel()

        trabajo = null

        tokenActual = null

        historial = emptyList()

        estadisticas = null

        paginacion = null

        envioSeleccionado = null

        cargando = false

        historialCargado = false

        mensajeError = null

        requiereIniciarSesion = false

        accesoDenegado = false

        busqueda = ""

        filtroEstado = "todos"

        filtroPromocion = null

        paginaActual = 1
    }

    override fun onCleared() {

        limpiarHistorial()

        super.onCleared()
    }
}