package com.example.wsanrdoid.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wsanrdoid.data.model.CrearFavoritoRequest
import com.example.wsanrdoid.data.model.EliminarFavoritoRequest
import com.example.wsanrdoid.data.model.Favorito
import com.example.wsanrdoid.data.network.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.Response

class FavoritosViewModel : ViewModel() {

    // ==========================================
    // ESTADOS DE FAVORITOS
    // ==========================================

    var favoritos by mutableStateOf<List<Favorito>>(
        emptyList()
    )
        private set

    var idsFavoritos by mutableStateOf<Set<Int>>(
        emptySet()
    )
        private set

    var cargando by mutableStateOf(false)
        private set

    var favoritosCargados by mutableStateOf(false)
        private set

    var procesando by mutableStateOf(false)
        private set

    var platilloProcesando by mutableStateOf<Int?>(null)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    var mensaje by mutableStateOf<String?>(null)
        private set

    var requiereIniciarSesion by mutableStateOf(false)
        private set

    private var tokenActual: String? = null

    private var trabajo: Job? = null

    private var versionSesion = 0L

    // ==========================================
    // TOTAL DE FAVORITOS
    // ==========================================

    val totalFavoritos: Int
        get() = idsFavoritos.size

    // ==========================================
    // COMPROBAR SI UN PLATILLO ES FAVORITO
    // ==========================================

    fun esFavorito(idPlatillo: Int): Boolean {

        return idsFavoritos.contains(idPlatillo)
    }

    // ==========================================
    // COMPROBAR SI UN PLATILLO ESTA PROCESANDOSE
    // ==========================================

    fun estaProcesando(idPlatillo: Int): Boolean {

        return procesando &&
                platilloProcesando == idPlatillo
    }

    // ==========================================
    // FORMATEAR TOKEN DE AUTENTICACION
    // ==========================================

    private fun prepararToken(token: String?): String? {

        val valor = token?.trim()

        if (valor.isNullOrBlank()) {

            return null
        }

        val tokenLimpio =
            if (valor.startsWith(
                    "Bearer ",
                    ignoreCase = true
                )
            ) {

                valor.substring(7).trim()

            } else {

                valor
            }

        if (tokenLimpio.isBlank()) {

            return null
        }

        return "Bearer $tokenLimpio"
    }

    // ==========================================
    // CONFIGURAR SESION DEL CLIENTE
    // ==========================================

    fun configurarSesion(
        token: String?,
        esInvitado: Boolean
    ) {

        val nuevoToken =
            if (esInvitado) {

                null

            } else {

                prepararToken(token)
            }

        if (nuevoToken == tokenActual) {

            if (
                nuevoToken != null &&
                !favoritosCargados &&
                !cargando &&
                !procesando
            ) {

                cargarFavoritos()
            }

            return
        }

        limpiarFavoritos()

        tokenActual = nuevoToken

        if (nuevoToken != null) {

            cargarFavoritos()
        }
    }

    // ==========================================
    // CARGAR FAVORITOS DESDE PHP
    // ==========================================

    fun cargarFavoritos() {

        val token = tokenActual ?: return

        if (cargando || procesando) return

        val version = versionSesion

        cargando = true

        mensajeError = null

        trabajo = viewModelScope.launch {

            try {

                consultarFavoritos(
                    token = token,
                    version = version
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                if (version == versionSesion) {

                    mensajeError =
                        "No se pudieron cargar los favoritos. Comprueba tu conexión."
                }

            } finally {

                if (version == versionSesion) {

                    cargando = false
                }
            }
        }
    }

    // ==========================================
    // CONSULTAR LISTADO DE FAVORITOS
    // ==========================================

    private suspend fun consultarFavoritos(
        token: String,
        version: Long
    ): Boolean {

        val respuesta =
            RetrofitClient.api.listarFavoritos(
                token = token
            )

        if (version != versionSesion) {

            return false
        }

        val cuerpo = respuesta.body()

        if (
            respuesta.isSuccessful &&
            cuerpo?.status == "success"
        ) {

            favoritos = cuerpo.favoritos.orEmpty()

            idsFavoritos = favoritos
                .map { it.id_platillo }
                .toSet()

            favoritosCargados = true

            return true
        }

        favoritosCargados = false

        mensajeError =
            cuerpo?.message
                ?: obtenerError(
                    respuesta,
                    "No se pudieron obtener los favoritos."
                )

        comprobarSesionExpirada(respuesta.code())

        return false
    }

    // ==========================================
    // AGREGAR O QUITAR FAVORITO
    // ==========================================

    fun alternarFavorito(idPlatillo: Int) {

        if (idPlatillo <= 0) return

        val token = tokenActual

        // LOS INVITADOS NO PUEDEN GUARDAR FAVORITOS

        if (token == null) {

            requiereIniciarSesion = true

            return
        }

        // EVITAR PULSACIONES DUPLICADAS

        if (procesando || cargando) return

        // EVITAR OPERAR SIN CONOCER EL ESTADO REAL

        if (!favoritosCargados) {

            cargarFavoritos()

            return
        }

        val quitarFavorito = esFavorito(idPlatillo)

        val version = versionSesion

        procesando = true

        platilloProcesando = idPlatillo

        mensajeError = null

        mensaje = null

        trabajo = viewModelScope.launch {

            try {

                val respuesta =
                    if (quitarFavorito) {

                        RetrofitClient.api.eliminarFavorito(
                            token = token,
                            request = EliminarFavoritoRequest(
                                id_platillo = idPlatillo
                            )
                        )

                    } else {

                        RetrofitClient.api.agregarFavorito(
                            token = token,
                            request = CrearFavoritoRequest(
                                id_platillo = idPlatillo
                            )
                        )
                    }

                if (version != versionSesion) {

                    return@launch
                }

                val cuerpo = respuesta.body()

                if (
                    respuesta.isSuccessful &&
                    cuerpo?.status == "success"
                ) {

                    // ACTUALIZAR EL CORAZON

                    if (quitarFavorito) {

                        idsFavoritos =
                            idsFavoritos - idPlatillo

                        favoritos = favoritos.filter {

                            it.id_platillo != idPlatillo
                        }

                        mensaje =
                            "Platillo quitado de favoritos."

                    } else {

                        idsFavoritos =
                            idsFavoritos + idPlatillo

                        mensaje =
                            "Platillo agregado a favoritos."
                    }

                    // SINCRONIZAR CON MYSQL

                    favoritosCargados = false

                    consultarFavoritos(
                        token = token,
                        version = version
                    )

                } else {

                    mensajeError =
                        cuerpo?.message
                            ?: obtenerError(
                                respuesta,
                                "No se pudo actualizar el favorito."
                            )

                    comprobarSesionExpirada(
                        respuesta.code()
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                if (version == versionSesion) {

                    favoritosCargados = false

                    mensajeError =
                        "No se pudo confirmar la operación. Actualiza tus favoritos."
                }

            } finally {

                if (version == versionSesion) {

                    procesando = false

                    platilloProcesando = null
                }
            }
        }
    }

    // ==========================================
    // COMPROBAR SESION EXPIRADA
    // ==========================================

    private fun comprobarSesionExpirada(
        codigo: Int
    ) {

        if (codigo == 401) {

            tokenActual = null

            favoritos = emptyList()

            idsFavoritos = emptySet()

            favoritosCargados = false

            mensaje = null

            requiereIniciarSesion = true
        }
    }

    // ==========================================
    // OBTENER MENSAJE DE ERROR DEL SERVIDOR
    // ==========================================

    private fun obtenerError(
        respuesta: Response<*>,
        mensajePredeterminado: String
    ): String {

        val mensajeServidor = try {

            val contenido =
                respuesta.errorBody()?.string()

            if (!contenido.isNullOrBlank()) {

                JSONObject(contenido)
                    .optString("message")
                    .takeIf { it.isNotBlank() }

            } else {

                null
            }

        } catch (e: Exception) {

            null
        }

        return mensajeServidor ?: when (
            respuesta.code()
        ) {

            400 ->
                "Los datos enviados no son válidos."

            401 ->
                "Tu sesión ha expirado. Inicia sesión nuevamente."

            403 ->
                "Esta función está disponible para clientes."

            404 ->
                "El platillo ya no existe."

            409 ->
                "El platillo no está disponible."

            500 ->
                "Ocurrió un error en el servidor."

            else ->
                mensajePredeterminado
        }
    }

    // ==========================================
    // CERRAR AVISO DE INICIO DE SESION
    // ==========================================

    fun cerrarAvisoInicioSesion() {

        requiereIniciarSesion = false
    }

    // ==========================================
    // LIMPIAR MENSAJES
    // ==========================================

    fun limpiarMensajes() {

        mensaje = null

        mensajeError = null
    }

    // ==========================================
    // LIMPIAR FAVORITOS AL CERRAR SESION
    // ==========================================

    fun limpiarFavoritos() {

        versionSesion++

        trabajo?.cancel()

        trabajo = null

        tokenActual = null

        favoritos = emptyList()

        idsFavoritos = emptySet()

        cargando = false

        favoritosCargados = false

        procesando = false

        platilloProcesando = null

        mensajeError = null

        mensaje = null

        requiereIniciarSesion = false
    }
}
