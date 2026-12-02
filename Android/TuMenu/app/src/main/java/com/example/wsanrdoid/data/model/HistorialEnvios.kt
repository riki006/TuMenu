package com.example.wsanrdoid.data.model

data class HistorialEnvio(
    val id_envio: Int,
    val id_promocion: Int,
    val id_usuario: Int,
    val titulo_promocion: String? = null,
    val nombre_usuario: String? = null,
    val correo_destino: String,
    val asunto: String,
    val estado: String,
    val intentos: Int,
    val mensaje_error: String? = null,
    val fecha_envio: String? = null,
    val ultimo_intento: String? = null,
    val fecha_creacion: String? = null,
    val fecha_actualizacion: String? = null
) {

    val esEnviado: Boolean
        get() = estado == "enviado"

    val esFallido: Boolean
        get() = estado == "fallido"

    val esPendiente: Boolean
        get() = estado == "pendiente"

    val esProcesando: Boolean
        get() = estado == "procesando"

    val esCancelado: Boolean
        get() = estado == "cancelado"

    val estadoVisible: String
        get() = when (estado) {
            "enviado" -> "Aceptado por SMTP"
            "fallido" -> "Fallido"
            "pendiente" -> "Pendiente"
            "procesando" -> "Procesando"
            "cancelado" -> "Cancelado"
            else -> "Desconocido"
        }

    val nombreVisible: String
        get() = nombre_usuario
            ?.takeIf { it.isNotBlank() }
            ?: "Cliente #$id_usuario"

    val promocionVisible: String
        get() = titulo_promocion
            ?.takeIf { it.isNotBlank() }
            ?: asunto
}

data class EstadisticasHistorialEnvios(
    val total: Int,
    val enviados: Int,
    val fallidos: Int,
    val pendientes: Int,
    val procesando: Int,
    val cancelados: Int,
    val total_intentos: Int
)

data class FiltrosHistorialEnvios(
    val buscar: String = "",
    val estado: String = "todos",
    val id_promocion: Int? = null
)

data class PaginacionHistorialEnvios(
    val pagina: Int,
    val limite: Int,
    val total_registros: Int,
    val total_paginas: Int,
    val tiene_anterior: Boolean,
    val tiene_siguiente: Boolean
)

data class HistorialEnviosResponse(
    val status: String,
    val message: String? = null,
    val estadisticas: EstadisticasHistorialEnvios? = null,
    val filtros: FiltrosHistorialEnvios? = null,
    val paginacion: PaginacionHistorialEnvios? = null,
    val historial: List<HistorialEnvio>? = null
) {

    val esExitosa: Boolean
        get() = status.equals(
            "success",
            ignoreCase = true
        )
}