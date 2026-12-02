package com.example.wsanrdoid.data.model

data class ConfiguracionRestaurante(
    val id_configuracion: Int,
    val nombre: String,
    val telefono: String?,
    val direccion: String?,
    val horario: String?,
    val descripcion: String?
)

data class ConfiguracionRestauranteResponse(
    val status: String,
    val message: String?,
    val configuracion: ConfiguracionRestaurante?
)

data class ActualizarConfiguracionRequest(
    val nombre: String,
    val telefono: String,
    val direccion: String,
    val horario: String,
    val descripcion: String
)

data class ActualizarConfiguracionResponse(
    val status: String,
    val message: String?
)