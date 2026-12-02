package com.example.wsanrdoid.data.model

/**
 * ============================================================
 * TU MENU
 * MODELOS DE PREFERENCIAS DE NOTIFICACIONES
 * ============================================================
 *
 * Modelos utilizados para consultar y actualizar las
 * preferencias de suscripcion a promociones por correo
 * electronico.
 *
 * Endpoints relacionados:
 *
 * GET:
 * notificacion/preferencias.php
 *
 * POST:
 * notificacion/actualizar_preferencias.php
 *
 * Base de datos:
 * preferencias_notificaciones
 *
 * ============================================================
 */


/**
 * Representa las preferencias de notificaciones
 * de un cliente registrado.
 */
data class PreferenciasNotificaciones(

    val id_usuario: Int,

    val recibir_promociones: Int,

    val fecha_consentimiento: String? = null,

    val fecha_cancelacion: String? = null

) {

    /**
     * Indica si el cliente ha activado
     * la recepcion de promociones.
     */
    val estaSuscrito: Boolean
        get() = recibir_promociones == 1


    /**
     * Indica si el cliente tiene desactivada
     * la recepcion de promociones.
     */
    val estaDesuscrito: Boolean
        get() = recibir_promociones == 0


    /**
     * Comprueba que el estado recibido
     * desde el servidor sea valido.
     */
    val estadoValido: Boolean
        get() = recibir_promociones == 0 ||
                recibir_promociones == 1


    /**
     * Indica si existe una fecha de consentimiento.
     */
    val tieneConsentimiento: Boolean
        get() = !fecha_consentimiento.isNullOrBlank()


    /**
     * Indica si existe una fecha de cancelacion.
     */
    val tieneCancelacion: Boolean
        get() = !fecha_cancelacion.isNullOrBlank()


    /**
     * Indica si existe una suscripcion activa
     * con consentimiento registrado.
     */
    val tieneSuscripcionActiva: Boolean
        get() = estaSuscrito &&
                tieneConsentimiento &&
                !tieneCancelacion


    /**
     * Devuelve el estado de la suscripcion
     * en un formato legible para la interfaz.
     */
    val estadoVisible: String
        get() = when {

            !estadoValido ->
                "Estado desconocido"

            estaSuscrito ->
                "Suscripción activada"

            else ->
                "Suscripción desactivada"
        }
}


/**
 * ============================================================
 * RESPUESTA DE CONSULTA DE PREFERENCIAS
 * ============================================================
 *
 * Endpoint:
 * GET notificacion/preferencias.php
 */
data class PreferenciasNotificacionesResponse(

    val status: String,

    val message: String? = null,

    val preferencias: PreferenciasNotificaciones? = null

) {

    /**
     * Indica si el servidor informa que la
     * consulta se realizo correctamente.
     */
    val esExitosa: Boolean
        get() = status.equals(
            "success",
            ignoreCase = true
        )
}


/**
 * ============================================================
 * SOLICITUD DE ACTUALIZACION DE PREFERENCIAS
 * ============================================================
 *
 * Endpoint:
 * POST notificacion/actualizar_preferencias.php
 *
 * Valores permitidos:
 *
 * 0 = Desactivar suscripcion
 * 1 = Activar suscripcion
 *
 * No se envia el id_usuario porque el servidor
 * identifica al cliente mediante su token.
 */
data class ActualizarPreferenciasNotificacionesRequest(

    val recibir_promociones: Int

) {

    /**
     * Impide construir una solicitud con
     * valores diferentes de cero o uno.
     */
    init {

        require(
            recibir_promociones == 0 ||
                    recibir_promociones == 1
        ) {
            "El valor de recibir_promociones debe ser 0 o 1."
        }
    }


    companion object {

        /**
         * Construye una solicitud para activar
         * la recepcion de promociones.
         */
        fun activar(): ActualizarPreferenciasNotificacionesRequest {

            return ActualizarPreferenciasNotificacionesRequest(
                recibir_promociones = 1
            )
        }


        /**
         * Construye una solicitud para desactivar
         * la recepcion de promociones.
         */
        fun desactivar(): ActualizarPreferenciasNotificacionesRequest {

            return ActualizarPreferenciasNotificacionesRequest(
                recibir_promociones = 0
            )
        }


        /**
         * Construye una solicitud a partir
         * de un valor booleano.
         *
         * Utilizado principalmente con Switch
         * de Jetpack Compose.
         */
        fun desdeEstado(
            activado: Boolean
        ): ActualizarPreferenciasNotificacionesRequest {

            return ActualizarPreferenciasNotificacionesRequest(

                recibir_promociones = if (activado) {
                    1
                } else {
                    0
                }
            )
        }
    }
}


/**
 * ============================================================
 * RESPUESTA DE ACTUALIZACION DE PREFERENCIAS
 * ============================================================
 *
 * Endpoint:
 * POST notificacion/actualizar_preferencias.php
 */
data class ActualizarPreferenciasNotificacionesResponse(

    val status: String,

    val message: String? = null,

    val preferencias: PreferenciasNotificaciones? = null

) {

    /**
     * Indica si el servidor informa que la
     * actualizacion se realizo correctamente.
     */
    val esExitosa: Boolean
        get() = status.equals(
            "success",
            ignoreCase = true
        )
}