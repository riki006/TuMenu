package com.example.wsanrdoid.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wsanrdoid.data.model.Categoria
import com.example.wsanrdoid.data.model.Platillo
import com.example.wsanrdoid.data.network.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class MenuViewModel : ViewModel() {

    // LISTA DE CATEGORIAS

    var categorias by mutableStateOf<List<Categoria>>(
        emptyList()
    )
        private set

    // LISTA DE PLATILLOS

    var platillos by mutableStateOf<List<Platillo>>(
        emptyList()
    )
        private set

    // ESTADOS DE LA PANTALLA

    var cargando by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    // BUSCADOR

    var busqueda by mutableStateOf("")
        private set

    // CATEGORIA SELECCIONADA

    var categoriaSeleccionada by mutableStateOf<Int?>(null)
        private set

    // DETALLE DEL PLATILLO

    var platilloSeleccionado by mutableStateOf<Platillo?>(null)
        private set

    var cargandoDetalle by mutableStateOf(false)
        private set

    // FILTRAR PLATILLOS

    val platillosFiltrados: List<Platillo>
        get() = platillos.filter { platillo ->

            val coincideCategoria =
                categoriaSeleccionada == null ||
                        platillo.id_categoria == categoriaSeleccionada

            val coincideBusqueda =
                platillo.nombre.contains(
                    busqueda.trim(),
                    ignoreCase = true
                ) ||
                        platillo.descripcion.orEmpty().contains(
                            busqueda.trim(),
                            ignoreCase = true
                        )

            platillo.disponible == 1 &&
                    coincideCategoria &&
                    coincideBusqueda
        }

    // PLATILLOS DESTACADOS

    val platillosDestacados: List<Platillo>
        get() = platillosFiltrados.filter {
            it.destacado == 1
        }

    // CARGAR DATOS AL INICIAR

    init {
        cargarMenu()
    }

    // OBTENER CATEGORIAS Y PLATILLOS

    fun cargarMenu() {

        if (cargando) return

        viewModelScope.launch {

            cargando = true
            mensajeError = null

            try {

                val respuestaCategorias =
                    RetrofitClient.api.listarCategorias()

                val datosCategorias =
                    respuestaCategorias.body()

                if (
                    respuestaCategorias.isSuccessful &&
                    datosCategorias?.status == "success"
                ) {

                    categorias =
                        datosCategorias.categorias.orEmpty()

                } else {

                    mensajeError =
                        datosCategorias?.message
                            ?: "Error al cargar las categorías"
                }

                val respuestaPlatillos =
                    RetrofitClient.api.listarPlatillos()

                val datosPlatillos =
                    respuestaPlatillos.body()

                if (
                    respuestaPlatillos.isSuccessful &&
                    datosPlatillos?.status == "success"
                ) {

                    platillos =
                        datosPlatillos.platillos.orEmpty()

                } else {

                    mensajeError =
                        datosPlatillos?.message
                            ?: "Error al cargar los platillos"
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

    // ACTUALIZAR BUSCADOR

    fun actualizarBusqueda(texto: String) {

        busqueda = texto
    }

    // SELECCIONAR CATEGORIA

    fun seleccionarCategoria(id: Int?) {

        categoriaSeleccionada = id
    }

    // LIMPIAR FILTROS

    fun limpiarFiltros() {

        busqueda = ""
        categoriaSeleccionada = null
    }

    // CONSULTAR DETALLE

    fun abrirDetalle(platillo: Platillo) {

        if (cargandoDetalle) return

        platilloSeleccionado = platillo

        viewModelScope.launch {

            cargandoDetalle = true

            try {

                val response =
                    RetrofitClient.api.detallePlatillo(
                        platillo.id_platillo
                    )

                val resultado = response.body()

                if (
                    response.isSuccessful &&
                    resultado?.status == "success" &&
                    resultado.platillo != null &&
                    platilloSeleccionado?.id_platillo ==
                    platillo.id_platillo
                ) {

                    platilloSeleccionado =
                        resultado.platillo
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                // Se conservan los datos de la lista
                // si falla la consulta del detalle.

            } finally {

                cargandoDetalle = false
            }
        }
    }

    // CERRAR DETALLE

    fun cerrarDetalle() {

        platilloSeleccionado = null
    }
}
