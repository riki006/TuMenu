<?php

require_once __DIR__ . '/../auth.php';

header('Content-Type: application/json; charset=utf-8');

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {

    http_response_code(405);

    echo json_encode([
        "status" => "error",
        "message" => "Metodo no permitido"
    ]);

    exit;
}

try {

    $usuario = verificarToken($db);

    $sql = "SELECT id_usuario,
                   nombre,
                   correo,
                   rol,
                   foto_perfil,
                   fecha_registro
            FROM usuarios
            WHERE id_usuario = ?";

    $stmt = $db->prepare($sql);

    $stmt->execute([
        $usuario['id_usuario']
    ]);

    $perfil = $stmt->fetch(PDO::FETCH_ASSOC);

    if (!$perfil) {

        http_response_code(404);

        echo json_encode([
            "status" => "error",
            "message" => "Usuario no encontrado"
        ]);

        exit;
    }

    echo json_encode([
        "status" => "success",
        "message" => "Perfil obtenido correctamente",
        "user" => [
            "id_usuario" => (int) $perfil['id_usuario'],
            "nombre" => $perfil['nombre'],
            "correo" => $perfil['correo'],
            "rol" => $perfil['rol'],
            "foto_perfil" => $perfil['foto_perfil'],
            "fecha_registro" => $perfil['fecha_registro']
        ]
    ], JSON_UNESCAPED_UNICODE);
} catch (Throwable $e) {

    error_log($e->getMessage());

    http_response_code(500);

    echo json_encode([
        "status" => "error",
        "message" => "Error al consultar el perfil"
    ]);
}
