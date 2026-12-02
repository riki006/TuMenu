
<?php

require_once __DIR__ . '/db.php';

// Obtener el encabezado de autenticacion
function obtenerAuthorization() {

    if (!empty($_SERVER['HTTP_AUTHORIZATION'])) {
        return trim($_SERVER['HTTP_AUTHORIZATION']);
    }

    if (!empty($_SERVER['REDIRECT_HTTP_AUTHORIZATION'])) {
        return trim($_SERVER['REDIRECT_HTTP_AUTHORIZATION']);
    }

    if (function_exists('getallheaders')) {

        $headers = getallheaders();

        foreach ($headers as $nombre => $valor) {

            if (strtolower($nombre) === 'authorization') {
                return trim($valor);
            }

        }
    }

    return '';
}

// Generar token de acceso
function generarToken($db, $id_usuario) {

    $token = bin2hex(random_bytes(32));

    $tokenHash = hash('sha256', $token);

    $sql = "INSERT INTO sesiones
            (id_usuario, token, fecha_expiracion)
            VALUES (?, ?, DATE_ADD(NOW(), INTERVAL 7 DAY))";

    $stmt = $db->prepare($sql);

    $stmt->execute([
        $id_usuario,
        $tokenHash
    ]);

    return $token;
}

// Verificar token
function verificarToken($db) {

    $header = obtenerAuthorization();

    if (!preg_match('/^Bearer ([a-f0-9]{64})$/i',
                    $header, $matches)) {

        http_response_code(401);

        echo json_encode([
            "status" => "error",
            "message" => "Acceso no autorizado"
        ]);

        exit;
    }

    $tokenHash = hash('sha256', $matches[1]);

    $sql = "SELECT u.id_usuario, u.nombre,
                   u.correo, u.rol
            FROM sesiones s
            INNER JOIN usuarios u
                ON s.id_usuario = u.id_usuario
            WHERE s.token = ?
            AND s.fecha_expiracion > NOW()";

    $stmt = $db->prepare($sql);

    $stmt->execute([$tokenHash]);

    $usuario = $stmt->fetch(PDO::FETCH_ASSOC);

    if (!$usuario) {

        http_response_code(401);

        echo json_encode([
            "status" => "error",
            "message" => "Sesion invalida o expirada"
        ]);

        exit;
    }

    return $usuario;
}

// Verificar permisos de administrador
function verificarAdmin($db) {

    $usuario = verificarToken($db);

    if ($usuario['rol'] !== 'admin') {

        http_response_code(403);

        echo json_encode([
            "status" => "error",
            "message" => "No tienes permisos de administrador"
        ]);

        exit;
    }

    return $usuario;
}
