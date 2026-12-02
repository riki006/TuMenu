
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

verificarToken($db);

$header = obtenerAuthorization();

$token = substr($header, 7);

$tokenHash = hash('sha256', $token);

try {

    $sql = "DELETE FROM sesiones WHERE token = ?";

    $stmt = $db->prepare($sql);

    $stmt->execute([$tokenHash]);

    echo json_encode([
        "status" => "success",
        "message" => "Sesion cerrada correctamente"
    ]);

} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "status" => "error",
        "message" => "Error al cerrar sesion"
    ]);
}
