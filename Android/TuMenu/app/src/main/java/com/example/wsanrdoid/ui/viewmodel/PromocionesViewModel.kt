package com.example.wsanrdoid.ui.viewmodel

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wsanrdoid.data.model.*
import com.example.wsanrdoid.data.network.RetrofitClient
import com.google.gson.GsonBuilder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class PromocionesViewModel : ViewModel() {

    // ==========================================
    // CONSTANTES
    // ==========================================

    companion object {

        private const val MAXIMO_IMAGEN =
            5 * 1024 * 1024

        private const val MAXIMA_DIMENSION = 6000

        private val PATRON_IMAGEN = Regex(
            "^fotos_promociones/[a-f0-9]{32}\\.(jpg|png|webp)$"
        )
    }

    // ==========================================
    // MODELO INTERNO DE IMAGEN
    // ==========================================

    private data class ImagenPreparada(
        val contenido: ByteArray,
        val tipoMime: String,
        val nombre: String,
        val ancho: Int,
        val alto: Int
    )

    private var imagenPreparada: ImagenPreparada? = null

    private var rutaImagenSubida: String? = null

    // ==========================================
    // LISTADO DE PROMOCIONES
    // ==========================================

    var promociones by mutableStateOf<List<Promocion>>(
        emptyList()
    )
        private set

    var promocionSeleccionada by mutableStateOf<Promocion?>(
        null
    )
        private set

    // ==========================================
    // LISTADO DE PLATILLOS
    // ==========================================

    var platillos by mutableStateOf<List<Platillo>>(
        emptyList()
    )
        private set

    var cargandoPlatillos by mutableStateOf(false)
        private set

    var platillosCargados by mutableStateOf(false)
        private set

    var errorPlatillos by mutableStateOf<String?>(null)
        private set

    // ==========================================
    // ESTADOS GENERALES
    // ==========================================

    var cargando by mutableStateOf(false)
        private set

    var cargandoDetalle by mutableStateOf(false)
        private set

    var procesando by mutableStateOf(false)
        private set

    var promocionesCargadas by mutableStateOf(false)
        private set

    var promocionProcesando by mutableStateOf<Int?>(null)
        private set

    // ==========================================
    // ESTADOS DEL FORMULARIO
    // ==========================================

    var guardandoPromocion by mutableStateOf(false)
        private set

    var guardadoExitoso by mutableStateOf(false)
        private set

    var errorFormulario by mutableStateOf<String?>(null)
        private set

    var mensajeFormulario by mutableStateOf<String?>(null)
        private set

    var idPromocionGuardada by mutableStateOf<Int?>(null)
        private set

    var guardadoSinConfirmar by mutableStateOf(false)
        private set

    // ==========================================
    // ESTADOS DE IMAGEN
    // ==========================================

    var imagenLocal by mutableStateOf<Uri?>(null)
        private set

    var validandoImagen by mutableStateOf(false)
        private set

    var subiendoImagen by mutableStateOf(false)
        private set

    var errorImagen by mutableStateOf<String?>(null)
        private set

    var informacionImagen by mutableStateOf<String?>(null)
        private set

    // ==========================================
    // MENSAJES GENERALES
    // ==========================================

    var mensajeError by mutableStateOf<String?>(null)
        private set

    var mensaje by mutableStateOf<String?>(null)
        private set

    var errorDetalle by mutableStateOf<String?>(null)
        private set

    var requiereIniciarSesion by mutableStateOf(false)
        private set

    // ==========================================
    // BUSQUEDA Y FILTROS
    // ==========================================

    var busqueda by mutableStateOf("")
        private set

    var filtroTipo by mutableStateOf("todas")
        private set

    var filtroEstado by mutableStateOf("todos")
        private set

    // ==========================================
    // CONTROL DE SESION
    // ==========================================

    private var tokenActual: String? = null

    private var modoAdministrador = false

    private var sesionConfigurada = false

    private var versionSesion = 0L

    private var versionDetalle = 0L

    private var versionImagen = 0L

    private var trabajoListado: Job? = null

    private var trabajoDetalle: Job? = null

    private var trabajoOperacion: Job? = null

    private var trabajoPlatillos: Job? = null

    private var trabajoImagen: Job? = null

    // ==========================================
    // SERIALIZACION JSON
    // ==========================================

    private val gsonConNulos = GsonBuilder()
        .serializeNulls()
        .create()

    // ==========================================
    // ESTADISTICAS
    // ==========================================

    val totalPromociones: Int
        get() = promociones.size

    val totalVigentes: Int
        get() = promociones.count {
            it.estaVigente && it.estaActiva
        }

    val totalProgramadas: Int
        get() = promociones.count {
            it.estaProgramada && it.estaActiva
        }

    val totalVencidas: Int
        get() = promociones.count {
            it.estaVencida && it.estaActiva
        }

    val totalInactivas: Int
        get() = promociones.count {
            it.estaInactiva
        }

    val totalPublicas: Int
        get() = promociones.count {
            it.esPublica
        }

    val totalExclusivas: Int
        get() = promociones.count {
            it.esExclusiva
        }

    val totalActivas: Int
        get() = promociones.count {
            it.estaActiva
        }

    val totalNoVigentes: Int
        get() = promociones.count {
            !it.estaVigente || !it.estaActiva
        }

    val ocupado: Boolean
        get() = cargando ||
                cargandoDetalle ||
                procesando ||
                cargandoPlatillos ||
                guardandoPromocion ||
                validandoImagen ||
                subiendoImagen

    // ==========================================
    // LISTADO FILTRADO
    // ==========================================

    val promocionesFiltradas: List<Promocion>
        get() {

            val textoBusqueda = busqueda.trim()

            return promociones.filter { promocion ->

                val coincideBusqueda =
                    textoBusqueda.isBlank() ||
                            promocion.titulo.contains(
                                textoBusqueda,
                                ignoreCase = true
                            ) ||
                            promocion.descripcion.contains(
                                textoBusqueda,
                                ignoreCase = true
                            ) ||
                            promocion.nombre_platillo
                                .orEmpty()
                                .contains(
                                    textoBusqueda,
                                    ignoreCase = true
                                ) ||
                            promocion.codigo_promocional
                                .orEmpty()
                                .contains(
                                    textoBusqueda,
                                    ignoreCase = true
                                )

                val coincideTipo = when (filtroTipo) {

                    "publicas" -> promocion.esPublica

                    "exclusivas" -> promocion.esExclusiva

                    else -> true
                }

                val coincideEstado = when (filtroEstado) {

                    "vigente" ->
                        promocion.estaVigente &&
                                promocion.estaActiva

                    "programada" ->
                        promocion.estaProgramada &&
                                promocion.estaActiva

                    "vencida" ->
                        promocion.estaVencida &&
                                promocion.estaActiva

                    "inactiva" ->
                        promocion.estaInactiva

                    else -> true
                }

                coincideBusqueda &&
                        coincideTipo &&
                        coincideEstado
            }
        }

    val totalFiltradas: Int
        get() = promocionesFiltradas.size

    // ==========================================
    // PREPARAR TOKEN
    // ==========================================

    private fun prepararToken(token: String?): String? {

        val valor = token?.trim()

        if (valor.isNullOrBlank()) {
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

        if (tokenLimpio.isBlank()) {
            return null
        }

        return "Bearer $tokenLimpio"
    }

    // ==========================================
    // CONFIGURAR SESION
    // ==========================================

    fun configurarSesion(
        token: String?,
        esAdministrador: Boolean = false
    ) {

        val tokenPreparado = prepararToken(token)

        if (
            sesionConfigurada &&
            tokenActual == tokenPreparado &&
            modoAdministrador == esAdministrador
        ) {

            if (
                !promocionesCargadas &&
                !cargando &&
                !procesando &&
                !requiereIniciarSesion
            ) {
                cargarPromociones()
            }

            return
        }

        limpiarPromociones()

        tokenActual = tokenPreparado

        modoAdministrador = esAdministrador

        sesionConfigurada = true

        if (
            modoAdministrador &&
            tokenActual == null
        ) {

            requiereIniciarSesion = true

            mensajeError =
                "Debes iniciar sesión como administrador."

            return
        }

        cargarPromociones()
    }

    // ==========================================
    // CARGAR PROMOCIONES
    // ==========================================

    fun cargarPromociones() {

        if (
            !sesionConfigurada ||
            procesando ||
            guardandoPromocion ||
            requiereIniciarSesion ||
            cargando
        ) {
            return
        }

        val token = tokenActual

        val administrador = modoAdministrador

        val version = versionSesion

        if (administrador && token == null) {

            requiereIniciarSesion = true

            mensajeError =
                "Debes iniciar sesión como administrador."

            return
        }

        cargando = true

        promocionesCargadas = false

        mensajeError = null

        trabajoListado = viewModelScope.launch {

            try {

                val respuesta =
                    RetrofitClient.api.listarPromociones(
                        admin = if (administrador) 1 else 0,
                        token = token
                    )

                if (version != versionSesion) {
                    return@launch
                }

                val cuerpo = respuesta.body()

                if (
                    respuesta.isSuccessful &&
                    cuerpo?.status == "success"
                ) {

                    promociones =
                        cuerpo.promociones.orEmpty()

                    promocionesCargadas = true

                } else {

                    promociones = emptyList()

                    promocionesCargadas = false

                    mensajeError =
                        cuerpo?.message
                            ?: obtenerErrorRespuesta(
                                respuesta,
                                "No se pudieron cargar las promociones."
                            )

                    verificarErrorSesion(
                        respuesta.code()
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                if (version == versionSesion) {

                    promociones = emptyList()

                    promocionesCargadas = false

                    mensajeError =
                        "No se pudo conectar con el servidor. Comprueba tu conexión."
                }

            } finally {

                if (version == versionSesion) {
                    cargando = false
                }
            }
        }
    }

    // ==========================================
    // ACTUALIZAR LISTADO
    // ==========================================

    fun actualizarPromociones() {

        if (ocupado) {
            return
        }

        mensaje = null

        mensajeError = null

        cargarPromociones()
    }

    // ==========================================
    // FILTROS
    // ==========================================

    fun cambiarBusqueda(texto: String) {
        busqueda = texto
    }

    fun cambiarFiltroTipo(tipo: String) {

        filtroTipo = when (tipo.lowercase()) {

            "publicas" -> "publicas"

            "exclusivas" -> "exclusivas"

            else -> "todas"
        }
    }

    fun cambiarFiltroEstado(estado: String) {

        filtroEstado = when (estado.lowercase()) {

            "vigente" -> "vigente"

            "programada" -> "programada"

            "vencida" -> "vencida"

            "inactiva" -> "inactiva"

            else -> "todos"
        }
    }

    fun limpiarFiltros() {

        busqueda = ""

        filtroTipo = "todas"

        filtroEstado = "todos"
    }

    // ==========================================
    // CONSULTAR DETALLE
    // ==========================================

    fun abrirDetalle(promocion: Promocion) {

        if (
            !sesionConfigurada ||
            procesando ||
            guardandoPromocion ||
            requiereIniciarSesion
        ) {
            return
        }

        versionDetalle++

        trabajoDetalle?.cancel()

        val version = versionSesion

        val detalleActual = versionDetalle

        val token = tokenActual

        val administrador = modoAdministrador

        promocionSeleccionada = promocion

        cargandoDetalle = true

        errorDetalle = null

        trabajoDetalle = viewModelScope.launch {

            try {

                val respuesta =
                    RetrofitClient.api.detallePromocion(
                        idPromocion = promocion.id_promocion,
                        admin = if (administrador) 1 else 0,
                        token = token
                    )

                if (
                    version != versionSesion ||
                    detalleActual != versionDetalle
                ) {
                    return@launch
                }

                val cuerpo = respuesta.body()

                val detalle = cuerpo?.promocion

                if (
                    respuesta.isSuccessful &&
                    cuerpo?.status == "success" &&
                    detalle != null &&
                    detalle.id_promocion ==
                    promocion.id_promocion
                ) {

                    promocionSeleccionada = detalle

                } else {

                    promocionSeleccionada = null

                    errorDetalle =
                        cuerpo?.message
                            ?: obtenerErrorRespuesta(
                                respuesta,
                                "No se pudo consultar la promoción."
                            )

                    verificarErrorSesion(
                        respuesta.code()
                    )

                    if (respuesta.code() == 404) {
                        cargarPromociones()
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                if (
                    version == versionSesion &&
                    detalleActual == versionDetalle
                ) {

                    promocionSeleccionada = null

                    errorDetalle =
                        "No se pudo cargar el detalle de la promoción."
                }

            } finally {

                if (
                    version == versionSesion &&
                    detalleActual == versionDetalle
                ) {
                    cargandoDetalle = false
                }
            }
        }
    }

    fun cerrarDetalle() {

        versionDetalle++

        trabajoDetalle?.cancel()

        trabajoDetalle = null

        promocionSeleccionada = null

        cargandoDetalle = false

        errorDetalle = null
    }

    // ==========================================
    // PREPARAR FORMULARIO
    // ==========================================

    fun prepararFormulario() {

        if (
            procesando ||
            guardandoPromocion ||
            validandoImagen
        ) {
            return
        }

        limpiarFormulario()

        cargarPlatillos()
    }

    // ==========================================
    // CARGAR PLATILLOS
    // ==========================================

    fun cargarPlatillos() {

        if (
            cargandoPlatillos ||
            procesando ||
            guardandoPromocion ||
            requiereIniciarSesion
        ) {
            return
        }

        if (
            !sesionConfigurada ||
            !modoAdministrador
        ) {

            errorPlatillos =
                "No tienes permisos para consultar los platillos."

            return
        }

        val token = tokenActual

        if (token.isNullOrBlank()) {

            requiereIniciarSesion = true

            errorPlatillos =
                "Debes iniciar sesión nuevamente."

            return
        }

        val version = versionSesion

        cargandoPlatillos = true

        platillosCargados = false

        errorPlatillos = null

        trabajoPlatillos = viewModelScope.launch {

            try {

                val respuesta =
                    RetrofitClient.api.listarPlatillos(
                        admin = 1,
                        token = token
                    )

                if (version != versionSesion) {
                    return@launch
                }

                val cuerpo = respuesta.body()

                if (
                    respuesta.isSuccessful &&
                    cuerpo?.status == "success"
                ) {

                    platillos =
                        cuerpo.platillos
                            .orEmpty()
                            .sortedBy {
                                it.nombre.lowercase()
                            }

                    platillosCargados = true

                } else {

                    platillos = emptyList()

                    platillosCargados = false

                    errorPlatillos =
                        cuerpo?.message
                            ?: obtenerErrorRespuesta(
                                respuesta,
                                "No se pudieron cargar los platillos."
                            )

                    verificarErrorSesion(
                        respuesta.code()
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                if (version == versionSesion) {

                    platillos = emptyList()

                    platillosCargados = false

                    errorPlatillos =
                        "No se pudo conectar con el servidor para consultar los platillos."
                }

            } finally {

                if (version == versionSesion) {
                    cargandoPlatillos = false
                }
            }
        }
    }

    // ==========================================
    // SELECCIONAR IMAGEN LOCAL
    // ==========================================

    fun seleccionarImagen(
        context: Context,
        uri: Uri
    ) {

        if (
            guardandoPromocion ||
            procesando ||
            requiereIniciarSesion ||
            guardadoExitoso ||
            guardadoSinConfirmar ||
            !sesionConfigurada ||
            !modoAdministrador
        ) {
            return
        }

        trabajoImagen?.cancel()

        versionImagen++

        val version = versionSesion

        val seleccionActual = versionImagen

        val contexto = context.applicationContext

        validandoImagen = true

        errorImagen = null

        errorFormulario = null

        trabajoImagen = viewModelScope.launch {

            try {

                val archivo = withContext(
                    Dispatchers.IO
                ) {

                    prepararImagenLocal(
                        contexto,
                        uri
                    )
                }

                if (
                    version != versionSesion ||
                    seleccionActual != versionImagen
                ) {
                    return@launch
                }

                imagenPreparada = archivo

                imagenLocal = uri

                rutaImagenSubida = null

                val formato = when (
                    archivo.tipoMime
                ) {

                    "image/jpeg" -> "JPG"

                    "image/png" -> "PNG"

                    else -> "WEBP"
                }

                val peso = String.format(
                    Locale.US,
                    "%.2f",
                    archivo.contenido.size /
                            (1024.0 * 1024.0)
                )

                informacionImagen =
                    "$formato · $peso MB · " +
                            "${archivo.ancho} × ${archivo.alto} px"

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                if (
                    version == versionSesion &&
                    seleccionActual == versionImagen
                ) {

                    errorImagen = if (
                        e is IllegalArgumentException
                    ) {

                        e.message
                            ?: "La imagen no es válida."

                    } else {

                        "No se pudo leer la imagen seleccionada."
                    }
                }

            } finally {

                if (
                    version == versionSesion &&
                    seleccionActual == versionImagen
                ) {

                    validandoImagen = false
                }
            }
        }
    }

    // ==========================================
    // LEER Y VALIDAR IMAGEN
    // ==========================================

    private fun prepararImagenLocal(
        context: Context,
        uri: Uri
    ): ImagenPreparada {

        val contenido = context.contentResolver
            .openInputStream(uri)
            ?.use { entrada ->

                val salida = ByteArrayOutputStream()

                val buffer = ByteArray(8192)

                var total = 0

                while (true) {

                    val cantidad = entrada.read(buffer)

                    if (cantidad == -1) {
                        break
                    }

                    total += cantidad

                    if (total > MAXIMO_IMAGEN) {

                        throw IllegalArgumentException(
                            "La imagen no debe superar los 5 MB."
                        )
                    }

                    salida.write(
                        buffer,
                        0,
                        cantidad
                    )
                }

                salida.toByteArray()

            } ?: throw IllegalArgumentException(
            "No se pudo abrir la imagen."
        )

        if (contenido.isEmpty()) {

            throw IllegalArgumentException(
                "La imagen está vacía."
            )
        }

        val opciones = BitmapFactory.Options().apply {

            inJustDecodeBounds = true
        }

        BitmapFactory.decodeByteArray(
            contenido,
            0,
            contenido.size,
            opciones
        )

        val ancho = opciones.outWidth

        val alto = opciones.outHeight

        val tipoMime = opciones.outMimeType

        val extension = when (tipoMime) {

            "image/jpeg" -> "jpg"

            "image/png" -> "png"

            "image/webp" -> "webp"

            else -> throw IllegalArgumentException(
                "Formato no permitido. Selecciona JPG, PNG o WEBP."
            )
        }

        if (
            ancho <= 0 ||
            alto <= 0
        ) {

            throw IllegalArgumentException(
                "El archivo seleccionado no es una imagen válida."
            )
        }

        if (
            ancho > MAXIMA_DIMENSION ||
            alto > MAXIMA_DIMENSION
        ) {

            throw IllegalArgumentException(
                "La imagen no debe superar los 6000 × 6000 píxeles."
            )
        }

        return ImagenPreparada(
            contenido = contenido,
            tipoMime = tipoMime,
            nombre = "promocion.$extension",
            ancho = ancho,
            alto = alto
        )
    }

    // ==========================================
    // QUITAR IMAGEN LOCAL
    // ==========================================

    fun quitarImagenSeleccionada() {

        if (
            guardandoPromocion ||
            subiendoImagen
        ) {
            return
        }

        limpiarImagenInterna()
    }

    fun limpiarErrorImagen() {
        errorImagen = null
    }

    private fun limpiarImagenInterna() {

        versionImagen++

        trabajoImagen?.cancel()

        trabajoImagen = null

        imagenPreparada = null

        imagenLocal = null

        rutaImagenSubida = null

        validandoImagen = false

        subiendoImagen = false

        errorImagen = null

        informacionImagen = null
    }

    // ==========================================
    // SUBIR IMAGEN AL SERVIDOR
    // ==========================================

    private suspend fun subirImagenPendiente(
        token: String,
        version: Long
    ): String? {

        val archivo = imagenPreparada

        if (archivo == null) {

            errorFormulario =
                "Selecciona nuevamente la imagen."

            return null
        }

        // Reutilizar una subida confirmada si el
        // registro anterior fue rechazado.

        rutaImagenSubida?.let {

            if (PATRON_IMAGEN.matches(it)) {
                return it
            }
        }

        subiendoImagen = true

        errorImagen = null

        try {

            val cuerpoArchivo =
                archivo.contenido.toRequestBody(
                    archivo.tipoMime.toMediaType()
                )

            val parteImagen =
                MultipartBody.Part.createFormData(
                    "imagen",
                    archivo.nombre,
                    cuerpoArchivo
                )

            val respuesta =
                RetrofitClient.api.subirImagenPromocion(
                    token = token,
                    imagen = parteImagen
                )

            if (version != versionSesion) {
                return null
            }

            val cuerpo = respuesta.body()

            val ruta = cuerpo?.imagen

            if (
                respuesta.isSuccessful &&
                cuerpo?.status == "success" &&
                ruta != null &&
                PATRON_IMAGEN.matches(ruta)
            ) {

                rutaImagenSubida = ruta

                return ruta
            }

            val texto = if (
                respuesta.isSuccessful
            ) {

                "El servidor no devolvió una ruta de imagen válida."

            } else {

                cuerpo?.message
                    ?: obtenerErrorRespuesta(
                        respuesta,
                        "No se pudo subir la imagen."
                    )
            }

            errorImagen = texto

            errorFormulario = texto

            verificarErrorSesion(
                respuesta.code()
            )

            return null

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            if (version == versionSesion) {

                errorImagen =
                    "No se pudo confirmar la subida de la imagen."

                errorFormulario =
                    "No se guardó la promoción. Comprueba la conexión e intenta nuevamente."
            }

            return null

        } finally {

            if (version == versionSesion) {
                subiendoImagen = false
            }
        }
    }

    // ==========================================
    // FORMATO DE FECHAS
    // ==========================================

    private fun formatoFecha(): SimpleDateFormat {

        return SimpleDateFormat(
            "yyyy-MM-dd HH:mm:ss",
            Locale.US
        ).apply {

            isLenient = false

            timeZone = TimeZone.getTimeZone(
                "America/El_Salvador"
            )
        }
    }

    private fun convertirFecha(
        valor: String
    ): Date? {

        return try {

            val formato = formatoFecha()

            val fecha = formato.parse(valor)

            if (
                fecha != null &&
                formato.format(fecha) == valor &&
                valor.take(4).toIntOrNull()
                    ?.let { it >= 1000 } == true
            ) {

                fecha

            } else {

                null
            }

        } catch (e: Exception) {

            null
        }
    }

    private fun textoOpcional(
        texto: String?
    ): String? {

        return texto
            ?.trim()
            ?.takeIf {
                it.isNotEmpty()
            }
    }

    // ==========================================
    // VALIDAR FORMULARIO
    // ==========================================

    fun validarFormulario(
        titulo: String,
        descripcion: String,
        idPlatillo: Int?,
        imagen: String?,
        codigoPromocional: String?,
        condiciones: String?,
        fechaInicio: String,
        fechaFin: String,
        exclusiva: Int,
        activa: Int,
        esEdicion: Boolean = false
    ): String? {

        if (titulo.isBlank()) {

            return "Ingresa el título de la promoción."
        }

        if (titulo.trim().length > 150) {

            return "El título no puede superar los 150 caracteres."
        }

        if (descripcion.isBlank()) {

            return "Ingresa la descripción de la promoción."
        }

        if (descripcion.trim().length > 10000) {

            return "La descripción no puede superar los 10000 caracteres."
        }

        if (
            codigoPromocional.orEmpty()
                .trim().length > 50
        ) {

            return "El código promocional no puede superar los 50 caracteres."
        }

        if (
            condiciones.orEmpty()
                .trim().length > 10000
        ) {

            return "Las condiciones no pueden superar los 10000 caracteres."
        }

        if (
            idPlatillo != null &&
            idPlatillo <= 0
        ) {

            return "El platillo seleccionado no es válido."
        }

        if (
            idPlatillo != null &&
            platillosCargados &&
            platillos.none {
                it.id_platillo == idPlatillo
            }
        ) {

            return "El platillo seleccionado ya no se encuentra disponible en el listado."
        }

        if (validandoImagen) {

            return "Espera mientras se valida la imagen."
        }

        val rutaImagen = textoOpcional(imagen)

        if (rutaImagen != null) {

            if (rutaImagen.length > 1000) {

                return "La ruta de la imagen es demasiado larga."
            }

            if (
                !PATRON_IMAGEN.matches(
                    rutaImagen
                )
            ) {

                return "La ruta de la imagen promocional no es válida."
            }
        }

        if (exclusiva !in listOf(0, 1)) {

            return "Selecciona un tipo de promoción válido."
        }

        if (activa !in listOf(0, 1)) {

            return "El estado de activación no es válido."
        }

        val inicio = convertirFecha(
            fechaInicio.trim()
        ) ?: return "Selecciona una fecha y hora de inicio válida."

        val fin = convertirFecha(
            fechaFin.trim()
        ) ?: return "Selecciona una fecha y hora de finalización válida."

        if (!fin.after(inicio)) {

            return "La fecha final debe ser posterior a la fecha inicial."
        }

        if (
            (!esEdicion || activa == 1) &&
            !fin.after(Date())
        ) {

            return if (esEdicion) {

                "Una promoción activa debe tener una fecha final futura."

            } else {

                "La fecha de finalización debe ser futura."
            }
        }

        return null
    }

    // ==========================================
    // VERIFICAR PERMISOS
    // ==========================================

    private fun obtenerTokenFormulario(): String? {

        if (
            ocupado ||
            guardadoExitoso ||
            guardadoSinConfirmar
        ) {
            return null
        }

        if (
            !sesionConfigurada ||
            !modoAdministrador
        ) {

            errorFormulario =
                "No tienes permisos para guardar promociones."

            return null
        }

        val token = tokenActual

        if (
            token.isNullOrBlank() ||
            requiereIniciarSesion
        ) {

            requiereIniciarSesion = true

            errorFormulario =
                "Tu sesión ha expirado. Inicia sesión nuevamente."

            return null
        }

        if (!promocionesCargadas) {

            errorFormulario =
                "Actualiza el listado de promociones antes de guardar."

            return null
        }

        return token
    }

    // ==========================================
    // CREAR PROMOCION
    // ==========================================

    fun crearPromocion(
        titulo: String,
        descripcion: String,
        idPlatillo: Int? = null,
        imagen: String? = null,
        codigoPromocional: String? = null,
        condiciones: String? = null,
        fechaInicio: String,
        fechaFin: String,
        exclusiva: Int = 0,
        activa: Int = 1
    ) {

        guardarPromocionInterna(
            idPromocion = null,
            titulo = titulo,
            descripcion = descripcion,
            idPlatillo = idPlatillo,
            imagen = imagen,
            codigoPromocional = codigoPromocional,
            condiciones = condiciones,
            fechaInicio = fechaInicio,
            fechaFin = fechaFin,
            exclusiva = exclusiva,
            activa = activa
        )
    }

    // ==========================================
    // ACTUALIZAR PROMOCION
    // ==========================================

    fun actualizarPromocion(
        idPromocion: Int,
        titulo: String,
        descripcion: String,
        idPlatillo: Int? = null,
        imagen: String? = null,
        codigoPromocional: String? = null,
        condiciones: String? = null,
        fechaInicio: String,
        fechaFin: String,
        exclusiva: Int = 0,
        activa: Int = 1
    ) {

        guardarPromocionInterna(
            idPromocion = idPromocion,
            titulo = titulo,
            descripcion = descripcion,
            idPlatillo = idPlatillo,
            imagen = imagen,
            codigoPromocional = codigoPromocional,
            condiciones = condiciones,
            fechaInicio = fechaInicio,
            fechaFin = fechaFin,
            exclusiva = exclusiva,
            activa = activa
        )
    }

    // ==========================================
    // PROCESO CENTRAL DE GUARDADO
    // ==========================================

    private fun guardarPromocionInterna(
        idPromocion: Int?,
        titulo: String,
        descripcion: String,
        idPlatillo: Int?,
        imagen: String?,
        codigoPromocional: String?,
        condiciones: String?,
        fechaInicio: String,
        fechaFin: String,
        exclusiva: Int,
        activa: Int
    ) {

        val token = obtenerTokenFormulario()
            ?: return

        val esEdicion = idPromocion != null

        if (idPromocion != null) {

            if (idPromocion <= 0) {

                errorFormulario =
                    "La promoción seleccionada no es válida."

                return
            }

            if (
                promociones.none {
                    it.id_promocion == idPromocion
                }
            ) {

                errorFormulario =
                    "La promoción ya no se encuentra en el listado."

                return
            }
        }

        val error = validarFormulario(
            titulo = titulo,
            descripcion = descripcion,
            idPlatillo = idPlatillo,
            imagen = imagen,
            codigoPromocional = codigoPromocional,
            condiciones = condiciones,
            fechaInicio = fechaInicio,
            fechaFin = fechaFin,
            exclusiva = exclusiva,
            activa = activa,
            esEdicion = esEdicion
        )

        if (error != null) {

            errorFormulario = error

            return
        }

        val version = versionSesion

        iniciarGuardado(idPromocion)

        trabajoOperacion = viewModelScope.launch {

            var recargarListado = false

            var solicitudEnviada = false

            try {

                // Subir la nueva imagen antes de
                // registrar o actualizar.

                val imagenFinal = if (
                    imagenPreparada != null
                ) {

                    subirImagenPendiente(
                        token,
                        version
                    ) ?: return@launch

                } else {

                    textoOpcional(imagen)
                }

                if (version != versionSesion) {
                    return@launch
                }

                if (idPromocion == null) {

                    val solicitud =
                        CrearPromocionRequest(
                            id_platillo = idPlatillo,
                            titulo = titulo.trim(),
                            descripcion = descripcion.trim(),
                            imagen = imagenFinal,
                            codigo_promocional =
                                textoOpcional(codigoPromocional),
                            condiciones =
                                textoOpcional(condiciones),
                            fecha_inicio = fechaInicio.trim(),
                            fecha_fin = fechaFin.trim(),
                            exclusiva = exclusiva,
                            activa = activa
                        )

                    solicitudEnviada = true

                    val respuesta =
                        RetrofitClient.api.crearPromocion(
                            token = token,
                            request = solicitud
                        )

                    if (version != versionSesion) {
                        return@launch
                    }

                    val cuerpo = respuesta.body()

                    val idCreado =
                        cuerpo?.id_promocion

                    if (
                        respuesta.isSuccessful &&
                        cuerpo?.status == "success" &&
                        idCreado != null &&
                        idCreado > 0
                    ) {

                        confirmarGuardado(
                            idPromocion = idCreado,
                            texto = cuerpo.message
                                ?: "Promoción registrada correctamente."
                        )

                        recargarListado = true

                    } else {

                        procesarErrorGuardado(
                            respuesta = respuesta,
                            mensajeServidor = cuerpo?.message,
                            esEdicion = false
                        )
                    }

                } else {

                    val solicitud =
                        ActualizarPromocionRequest(
                            id_promocion = idPromocion,
                            id_platillo = idPlatillo,
                            titulo = titulo.trim(),
                            descripcion = descripcion.trim(),
                            imagen = imagenFinal,
                            codigo_promocional =
                                textoOpcional(codigoPromocional),
                            condiciones =
                                textoOpcional(condiciones),
                            fecha_inicio = fechaInicio.trim(),
                            fecha_fin = fechaFin.trim(),
                            exclusiva = exclusiva,
                            activa = activa
                        )

                    // Conservar todos los valores
                    // nulos requeridos por update.php.

                    val json = gsonConNulos.toJson(
                        solicitud
                    )

                    val requestBody =
                        json.toRequestBody(
                            "application/json; charset=utf-8"
                                .toMediaType()
                        )

                    solicitudEnviada = true

                    val respuesta =
                        RetrofitClient.api.actualizarPromocion(
                            token = token,
                            request = requestBody
                        )

                    if (version != versionSesion) {
                        return@launch
                    }

                    val cuerpo = respuesta.body()

                    if (
                        respuesta.isSuccessful &&
                        cuerpo?.status == "success" &&
                        cuerpo.id_promocion == idPromocion
                    ) {

                        // Actualizar la copia local
                        // antes de recargar el listado.

                        promociones = promociones.map {

                            if (
                                it.id_promocion == idPromocion
                            ) {

                                it.copy(
                                    id_platillo = idPlatillo,
                                    nombre_platillo =
                                        platillos.firstOrNull {
                                                platillo ->
                                            platillo.id_platillo ==
                                                    idPlatillo
                                        }?.nombre,
                                    titulo = titulo.trim(),
                                    descripcion = descripcion.trim(),
                                    imagen = imagenFinal,
                                    codigo_promocional =
                                        textoOpcional(codigoPromocional),
                                    condiciones =
                                        textoOpcional(condiciones),
                                    fecha_inicio = fechaInicio.trim(),
                                    fecha_fin = fechaFin.trim(),
                                    exclusiva = exclusiva,
                                    activa = activa
                                )

                            } else {

                                it
                            }
                        }

                        confirmarGuardado(
                            idPromocion = idPromocion,
                            texto = cuerpo.message
                                ?: "Promoción actualizada correctamente."
                        )

                        if (
                            promocionSeleccionada
                                ?.id_promocion == idPromocion
                        ) {
                            cerrarDetalle()
                        }

                        recargarListado = true

                    } else {

                        procesarErrorGuardado(
                            respuesta = respuesta,
                            mensajeServidor = cuerpo?.message,
                            esEdicion = true
                        )

                        if (respuesta.code() == 404) {

                            recargarListado = true
                        }
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                if (version == versionSesion) {

                    if (solicitudEnviada) {

                        marcarGuardadoSinConfirmar(
                            "No se pudo confirmar el guardado. Revisa el listado antes de volver a intentarlo."
                        )

                    } else {

                        errorFormulario =
                            "No se pudo preparar el guardado de la promoción."
                    }
                }

            } finally {

                if (version == versionSesion) {

                    finalizarGuardado(
                        recargarListado
                    )
                }
            }
        }
    }

    // ==========================================
    // PROCESAR ERROR DE GUARDADO
    // ==========================================

    private fun procesarErrorGuardado(
        respuesta: Response<*>,
        mensajeServidor: String?,
        esEdicion: Boolean
    ) {

        if (
            respuesta.isSuccessful ||
            respuesta.code() >= 500
        ) {

            marcarGuardadoSinConfirmar(
                if (esEdicion) {

                    "No se pudo confirmar la actualización. Revisa el listado antes de volver a editar."

                } else {

                    "No se pudo confirmar el registro. Revisa el listado antes de crear nuevamente la promoción."
                }
            )

        } else {

            errorFormulario =
                mensajeServidor
                    ?: obtenerErrorRespuesta(
                        respuesta,
                        if (esEdicion) {

                            "No se pudo actualizar la promoción."

                        } else {

                            "No se pudo registrar la promoción."
                        }
                    )
        }

        verificarErrorSesion(
            respuesta.code()
        )
    }

    // ==========================================
    // INICIAR GUARDADO
    // ==========================================

    private fun iniciarGuardado(
        idPromocion: Int?
    ) {

        procesando = true

        guardandoPromocion = true

        promocionProcesando = idPromocion

        guardadoExitoso = false

        guardadoSinConfirmar = false

        errorFormulario = null

        mensajeFormulario = null

        idPromocionGuardada = null

        mensaje = null

        mensajeError = null
    }

    // ==========================================
    // CONFIRMAR GUARDADO
    // ==========================================

    private fun confirmarGuardado(
        idPromocion: Int,
        texto: String
    ) {

        idPromocionGuardada = idPromocion

        mensajeFormulario = texto

        mensaje = texto

        errorFormulario = null

        guardadoExitoso = true

        guardadoSinConfirmar = false
    }

    private fun marcarGuardadoSinConfirmar(
        texto: String
    ) {

        errorFormulario = texto

        guardadoExitoso = false

        guardadoSinConfirmar = true

        promocionesCargadas = false
    }

    private fun finalizarGuardado(
        recargarListado: Boolean
    ) {

        guardandoPromocion = false

        procesando = false

        subiendoImagen = false

        promocionProcesando = null

        if (
            recargarListado &&
            !requiereIniciarSesion
        ) {

            cargarPromociones()
        }
    }

    // ==========================================
    // LIMPIAR FORMULARIO
    // ==========================================

    fun limpiarFormulario() {

        if (guardandoPromocion) {
            return
        }

        limpiarImagenInterna()

        guardadoExitoso = false

        guardadoSinConfirmar = false

        errorFormulario = null

        mensajeFormulario = null

        idPromocionGuardada = null
    }

    fun limpiarErrorFormulario() {

        if (!guardadoSinConfirmar) {

            errorFormulario = null
        }
    }

    // ==========================================
    // ELIMINAR PROMOCION
    // ==========================================

    fun eliminarPromocion(
        promocion: Promocion
    ) {

        if (
            ocupado ||
            requiereIniciarSesion ||
            !promocionesCargadas
        ) {
            return
        }

        if (!modoAdministrador) {

            mensajeError =
                "No tienes permisos para eliminar promociones."

            return
        }

        val token = tokenActual

        if (token.isNullOrBlank()) {

            requiereIniciarSesion = true

            mensajeError =
                "Tu sesión ha expirado. Inicia sesión nuevamente."

            return
        }

        if (promocion.id_promocion <= 0) {

            mensajeError =
                "La promoción seleccionada no es válida."

            return
        }

        if (
            promociones.none {

                it.id_promocion ==
                        promocion.id_promocion
            }
        ) {

            mensajeError =
                "La promoción ya no se encuentra en el listado."

            return
        }

        val version = versionSesion

        procesando = true

        promocionProcesando =
            promocion.id_promocion

        mensaje = null

        mensajeError = null

        trabajoOperacion = viewModelScope.launch {

            var recargarListado = false

            try {

                val respuesta =
                    RetrofitClient.api.eliminarPromocion(
                        token = token,
                        request = EliminarPromocionRequest(
                            id_promocion =
                                promocion.id_promocion
                        )
                    )

                if (version != versionSesion) {
                    return@launch
                }

                val cuerpo = respuesta.body()

                if (
                    respuesta.isSuccessful &&
                    cuerpo?.status == "success"
                ) {

                    when {

                        cuerpo.eliminada -> {

                            promociones =
                                promociones.filterNot {

                                    it.id_promocion ==
                                            promocion.id_promocion
                                }

                            mensaje =
                                cuerpo.message
                                    ?: "Promoción eliminada correctamente."
                        }

                        cuerpo.accion.equals(
                            "desactivada",
                            ignoreCase = true
                        ) -> {

                            promociones =
                                promociones.map {

                                    if (
                                        it.id_promocion ==
                                        promocion.id_promocion
                                    ) {

                                        it.copy(
                                            activa = 0,
                                            estado = "inactiva"
                                        )

                                    } else {

                                        it
                                    }
                                }

                            mensaje =
                                cuerpo.message
                                    ?: "La promoción fue desactivada para conservar su historial."
                        }

                        else -> {

                            mensaje =
                                cuerpo.message
                                    ?: "Operación completada. Se actualizará el listado."
                        }
                    }

                    if (
                        promocionSeleccionada
                            ?.id_promocion ==
                        promocion.id_promocion
                    ) {

                        cerrarDetalle()
                    }

                    recargarListado = true

                } else {

                    mensajeError =
                        cuerpo?.message
                            ?: obtenerErrorRespuesta(
                                respuesta,
                                "No se pudo eliminar la promoción."
                            )

                    verificarErrorSesion(
                        respuesta.code()
                    )

                    if (respuesta.code() == 404) {

                        recargarListado = true
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                if (version == versionSesion) {

                    mensajeError =
                        "No se pudo confirmar la eliminación. Actualiza el listado antes de volver a intentarlo."

                    promocionesCargadas = false
                }

            } finally {

                if (version == versionSesion) {

                    procesando = false

                    promocionProcesando = null

                    if (
                        recargarListado &&
                        !requiereIniciarSesion
                    ) {

                        cargarPromociones()
                    }
                }
            }
        }
    }

    // ==========================================
    // VERIFICAR OPERACION
    // ==========================================

    fun estaProcesando(
        idPromocion: Int
    ): Boolean {

        return procesando &&
                promocionProcesando == idPromocion
    }

    // ==========================================
    // ERRORES DE SESION
    // ==========================================

    private fun verificarErrorSesion(
        codigoHttp: Int
    ) {

        if (
            codigoHttp == 401 ||
            (
                    codigoHttp == 403 &&
                            modoAdministrador
                    )
        ) {

            versionSesion++

            tokenActual = null

            requiereIniciarSesion = true

            trabajoListado?.cancel()

            trabajoPlatillos?.cancel()

            trabajoListado = null

            trabajoPlatillos = null

            cerrarDetalle()

            limpiarImagenInterna()

            promociones = emptyList()

            promocionesCargadas = false

            platillos = emptyList()

            platillosCargados = false

            cargando = false

            cargandoPlatillos = false

            procesando = false

            guardandoPromocion = false

            promocionProcesando = null

            val texto = if (
                codigoHttp == 401
            ) {

                "Tu sesión ha expirado. Inicia sesión nuevamente."

            } else {

                "No tienes permisos de administrador."
            }

            mensajeError = texto

            errorFormulario = texto

            errorPlatillos = texto
        }
    }

    // ==========================================
    // LEER ERRORES PHP
    // ==========================================

    private fun obtenerErrorRespuesta(
        respuesta: Response<*>,
        mensajePredeterminado: String
    ): String {

        val mensajeServidor = try {

            val contenido =
                respuesta.errorBody()?.string()

            if (!contenido.isNullOrBlank()) {

                JSONObject(contenido)
                    .optString("message")
                    .takeIf {

                        it.isNotBlank() &&
                                !it.equals(
                                    "null",
                                    ignoreCase = true
                                )
                    }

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
                "Tu sesión ha expirado."

            403 ->
                "No tienes permisos para realizar esta operación."

            404 ->
                "La promoción o el platillo no existe."

            409 ->
                "Existe un conflicto con los datos registrados."

            413 ->
                "La imagen supera el tamaño permitido."

            415 ->
                "El formato de imagen no está permitido."

            500 ->
                "Ocurrió un error interno en el servidor."

            else ->
                "$mensajePredeterminado (HTTP ${respuesta.code()})"
        }
    }

    // ==========================================
    // LIMPIAR MENSAJES
    // ==========================================

    fun limpiarMensajes() {

        mensaje = null

        mensajeError = null

        errorDetalle = null
    }

    fun limpiarMensaje() {
        mensaje = null
    }

    fun limpiarError() {
        mensajeError = null
    }

    // ==========================================
    // LIMPIAR TODAS LAS PROMOCIONES
    // ==========================================

    fun limpiarPromociones() {

        versionSesion++

        versionDetalle++

        trabajoListado?.cancel()

        trabajoDetalle?.cancel()

        trabajoOperacion?.cancel()

        trabajoPlatillos?.cancel()

        trabajoListado = null

        trabajoDetalle = null

        trabajoOperacion = null

        trabajoPlatillos = null

        limpiarImagenInterna()

        promociones = emptyList()

        promocionSeleccionada = null

        platillos = emptyList()

        cargando = false

        cargandoDetalle = false

        cargandoPlatillos = false

        procesando = false

        promocionesCargadas = false

        platillosCargados = false

        promocionProcesando = null

        guardandoPromocion = false

        guardadoExitoso = false

        guardadoSinConfirmar = false

        idPromocionGuardada = null

        mensajeError = null

        mensaje = null

        errorDetalle = null

        errorPlatillos = null

        errorFormulario = null

        mensajeFormulario = null

        requiereIniciarSesion = false

        tokenActual = null

        modoAdministrador = false

        sesionConfigurada = false

        limpiarFiltros()
    }

    // ==========================================
    // LIBERAR RECURSOS
    // ==========================================

    override fun onCleared() {

        limpiarPromociones()

        super.onCleared()
    }
}