
<?php

require_once __DIR__ . '/../auth.php';

header('Content-Type: application/json; charset=utf-8');

// ==========================================
// VERIFICAR METODO GET
// ==========================================

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {

    http_response_code(405);

    echo json_encode([
        "status" => "error",
        "message" => "Método no permitido"
    ]);

    exit;
}

// ==========================================
// VERIFICAR PERMISOS DEL ADMINISTRADOR
// ==========================================

verificarAdmin($db);

try {

    // CONSULTAR USUARIOS CON SU FOTO DE PERFIL

    $sql = "SELECT
                id_usuario,
                nombre,
                correo,
                rol,
                foto_perfil
            FROM usuarios
            ORDER BY id_usuario DESC";

    $stmt = $db->prepare($sql);

    $stmt->execute();

    $usuarios = $stmt->fetchAll(PDO::FETCH_ASSOC);

    foreach ($usuarios as &$usuario) {

        $usuario['id_usuario'] =
            (int) $usuario['id_usuario'];

        if (
            empty($usuario['foto_perfil']) ||
            strtolower(trim($usuario['foto_perfil'])) === 'null'
        ) {

            $usuario['foto_perfil'] = null;
        }
    }

    unset($usuario);

    echo json_encode([
        "status" => "success",
        "message" => "Usuarios obtenidos correctamente",
        "usuarios" => $usuarios
    ], JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);

} catch (PDOException $e) {

    http_response_code(500);

    echo json_encode([
        "status" => "error",
        "message" => "Error al consultar usuarios"
    ], JSON_UNESCAPED_UNICODE);
}
