
<?php

require_once '../db.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    http_response_code(405);
    echo json_encode([
        "status" => "error",
        "message" => "Metodo no permitido"
    ]);
    exit;
}

try {

    $sql = "SELECT id_categoria, nombre,
                   descripcion, imagen
            FROM categorias
            ORDER BY id_categoria ASC";

    $stmt = $db->prepare($sql);
    $stmt->execute();

    $categorias = $stmt->fetchAll(PDO::FETCH_ASSOC);

    echo json_encode([
        "status" => "success",
        "categorias" => $categorias
    ]);
} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "status" => "error",
        "message" => "Error al consultar categorias"
    ]);
}
