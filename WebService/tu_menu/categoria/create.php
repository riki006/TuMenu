
<?php

require_once '../auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode([
        "status" => "error",
        "message" => "Metodo no permitido"
    ]);
    exit;
}

// Solo el administrador puede crear categorias
verificarAdmin($db);

$datos = json_decode(
    file_get_contents("php://input"),
    true
);

if (!is_array($datos)) {
    $datos = $_POST;
}

$nombre = trim($datos['nombre'] ?? '');
$descripcion = trim($datos['descripcion'] ?? '');
$imagen = trim($datos['imagen'] ?? '');

if ($nombre === '') {

    http_response_code(400);

    echo json_encode([
        "status" => "error",
        "message" => "Ingrese el nombre de la categoria"
    ]);

    exit;
}

try {

    $sql = "INSERT INTO categorias
            (nombre, descripcion, imagen)
            VALUES (?, ?, ?)";

    $stmt = $db->prepare($sql);

    $stmt->execute([
        $nombre,
        $descripcion,
        $imagen
    ]);

    echo json_encode([
        "status" => "success",
        "message" => "Categoria registrada correctamente",
        "id_categoria" => (int) $db->lastInsertId()
    ]);
} catch (PDOException $e) {

    if ($e->getCode() === '23000') {

        http_response_code(409);

        echo json_encode([
            "status" => "error",
            "message" => "La categoria ya existe"
        ]);
    } else {

        http_response_code(500);

        echo json_encode([
            "status" => "error",
            "message" => "Error al registrar categoria"
        ]);
    }
}
