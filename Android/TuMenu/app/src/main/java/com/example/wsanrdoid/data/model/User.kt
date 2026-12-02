package com.example.wsanrdoid.data.model

data class User(
    val id_usuario: Int,
    val nombre: String,
    val correo: String,
    val rol: String,
    val foto_perfil: String? = null,
    val fecha_registro: String? = null
)
