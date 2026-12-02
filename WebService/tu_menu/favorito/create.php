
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
// VALIDAR PLATILLO
// ==========================================

if ($id_platillo === false) {

    responder(400, [
        "status" => "error",
        "message" => "El platillo seleccionado no es válido"
    ]);
}

// ==========================================
// AGREGAR FAVORITO
// ==========================================

try {

    // COMPROBAR QUE EL PLATILLO EXISTE

    $stmtPlatillo = $db->prepare(
        "SELECT id_platillo
         FROM platillos
         WHERE id_platillo = ?
         LIMIT 1"
    );

    $stmtPlatillo->execute([
        $id_platillo
    ]);

    $platillo = $stmtPlatillo->fetch(
        PDO::FETCH_ASSOC
    );

    if (!$platillo) {

        responder(404, [
            "status" => "error",
            "message" => "El platillo no existe"
        ]);
    }

    // ==========================================
    // INSERTAR FAVORITO SIN DUPLICADOS
    // ==========================================

    $sql = "INSERT INTO favoritos (
                id_usuario,
                id_platillo
            )
            VALUES (?, ?)
            ON DUPLICATE KEY UPDATE
                id_favorito = id_favorito";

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
        "message" => "Platillo guardado en favoritos",
        "id_platillo" => $id_platillo,
        "es_favorito" => true
    ]);

} catch (PDOException $e) {

    error_log(
        "Error al agregar favorito: " .
        $e->getMessage()
    );

    if ($e->getCode() === '23000') {

        responder(409, [
            "status" => "error",
            "message" => "El usuario o el platillo ya no está disponible"
        ]);
    }

    responder(500, [
        "status" => "error",
        "message" => "No se pudo agregar el favorito"
    ]);
}
