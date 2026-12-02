
<?php

require_once '../auth.php';

header('Content-Type: application/json; charset=utf-8');

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {

    http_response_code(405);

    echo json_encode([
        "status" => "error",
        "message" => "Metodo no permitido"
    ]);

    exit;
}

$id_platillo = (int) ($_GET['id_platillo'] ?? 0);
$admin = (int) ($_GET['admin'] ?? 0);

if ($admin === 1) {
    verificarAdmin($db);
}

if ($id_platillo <= 0) {

    http_response_code(400);

    echo json_encode([
        "status" => "error",
        "message" => "Platillo no valido"
    ]);

    exit;
}

try {

    $sql = "SELECT p.id_platillo,
                   p.id_categoria,
                   c.nombre AS categoria,
                   p.nombre,
                   p.descripcion,
                   p.precio,
                   p.imagen,
                   p.disponible,
                   p.destacado
            FROM platillos p
            INNER JOIN categorias c
                ON p.id_categoria = c.id_categoria
            WHERE p.id_platillo = ?";

    if ($admin !== 1) {
        $sql .= " AND p.disponible = 1";
    }

    $stmt = $db->prepare($sql);
    $stmt->execute([$id_platillo]);

    $platillo = $stmt->fetch(PDO::FETCH_ASSOC);

    if (!$platillo) {

        http_response_code(404);

        echo json_encode([
            "status" => "error",
            "message" => "Platillo no encontrado"
        ]);

        exit;
    }

    echo json_encode([
        "status" => "success",
        "platillo" => $platillo
    ], JSON_UNESCAPED_UNICODE);
} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "status" => "error",
        "message" => "Error al consultar platillo"
    ]);
}
