
<?php

require_once __DIR__ . '/../auth.php';

header('Content-Type: application/json; charset=utf-8');

// ==========================================
// RESPUESTAS JSON
// ==========================================

function responder($codigo, $datos) {

    http_response_code($codigo);

    echo json_encode(
        $datos,
        JSON_UNESCAPED_UNICODE |
        JSON_UNESCAPED_SLASHES
    );

    exit;
}

// ==========================================
// VERIFICAR METODO
// ==========================================

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {

    responder(405, [
        "status" => "error",
        "message" => "Método no permitido"
    ]);
}

// ==========================================
// VERIFICAR ADMINISTRADOR
// ==========================================

verificarAdmin($db);

// ==========================================
// VALIDAR ARCHIVO RECIBIDO
// ==========================================

if (
    !isset($_FILES['imagen']) ||
    !is_array($_FILES['imagen'])
) {

    responder(400, [
        "status" => "error",
        "message" => "Selecciona una imagen"
    ]);
}

$archivo = $_FILES['imagen'];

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
        "message" => "Archivo no válido"
    ]);
}

// ==========================================
// VERIFICAR ERRORES DE SUBIDA
// ==========================================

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
        "message" => "No se pudo recibir la imagen"
    ]);
}

$archivoTemporal = $archivo['tmp_name'];

if (!is_uploaded_file($archivoTemporal)) {

    responder(400, [
        "status" => "error",
        "message" => "Archivo no válido"
    ]);
}

// ==========================================
// TAMAÑO MAXIMO: 5 MB
// ==========================================

$tamanoMaximo = 5 * 1024 * 1024;

$tamanoReal = filesize($archivoTemporal);

if (
    $tamanoReal === false ||
    $tamanoReal <= 0
) {

    responder(400, [
        "status" => "error",
        "message" => "La imagen está vacía"
    ]);
}

if ($tamanoReal > $tamanoMaximo) {

    responder(413, [
        "status" => "error",
        "message" => "La imagen no puede superar los 5 MB"
    ]);
}

// ==========================================
// FORMATOS PERMITIDOS
// ==========================================

$formatosPermitidos = [
    'image/jpeg' => 'jpg',
    'image/png' => 'png',
    'image/webp' => 'webp'
];

try {

    $finfo = new finfo(FILEINFO_MIME_TYPE);

    $tipoMime = $finfo->file($archivoTemporal);

    if (!isset($formatosPermitidos[$tipoMime])) {

        responder(415, [
            "status" => "error",
            "message" => "Solo se permiten imágenes JPG, PNG o WEBP"
        ]);
    }

    // ==========================================
    // COMPROBAR QUE SEA UNA IMAGEN REAL
    // ==========================================

    $informacionImagen = @getimagesize(
        $archivoTemporal
    );

    if (
        $informacionImagen === false ||
        ($informacionImagen['mime'] ?? '') !== $tipoMime
    ) {

        responder(400, [
            "status" => "error",
            "message" => "El archivo no es una imagen válida"
        ]);
    }

    $ancho = $informacionImagen[0];
    $alto = $informacionImagen[1];

    if (
        $ancho <= 0 ||
        $alto <= 0 ||
        $ancho > 6000 ||
        $alto > 6000
    ) {

        responder(400, [
            "status" => "error",
            "message" => "Las dimensiones máximas son 6000 x 6000 píxeles"
        ]);
    }

    // ==========================================
    // CARPETA DE ALMACENAMIENTO
    // ==========================================

    $carpetaDestino =
        __DIR__ . '/../fotos_categorias/';

    if (
        !is_dir($carpetaDestino) ||
        !is_writable($carpetaDestino)
    ) {

        responder(500, [
            "status" => "error",
            "message" => "La carpeta de imágenes no está disponible"
        ]);
    }

    // ==========================================
    // GENERAR NOMBRE UNICO
    // ==========================================

    $extension = $formatosPermitidos[$tipoMime];

    $nombreArchivo =
        bin2hex(random_bytes(16)) .
        '.' .
        $extension;

    $rutaDestino =
        $carpetaDestino . $nombreArchivo;

    // ==========================================
    // GUARDAR IMAGEN
    // ==========================================

    if (
        !move_uploaded_file(
            $archivoTemporal,
            $rutaDestino
        )
    ) {

        responder(500, [
            "status" => "error",
            "message" => "No se pudo guardar la imagen"
        ]);
    }

    // ==========================================
    // RUTA RELATIVA PARA MYSQL
    // ==========================================

    $rutaImagen =
        'fotos_categorias/' . $nombreArchivo;

    responder(201, [
        "status" => "success",
        "message" => "Imagen subida correctamente",
        "imagen" => $rutaImagen
    ]);

} catch (Throwable $e) {

    error_log(
        "Error al subir imagen de categoría: " .
        $e->getMessage()
    );

    responder(500, [
        "status" => "error",
        "message" => "Error al procesar la imagen"
    ]);
}
