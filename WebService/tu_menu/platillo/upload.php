
<?php

require_once '../auth.php';

header('Content-Type: application/json; charset=utf-8');

// Solo permitir peticiones POST
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {

    http_response_code(405);

    echo json_encode([
        "status" => "error",
        "message" => "Metodo no permitido"
    ]);

    exit;
}

// Solo administradores autenticados
verificarAdmin($db);

// Comprobar que se envio una imagen
if (
    !isset($_FILES['imagen']) ||
    !is_array($_FILES['imagen'])
) {

    http_response_code(400);

    echo json_encode([
        "status" => "error",
        "message" => "No se recibio ninguna imagen"
    ]);

    exit;
}

$archivo = $_FILES['imagen'];

if ($archivo['error'] !== UPLOAD_ERR_OK) {

    http_response_code(400);

    echo json_encode([
        "status" => "error",
        "message" => "Error al recibir la imagen"
    ]);

    exit;
}

// Limite de 5 MB
$tamanoMaximo = 5 * 1024 * 1024;

if ($archivo['size'] > $tamanoMaximo) {

    http_response_code(400);

    echo json_encode([
        "status" => "error",
        "message" => "La imagen supera los 5 MB permitidos"
    ]);

    exit;
}

// Detectar el tipo real del archivo
$finfo = new finfo(FILEINFO_MIME_TYPE);

$tipo = $finfo->file($archivo['tmp_name']);

$tiposPermitidos = [
    'image/jpeg' => 'jpg',
    'image/png' => 'png',
    'image/webp' => 'webp'
];

if (!isset($tiposPermitidos[$tipo])) {

    http_response_code(400);

    echo json_encode([
        "status" => "error",
        "message" => "Solo se permiten imagenes JPG, PNG o WEBP"
    ]);

    exit;
}

// Carpeta de destino
$directorio = __DIR__ . '/../uploads/platillos/';

if (!is_dir($directorio)) {

    if (!mkdir($directorio, 0755, true)) {

        http_response_code(500);

        echo json_encode([
            "status" => "error",
            "message" => "No se pudo crear la carpeta de imagenes"
        ]);

        exit;
    }
}

// Nombre aleatorio para evitar duplicados
$extension = $tiposPermitidos[$tipo];

$nombreArchivo = bin2hex(random_bytes(16)) . '.' . $extension;

$rutaDestino = $directorio . $nombreArchivo;

// Guardar la imagen
if (!move_uploaded_file(
    $archivo['tmp_name'],
    $rutaDestino
)) {

    http_response_code(500);

    echo json_encode([
        "status" => "error",
        "message" => "No se pudo guardar la imagen"
    ]);

    exit;
}

// Ruta que guardaremos en MySQL
$rutaRelativa = 'uploads/platillos/' . $nombreArchivo;

echo json_encode([
    "status" => "success",
    "message" => "Imagen subida correctamente",
    "imagen" => $rutaRelativa
], JSON_UNESCAPED_UNICODE);
