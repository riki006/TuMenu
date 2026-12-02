package com.example.wsanrdoid.data.model

data class EnviarPromocionRequest(
    val id_promocion: Int,
    val confirmar_envio: Boolean = false,
    val limite: Int = 1
) {
    init {
        require(id_promocion > 0)
        require(limite in 1..5)
    }
}

data class ResumenEnvioPromocion(
    val total_suscritos: Int,
    val disponibles: Int,
    val enviados_previamente: Int,
    val fallidos_previamente: Int,
    val pendientes_revision: Int,
    val cancelados_previamente: Int
)

data class ResultadoIndividualEnvio(
    val id_envio: Int,
    val id_usuario: Int,
    val estado: String,
    val message: String? = null
)

data class EnviarPromocionResponse(
    val status: String,
    val message: String? = null,
    val modo: String? = null,
    val id_promocion: Int? = null,
    val titulo: String? = null,
    val limite: Int? = null,
    val procesados: Int = 0,
    val enviados: Int = 0,
    val fallidos: Int = 0,
    val cancelados: Int = 0,
    val omitidos: Int = 0,
    val interrumpido: Boolean = false,
    val resumen: ResumenEnvioPromocion? = null,
    val resultados: List<ResultadoIndividualEnvio>? = null
) {
    val esExitosa: Boolean
        get() = status.equals("success", ignoreCase = true)

    val esSimulacion: Boolean
        get() = modo == "simulacion"

    val esEnvio: Boolean
        get() = modo == "envio"

    val tieneDisponibles: Boolean
        get() = (resumen?.disponibles ?: 0) > 0
}