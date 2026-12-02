
<?php

require_once '../auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {

    http_response_code(405);

    echo json_encode([
        "status" => "error",
        "message" => "Metodo no permitido"
    ]);

    exit;
}

$usuario = verificarToken($db);

echo json_encode([
    "status" => "success",
    "user" => [
        "id_usuario" => (int) $usuario['id_usuario'],
        "nombre" => $usuario['nombre'],
        "correo" => $usuario['correo'],
        "rol" => $usuario['rol']
    ]
]);
