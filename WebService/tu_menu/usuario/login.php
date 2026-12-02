<?php

require_once '../db.php';
require_once '../auth.php';

header('Content-Type: application/json; charset=utf-8');

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {

    http_response_code(405);

    echo json_encode([
        "status" => "error",
        "message" => "Metodo no permitido"
    ]);

    exit;
}

$datos = json_decode(
    file_get_contents("php://input"),
    true
);

if (!is_array($datos)) {
    $datos = $_POST;
}

$correo = trim($datos['correo'] ?? '');
$password = $datos['password'] ?? '';

if ($correo === '' || $password === '') {

    echo json_encode([
        "status" => "error",
        "message" => "Ingrese correo y contrasena"
    ]);

    exit;
}

try {

    $sql = "SELECT id_usuario,
                   nombre,
                   correo,
                   foto_perfil,
                   password,
                   rol
            FROM usuarios
            WHERE correo = ?";

    $stmt = $db->prepare($sql);

    $stmt->execute([$correo]);

    $usuario = $stmt->fetch(PDO::FETCH_ASSOC);

    if (
        $usuario &&
        password_verify(
            $password,
            $usuario['password']
        )
    ) {

        $token = generarToken(
            $db,
            $usuario['id_usuario']
        );

        echo json_encode([
            "status" => "success",
            "message" => "Inicio de sesion exitoso",
            "token" => $token,

            "user" => [
                "id_usuario" => (int) $usuario['id_usuario'],
                "nombre" => $usuario['nombre'],
                "correo" => $usuario['correo'],
                "rol" => $usuario['rol'],
                "foto_perfil" => $usuario['foto_perfil']
            ]

        ], JSON_UNESCAPED_UNICODE);

    } else {

        http_response_code(401);

        echo json_encode([
            "status" => "error",
            "message" => "Correo o contrasena incorrectos"
        ]);
    }

} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "status" => "error",
        "message" => "Error al iniciar sesion"
    ]);
}
