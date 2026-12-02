package com.example.wsanrdoid.data.model

// ==========================================
// RESPUESTA DEL PERFIL
// ==========================================

data class PerfilResponse(
    val status: String,
    val message: String? = null,
    val user: User? = null
)

// ==========================================
// RESPUESTA DE LA FOTO DE PERFIL
// ==========================================

data class FotoPerfilResponse(
    val status: String,
    val message: String? = null,
    val foto_perfil: String? = null
)

// ==========================================
// ACTUALIZAR INFORMACION PERSONAL
// ==========================================

data class ActualizarPerfilRequest(
    val nombre: String,
    val correo: String,
    val password_actual: String
)

// ==========================================
// CAMBIAR CONTRASENA
// ==========================================

data class CambiarPasswordRequest(
    val password_actual: String,
    val password_nueva: String,
    val confirmar_password: String
)

// ==========================================
// RESPUESTA DEL CAMBIO DE CONTRASENA
// ==========================================

data class CambiarPasswordResponse(
    val status: String,
    val message: String? = null,
    val cerrar_sesion: Boolean = false
)
