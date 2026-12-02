package com.example.wsanrdoid.data.network

import com.example.wsanrdoid.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface UserApiService {

    // AUTENTICACION

    @POST("usuario/login.php")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @POST("usuario/create.php")
    suspend fun registrarUsuario(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    @GET("usuario/list.php")
    suspend fun listarUsuarios(
        @Header("Authorization") token: String
    ): Response<UsuariosAdminResponse>

    // PERFIL DEL USUARIO

    @GET("usuario/perfil.php")
    suspend fun obtenerPerfil(
        @Header("Authorization") token: String
    ): Response<PerfilResponse>

    @Multipart
    @POST("usuario/upload_foto.php")
    suspend fun subirFotoPerfil(
        @Header("Authorization") token: String,
        @Part imagen: MultipartBody.Part
    ): Response<FotoPerfilResponse>

    @POST("usuario/delete_foto.php")
    suspend fun eliminarFotoPerfil(
        @Header("Authorization") token: String
    ): Response<FotoPerfilResponse>

    @POST("usuario/actualizar_perfil.php")
    suspend fun actualizarPerfil(
        @Header("Authorization") token: String,
        @Body request: ActualizarPerfilRequest
    ): Response<PerfilResponse>

    @POST("usuario/cambiar_password.php")
    suspend fun cambiarPassword(
        @Header("Authorization") token: String,
        @Body request: CambiarPasswordRequest
    ): Response<CambiarPasswordResponse>

    // CATEGORIAS

    @GET("categoria/list.php")
    suspend fun listarCategorias():
            Response<CategoriaResponse>

    @POST("categoria/create.php")
    suspend fun crearCategoria(
        @Header("Authorization") token: String,
        @Body request: CrearCategoriaRequest
    ): Response<CategoriaAdminResponse>

    @POST("categoria/update.php")
    suspend fun actualizarCategoria(
        @Header("Authorization") token: String,
        @Body request: ActualizarCategoriaRequest
    ): Response<CategoriaAdminResponse>

    @POST("categoria/delete.php")
    suspend fun eliminarCategoria(
        @Header("Authorization") token: String,
        @Body request: EliminarCategoriaRequest
    ): Response<CategoriaAdminResponse>

    @Multipart
    @POST("categoria/upload.php")
    suspend fun subirImagenCategoria(
        @Header("Authorization") token: String,
        @Part imagen: MultipartBody.Part
    ): Response<SubirImagenCategoriaResponse>

    // PLATILLOS

    @GET("platillo/list.php")
    suspend fun listarPlatillos(
        @Query("buscar") buscar: String? = null,
        @Query("id_categoria") idCategoria: Int? = null,
        @Query("destacado") destacado: Int? = null,
        @Query("admin") admin: Int? = null,
        @Header("Authorization") token: String? = null
    ): Response<PlatilloResponse>

    @GET("platillo/details.php")
    suspend fun detallePlatillo(
        @Query("id_platillo") idPlatillo: Int
    ): Response<PlatilloDetalleResponse>

    @POST("platillo/create.php")
    suspend fun crearPlatillo(
        @Header("Authorization") token: String,
        @Body request: CrearPlatilloRequest
    ): Response<CrearPlatilloResponse>

    @POST("platillo/update.php")
    suspend fun actualizarPlatillo(
        @Header("Authorization") token: String,
        @Body request: ActualizarPlatilloRequest
    ): Response<ActualizarPlatilloResponse>

    @POST("platillo/delete.php")
    suspend fun eliminarPlatillo(
        @Header("Authorization") token: String,
        @Body request: EliminarPlatilloRequest
    ): Response<EliminarPlatilloResponse>

    @Multipart
    @POST("platillo/upload.php")
    suspend fun subirImagenPlatillo(
        @Header("Authorization") token: String,
        @Part imagen: MultipartBody.Part
    ): Response<SubirImagenResponse>

    // FAVORITOS

    @GET("favorito/list.php")
    suspend fun listarFavoritos(
        @Header("Authorization") token: String
    ): Response<FavoritosResponse>

    @POST("favorito/create.php")
    suspend fun agregarFavorito(
        @Header("Authorization") token: String,
        @Body request: CrearFavoritoRequest
    ): Response<FavoritoOperacionResponse>

    @POST("favorito/delete.php")
    suspend fun eliminarFavorito(
        @Header("Authorization") token: String,
        @Body request: EliminarFavoritoRequest
    ): Response<FavoritoOperacionResponse>

    // PROMOCIONES

    @GET("promocion/list.php")
    suspend fun listarPromociones(
        @Query("buscar") buscar: String? = null,
        @Query("admin") admin: Int? = null,
        @Header("Authorization") token: String? = null
    ): Response<PromocionesResponse>

    @GET("promocion/details.php")
    suspend fun detallePromocion(
        @Query("id_promocion") idPromocion: Int,
        @Query("admin") admin: Int? = null,
        @Header("Authorization") token: String? = null
    ): Response<PromocionDetalleResponse>

    @POST("promocion/create.php")
    suspend fun crearPromocion(
        @Header("Authorization") token: String,
        @Body request: CrearPromocionRequest
    ): Response<CrearPromocionResponse>

    @POST("promocion/update.php")
    suspend fun actualizarPromocion(
        @Header("Authorization") token: String,
        @Body request: RequestBody
    ): Response<ActualizarPromocionResponse>

    @POST("promocion/delete.php")
    suspend fun eliminarPromocion(
        @Header("Authorization") token: String,
        @Body request: EliminarPromocionRequest
    ): Response<EliminarPromocionResponse>

    @Multipart
    @POST("promocion/upload.php")
    suspend fun subirImagenPromocion(
        @Header("Authorization") token: String,
        @Part imagen: MultipartBody.Part
    ): Response<SubirImagenPromocionResponse>

    // PREFERENCIAS DE NOTIFICACIONES

    @GET("notificacion/preferencias.php")
    suspend fun obtenerPreferenciasNotificaciones(
        @Header("Authorization") token: String
    ): Response<PreferenciasNotificacionesResponse>

    @POST("notificacion/actualizar_preferencias.php")
    suspend fun actualizarPreferenciasNotificaciones(
        @Header("Authorization") token: String,
        @Body request: ActualizarPreferenciasNotificacionesRequest
    ): Response<ActualizarPreferenciasNotificacionesResponse>

    // ENVIO DE PROMOCIONES

    @POST("notificacion/enviar_promocion.php")
    suspend fun enviarPromocion(
        @Header("Authorization") token: String,
        @Body request: EnviarPromocionRequest
    ): Response<EnviarPromocionResponse>

    // HISTORIAL DE ENVIOS

    @GET("notificacion/historial.php")
    suspend fun obtenerHistorialEnvios(
        @Header("Authorization") token: String,
        @Query("buscar") buscar: String? = null,
        @Query("estado") estado: String = "todos",
        @Query("id_promocion") idPromocion: Int? = null,
        @Query("pagina") pagina: Int = 1,
        @Query("limite") limite: Int = 20
    ): Response<HistorialEnviosResponse>

    // CONFIGURACION DEL RESTAURANTE

    @GET("configuracion/details.php")
    suspend fun obtenerConfiguracion():
            Response<ConfiguracionRestauranteResponse>

    @POST("configuracion/update.php")
    suspend fun actualizarConfiguracion(
        @Header("Authorization") token: String,
        @Body request: ActualizarConfiguracionRequest
    ): Response<ConfiguracionRestauranteResponse>
}