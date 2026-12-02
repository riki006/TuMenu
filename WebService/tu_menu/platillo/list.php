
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

$id_categoria = (int) ($_GET['id_categoria'] ?? 0);
$buscar = trim($_GET['buscar'] ?? '');
$destacado = (int) ($_GET['destacado'] ?? 0);
$admin = (int) ($_GET['admin'] ?? 0);

if ($admin === 1) {
    verificarAdmin($db);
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
            WHERE 1 = 1";

    $parametros = [];

    if ($admin !== 1) {
        $sql .= " AND p.disponible = 1";
    }

    if ($id_categoria > 0) {

        $sql .= " AND p.id_categoria = ?";
        $parametros[] = $id_categoria;
    }

    if ($buscar !== '') {

        $sql .= " AND (p.nombre LIKE ?
                  OR p.descripcion LIKE ?)";

        $parametros[] = "%" . $buscar . "%";
        $parametros[] = "%" . $buscar . "%";
    }

    if ($destacado === 1) {
        $sql .= " AND p.destacado = 1";
    }

    $sql .= " ORDER BY p.id_platillo ASC";

    $stmt = $db->prepare($sql);
    $stmt->execute($parametros);

    $platillos = $stmt->fetchAll(PDO::FETCH_ASSOC);

    echo json_encode([
        "status" => "success",
        "platillos" => $platillos
    ], JSON_UNESCAPED_UNICODE);
} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "status" => "error",
        "message" => "Error al consultar platillos"
    ]);
}
