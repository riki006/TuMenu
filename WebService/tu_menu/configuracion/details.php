<?php

require_once '../db.php';

header('Content-Type: application/json; charset=utf-8');

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {

    http_response_code(405);

    echo json_encode([
        "status" => "error",
        "message" => "Metodo no permitido"
    ]);

    exit;
}

try {

    $sql = "SELECT
                id_configuracion,
                nombre,
                telefono,
                direccion,
                horario,
                descripcion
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

    $configuracion['id_configuracion'] =
        (int) $configuracion['id_configuracion'];

    echo json_encode([
        "status" => "success",
        "configuracion" => $configuracion
    ], JSON_UNESCAPED_UNICODE);

} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "status" => "error",
        "message" => "Error al consultar la configuracion"
    ], JSON_UNESCAPED_UNICODE);
}
