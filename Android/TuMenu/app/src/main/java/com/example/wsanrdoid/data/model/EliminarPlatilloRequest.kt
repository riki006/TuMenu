package com.example.wsanrdoid.data.model

data class EliminarPlatilloRequest(
    val id_platillo: Int
)

data class EliminarPlatilloResponse(
    val status: String,
    val message: String?
)