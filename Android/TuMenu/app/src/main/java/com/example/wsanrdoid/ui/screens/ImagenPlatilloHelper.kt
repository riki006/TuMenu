package com.example.wsanrdoid.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream

private const val TAMANO_MAXIMO_IMAGEN = 5 * 1024 * 1024

suspend fun prepararImagenPlatillo(
    context: Context,
    uri: Uri
): MultipartBody.Part = withContext(Dispatchers.IO) {

    val resolver = context.contentResolver

    val tipoMime = resolver.getType(uri)
        ?.lowercase()
        ?: throw IllegalArgumentException(
            "No se pudo identificar el formato de la imagen."
        )

    val extension = when (tipoMime) {
        "image/jpeg" -> "jpg"
        "image/png" -> "png"
        "image/webp" -> "webp"
        else -> throw IllegalArgumentException(
            "Selecciona una imagen JPG, PNG o WEBP."
        )
    }

    resolver.query(
        uri,
        arrayOf(OpenableColumns.SIZE),
        null,
        null,
        null
    )?.use { cursor ->

        if (cursor.moveToFirst()) {

            val columna = cursor.getColumnIndex(
                OpenableColumns.SIZE
            )

            if (columna >= 0 && !cursor.isNull(columna)) {

                val tamano = cursor.getLong(columna)

                if (tamano > TAMANO_MAXIMO_IMAGEN) {
                    throw IllegalArgumentException(
                        "La imagen supera el límite de 5 MB."
                    )
                }
            }
        }
    }

    val datos = resolver.openInputStream(uri)?.use { entrada ->

        val salida = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0

        while (true) {

            val leidos = entrada.read(buffer)

            if (leidos == -1) break

            total += leidos

            if (total > TAMANO_MAXIMO_IMAGEN) {
                throw IllegalArgumentException(
                    "La imagen supera el límite de 5 MB."
                )
            }

            salida.write(buffer, 0, leidos)
        }

        salida.toByteArray()

    } ?: throw IllegalArgumentException(
        "No se pudo abrir la fotografía seleccionada."
    )

    if (datos.isEmpty()) {
        throw IllegalArgumentException(
            "La fotografía seleccionada está vacía."
        )
    }

    val cuerpo = datos.toRequestBody(
        tipoMime.toMediaType()
    )

    MultipartBody.Part.createFormData(
        name = "imagen",
        filename = "platillo.$extension",
        body = cuerpo
    )
}
