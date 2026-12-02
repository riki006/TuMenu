
<?php

require_once '../db.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode([
        "status" => "error",
        "message" => "Metodo no permitido"
    ]);
    exit;
}

$datos = json_decode(file_get_contents("php://input"), true);

if (!is_array($datos)) {
    $datos = $_POST;
}

$nombre = trim($datos['nombre'] ?? '');
$correo = trim($datos['correo'] ?? '');
$password = $datos['password'] ?? '';

if ($nombre === '' || $correo === '' || $password === '') {
    echo json_encode([
        "status" => "error",
        "message" => "Complete todos los campos"
    ]);
    exit;
}

if (!filter_var($correo, FILTER_VALIDATE_EMAIL)) {
    echo json_encode([
        "status" => "error",
        "message" => "Correo electronico no valido"
    ]);
    exit;
}

if (strlen($password) < 6 || strlen($password) > 72) {
    echo json_encode([
        "status" => "error",
        "message" => "La contrasena debe tener entre 6 y 72 bytes"
    ]);
    exit;
}

try {

    $sql = "SELECT id_usuario FROM usuarios WHERE correo = ?";

    $stmt = $db->prepare($sql);
    $stmt->execute([$correo]);

    if ($stmt->fetch()) {
        echo json_encode([
            "status" => "error",
            "message" => "El correo ya esta registrado"
        ]);
        exit;
    }

    $passwordHash = password_hash($password, PASSWORD_DEFAULT);

    $sql = "INSERT INTO usuarios
            (nombre, correo, password, rol)
            VALUES (?, ?, ?, 'cliente')";

    $stmt = $db->prepare($sql);

    $stmt->execute([
        $nombre,
        $correo,
        $passwordHash
    ]);

    echo json_encode([
        "status" => "success",
        "message" => "Usuario registrado correctamente"
    ]);
} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "status" => "error",
        "message" => "Error al registrar usuario"
    ]);
}
