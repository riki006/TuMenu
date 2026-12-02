
<?php

require_once __DIR__ . '/../auth.php';

header('Content-Type: application/json; charset=utf-8');

// ==========================================
// FUNCION PARA RESPONDER EN JSON
// ==========================================

function responder($codigo, $datos) {

    http_response_code($codigo);

    echo json_encode(
        $datos,
        JSON_UNESCAPED_UNICODE |
        JSON_UNESCAPED_SLASHES
    );

    exit;
}

// ==========================================
// VERIFICAR METODO POST
// ==========================================

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {

    responder(405, [
        "status" => "error",
        "message" => "Método no permitido"
    ]);
}

// ==========================================
// VERIFICAR SESION
// ==========================================

$usuario = verificarToken($db);

if ($usuario['rol'] !== 'cliente') {

    responder(403, [
        "status" => "error",
        "message" => "Esta función está disponible para clientes"
    ]);
}

$id_usuario = (int) $usuario['id_usuario'];

// ==========================================
// RECIBIR DATOS
// ==========================================

$datos = json_decode(
    file_get_contents('php://input'),
    true
);

if (!is_array($datos)) {

    $datos = $_POST;
}

$id_platillo = filter_var(
    $datos['id_platillo'] ?? null,
    FILTER_VALIDATE_INT,
    [
        "options" => [
            "min_range" => 1,
            "max_range" => 2147483647
        ]
    ]
);

// ==========================================
// VALIDAR DATOS
// ==========================================

if ($id_platillo === false) {

    responder(400, [
        "status" => "error",
        "message" => "El platillo seleccionado no es válido"
    ]);
}

// ==========================================
// ELIMINAR FAVORITO
// ==========================================

try {

    $sql = "DELETE FROM favoritos
            WHERE id_usuario = ?
            AND id_platillo = ?";

    $stmt = $db->prepare($sql);

    $stmt->execute([
        $id_usuario,
        $id_platillo
    ]);

    // ==========================================
    // RESPUESTA EXITOSA
    // ==========================================

    responder(200, [
        "status" => "success",
        "message" => "Platillo quitado de favoritos",
        "id_platillo" => $id_platillo,
        "es_favorito" => false
    ]);

} catch (PDOException $e) {

    error_log(
        "Error al eliminar favorito: " .
        $e->getMessage()
    );

    responder(500, [
        "status" => "error",
        "message" => "No se pudo quitar el favorito"
    ]);
}
