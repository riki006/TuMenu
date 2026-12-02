package com.example.wsanrdoid.data.model

data class Platillo(
    val id_platillo: Int,
    val id_categoria: Int,
    val categoria: String?,
    val nombre: String,
    val descripcion: String?,
    val precio: String,
    val imagen: String?,
    val disponible: Int,
    val destacado: Int
)

data class PlatilloResponse(
    val status: String,
    val message: String? = null,
    val platillos: List<Platillo>? = null
)

data class PlatilloDetalleResponse(
    val status: String,
    val message: String? = null,
    val platillo: Platillo? = null
)