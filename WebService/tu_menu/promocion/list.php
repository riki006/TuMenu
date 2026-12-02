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

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {

    responder(405, [
        "status" => "error",
        "message" => "Metodo no permitido"
    ]);
}

// =====================================================
// PARAMETROS DE CONSULTA
// =====================================================

$admin = $_GET['admin'] ?? '0';

$buscar = $_GET['buscar'] ?? '';

if (
    !in_array($admin, ['0', '1'], true) ||
    !is_string($buscar)
) {

    responder(400, [
        "status" => "error",
        "message" => "Parametros no validos"
    ]);
}

$admin = (int) $admin;

$buscar = trim($buscar);

$usuario = null;

$esCliente = false;

// =====================================================
// VERIFICAR AUTENTICACION
// =====================================================

try {

    if ($admin === 1) {

        $usuario = verificarAdmin($db);
    } elseif (obtenerAuthorization() !== '') {

        $usuario = verificarToken($db);

        $esCliente = $usuario['rol'] === 'cliente';
    }

    // =================================================
    // CONSULTAR PROMOCIONES
    // =================================================

    $sql = "SELECT
                pr.id_promocion,
                pr.id_platillo,
                pr.creado_por,
                p.nombre AS nombre_platillo,
                pr.titulo,
                pr.descripcion,
                pr.imagen,
                pr.codigo_promocional,
                pr.condiciones,
                pr.fecha_inicio,
                pr.fecha_fin,
                pr.exclusiva,
                pr.activa,
                pr.fecha_creacion,
                pr.fecha_actualizacion,

                CASE

                    WHEN pr.activa = 0
                        THEN 'inactiva'

                    WHEN pr.fecha_fin <= NOW()
                        THEN 'vencida'

                    WHEN pr.fecha_inicio > NOW()
                        THEN 'programada'

                    ELSE 'vigente'

                END AS estado

            FROM promociones pr

            LEFT JOIN platillos p
                ON pr.id_platillo = p.id_platillo

            WHERE 1 = 1";

    $parametros = [];

    // =================================================
    // FILTROS PARA CLIENTES E INVITADOS
    // =================================================

    if ($admin !== 1) {

        $sql .= " AND pr.activa = 1";

        $sql .= " AND pr.fecha_inicio <= NOW()";

        $sql .= " AND pr.fecha_fin > NOW()";

        // Ocultar promociones exclusivas a invitados

        if (!$esCliente) {

            $sql .= " AND pr.exclusiva = 0";
        }
    }

    // =================================================
    // BUSQUEDA DE PROMOCIONES
    // =================================================

    if ($buscar !== '') {

        $sql .= " AND (
                    pr.titulo LIKE ?
                    OR pr.descripcion LIKE ?
                    OR p.nombre LIKE ?
                  )";

        $parametros[] = "%" . $buscar . "%";

        $parametros[] = "%" . $buscar . "%";

        $parametros[] = "%" . $buscar . "%";
    }

    // =================================================
    // ORDENAR RESULTADOS
    // =================================================

    $sql .= " ORDER BY
                pr.fecha_creacion DESC,
                pr.id_promocion DESC";

    $stmt = $db->prepare($sql);

    $stmt->execute($parametros);

    $promociones = $stmt->fetchAll(
        PDO::FETCH_ASSOC
    );

    // =================================================
    // NORMALIZAR TIPOS DE DATOS PARA ANDROID
    // =================================================

    foreach ($promociones as &$promocion) {

        $promocion['id_promocion'] =
            (int) $promocion['id_promocion'];

        $promocion['id_platillo'] =
            $promocion['id_platillo'] !== null
            ? (int) $promocion['id_platillo']
            : null;

        $promocion['creado_por'] =
            $promocion['creado_por'] !== null
            ? (int) $promocion['creado_por']
            : null;

        $promocion['exclusiva'] =
            (int) $promocion['exclusiva'];

        $promocion['activa'] =
            (int) $promocion['activa'];

        // El identificador del administrador
        // no es necesario para clientes e invitados.

        if ($admin !== 1) {

            unset($promocion['creado_por']);
        }
    }

    unset($promocion);

    // =================================================
    // RESPUESTA EXITOSA
    // =================================================

    responder(200, [

        "status" => "success",

        "message" =>
        "Promociones obtenidas correctamente",

        "total" => count($promociones),

        "promociones" => $promociones

    ]);
} catch (PDOException $e) {

    error_log(
        "Error al listar promociones: " .
            $e->getMessage()
    );

    responder(500, [

        "status" => "error",

        "message" =>
        "Error al consultar promociones"

    ]);
}
