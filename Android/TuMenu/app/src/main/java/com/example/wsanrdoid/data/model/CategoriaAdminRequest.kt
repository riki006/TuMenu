package com.example.wsanrdoid.data.model

// ==========================================
// CREAR CATEGORIA
// ==========================================

data class CrearCategoriaRequest(
    val nombre: String,
    val descripcion: String,
    val imagen: String
)

// ==========================================
// ACTUALIZAR CATEGORIA
// ==========================================

data class ActualizarCategoriaRequest(
    val id_categoria: Int,
    val nombre: String,
    val descripcion: String,
    val imagen: String
)

// ==========================================
// ELIMINAR CATEGORIA
// ==========================================

data class EliminarCategoriaRequest(
    val id_categoria: Int
)

// ==========================================
// RESPUESTA DE ADMINISTRACION
// ==========================================

data class CategoriaAdminResponse(
    val status: String,
    val message: String?,
    val id_categoria: Int? = null
)

// ==========================================
// RESPUESTA DE SUBIDA DE IMAGEN
// ==========================================

data class SubirImagenCategoriaResponse(
    val status: String,
    val message: String? = null,
    val imagen: String? = null
)
