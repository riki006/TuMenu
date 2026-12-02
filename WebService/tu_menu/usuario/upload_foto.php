<?php

require_once __DIR__ . '/../auth.php';

header('Content-Type: application/json; charset=utf-8');

function responderError($codigo, $mensaje)
{

    http_response_code($codigo);

    echo json_encode([
        "status" => "error",
        "message" => $mensaje
    ], JSON_UNESCAPED_UNICODE);

    exit;
}

// Eliminar solamente fotografias de perfil validas
function eliminarFotoAnterior($ruta)
{

    if (empty($ruta)) {
        return;
    }

    if (!preg_match(
        '#^fotos_perfil/[a-f0-9]{32}\.(jpg|png|webp)$#D',
        $ruta
    )) {
        return;
    }

    $archivo = __DIR__ . '/../' . $ruta;

    if (is_file($archivo)) {
        @unlink($archivo);
    }
}

// Solo permitir POST
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {

    responderError(
        405,
        "Metodo no permitido"
    );
}

$rutaDestino = null;
$guardadoEnBD = false;

try {

    // Identificar al usuario mediante su token
    $usuario = verificarToken($db);

    $idUsuario = (int) $usuario['id_usuario'];

    // Comprobar que se recibio una imagen
    if (
        !isset($_FILES['imagen']) ||
        !is_array($_FILES['imagen'])
    ) {

        responderError(
            400,
            "No se recibio ninguna imagen"
        );
    }

    $archivo = $_FILES['imagen'];

    if (
        !isset(
            $archivo['error'],
            $archivo['tmp_name'],
            $archivo['size']
        ) ||
        $archivo['error'] !== UPLOAD_ERR_OK ||
        !is_string($archivo['tmp_name']) ||
        !is_uploaded_file($archivo['tmp_name'])
    ) {

        responderError(
            400,
            "Error al recibir la imagen"
        );
    }

    // Limite de 5 MB
    $tamanoMaximo = 5 * 1024 * 1024;

    if (
        $archivo['size'] <= 0 ||
        $archivo['size'] > $tamanoMaximo
    ) {

        responderError(
            400,
            "La imagen debe pesar menos de 5 MB"
        );
    }

    // Detectar el formato real de la imagen
    $finfo = new finfo(FILEINFO_MIME_TYPE);

    $tipo = $finfo->file(
        $archivo['tmp_name']
    );

    $tiposPermitidos = [
        'image/jpeg' => 'jpg',
        'image/png' => 'png',
        'image/webp' => 'webp'
    ];

    if (!isset($tiposPermitidos[$tipo])) {

        responderError(
            400,
            "Solo se permiten imagenes JPG, PNG o WEBP"
        );
    }

    // Comprobar que realmente sea una imagen
    $informacionImagen = @getimagesize(
        $archivo['tmp_name']
    );

    if ($informacionImagen === false) {

        responderError(
            400,
            "El archivo no es una imagen valida"
        );
    }

    // Evitar imagenes excesivamente grandes
    if (
        $informacionImagen[0] > 6000 ||
        $informacionImagen[1] > 6000
    ) {

        responderError(
            400,
            "La imagen tiene dimensiones demasiado grandes"
        );
    }

    // Carpeta de fotografias de perfil
    $directorio = __DIR__ . '/../fotos_perfil/';

    if (!is_dir($directorio)) {

        if (
            !mkdir($directorio, 0755, true) &&
            !is_dir($directorio)
        ) {

            responderError(
                500,
                "No se pudo crear la carpeta de fotografias"
            );
        }
    }

    // Generar un nombre unico
    $extension = $tiposPermitidos[$tipo];

    $nombreArchivo =
        bin2hex(random_bytes(16))
        . '.'
        . $extension;

    $rutaDestino =
        $directorio . $nombreArchivo;

    $rutaRelativa =
        'fotos_perfil/' . $nombreArchivo;

    // Guardar la fotografia
    if (!move_uploaded_file(
        $archivo['tmp_name'],
        $rutaDestino
    )) {

        responderError(
            500,
            "No se pudo guardar la fotografia"
        );
    }

    // Iniciar transaccion
    $db->beginTransaction();

    // Obtener y bloquear el registro del usuario
    $sqlAnterior = "SELECT foto_perfil
                    FROM usuarios
                    WHERE id_usuario = ?
                    FOR UPDATE";

    $stmtAnterior = $db->prepare(
        $sqlAnterior
    );

    $stmtAnterior->execute([
        $idUsuario
    ]);

    $registroAnterior =
        $stmtAnterior->fetch(PDO::FETCH_ASSOC);

    if (!$registroAnterior) {

        throw new RuntimeException(
            "Usuario no encontrado"
        );
    }

    $fotoAnterior =
        $registroAnterior['foto_perfil'];

    // Actualizar la fotografia del usuario
    $sql = "UPDATE usuarios
            SET foto_perfil = ?
            WHERE id_usuario = ?";

    $stmt = $db->prepare($sql);

    $stmt->execute([
        $rutaRelativa,
        $idUsuario
    ]);

    $db->commit();

    $guardadoEnBD = true;

    // Eliminar la fotografia anterior
    eliminarFotoAnterior(
        $fotoAnterior
    );

    echo json_encode([
        "status" => "success",
        "message" => "Foto de perfil actualizada correctamente",
        "foto_perfil" => $rutaRelativa
    ], JSON_UNESCAPED_UNICODE);
} catch (Throwable $e) {

    if ($db->inTransaction()) {
        $db->rollBack();
    }

    // Eliminar el archivo nuevo si no se guardo en MySQL
    if (
        !$guardadoEnBD &&
        $rutaDestino !== null &&
        is_file($rutaDestino)
    ) {

        @unlink($rutaDestino);
    }

    error_log($e->getMessage());

    responderError(
        500,
        "Error al actualizar la foto de perfil"
    );
}
