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

// Solo el administrador puede modificar la configuracion
verificarAdmin($db);

$datos = json_decode(
    file_get_contents("php://input"),
    true
);

if (!is_array($datos)) {
    $datos = $_POST;
}

$nombre = trim($datos['nombre'] ?? '');
$telefono = trim($datos['telefono'] ?? '');
$direccion = trim($datos['direccion'] ?? '');
$horario = trim($datos['horario'] ?? '');
$descripcion = trim($datos['descripcion'] ?? '');

if ($nombre === '') {

    http_response_code(400);

    echo json_encode([
        "status" => "error",
        "message" => "El nombre del restaurante es obligatorio"
    ]);

    exit;
}

if (
    mb_strlen($nombre) > 150 ||
    mb_strlen($telefono) > 30 ||
    mb_strlen($direccion) > 255 ||
    mb_strlen($horario) > 255
) {

    http_response_code(400);

    echo json_encode([
        "status" => "error",
        "message" => "Uno de los campos supera la longitud permitida"
    ]);

    exit;
}

try {

    $sql = "SELECT id_configuracion
            FROM configuracion_restaurante
            ORDER BY id_configuracion ASC
            LIMIT 1";

    $stmt = $db->prepare($sql);
    $stmt->execute();

    $configuracion = $stmt->fetch(PDO::FETCH_ASSOC);

    if (!$configuracion) {

        http_response_code(404);

        echo json_encode([
            "status" => "error",
            "message" => "No se encontro la configuracion del restaurante"
        ]);

        exit;
    }

    $sql = "UPDATE configuracion_restaurante
            SET nombre = ?,
                telefono = ?,
                direccion = ?,
                horario = ?,
                descripcion = ?
            WHERE id_configuracion = ?";

    $stmt = $db->prepare($sql);

    $stmt->execute([
        $nombre,
        $telefono,
        $direccion,
        $horario,
        $descripcion,
        (int) $configuracion['id_configuracion']
    ]);

    echo json_encode([
        "status" => "success",
        "message" => "Configuracion actualizada correctamente"
    ], JSON_UNESCAPED_UNICODE);

} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "status" => "error",
        "message" => "Error al actualizar la configuracion"
    ], JSON_UNESCAPED_UNICODE);
}
