<?php

require_once __DIR__ . '/../auth.php';

header('Content-Type: application/json; charset=utf-8');

// Solo permitir POST
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {

    http_response_code(405);

    echo json_encode([
        "status" => "error",
        "message" => "Metodo no permitido"
    ]);

    exit;
}

try {

    // Verificar la sesion del usuario
    $usuario = verificarToken($db);

    $idUsuario = (int) $usuario['id_usuario'];

    // Iniciar transaccion
    $db->beginTransaction();

    // Consultar la fotografia actual
    $sql = "SELECT foto_perfil
            FROM usuarios
            WHERE id_usuario = ?
            FOR UPDATE";

    $stmt = $db->prepare($sql);

    $stmt->execute([
        $idUsuario
    ]);

    $registro = $stmt->fetch(
        PDO::FETCH_ASSOC
    );

    if (!$registro) {

        $db->rollBack();

        http_response_code(404);

        echo json_encode([
            "status" => "error",
            "message" => "Usuario no encontrado"
        ]);

        exit;
    }

    $fotoAnterior =
        $registro['foto_perfil'];

    // Eliminar la referencia de MySQL
    $sqlActualizar = "UPDATE usuarios
                      SET foto_perfil = NULL
                      WHERE id_usuario = ?";

    $stmtActualizar = $db->prepare(
        $sqlActualizar
    );

    $stmtActualizar->execute([
        $idUsuario
    ]);

    $db->commit();

    // Eliminar la fotografia del servidor
    if (
        !empty($fotoAnterior) &&
        preg_match(
            '#^fotos_perfil/[a-f0-9]{32}\.(jpg|png|webp)$#D',
            $fotoAnterior
        )
    ) {

        $rutaArchivo =
            __DIR__ . '/../' . $fotoAnterior;

        if (is_file($rutaArchivo)) {

            @unlink($rutaArchivo);
        }
    }

    echo json_encode([
        "status" => "success",
        "message" => "Foto de perfil eliminada correctamente",
        "foto_perfil" => null
    ], JSON_UNESCAPED_UNICODE);

} catch (Throwable $e) {

    if ($db->inTransaction()) {
        $db->rollBack();
    }

    error_log($e->getMessage());

    http_response_code(500);

    echo json_encode([
        "status" => "error",
        "message" => "Error al eliminar la foto de perfil"
    ]);
}
