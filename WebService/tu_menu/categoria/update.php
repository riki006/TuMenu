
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
$nombre = trim($datos['nombre'] ?? '');
$descripcion = trim($datos['descripcion'] ?? '');
$imagen = trim($datos['imagen'] ?? '');

if ($id_categoria <= 0 || $nombre === '') {

    http_response_code(400);

    echo json_encode([
        "status" => "error",
        "message" => "Complete los datos requeridos"
    ]);

    exit;
}

try {

    $sql = "SELECT id_categoria
            FROM categorias
            WHERE id_categoria = ?";

    $stmt = $db->prepare($sql);
    $stmt->execute([$id_categoria]);

    if (!$stmt->fetch()) {

        http_response_code(404);

        echo json_encode([
            "status" => "error",
            "message" => "Categoria no encontrada"
        ]);

        exit;
    }

    $sql = "UPDATE categorias
            SET nombre = ?,
                descripcion = ?,
                imagen = ?
            WHERE id_categoria = ?";

    $stmt = $db->prepare($sql);

    $stmt->execute([
        $nombre,
        $descripcion,
        $imagen,
        $id_categoria
    ]);

    echo json_encode([
        "status" => "success",
        "message" => "Categoria actualizada correctamente"
    ]);
} catch (PDOException $e) {

    if ($e->getCode() === '23000') {

        http_response_code(409);

        echo json_encode([
            "status" => "error",
            "message" => "El nombre de la categoria ya existe"
        ]);
    } else {

        http_response_code(500);

        echo json_encode([
            "status" => "error",
            "message" => "Error al actualizar categoria"
        ]);
    }
}
