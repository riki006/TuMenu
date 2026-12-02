<?php

header("Content-Type: application/json; charset=UTF-8");
header("Cache-Control: no-store, no-cache, must-revalidate, max-age=0");

// =============================================
// VALIDAR METODO HTTP
// =============================================

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {

    header("Allow: POST");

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
    // VERIFICAR TOKEN
    // =========================================

    $usuario = verificarToken($db);

    // =========================================
    // VERIFICAR ROL DEL USUARIO
    // =========================================

    if ($usuario['rol'] !== 'cliente') {

        http_response_code(403);

        echo json_encode([
            "status" => "error",
            "message" => "Solo los clientes registrados pueden actualizar sus preferencias de notificaciones"
        ], JSON_UNESCAPED_UNICODE);

        exit;
    }

    // =========================================
    // OBTENER ID DEL CLIENTE AUTENTICADO
    // =========================================

    $id_usuario = (int) $usuario['id_usuario'];

    // =========================================
    // RECIBIR DATOS
    // =========================================

    $contenido = file_get_contents("php://input");

    $tipoContenido = strtolower(
        $_SERVER['CONTENT_TYPE'] ?? ''
    );

    if (strpos($tipoContenido, 'application/json') !== false) {

        $datos = json_decode($contenido, true);

        if (
            json_last_error() !== JSON_ERROR_NONE ||
            !is_array($datos)
        ) {

            http_response_code(400);

            echo json_encode([
                "status" => "error",
                "message" => "El contenido JSON no es valido"
            ], JSON_UNESCAPED_UNICODE);

            exit;
        }

    } else {

        $datos = $_POST;
    }

    // =========================================
    // VALIDAR CAMPO OBLIGATORIO
    // =========================================

    if (!array_key_exists('recibir_promociones', $datos)) {

        http_response_code(400);

        echo json_encode([
            "status" => "error",
            "message" => "El campo recibir_promociones es obligatorio"
        ], JSON_UNESCAPED_UNICODE);

        exit;
    }

    // =========================================
    // VALIDAR VALOR DE LA PREFERENCIA
    // =========================================

    $valor = $datos['recibir_promociones'];

    if (!in_array($valor, [0, 1, '0', '1'], true)) {

        http_response_code(400);

        echo json_encode([
            "status" => "error",
            "message" => "El campo recibir_promociones debe ser 0 o 1"
        ], JSON_UNESCAPED_UNICODE);

        exit;
    }

    $recibir_promociones = (int) $valor;

    // =========================================
    // INICIAR TRANSACCION
    // =========================================

    $db->beginTransaction();

    // =========================================
    // BLOQUEAR Y VERIFICAR USUARIO
    // =========================================

    $sqlUsuario = "SELECT id_usuario, rol
                   FROM usuarios
                   WHERE id_usuario = ?
                   FOR UPDATE";

    $stmtUsuario = $db->prepare($sqlUsuario);

    $stmtUsuario->execute([
        $id_usuario
    ]);

    $usuarioActual = $stmtUsuario->fetch(
        PDO::FETCH_ASSOC
    );

    if (
        !$usuarioActual ||
        $usuarioActual['rol'] !== 'cliente'
    ) {

        $db->rollBack();

        http_response_code(403);

        echo json_encode([
            "status" => "error",
            "message" => "El usuario no tiene permisos para actualizar preferencias"
        ], JSON_UNESCAPED_UNICODE);

        exit;
    }

    // =========================================
    // CONSULTAR PREFERENCIA ACTUAL
    // =========================================

    $sqlConsultar = "SELECT
                         id_usuario,
                         recibir_promociones,
                         fecha_consentimiento,
                         fecha_cancelacion
                     FROM preferencias_notificaciones
                     WHERE id_usuario = ?
                     FOR UPDATE";

    $stmtConsultar = $db->prepare($sqlConsultar);

    $stmtConsultar->execute([
        $id_usuario
    ]);

    $preferenciaActual = $stmtConsultar->fetch(
        PDO::FETCH_ASSOC
    );

    $mensaje = "Preferencias actualizadas correctamente";

    // =========================================
    // CREAR PREFERENCIA SI NO EXISTE
    // =========================================

    if (!$preferenciaActual) {

        if ($recibir_promociones === 1) {

            $sqlInsertar = "INSERT INTO preferencias_notificaciones (
                                id_usuario,
                                recibir_promociones,
                                fecha_consentimiento,
                                fecha_cancelacion
                            ) VALUES (
                                ?,
                                1,
                                NOW(),
                                NULL
                            )";

            $mensaje = "Suscripcion a promociones activada correctamente";

        } else {

            $sqlInsertar = "INSERT INTO preferencias_notificaciones (
                                id_usuario,
                                recibir_promociones,
                                fecha_consentimiento,
                                fecha_cancelacion
                            ) VALUES (
                                ?,
                                0,
                                NULL,
                                NULL
                            )";

            $mensaje = "Preferencias guardadas correctamente";
        }

        $stmtInsertar = $db->prepare($sqlInsertar);

        $stmtInsertar->execute([
            $id_usuario
        ]);

    } else {

        // =====================================
        // OBTENER ESTADO ACTUAL
        // =====================================

        $estadoActual = (int)
            $preferenciaActual['recibir_promociones'];

        // =====================================
        // VERIFICAR SI EXISTE UN CAMBIO
        // =====================================

        if ($estadoActual === $recibir_promociones) {

            $mensaje = "Las preferencias ya se encuentran actualizadas";

        } elseif ($recibir_promociones === 1) {

            // =================================
            // ACTIVAR SUSCRIPCION
            // =================================

            $sqlActualizar = "UPDATE preferencias_notificaciones
                              SET recibir_promociones = 1,
                                  fecha_consentimiento = NOW(),
                                  fecha_cancelacion = NULL
                              WHERE id_usuario = ?";

            $stmtActualizar = $db->prepare(
                $sqlActualizar
            );

            $stmtActualizar->execute([
                $id_usuario
            ]);

            $mensaje = "Suscripcion a promociones activada correctamente";

        } else {

            // =================================
            // DESACTIVAR SUSCRIPCION
            // =================================

            $sqlActualizar = "UPDATE preferencias_notificaciones
                              SET recibir_promociones = 0,
                                  fecha_cancelacion = NOW()
                              WHERE id_usuario = ?";

            $stmtActualizar = $db->prepare(
                $sqlActualizar
            );

            $stmtActualizar->execute([
                $id_usuario
            ]);

            $mensaje = "Suscripcion a promociones desactivada correctamente";
        }
    }

    // =========================================
    // OBTENER PREFERENCIAS ACTUALIZADAS
    // =========================================

    $sqlResultado = "SELECT
                         id_usuario,
                         recibir_promociones,
                         fecha_consentimiento,
                         fecha_cancelacion
                     FROM preferencias_notificaciones
                     WHERE id_usuario = ?
                     LIMIT 1";

    $stmtResultado = $db->prepare(
        $sqlResultado
    );

    $stmtResultado->execute([
        $id_usuario
    ]);

    $preferencias = $stmtResultado->fetch(
        PDO::FETCH_ASSOC
    );

    // =========================================
    // VERIFICAR RESULTADO
    // =========================================

    if (!$preferencias) {

        throw new RuntimeException(
            "No se pudieron recuperar las preferencias actualizadas"
        );
    }

    // =========================================
    // NORMALIZAR TIPOS DE DATOS
    // =========================================

    $preferencias = [

        "id_usuario" =>
            (int) $preferencias['id_usuario'],

        "recibir_promociones" =>
            (int) $preferencias['recibir_promociones'],

        "fecha_consentimiento" =>
            $preferencias['fecha_consentimiento'],

        "fecha_cancelacion" =>
            $preferencias['fecha_cancelacion']
    ];

    // =========================================
    // CONFIRMAR TRANSACCION
    // =========================================

    $db->commit();

    // =========================================
    // RESPUESTA EXITOSA
    // =========================================

    http_response_code(200);

    echo json_encode([
        "status" => "success",
        "message" => $mensaje,
        "preferencias" => $preferencias
    ], JSON_UNESCAPED_UNICODE);

} catch (Throwable $e) {

    // =========================================
    // REVERTIR TRANSACCION EN CASO DE ERROR
    // =========================================

    if ($db->inTransaction()) {

        $db->rollBack();
    }

    // =========================================
    // REGISTRAR ERROR EN EL SERVIDOR
    // =========================================

    error_log(
        "Error al actualizar preferencias: "
        . $e->getMessage()
    );

    // =========================================
    // RESPUESTA DE ERROR
    // =========================================

    http_response_code(500);

    echo json_encode([
        "status" => "error",
        "message" => "Error interno al actualizar las preferencias de notificaciones"
    ], JSON_UNESCAPED_UNICODE);
}