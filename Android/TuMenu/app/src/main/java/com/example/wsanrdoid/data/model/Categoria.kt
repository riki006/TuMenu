package com.example.wsanrdoid.data.model

data class Categoria(
    val id_categoria: Int,
    val nombre: String,
    val descripcion: String?,
    val imagen: String?
)

data class CategoriaResponse(
    val status: String,
    val message: String? = null,
    val categorias: List<Categoria>? = null
)