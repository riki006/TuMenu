package com.example.wsanrdoid.data.model

// ==========================================
// MODELO DE PLATILLO FAVORITO
// ==========================================

data class Favorito(

    val id_favorito: Int,

    val fecha_registro: String? = null,

    val id_platillo: Int,

    val id_categoria: Int,

    val categoria: String?,

    val nombre: String,

    val descripcion: String?,

    val precio: String,

    val imagen: String?,

    val disponible: Int,

    val destacado: Int

) {

    // CONVERTIR FAVORITO EN PLATILLO
    // PARA REUTILIZAR EL DETALLE DEL MENU

    fun aPlatillo(): Platillo {

        return Platillo(
            id_platillo = id_platillo,
            id_categoria = id_categoria,
            categoria = categoria,
            nombre = nombre,
            descripcion = descripcion,
            precio = precio,
            imagen = imagen,
            disponible = disponible,
            destacado = destacado
        )
    }
}

// ==========================================
// RESPUESTA DEL LISTADO DE FAVORITOS
// ==========================================

data class FavoritosResponse(

    val status: String,

    val message: String? = null,

    val total: Int = 0,

    val favoritos: List<Favorito>? = null
)

// ==========================================
// SOLICITUD PARA AGREGAR FAVORITO
// ==========================================

data class CrearFavoritoRequest(

    val id_platillo: Int
)

// ==========================================
// SOLICITUD PARA ELIMINAR FAVORITO
// ==========================================

data class EliminarFavoritoRequest(

    val id_platillo: Int
)

// ==========================================
// RESPUESTA AL AGREGAR O ELIMINAR
// ==========================================

data class FavoritoOperacionResponse(

    val status: String,

    val message: String? = null,

    val id_platillo: Int? = null,

    val es_favorito: Boolean? = null
)
