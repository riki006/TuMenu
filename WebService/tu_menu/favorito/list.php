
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
// VERIFICAR METODO GET
// ==========================================

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {

    responder(405, [
        "status" => "error",
        "message" => "Método no permitido"
    ]);
}

// ==========================================
// VERIFICAR SESION DEL USUARIO
// ==========================================

$usuario = verificarToken($db);

// SOLO LOS CLIENTES PUEDEN USAR FAVORITOS

if ($usuario['rol'] !== 'cliente') {

    responder(403, [
        "status" => "error",
        "message" => "Esta función está disponible para clientes"
    ]);
}

$id_usuario = (int) $usuario['id_usuario'];

// ==========================================
// CONSULTAR FAVORITOS
// ==========================================

try {

    $sql = "SELECT
                f.id_favorito,
                f.fecha_registro,
                p.id_platillo,
                p.id_categoria,
                c.nombre AS categoria,
                p.nombre,
                p.descripcion,
                p.precio,
                p.imagen,
                p.disponible,
                p.destacado
            FROM favoritos f
            INNER JOIN platillos p
                ON f.id_platillo = p.id_platillo
            LEFT JOIN categorias c
                ON p.id_categoria = c.id_categoria
            WHERE f.id_usuario = ?
            ORDER BY
                f.fecha_registro DESC,
                f.id_favorito DESC";

    $stmt = $db->prepare($sql);

    $stmt->execute([
        $id_usuario
    ]);

    $favoritos = $stmt->fetchAll(
        PDO::FETCH_ASSOC
    );

    // ==========================================
    // CONVERTIR TIPOS DE DATOS
    // ==========================================

    foreach ($favoritos as &$favorito) {

        $favorito['id_favorito'] =
            (int) $favorito['id_favorito'];

        $favorito['id_platillo'] =
            (int) $favorito['id_platillo'];

        $favorito['id_categoria'] =
            (int) $favorito['id_categoria'];

        $favorito['precio'] =
            (string) $favorito['precio'];

        $favorito['disponible'] =
            (int) $favorito['disponible'];

        $favorito['destacado'] =
            (int) $favorito['destacado'];
    }

    unset($favorito);

    // ==========================================
    // RESPUESTA EXITOSA
    // ==========================================

    responder(200, [
        "status" => "success",
        "message" => "Favoritos obtenidos correctamente",
        "total" => count($favoritos),
        "favoritos" => $favoritos
    ]);

} catch (PDOException $e) {

    error_log(
        "Error al consultar favoritos: " .
        $e->getMessage()
    );

    responder(500, [
        "status" => "error",
        "message" => "Error al consultar favoritos"
    ]);
}
