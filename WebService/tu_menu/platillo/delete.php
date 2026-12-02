
<?php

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

verificarAdmin($db);

$datos = json_decode(
    file_get_contents("php://input"),
    true
);

if (!is_array($datos)) {
    $datos = $_POST;
}

$id_platillo = (int) ($datos['id_platillo'] ?? 0);

if ($id_platillo <= 0) {

    http_response_code(400);

    echo json_encode([
        "status" => "error",
        "message" => "Platillo no valido"
    ]);

    exit;
}

try {

    $sql = "DELETE FROM platillos
            WHERE id_platillo = ?";

    $stmt = $db->prepare($sql);
    $stmt->execute([$id_platillo]);

    if ($stmt->rowCount() === 0) {

        http_response_code(404);

        echo json_encode([
            "status" => "error",
            "message" => "Platillo no encontrado"
        ]);

        exit;
    }

    echo json_encode([
        "status" => "success",
        "message" => "Platillo eliminado correctamente"
    ]);
} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "status" => "error",
        "message" => "Error al eliminar platillo"
    ]);
}
