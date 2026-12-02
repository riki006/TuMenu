package com.example.wsanrdoid.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wsanrdoid.data.network.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

class EstadisticasAdminViewModel : ViewModel() {

    // ==========================================
    // ESTADISTICAS DEL ADMINISTRADOR
    // ==========================================

    var totalPlatillos by mutableStateOf<Int?>(null)
        private set

    var totalCategorias by mutableStateOf<Int?>(null)
        private set

    var totalUsuarios by mutableStateOf<Int?>(null)
        private set

    var totalDisponibles by mutableStateOf<Int?>(null)
        private set

    // ==========================================
    // ESTADOS DE CARGA Y ERROR
    // ==========================================

    var cargando by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    private var trabajoEstadisticas: Job? = null

    private var tokenActual: String? = null

    // ==========================================
    // CARGAR ESTADISTICAS
    // ==========================================

    fun cargarEstadisticas(token: String) {

        if (token.isBlank()) {

            limpiarEstadisticas()

            mensajeError =
                "No se encontró una sesión válida"

            return
        }

        val tokenAutorizacion = if (
            token.startsWith(
                "Bearer ",
                ignoreCase = true
            )
        ) {
            token
        } else {
            "Bearer $token"
        }

        // Limpiar datos si cambia la sesion

        if (tokenActual != tokenAutorizacion) {

            limpiarEstadisticas()

            tokenActual = tokenAutorizacion
        }

        // Evitar consultas duplicadas

        if (cargando) return

        cargando = true
        mensajeError = null

        trabajoEstadisticas = viewModelScope.launch {

            try {

                // Ejecutar las tres consultas
                // al mismo tiempo

                coroutineScope {

                    val consultaPlatillos = async {

                        RetrofitClient.api.listarPlatillos(
                            admin = 1,
                            token = tokenAutorizacion
                        )
                    }

                    val consultaCategorias = async {

                        RetrofitClient.api.listarCategorias()
                    }

                    val consultaUsuarios = async {

                        RetrofitClient.api.listarUsuarios(
                            token = tokenAutorizacion
                        )
                    }

                    // Obtener respuestas

                    val respuestaPlatillos =
                        consultaPlatillos.await()

                    val respuestaCategorias =
                        consultaCategorias.await()

                    val respuestaUsuarios =
                        consultaUsuarios.await()

                    // Verificar que la sesion
                    // no haya cambiado

                    if (
                        tokenActual != tokenAutorizacion
                    ) return@coroutineScope

                    val errores = mutableListOf<String>()

                    // ==================================
                    // TOTAL DE PLATILLOS
                    // ==================================

                    val datosPlatillos =
                        respuestaPlatillos.body()

                    val platillos =
                        datosPlatillos?.platillos

                    if (
                        respuestaPlatillos.isSuccessful &&
                        datosPlatillos?.status == "success" &&
                        platillos != null
                    ) {

                        val listaPlatillos =
                            platillos.distinctBy {
                                it.id_platillo
                            }

                        totalPlatillos =
                            listaPlatillos.size

                        // ==============================
                        // PLATILLOS DISPONIBLES
                        // ==============================

                        totalDisponibles =
                            listaPlatillos.count {
                                it.disponible == 1
                            }

                    } else {

                        totalPlatillos = null
                        totalDisponibles = null

                        errores.add("platillos")
                    }

                    // ==================================
                    // TOTAL DE CATEGORIAS
                    // ==================================

                    val datosCategorias =
                        respuestaCategorias.body()

                    val categorias =
                        datosCategorias?.categorias

                    if (
                        respuestaCategorias.isSuccessful &&
                        datosCategorias?.status == "success" &&
                        categorias != null
                    ) {

                        totalCategorias =
                            categorias.distinctBy {
                                it.id_categoria
                            }.size

                    } else {

                        totalCategorias = null

                        errores.add("categorías")
                    }

                    // ==================================
                    // TOTAL DE USUARIOS
                    // ==================================

                    val datosUsuarios =
                        respuestaUsuarios.body()

                    val usuarios =
                        datosUsuarios?.usuarios

                    if (
                        respuestaUsuarios.isSuccessful &&
                        datosUsuarios?.status == "success" &&
                        usuarios != null
                    ) {

                        totalUsuarios =
                            usuarios.distinctBy {
                                it.id_usuario
                            }.size

                    } else {

                        totalUsuarios = null

                        errores.add("usuarios")
                    }

                    // ==================================
                    // VERIFICAR ERRORES
                    // ==================================

                    mensajeError = if (
                        errores.isNotEmpty()
                    ) {

                        "No se pudieron cargar los datos de: " +
                                errores.joinToString(", ")

                    } else {

                        null
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                if (
                    tokenActual == tokenAutorizacion
                ) {

                    totalPlatillos = null
                    totalCategorias = null
                    totalUsuarios = null
                    totalDisponibles = null

                    mensajeError =
                        "No se pudo conectar con el servidor"
                }

            } finally {

                if (
                    tokenActual == tokenAutorizacion
                ) {

                    cargando = false
                }
            }
        }
    }

    // ==========================================
    // LIMPIAR ESTADISTICAS
    // ==========================================

    fun limpiarEstadisticas() {

        trabajoEstadisticas?.cancel()

        trabajoEstadisticas = null

        tokenActual = null

        totalPlatillos = null

        totalCategorias = null

        totalUsuarios = null

        totalDisponibles = null

        cargando = false

        mensajeError = null
    }
}
