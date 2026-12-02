<?php

require_once __DIR__ . '/../auth.php';

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');

// =====================================================
// RESPUESTA JSON
// =====================================================

function responder($codigo, $datos)
{

    http_response_code($codigo);

    echo json_encode(
        $datos,
        JSON_UNESCAPED_UNICODE |
            JSON_UNESCAPED_SLASHES
    );

    exit;
}

// =====================================================
// VALIDAR METODO HTTP
// =====================================================

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {

    responder(405, [

        "status" => "error",

        "message" => "Metodo no permitido"

    ]);
}

// =====================================================
// PROCESAR SOLICITUD
// =====================================================

try {

    // =================================================
    // VERIFICAR PERMISOS DE ADMINISTRADOR
    // =================================================

    verificarAdmin($db);

    // =================================================
    // RECIBIR DATOS
    // =================================================

    $contenido = file_get_contents("php://input");

    $tipoContenido = $_SERVER['CONTENT_TYPE'] ?? '';

    if (
        stripos(
            $tipoContenido,
            'application/json'
        ) !== false
    ) {

        $datos = json_decode($contenido, true);

        if (
            json_last_error() !== JSON_ERROR_NONE ||
            !is_array($datos)
        ) {

            responder(400, [

                "status" => "error",

                "message" => "JSON no valido"

            ]);
        }
    } else {

        $datos = $_POST;
    }

    // =================================================
    // VALIDAR IDENTIFICADOR DE PROMOCION
    // =================================================

    $valorId = $datos['id_promocion'] ?? null;

    if (
        !is_int($valorId) &&
        !is_string($valorId)
    ) {

        responder(400, [

            "status" => "error",

            "message" =>
            "Identificador de promocion no valido"

        ]);
    }

    $id_promocion = filter_var(

        $valorId,

        FILTER_VALIDATE_INT,

        [
            'options' => [

                'min_range' => 1,

                'max_range' => 2147483647

            ]
        ]
    );

    if ($id_promocion === false) {

        responder(400, [

            "status" => "error",

            "message" =>
            "Identificador de promocion no valido"

        ]);
    }

    // =================================================
    // INICIAR TRANSACCION
    // =================================================

    $db->beginTransaction();

    // =================================================
    // VERIFICAR EXISTENCIA DE LA PROMOCION
    // =================================================

    $sqlPromocion = "SELECT

                        id_promocion,
                        titulo,
                        imagen,
                        activa

                     FROM promociones

                     WHERE id_promocion = ?

                     FOR UPDATE";

    $stmtPromocion = $db->prepare(
        $sqlPromocion
    );

    $stmtPromocion->execute([
        $id_promocion
    ]);

    $promocion = $stmtPromocion->fetch(
        PDO::FETCH_ASSOC
    );

    if (!$promocion) {

        $db->rollBack();

        responder(404, [

            "status" => "error",

            "message" => "La promocion no existe"

        ]);
    }

    // =================================================
    // CONSULTAR HISTORIAL DE ENVIOS
    // =================================================

    $sqlHistorial = "SELECT

                        COUNT(*) AS total_envios

                     FROM historial_envios

                     WHERE id_promocion = ?";

    $stmtHistorial = $db->prepare(
        $sqlHistorial
    );

    $stmtHistorial->execute([
        $id_promocion
    ]);

    $totalEnvios = (int) $stmtHistorial->fetchColumn();

    // =================================================
    // VERIFICAR SI EXISTEN ENVIOS EN PROCESAMIENTO
    // =================================================

    $sqlProcesando = "SELECT COUNT(*)

                      FROM historial_envios

                      WHERE id_promocion = ?

                      AND estado = 'procesando'";

    $stmtProcesando = $db->prepare(
        $sqlProcesando
    );

    $stmtProcesando->execute([
        $id_promocion
    ]);

    $totalProcesando =
        (int) $stmtProcesando->fetchColumn();

    if ($totalProcesando > 0) {

        $db->rollBack();

        responder(409, [

            "status" => "error",

            "message" =>
            "La promocion tiene envios en proceso. Intente nuevamente mas tarde"

        ]);
    }

    // =================================================
    // CASO 1: PROMOCION CON HISTORIAL
    // =================================================

    if ($totalEnvios > 0) {

        // Desactivar promocion

        $sqlDesactivar = "UPDATE promociones

                          SET activa = 0

                          WHERE id_promocion = ?";

        $stmtDesactivar = $db->prepare(
            $sqlDesactivar
        );

        $stmtDesactivar->execute([
            $id_promocion
        ]);

        // Cancelar correos pendientes

        $sqlCancelar = "UPDATE historial_envios

                        SET estado = 'cancelado'

                        WHERE id_promocion = ?

                        AND estado IN (
                            'pendiente',
                            'fallido'
                        )";

        $stmtCancelar = $db->prepare(
            $sqlCancelar
        );

        $stmtCancelar->execute([
            $id_promocion
        ]);

        $totalCancelados =
            $stmtCancelar->rowCount();

        // Confirmar cambios

        $db->commit();

        responder(200, [

            "status" => "success",

            "message" =>
            "Promocion desactivada para conservar el historial de envios",

            "id_promocion" => $id_promocion,

            "accion" => "desactivada",

            "eliminada" => false,

            "activa" => 0,

            "total_envios" => $totalEnvios,

            "envios_cancelados" => $totalCancelados

        ]);
    }

    // =================================================
    // CASO 2: PROMOCION SIN HISTORIAL
    // =================================================

    $sqlEliminar = "DELETE FROM promociones

                    WHERE id_promocion = ?";

    $stmtEliminar = $db->prepare(
        $sqlEliminar
    );

    $stmtEliminar->execute([
        $id_promocion
    ]);

    if ($stmtEliminar->rowCount() !== 1) {

        $db->rollBack();

        responder(409, [

            "status" => "error",

            "message" =>
            "No se pudo eliminar la promocion"

        ]);
    }

    // =================================================
    // CONFIRMAR ELIMINACION
    // =================================================

    $db->commit();

    // =================================================
    // RESPUESTA EXITOSA
    // =================================================

    responder(200, [

        "status" => "success",

        "message" =>
        "Promocion eliminada correctamente",

        "id_promocion" => $id_promocion,

        "accion" => "eliminada",

        "eliminada" => true,

        "total_envios" => 0,

        "envios_cancelados" => 0

    ]);
} catch (PDOException $e) {

    if ($db->inTransaction()) {

        $db->rollBack();
    }

    error_log(
        "Error al eliminar promocion: " .
            $e->getMessage()
    );

    if ($e->getCode() === '23000') {

        responder(409, [

            "status" => "error",

            "message" =>
            "La promocion tiene registros relacionados. Actualice e intente nuevamente"

        ]);
    }

    responder(500, [

        "status" => "error",

        "message" =>
        "Error al eliminar promocion"

    ]);
} catch (Throwable $e) {

    if ($db->inTransaction()) {

        $db->rollBack();
    }

    error_log(
        "Error interno al eliminar promocion: " .
            $e->getMessage()
    );

    responder(500, [

        "status" => "error",

        "message" =>
        "Error interno del servidor"

    ]);
}
