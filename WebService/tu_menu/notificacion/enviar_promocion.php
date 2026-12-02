<?php

declare(strict_types=1);

header('Content-Type: application/json; charset=UTF-8');
header('Cache-Control: no-store, no-cache, must-revalidate');

date_default_timezone_set('America/El_Salvador');

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {

    header('Allow: POST');

    http_response_code(405);

    echo json_encode([
        'status' => 'error',
        'message' => 'Metodo no permitido.'
    ], JSON_UNESCAPED_UNICODE);

    exit;
}

require_once __DIR__ . '/../auth.php';
require_once __DIR__ . '/../correo/ServicioCorreo.php';
require_once __DIR__ . '/../correo/PlantillaPromocion.php';

function responderEnvio(
    int $codigo,
    array $respuesta
): void {

    http_response_code($codigo);

    echo json_encode(
        $respuesta,
        JSON_UNESCAPED_UNICODE |
        JSON_UNESCAPED_SLASHES
    );
}

function obtenerPromocionEnvio(
    PDO $db,
    int $idPromocion
): ?array {

    $sql = "
        SELECT
            id_promocion,
            id_platillo,
            titulo,
            descripcion,
            imagen,
            codigo_promocional,
            condiciones,
            fecha_inicio,
            fecha_fin,
            exclusiva,
            activa,
            CASE
                WHEN activa = 1
                AND fecha_inicio <= NOW()
                AND fecha_fin > NOW()
                THEN 1
                ELSE 0
            END AS vigente
        FROM promociones
        WHERE id_promocion = ?
        LIMIT 1
    ";

    $stmt = $db->prepare($sql);

    $stmt->execute([$idPromocion]);

    $promocion = $stmt->fetch(PDO::FETCH_ASSOC);

    return $promocion ?: null;
}

function obtenerDestinatariosEnvio(
    PDO $db,
    int $idPromocion,
    int $limite
): array {

    $limite = max(1, min(5, $limite));

    $sql = "
        SELECT
            u.id_usuario,
            u.nombre,
            u.correo
        FROM usuarios AS u

        INNER JOIN preferencias_notificaciones AS p
            ON p.id_usuario = u.id_usuario

        LEFT JOIN historial_envios AS h
            ON h.id_usuario = u.id_usuario
            AND h.id_promocion = ?

        WHERE u.rol = 'cliente'
            AND p.recibir_promociones = 1
            AND p.fecha_consentimiento IS NOT NULL
            AND p.fecha_cancelacion IS NULL
            AND h.id_envio IS NULL

        ORDER BY u.id_usuario ASC

        LIMIT {$limite}
    ";

    $stmt = $db->prepare($sql);

    $stmt->execute([$idPromocion]);

    return $stmt->fetchAll(PDO::FETCH_ASSOC);
}

function obtenerResumenEnvio(
    PDO $db,
    int $idPromocion
): array {

    $sql = "
        SELECT

            COUNT(*) AS total_suscritos,

            COALESCE(SUM(
                CASE
                    WHEN h.id_envio IS NULL
                    THEN 1 ELSE 0
                END
            ), 0) AS disponibles,

            COALESCE(SUM(
                CASE
                    WHEN h.estado = 'enviado'
                    THEN 1 ELSE 0
                END
            ), 0) AS enviados_previamente,

            COALESCE(SUM(
                CASE
                    WHEN h.estado = 'fallido'
                    THEN 1 ELSE 0
                END
            ), 0) AS fallidos_previamente,

            COALESCE(SUM(
                CASE
                    WHEN h.estado IN (
                        'pendiente',
                        'procesando'
                    )
                    THEN 1 ELSE 0
                END
            ), 0) AS pendientes_revision,

            COALESCE(SUM(
                CASE
                    WHEN h.estado = 'cancelado'
                    THEN 1 ELSE 0
                END
            ), 0) AS cancelados_previamente

        FROM usuarios AS u

        INNER JOIN preferencias_notificaciones AS p
            ON p.id_usuario = u.id_usuario

        LEFT JOIN historial_envios AS h
            ON h.id_usuario = u.id_usuario
            AND h.id_promocion = ?

        WHERE u.rol = 'cliente'
            AND p.recibir_promociones = 1
            AND p.fecha_consentimiento IS NOT NULL
            AND p.fecha_cancelacion IS NULL
    ";

    $stmt = $db->prepare($sql);

    $stmt->execute([$idPromocion]);

    $resumen = $stmt->fetch(PDO::FETCH_ASSOC);

    return [
        'total_suscritos' =>
            (int) ($resumen['total_suscritos'] ?? 0),

        'disponibles' =>
            (int) ($resumen['disponibles'] ?? 0),

        'enviados_previamente' =>
            (int) ($resumen['enviados_previamente'] ?? 0),

        'fallidos_previamente' =>
            (int) ($resumen['fallidos_previamente'] ?? 0),

        'pendientes_revision' =>
            (int) ($resumen['pendientes_revision'] ?? 0),

        'cancelados_previamente' =>
            (int) ($resumen['cancelados_previamente'] ?? 0)
    ];
}

function registrarEnvioProcesando(
    PDO $db,
    int $idPromocion,
    int $idUsuario,
    string $correo,
    string $asunto
): int {

    $sql = "
        INSERT INTO historial_envios (
            id_promocion,
            id_usuario,
            correo_destino,
            asunto,
            estado,
            intentos,
            mensaje_error,
            fecha_envio,
            ultimo_intento
        )
        VALUES (
            ?,
            ?,
            ?,
            ?,
            'procesando',
            1,
            NULL,
            NULL,
            NOW()
        )
    ";

    $stmt = $db->prepare($sql);

    $stmt->execute([
        $idPromocion,
        $idUsuario,
        $correo,
        $asunto
    ]);

    return (int) $db->lastInsertId();
}

function finalizarEnvioRegistrado(
    PDO $db,
    int $idEnvio,
    string $estado,
    ?string $mensajeError = null
): void {

    if (
        !in_array(
            $estado,
            ['enviado', 'fallido', 'cancelado'],
            true
        )
    ) {
        throw new InvalidArgumentException(
            'Estado de envio no valido.'
        );
    }

    $sql = "
        UPDATE historial_envios
        SET
            estado = ?,
            mensaje_error = ?,
            fecha_envio = CASE
                WHEN ? = 'enviado'
                THEN NOW()
                ELSE NULL
            END
        WHERE id_envio = ?
            AND estado = 'procesando'
    ";

    $stmt = $db->prepare($sql);

    $stmt->execute([
        $estado,
        $mensajeError,
        $estado,
        $idEnvio
    ]);

    if ($stmt->rowCount() !== 1) {

        throw new RuntimeException(
            'No se pudo confirmar el estado del historial.'
        );
    }
}

function obtenerClienteAutorizado(
    PDO $db,
    int $idUsuario
): ?array {

    $sql = "
        SELECT
            u.id_usuario,
            u.nombre,
            u.correo
        FROM usuarios AS u

        INNER JOIN preferencias_notificaciones AS p
            ON p.id_usuario = u.id_usuario

        WHERE u.id_usuario = ?
            AND u.rol = 'cliente'
            AND p.recibir_promociones = 1
            AND p.fecha_consentimiento IS NOT NULL
            AND p.fecha_cancelacion IS NULL

        LIMIT 1
    ";

    $stmt = $db->prepare($sql);

    $stmt->execute([$idUsuario]);

    $cliente = $stmt->fetch(PDO::FETCH_ASSOC);

    return $cliente ?: null;
}

$bloqueoAdquirido = false;

$nombreBloqueo = null;

try {

    // ==========================================
    // 1. AUTENTICACION Y PERMISOS
    // ==========================================

    $administrador = verificarAdmin($db);

    // ==========================================
    // 2. RECIBIR DATOS JSON
    // ==========================================

    $contenido = file_get_contents('php://input');

    $datos = json_decode(
        $contenido,
        true
    );

    if (
        json_last_error() !== JSON_ERROR_NONE ||
        !is_array($datos)
    ) {

        responderEnvio(400, [
            'status' => 'error',
            'message' => 'El contenido JSON no es valido.'
        ]);

        return;
    }

    // ==========================================
    // 3. VALIDAR PROMOCION
    // ==========================================

    $idPromocion = $datos['id_promocion'] ?? null;

    if (
        !is_int($idPromocion) ||
        $idPromocion <= 0
    ) {

        responderEnvio(400, [
            'status' => 'error',
            'message' =>
                'El identificador de la promocion no es valido.'
        ]);

        return;
    }

    // ==========================================
    // 4. VALIDAR MODALIDAD
    // ==========================================

    $confirmarEnvio =
        $datos['confirmar_envio'] ?? false;

    if (!is_bool($confirmarEnvio)) {

        responderEnvio(400, [
            'status' => 'error',
            'message' =>
                'confirmar_envio debe ser true o false.'
        ]);

        return;
    }

    $limite = $datos['limite'] ?? 5;

    if (
        !is_int($limite) ||
        $limite < 1 ||
        $limite > 5
    ) {

        responderEnvio(400, [
            'status' => 'error',
            'message' =>
                'El limite debe estar entre 1 y 5.'
        ]);

        return;
    }

    // ==========================================
    // 5. CONSULTAR PROMOCION
    // ==========================================

    $promocion = obtenerPromocionEnvio(
        $db,
        $idPromocion
    );

    if ($promocion === null) {

        responderEnvio(404, [
            'status' => 'error',
            'message' => 'La promocion no existe.'
        ]);

        return;
    }

    if ((int) $promocion['vigente'] !== 1) {

        responderEnvio(409, [
            'status' => 'error',
            'message' =>
                'Solo se pueden enviar promociones activas y vigentes.'
        ]);

        return;
    }

    // ==========================================
    // 6. SIMULACION SIN ENVIAR CORREOS
    // ==========================================

    if (!$confirmarEnvio) {

        $resumen = obtenerResumenEnvio(
            $db,
            $idPromocion
        );

        responderEnvio(200, [
            'status' => 'success',
            'message' =>
                'Simulacion realizada correctamente.',
            'modo' => 'simulacion',
            'id_promocion' => $idPromocion,
            'titulo' => $promocion['titulo'],
            'resumen' => $resumen,
            'limite' => $limite,
            'procesados' => 0,
            'enviados' => 0,
            'fallidos' => 0,
            'cancelados' => 0
        ]);

        return;
    }

    // ==========================================
    // 7. BLOQUEAR ENVIOS CONCURRENTES
    // ==========================================

    $nombreBloqueo =
        'tu_menu_envio_promocion_' . $idPromocion;

    $stmtBloqueo = $db->prepare(
        'SELECT GET_LOCK(?, 0)'
    );

    $stmtBloqueo->execute([
        $nombreBloqueo
    ]);

    $bloqueoAdquirido =
        (int) $stmtBloqueo->fetchColumn() === 1;

    if (!$bloqueoAdquirido) {

        responderEnvio(409, [
            'status' => 'error',
            'message' =>
                'Esta promocion ya se esta procesando.'
        ]);

        return;
    }

    // ==========================================
    // 8. VOLVER A VALIDAR LA PROMOCION
    // ==========================================

    $promocion = obtenerPromocionEnvio(
        $db,
        $idPromocion
    );

    if (
        $promocion === null ||
        (int) $promocion['vigente'] !== 1
    ) {

        responderEnvio(409, [
            'status' => 'error',
            'message' =>
                'La promocion ya no esta disponible.'
        ]);

        return;
    }

    // ==========================================
    // 9. OBTENER CLIENTES SUSCRITOS
    // ==========================================

    $destinatarios = obtenerDestinatariosEnvio(
        $db,
        $idPromocion,
        $limite
    );

    $procesados = 0;

    $enviados = 0;

    $fallidos = 0;

    $cancelados = 0;

    $omitidos = 0;

    $resultados = [];

    $interrumpido = false;

    // ==========================================
    // 10. COMPROBAR SI EXISTEN DESTINATARIOS
    // ==========================================

    if (empty($destinatarios)) {

        responderEnvio(200, [
            'status' => 'success',
            'message' =>
                'No existen nuevos destinatarios disponibles.',
            'modo' => 'envio',
            'id_promocion' => $idPromocion,
            'procesados' => 0,
            'enviados' => 0,
            'fallidos' => 0,
            'cancelados' => 0,
            'omitidos' => 0,
            'interrumpido' => false,
            'resumen' => obtenerResumenEnvio(
                $db,
                $idPromocion
            ),
            'resultados' => []
        ]);

        return;
    }

    // ==========================================
    // 11. PREPARAR SERVICIO SMTP
    // ==========================================

    $servicioCorreo = new ServicioCorreo();

    // ==========================================
    // 12. PROCESAR DESTINATARIOS
    // ==========================================

    foreach ($destinatarios as $destinatario) {

        $idUsuario =
            (int) $destinatario['id_usuario'];

        // Comprobar nuevamente la vigencia.

        $promocionActual = obtenerPromocionEnvio(
            $db,
            $idPromocion
        );

        if (
            $promocionActual === null ||
            (int) $promocionActual['vigente'] !== 1
        ) {

            $interrumpido = true;

            break;
        }

        // Comprobar nuevamente el consentimiento.

        $cliente = obtenerClienteAutorizado(
            $db,
            $idUsuario
        );

        if ($cliente === null) {

            $omitidos++;

            continue;
        }

        $correoDestino = trim(
            (string) $cliente['correo']
        );

        $nombreDestino = trim(
            (string) $cliente['nombre']
        );

        // Generar contenido personalizado.

        $plantilla = PlantillaPromocion::generar(
            $cliente,
            $promocionActual
        );

        $asunto = $plantilla['asunto'];

        // Reservar el envio antes de contactar SMTP.
        // La restriccion UNIQUE evita duplicados.

        try {

            $idEnvio = registrarEnvioProcesando(
                $db,
                $idPromocion,
                $idUsuario,
                $correoDestino,
                $asunto
            );

        } catch (PDOException $e) {

            $codigoMariaDB =
                (int) ($e->errorInfo[1] ?? 0);

            if ($codigoMariaDB === 1062) {

                $omitidos++;

                continue;
            }

            throw $e;
        }

        $procesados++;

        // Validar correo electronico.

        if (
            !filter_var(
                $correoDestino,
                FILTER_VALIDATE_EMAIL
            )
        ) {

            finalizarEnvioRegistrado(
                $db,
                $idEnvio,
                'fallido',
                'Correo de destino no valido.'
            );

            $fallidos++;

            $resultados[] = [
                'id_envio' => $idEnvio,
                'id_usuario' => $idUsuario,
                'estado' => 'fallido',
                'message' =>
                    'Correo de destino no valido.'
            ];

            continue;
        }

        // Ultima comprobacion antes del envio.

        $clienteConfirmado =
            obtenerClienteAutorizado(
                $db,
                $idUsuario
            );

        $promocionConfirmada =
            obtenerPromocionEnvio(
                $db,
                $idPromocion
            );

        if (
            $clienteConfirmado === null ||
            $promocionConfirmada === null ||
            (int) $promocionConfirmada['vigente'] !== 1 ||
            trim((string) $clienteConfirmado['correo'])
                !== $correoDestino ||
            $promocionConfirmada !== $promocionActual
        ) {

            finalizarEnvioRegistrado(
                $db,
                $idEnvio,
                'cancelado',
                'El consentimiento, correo o promocion cambio antes del envio.'
            );

            $cancelados++;

            $resultados[] = [
                'id_envio' => $idEnvio,
                'id_usuario' => $idUsuario,
                'estado' => 'cancelado',
                'message' =>
                    'Las condiciones del envio cambiaron.'
            ];

            continue;
        }

        // ======================================
        // 13. ENVIAR CORREO REAL
        // ======================================

        $resultadoCorreo = $servicioCorreo->enviar(
            $correoDestino,
            $nombreDestino,
            $asunto,
            $plantilla['html'],
            $plantilla['texto']
        );

        // ======================================
        // 14. REGISTRAR RESULTADO
        // ======================================

        if (
            ($resultadoCorreo['status'] ?? '')
                === 'success'
        ) {

            finalizarEnvioRegistrado(
                $db,
                $idEnvio,
                'enviado'
            );

            $enviados++;

            $resultados[] = [
                'id_envio' => $idEnvio,
                'id_usuario' => $idUsuario,
                'estado' => 'enviado',
                'message' =>
                    'Correo aceptado por SMTP.'
            ];

        } else {

            finalizarEnvioRegistrado(
                $db,
                $idEnvio,
                'fallido',
                'No se pudo confirmar el envio SMTP. Requiere revision.'
            );

            $fallidos++;

            $resultados[] = [
                'id_envio' => $idEnvio,
                'id_usuario' => $idUsuario,
                'estado' => 'fallido',
                'message' =>
                    'No se pudo confirmar el envio.'
            ];

            // Detener el lote ante un error SMTP
            // para evitar fallos repetidos.

            $interrumpido = true;

            break;
        }
    }

    // ==========================================
    // 15. OBTENER RESUMEN FINAL
    // ==========================================

    $resumen = obtenerResumenEnvio(
        $db,
        $idPromocion
    );

    // ==========================================
    // 16. RESPUESTA JSON
    // ==========================================

    responderEnvio(200, [
        'status' => 'success',

        'message' => $interrumpido
            ? 'Lote interrumpido. Revisa los resultados.'
            : 'Lote procesado correctamente.',

        'modo' => 'envio',

        'id_promocion' => $idPromocion,

        'titulo' => $promocion['titulo'],

        'procesados' => $procesados,

        'enviados' => $enviados,

        'fallidos' => $fallidos,

        'cancelados' => $cancelados,

        'omitidos' => $omitidos,

        'interrumpido' => $interrumpido,

        'resumen' => $resumen,

        'resultados' => $resultados
    ]);

} catch (Throwable $e) {

    error_log(
        '[Tu Menu Envio Promocion] ' .
        $e->getMessage()
    );

    responderEnvio(500, [
        'status' => 'error',
        'message' =>
            'No se pudo completar el proceso. Revisa el historial antes de repetir el envio.'
    ]);

} finally {

    // ==========================================
    // 17. LIBERAR BLOQUEO
    // ==========================================

    if (
        $bloqueoAdquirido &&
        $nombreBloqueo !== null
    ) {

        try {

            $stmtLiberar = $db->prepare(
                'SELECT RELEASE_LOCK(?)'
            );

            $stmtLiberar->execute([
                $nombreBloqueo
            ]);

        } catch (Throwable $e) {

            error_log(
                '[Tu Menu Bloqueo SMTP] ' .
                $e->getMessage()
            );
        }
    }
}