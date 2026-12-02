<?php

require_once __DIR__ . '/../auth.php';

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');

// =====================================================
// RESPUESTA JSON
// =====================================================

function responder($codigo, $datos) {

    http_response_code($codigo);

    echo json_encode(
        $datos,
        JSON_UNESCAPED_UNICODE |
        JSON_UNESCAPED_SLASHES
    );

    exit;
}

// =====================================================
// VALIDAR METODO HTTP
// =====================================================

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {

    responder(405, [

        "status" => "error",

        "message" => "Metodo no permitido"

    ]);
}

// =====================================================
// PROCESAR SOLICITUD
// =====================================================

try {

    // =================================================
    // VERIFICAR PERMISOS DE ADMINISTRADOR
    // =================================================

    verificarAdmin($db);

    // =================================================
    // VERIFICAR ARCHIVO RECIBIDO
    // =================================================

    if (
        !isset($_FILES['imagen']) ||
        !is_array($_FILES['imagen'])
    ) {

        responder(400, [

            "status" => "error",

            "message" => "No se recibio ninguna imagen"

        ]);
    }

    $archivo = $_FILES['imagen'];

    // =================================================
    // VALIDAR ESTRUCTURA DEL ARCHIVO
    // =================================================

    if (
        !isset(
            $archivo['error'],
            $archivo['tmp_name'],
            $archivo['size']
        ) ||
        !is_int($archivo['error']) ||
        !is_string($archivo['tmp_name']) ||
        !is_int($archivo['size'])
    ) {

        responder(400, [

            "status" => "error",

            "message" => "Archivo no valido"

        ]);
    }

    // =================================================
    // VERIFICAR ERRORES DE CARGA
    // =================================================

    if (
        $archivo['error'] === UPLOAD_ERR_INI_SIZE ||
        $archivo['error'] === UPLOAD_ERR_FORM_SIZE
    ) {

        responder(413, [

            "status" => "error",

            "message" => "La imagen supera el tamaño permitido"

        ]);
    }

    if ($archivo['error'] !== UPLOAD_ERR_OK) {

        responder(400, [

            "status" => "error",

            "message" => "Ocurrio un error al recibir la imagen"

        ]);
    }

    // =================================================
    // VERIFICAR ARCHIVO TEMPORAL
    // =================================================

    $archivoTemporal = $archivo['tmp_name'];

    if (!is_uploaded_file($archivoTemporal)) {

        responder(400, [

            "status" => "error",

            "message" => "El archivo recibido no es valido"

        ]);
    }

    // =================================================
    // VALIDAR TAMAÑO MAXIMO: 5 MB
    // =================================================

    $tamanoMaximo = 5 * 1024 * 1024;

    $tamanoReal = filesize($archivoTemporal);

    if (
        $tamanoReal === false ||
        $tamanoReal <= 0
    ) {

        responder(400, [

            "status" => "error",

            "message" => "La imagen esta vacia o no es valida"

        ]);
    }

    if ($tamanoReal > $tamanoMaximo) {

        responder(413, [

            "status" => "error",

            "message" => "La imagen no debe superar los 5 MB"

        ]);
    }

    // =================================================
    // VALIDAR TIPO MIME REAL
    // =================================================

    $finfo = new finfo(FILEINFO_MIME_TYPE);

    $tipoMime = $finfo->file(
        $archivoTemporal
    );

    $formatosPermitidos = [

        'image/jpeg' => 'jpg',

        'image/png' => 'png',

        'image/webp' => 'webp'

    ];

    if (
        $tipoMime === false ||
        !isset($formatosPermitidos[$tipoMime])
    ) {

        responder(415, [

            "status" => "error",

            "message" =>
                "Formato no permitido. Utilice JPG, PNG o WEBP"

        ]);
    }

    // =================================================
    // VERIFICAR QUE SEA UNA IMAGEN REAL
    // =================================================

    $informacionImagen = @getimagesize(
        $archivoTemporal
    );

    if (
        $informacionImagen === false ||
        !isset($informacionImagen['mime']) ||
        $informacionImagen['mime'] !== $tipoMime
    ) {

        responder(400, [

            "status" => "error",

            "message" => "El archivo no es una imagen valida"

        ]);
    }

    // =================================================
    // VALIDAR DIMENSIONES
    // =================================================

    $ancho = (int) $informacionImagen[0];

    $alto = (int) $informacionImagen[1];

    if (
        $ancho <= 0 ||
        $alto <= 0 ||
        $ancho > 6000 ||
        $alto > 6000
    ) {

        responder(400, [

            "status" => "error",

            "message" =>
                "La imagen no debe superar los 6000 x 6000 pixeles"

        ]);
    }

    // =================================================
    // DIRECTORIO DE ALMACENAMIENTO
    // =================================================

    $directorio = __DIR__ .
        '/../fotos_promociones/';

    if (!is_dir($directorio)) {

        responder(500, [

            "status" => "error",

            "message" =>
                "No existe la carpeta de imagenes promocionales"

        ]);
    }

    if (!is_writable($directorio)) {

        responder(500, [

            "status" => "error",

            "message" =>
                "No hay permisos para guardar la imagen"

        ]);
    }

    // =================================================
    // GENERAR NOMBRE SEGURO Y UNICO
    // =================================================

    $extension = $formatosPermitidos[$tipoMime];

    do {

        $nombreArchivo = bin2hex(
            random_bytes(16)
        ) . '.' . $extension;

        $rutaDestino = $directorio .
            $nombreArchivo;

    } while (file_exists($rutaDestino));

    // =================================================
    // GUARDAR IMAGEN EN EL SERVIDOR
    // =================================================

    if (
        !move_uploaded_file(
            $archivoTemporal,
            $rutaDestino
        )
    ) {

        responder(500, [

            "status" => "error",

            "message" =>
                "No se pudo guardar la imagen promocional"

        ]);
    }

    // =================================================
    // GENERAR RUTA RELATIVA
    // =================================================

    $rutaImagen = 'fotos_promociones/' .
        $nombreArchivo;

    // =================================================
    // RESPUESTA EXITOSA
    // =================================================

    responder(201, [

        "status" => "success",

        "message" =>
            "Imagen promocional subida correctamente",

        "imagen" => $rutaImagen,

        "nombre_archivo" => $nombreArchivo,

        "tipo_mime" => $tipoMime,

        "tamano" => $tamanoReal,

        "ancho" => $ancho,

        "alto" => $alto

    ]);

} catch (Throwable $e) {

    error_log(
        "Error al subir imagen promocional: " .
        $e->getMessage()
    );

    responder(500, [

        "status" => "error",

        "message" =>
            "Error interno al subir la imagen"

    ]);
}