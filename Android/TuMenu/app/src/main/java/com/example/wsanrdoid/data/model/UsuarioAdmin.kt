
package com.example.wsanrdoid.data.model

// ==========================================
// MODELO DE USUARIO PARA EL ADMINISTRADOR
// ==========================================

data class UsuarioAdmin(
    val id_usuario: Int,
    val nombre: String,
    val correo: String,
    val rol: String,
    val foto_perfil: String? = null
)

// ==========================================
// RESPUESTA DEL LISTADO DE USUARIOS
// ==========================================

data class UsuariosAdminResponse(
    val status: String,
    val message: String?,
    val usuarios: List<UsuarioAdmin>?
)
