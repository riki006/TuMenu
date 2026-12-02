package com.example.wsanrdoid.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.wsanrdoid.data.model.Favorito
import com.example.wsanrdoid.data.model.Platillo
import com.example.wsanrdoid.ui.viewmodel.FavoritosViewModel
import java.util.Locale

private val FavoritosNaranja = Color(0xFFFF6900)
private val FavoritosCrema = Color(0xFFFDF8F3)
private val FavoritosCafe = Color(0xFF382419)
private val FavoritosGris = Color(0xFFA88D7E)
private val FavoritosClaro = Color(0xFFFFEDDF)
private val FavoritosVerde = Color(0xFF2E9B72)

private const val SERVIDOR_FAVORITOS =
    "http://10.103.237.126/tu_menu/"

// ==========================================
// PANTALLA MIS FAVORITOS
// ==========================================

@Composable
fun FavoritosScreen(
    favoritosViewModel: FavoritosViewModel,
    esInvitado: Boolean,
    onAbrirDetalle: (Platillo) -> Unit,
    onExplorarMenu: () -> Unit,
    onIniciarSesion: () -> Unit
) {

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(FavoritosCrema),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // ENCABEZADO

        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Mis favoritos",
                        fontSize = 30.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = FavoritosCafe
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = "Tus sabores preferidos en un solo lugar",
                        fontSize = 14.sp,
                        color = FavoritosGris
                    )
                }

                if (!esInvitado) {

                    IconButton(
                        onClick = {
                            favoritosViewModel.cargarFavoritos()
                        },
                        enabled =
                            !favoritosViewModel.cargando &&
                                    !favoritosViewModel.procesando,
                        modifier = Modifier.background(
                            FavoritosClaro,
                            CircleShape
                        )
                    ) {

                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Actualizar favoritos",
                            tint = FavoritosNaranja
                        )
                    }
                }
            }
        }

        // USUARIO INVITADO

        if (esInvitado) {

            item {

                EstadoFavoritos(
                    titulo = "¡Guarda tus favoritos!",
                    descripcion =
                        "Inicia sesión o crea una cuenta para guardar los platillos que más te gustan.",
                    textoBoton = "Iniciar sesión",
                    onClick = onIniciarSesion
                )
            }

        } else {

            // CONTADOR DE FAVORITOS

            item {

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = FavoritosClaro
                ) {

                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(
                                    Color.White,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {

                            Icon(
                                Icons.Default.Favorite,
                                contentDescription = null,
                                tint = FavoritosNaranja,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        Spacer(Modifier.width(16.dp))

                        Column {

                            Text(
                                text =
                                    "${favoritosViewModel.totalFavoritos} platillos",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = FavoritosCafe
                            )

                            Text(
                                text = "Guardados en favoritos",
                                fontSize = 13.sp,
                                color = FavoritosGris
                            )
                        }
                    }
                }
            }

            // CARGANDO

            if (favoritosViewModel.cargando) {

                item {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        CircularProgressIndicator(
                            color = FavoritosNaranja
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = "Cargando favoritos...",
                            color = FavoritosGris
                        )
                    }
                }
            }

            // ERROR

            favoritosViewModel.mensajeError?.let { error ->

                item {

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFFE9E5)
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Text(
                                text = error,
                                color = Color(0xFFD84335),
                                textAlign = TextAlign.Center
                            )

                            Spacer(Modifier.height(10.dp))

                            Button(
                                onClick = {
                                    favoritosViewModel.cargarFavoritos()
                                },
                                enabled =
                                    !favoritosViewModel.cargando &&
                                            !favoritosViewModel.procesando,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FavoritosNaranja
                                )
                            ) {

                                Text("Reintentar")
                            }
                        }
                    }
                }
            }

            // LISTADO VACIO

            if (
                favoritosViewModel.favoritosCargados &&
                favoritosViewModel.favoritos.isEmpty() &&
                !favoritosViewModel.cargando &&
                !favoritosViewModel.procesando &&
                favoritosViewModel.mensajeError == null
            ) {

                item {

                    EstadoFavoritos(
                        titulo = "Aún no tienes favoritos",
                        descripcion =
                            "Presiona el corazón de los platillos que más te gusten para encontrarlos aquí.",
                        textoBoton = "Explorar menú",
                        onClick = onExplorarMenu
                    )
                }
            }

            // LISTADO DE PLATILLOS FAVORITOS

            items(
                items = favoritosViewModel.favoritos.distinctBy {
                    it.id_platillo
                },
                key = { it.id_platillo }
            ) { favorito ->

                TarjetaFavorito(
                    favorito = favorito,
                    favoritosViewModel = favoritosViewModel,
                    onAbrirDetalle = {
                        onAbrirDetalle(favorito.aPlatillo())
                    }
                )
            }
        }

        item {

            Spacer(Modifier.height(12.dp))
        }
    }
}

// ==========================================
// TARJETA DE PLATILLO FAVORITO
// ==========================================

@Composable
private fun TarjetaFavorito(
    favorito: Favorito,
    favoritosViewModel: FavoritosViewModel,
    onAbrirDetalle: () -> Unit
) {

    Card(
        onClick = onAbrirDetalle,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            ImagenFavorito(
                imagen = favorito.imagen,
                descripcion = favorito.nombre,
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = favorito.categoria.orEmpty(),
                    color = FavoritosGris,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = favorito.nombre,
                    color = FavoritosCafe,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = PrecioFavorito(favorito.precio),
                    color = FavoritosNaranja,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector =
                            if (favorito.disponible == 1) {
                                Icons.Default.CheckCircle
                            } else {
                                Icons.Default.Close
                            },
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint =
                            if (favorito.disponible == 1) {
                                FavoritosVerde
                            } else {
                                Color.Red
                            }
                    )

                    Spacer(Modifier.width(4.dp))

                    Text(
                        text =
                            if (favorito.disponible == 1) {
                                "Disponible"
                            } else {
                                "No disponible"
                            },
                        color =
                            if (favorito.disponible == 1) {
                                FavoritosVerde
                            } else {
                                Color.Red
                            },
                        fontSize = 11.sp
                    )
                }
            }

            BotonFavorito(
                idPlatillo = favorito.id_platillo,
                favoritosViewModel = favoritosViewModel
            )
        }
    }
}

// ==========================================
// BOTON DE CORAZON REUTILIZABLE
// ==========================================

@Composable
fun BotonFavorito(
    idPlatillo: Int,
    favoritosViewModel: FavoritosViewModel,
    modifier: Modifier = Modifier
) {

    val esFavorito =
        favoritosViewModel.esFavorito(idPlatillo)

    val procesando =
        favoritosViewModel.estaProcesando(idPlatillo)

    IconButton(
        onClick = {
            favoritosViewModel.alternarFavorito(idPlatillo)
        },
        enabled =
            !favoritosViewModel.procesando &&
                    !favoritosViewModel.cargando,
        modifier = modifier
            .size(44.dp)
            .background(
                Color.White,
                CircleShape
            )
    ) {

        if (procesando) {

            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = FavoritosNaranja,
                strokeWidth = 2.dp
            )

        } else {

            Icon(
                imageVector =
                    if (esFavorito) {
                        Icons.Default.Favorite
                    } else {
                        Icons.Default.FavoriteBorder
                    },
                contentDescription =
                    if (esFavorito) {
                        "Quitar de favoritos"
                    } else {
                        "Agregar a favoritos"
                    },
                tint = FavoritosNaranja,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

// ==========================================
// ESTADO VACIO O INVITADO
// ==========================================

@Composable
private fun EstadoFavoritos(
    titulo: String,
    descripcion: String,
    textoBoton: String,
    onClick: () -> Unit
) {

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(
                        FavoritosClaro,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    tint = FavoritosNaranja,
                    modifier = Modifier.size(50.dp)
                )
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = titulo,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = FavoritosCafe,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = descripcion,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                color = FavoritosGris,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FavoritosNaranja
                )
            ) {

                Text(
                    text = textoBoton,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ==========================================
// AVISO PARA USUARIOS INVITADOS
// ==========================================

@Composable
fun AvisoSesionFavoritos(
    onIniciarSesion: () -> Unit,
    onCerrar: () -> Unit
) {

    AlertDialog(
        onDismissRequest = onCerrar,
        containerColor = FavoritosCrema,
        shape = RoundedCornerShape(24.dp),
        icon = {

            Box(
                modifier = Modifier
                    .size(70.dp)
                    .background(
                        FavoritosClaro,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    Icons.Default.Favorite,
                    contentDescription = null,
                    tint = FavoritosNaranja,
                    modifier = Modifier.size(36.dp)
                )
            }
        },
        title = {

            Text(
                text = "¡Guarda tus favoritos!",
                color = FavoritosCafe,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        },
        text = {

            Text(
                text =
                    "Necesitas iniciar sesión o crear una cuenta para guardar tus platillos favoritos.",
                color = FavoritosGris,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
        },
        confirmButton = {

            Button(
                onClick = onIniciarSesion,
                colors = ButtonDefaults.buttonColors(
                    containerColor = FavoritosNaranja
                )
            ) {

                Text("Iniciar sesión")
            }
        },
        dismissButton = {

            TextButton(
                onClick = onCerrar
            ) {

                Text(
                    text = "Ahora no",
                    color = FavoritosNaranja
                )
            }
        }
    )
}

// ==========================================
// IMAGEN DEL FAVORITO
// ==========================================

@Composable
private fun ImagenFavorito(
    imagen: String?,
    descripcion: String,
    modifier: Modifier = Modifier
) {

    val url = UrlImagenFavorito(imagen)

    var imagenCargada by remember(url) {
        mutableStateOf(false)
    }

    Box(
        modifier = modifier.background(FavoritosClaro),
        contentAlignment = Alignment.Center
    ) {

        if (!imagenCargada) {

            Icon(
                Icons.Default.Restaurant,
                contentDescription = null,
                tint = FavoritosNaranja,
                modifier = Modifier.size(36.dp)
            )
        }

        if (url != null) {

            AsyncImage(
                model = url,
                contentDescription = descripcion,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onLoading = {
                    imagenCargada = false
                },
                onSuccess = {
                    imagenCargada = true
                },
                onError = {
                    imagenCargada = false
                }
            )
        }
    }
}

// ==========================================
// CONSTRUIR URL DE IMAGEN
// ==========================================

private fun UrlImagenFavorito(
    imagen: String?
): String? {

    val ruta = imagen?.trim()

    if (
        ruta.isNullOrEmpty() ||
        ruta.equals("null", ignoreCase = true)
    ) {

        return null
    }

    return when {

        ruta.startsWith("http://") ||
                ruta.startsWith("https://") -> {

            ruta
        }

        ruta.startsWith("/tu_menu/") -> {

            "http://10.103.237.126$ruta"
        }

        ruta.startsWith("tu_menu/") -> {

            "http://10.103.237.126/$ruta"
        }

        else -> {

            SERVIDOR_FAVORITOS + ruta.trimStart('/')
        }
    }
}

// ==========================================
// FORMATEAR PRECIO
// ==========================================

private fun PrecioFavorito(
    precio: String
): String {

    val numero = precio.toDoubleOrNull()

    return if (numero != null) {

        "$" + String.format(
            Locale.US,
            "%.2f",
            numero
        )

    } else {

        "$" + precio
    }
}
