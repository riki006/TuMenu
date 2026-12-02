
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
$id_categoria = (int) ($datos['id_categoria'] ?? 0);
$nombre = trim($datos['nombre'] ?? '');
$descripcion = trim($datos['descripcion'] ?? '');
$precio = $datos['precio'] ?? '';
$imagen = trim($datos['imagen'] ?? '');
$disponible = (int) ($datos['disponible'] ?? 1);
$destacado = (int) ($datos['destacado'] ?? 0);

if (
    $id_platillo <= 0 ||
    $id_categoria <= 0 ||
    $nombre === '' ||
    $descripcion === '' ||
    !is_numeric($precio) ||
    $precio <= 0 ||
    !in_array($disponible, [0, 1], true) ||
    !in_array($destacado, [0, 1], true)
) {

    http_response_code(400);

    echo json_encode([
        "status" => "error",
        "message" => "Complete los datos correctamente"
    ]);

    exit;
}

try {

    $sql = "SELECT id_platillo
            FROM platillos
            WHERE id_platillo = ?";

    $stmt = $db->prepare($sql);
    $stmt->execute([$id_platillo]);

    if (!$stmt->fetch()) {

        http_response_code(404);

        echo json_encode([
            "status" => "error",
            "message" => "Platillo no encontrado"
        ]);

        exit;
    }

    $sql = "UPDATE platillos
            SET id_categoria = ?,
                nombre = ?,
                descripcion = ?,
                precio = ?,
                imagen = ?,
                disponible = ?,
                destacado = ?
            WHERE id_platillo = ?";

    $stmt = $db->prepare($sql);

    $stmt->execute([
        $id_categoria,
        $nombre,
        $descripcion,
        $precio,
        $imagen === '' ? null : $imagen,
        $disponible,
        $destacado,
        $id_platillo
    ]);

    echo json_encode([
        "status" => "success",
        "message" => "Platillo actualizado correctamente"
    ]);
} catch (PDOException $e) {

    if ($e->getCode() === '23000') {

        http_response_code(409);

        echo json_encode([
            "status" => "error",
            "message" => "Verifique la categoria y los datos"
        ]);
    } else {

        http_response_code(500);

        echo json_encode([
            "status" => "error",
            "message" => "Error al actualizar platillo"
        ]);
    }
}
