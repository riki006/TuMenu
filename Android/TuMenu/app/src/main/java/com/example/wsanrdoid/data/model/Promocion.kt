package com.example.wsanrdoid.data.model

// =====================================================
// MODELO PRINCIPAL DE PROMOCIONES
// =====================================================

data class Promocion(

    val id_promocion: Int,

    val id_platillo: Int? = null,

    val creado_por: Int? = null,

    val nombre_platillo: String? = null,

    val titulo: String,

    val descripcion: String,

    val imagen: String? = null,

    val codigo_promocional: String? = null,

    val condiciones: String? = null,

    val fecha_inicio: String,

    val fecha_fin: String,

    val exclusiva: Int = 0,

    val activa: Int = 1,

    val fecha_creacion: String? = null,

    val fecha_actualizacion: String? = null,

    val estado: String = ""

) {

    // Determinar si la promocion es exclusiva

    val esExclusiva: Boolean
        get() = exclusiva == 1

    // Determinar si la promocion es publica

    val esPublica: Boolean
        get() = exclusiva == 0

    // Determinar si esta activada

    val estaActiva: Boolean
        get() = activa == 1

    // Determinar si esta vigente

    val estaVigente: Boolean
        get() = estado.equals(
            "vigente",
            ignoreCase = true
        )

    // Determinar si esta programada

    val estaProgramada: Boolean
        get() = estado.equals(
            "programada",
            ignoreCase = true
        )

    // Determinar si esta vencida

    val estaVencida: Boolean
        get() = estado.equals(
            "vencida",
            ignoreCase = true
        )

    // Determinar si esta inactiva

    val estaInactiva: Boolean
        get() = activa == 0 ||
                estado.equals(
                    "inactiva",
                    ignoreCase = true
                )

    // Obtener el tipo de promocion

    val tipoPromocion: String
        get() = if (esExclusiva) {
            "Exclusiva"
        } else {
            "Pública"
        }

    // Obtener el estado para mostrar en pantalla

    val estadoVisible: String
        get() = when {

            estaInactiva -> "Inactiva"

            estaVencida -> "Vencida"

            estaProgramada -> "Programada"

            estaVigente -> "Vigente"

            else -> "Desconocido"
        }
}


// =====================================================
// RESPUESTA DEL LISTADO DE PROMOCIONES
// =====================================================

data class PromocionesResponse(

    val status: String,

    val message: String? = null,

    val total: Int = 0,

    val promociones: List<Promocion>? = null
)


// =====================================================
// RESPUESTA DEL DETALLE DE UNA PROMOCION
// =====================================================

data class PromocionDetalleResponse(

    val status: String,

    val message: String? = null,

    val promocion: Promocion? = null
)


// =====================================================
// SOLICITUD PARA CREAR PROMOCION
// =====================================================

data class CrearPromocionRequest(

    val id_platillo: Int? = null,

    val titulo: String,

    val descripcion: String,

    val imagen: String? = null,

    val codigo_promocional: String? = null,

    val condiciones: String? = null,

    val fecha_inicio: String,

    val fecha_fin: String,

    val exclusiva: Int = 0,

    val activa: Int = 1
)


// =====================================================
// RESPUESTA AL CREAR PROMOCION
// =====================================================

data class CrearPromocionResponse(

    val status: String,

    val message: String? = null,

    val id_promocion: Int? = null
)


// =====================================================
// SOLICITUD PARA ACTUALIZAR PROMOCION
// =====================================================

data class ActualizarPromocionRequest(

    val id_promocion: Int,

    val id_platillo: Int? = null,

    val titulo: String,

    val descripcion: String,

    val imagen: String? = null,

    val codigo_promocional: String? = null,

    val condiciones: String? = null,

    val fecha_inicio: String,

    val fecha_fin: String,

    val exclusiva: Int = 0,

    val activa: Int = 1
)


// =====================================================
// RESPUESTA AL ACTUALIZAR PROMOCION
// =====================================================

data class ActualizarPromocionResponse(

    val status: String,

    val message: String? = null,

    val id_promocion: Int? = null
)


// =====================================================
// SOLICITUD PARA ELIMINAR PROMOCION
// =====================================================

data class EliminarPromocionRequest(

    val id_promocion: Int
)


// =====================================================
// RESPUESTA AL ELIMINAR PROMOCION
// =====================================================

data class EliminarPromocionResponse(

    val status: String,

    val message: String? = null,

    val id_promocion: Int? = null,

    val accion: String? = null,

    val eliminada: Boolean = false,

    val total_envios: Int = 0,

    val envios_cancelados: Int = 0
)


// =====================================================
// RESPUESTA AL SUBIR IMAGEN PROMOCIONAL
// =====================================================

data class SubirImagenPromocionResponse(

    val status: String,

    val message: String? = null,

    val imagen: String? = null,

    val nombre_archivo: String? = null,

    val tipo_mime: String? = null,

    val tamano: Long? = null,

    val ancho: Int? = null,

    val alto: Int? = null
)