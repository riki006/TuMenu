package com.example.wsanrdoid.data.model

data class CrearPlatilloRequest(
    val id_categoria: Int,
    val nombre: String,
    val descripcion: String,
    val precio: Double,
    val imagen: String?,
    val disponible: Int,
    val destacado: Int
)

data class CrearPlatilloResponse(
    val status: String,
    val message: String?,
    val id_platillo: Int?
)
