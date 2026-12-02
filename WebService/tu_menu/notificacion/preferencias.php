<?php

header("Content-Type: application/json; charset=UTF-8");
header("Cache-Control: no-store, no-cache, must-revalidate, max-age=0");

// =============================================
// VALIDAR METODO HTTP
// =============================================

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {

    header("Allow: GET");

    http_response_code(405);

    echo json_encode([
        "status" => "error",
        "message" => "Metodo no permitido"
    ], JSON_UNESCAPED_UNICODE);

    exit;
}

// =============================================
// CONEXION Y AUTENTICACION
// =============================================

require_once __DIR__ . '/../auth.php';

try {

    // =========================================
    // VERIFICAR TOKEN DEL USUARIO
    // =========================================

    $usuario = verificarToken($db);

    // =========================================
    // VERIFICAR ROL DEL USUARIO
    // =========================================

    if ($usuario['rol'] !== 'cliente') {

        http_response_code(403);

        echo json_encode([
            "status" => "error",
            "message" => "Solo los clientes registrados pueden consultar sus preferencias de notificaciones"
        ], JSON_UNESCAPED_UNICODE);

        exit;
    }

    // =========================================
    // OBTENER ID DEL CLIENTE AUTENTICADO
    // =========================================

    $id_usuario = (int) $usuario['id_usuario'];

    // =========================================
    // CONSULTAR PREFERENCIAS
    // =========================================

    $sql = "SELECT
                id_usuario,
                recibir_promociones,
                fecha_consentimiento,
                fecha_cancelacion
            FROM preferencias_notificaciones
            WHERE id_usuario = ?
            LIMIT 1";

    $stmt = $db->prepare($sql);

    $stmt->execute([
        $id_usuario
    ]);

    $preferencias = $stmt->fetch(PDO::FETCH_ASSOC);

    // =========================================
    // PREFERENCIAS POR DEFECTO
    // =========================================

    if (!$preferencias) {

        $preferencias = [
            "id_usuario" => $id_usuario,
            "recibir_promociones" => 0,
            "fecha_consentimiento" => null,
            "fecha_cancelacion" => null
        ];

    } else {

        // =====================================
        // NORMALIZAR TIPOS DE DATOS
        // =====================================

        $preferencias = [
            "id_usuario" =>
                (int) $preferencias['id_usuario'],

            "recibir_promociones" =>
                (int) $preferencias['recibir_promociones'] === 1
                    ? 1
                    : 0,

            "fecha_consentimiento" =>
                $preferencias['fecha_consentimiento'],

            "fecha_cancelacion" =>
                $preferencias['fecha_cancelacion']
        ];
    }

    // =========================================
    // RESPUESTA EXITOSA
    // =========================================

    http_response_code(200);

    echo json_encode([
        "status" => "success",
        "message" => "Preferencias obtenidas correctamente",
        "preferencias" => $preferencias
    ], JSON_UNESCAPED_UNICODE);

} catch (Throwable $e) {

    // =========================================
    // REGISTRAR ERROR EN EL SERVIDOR
    // =========================================

    error_log(
        "Error al consultar preferencias: "
        . $e->getMessage()
    );

    // =========================================
    // RESPUESTA DE ERROR
    // =========================================

    http_response_code(500);

    echo json_encode([
        "status" => "error",
        "message" => "Error interno al consultar las preferencias de notificaciones"
    ], JSON_UNESCAPED_UNICODE);
}