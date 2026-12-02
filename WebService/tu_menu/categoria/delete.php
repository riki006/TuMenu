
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

verificarAdmin($db);

$datos = json_decode(
    file_get_contents("php://input"),
    true
);

if (!is_array($datos)) {
    $datos = $_POST;
}

$id_categoria = (int) ($datos['id_categoria'] ?? 0);

if ($id_categoria <= 0) {

    http_response_code(400);

    echo json_encode([
        "status" => "error",
        "message" => "Categoria no valida"
    ]);

    exit;
}

try {

    $sql = "DELETE FROM categorias
            WHERE id_categoria = ?";

    $stmt = $db->prepare($sql);
    $stmt->execute([$id_categoria]);

    if ($stmt->rowCount() === 0) {

        http_response_code(404);

        echo json_encode([
            "status" => "error",
            "message" => "Categoria no encontrada"
        ]);

        exit;
    }

    echo json_encode([
        "status" => "success",
        "message" => "Categoria eliminada correctamente"
    ]);
} catch (PDOException $e) {

    if ($e->getCode() === '23000') {

        http_response_code(409);

        echo json_encode([
            "status" => "error",
            "message" => "No se puede eliminar una categoria que contiene platillos"
        ]);
    } else {

        http_response_code(500);

        echo json_encode([
            "status" => "error",
            "message" => "Error al eliminar categoria"
        ]);
    }
}
