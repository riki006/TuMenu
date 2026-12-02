package com.example.wsanrdoid.data.model

data class ActualizarPlatilloRequest(
    val id_platillo: Int,
    val id_categoria: Int,
    val nombre: String,
    val descripcion: String,
    val precio: Double,
    val imagen: String?,
    val disponible: Int,
    val destacado: Int
)

data class ActualizarPlatilloResponse(
    val status: String,
    val message: String?
)