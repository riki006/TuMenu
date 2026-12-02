<?php

require_once __DIR__ . '/../auth.php';

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');

// =====================================================
// RESPUESTA JSON
// =====================================================

function responder($codigo, $datos) {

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
// VALIDAR IDENTIFICADOR DE PROMOCION
// =====================================================

$id_promocion = filter_var(

    $_GET['id_promocion'] ?? null,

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

// =====================================================
// PARAMETROS DE AUTENTICACION
// =====================================================

$admin = $_GET['admin'] ?? '0';

if (!in_array($admin, ['0', '1'], true)) {

    responder(400, [

        "status" => "error",

        "message" => "Parametro admin no valido"

    ]);
}

$admin = (int) $admin;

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
    // CONSULTAR PROMOCION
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

            WHERE pr.id_promocion = ?";

    $parametros = [$id_promocion];

    // =================================================
    // RESTRICCIONES PARA CLIENTES E INVITADOS
    // =================================================

    if ($admin !== 1) {

        $sql .= " AND pr.activa = 1";

        $sql .= " AND pr.fecha_inicio <= NOW()";

        $sql .= " AND pr.fecha_fin > NOW()";

        if (!$esCliente) {

            $sql .= " AND pr.exclusiva = 0";
        }
    }

    $sql .= " LIMIT 1";

    $stmt = $db->prepare($sql);

    $stmt->execute($parametros);

    $promocion = $stmt->fetch(
        PDO::FETCH_ASSOC
    );

    // =================================================
    // VERIFICAR EXISTENCIA
    // =================================================

    if (!$promocion) {

        responder(404, [

            "status" => "error",

            "message" =>
                "Promocion no encontrada o no disponible"

        ]);
    }

    // =================================================
    // NORMALIZAR TIPOS DE DATOS
    // =================================================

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

    if ($admin !== 1) {

        unset($promocion['creado_por']);
    }

    // =================================================
    // RESPUESTA EXITOSA
    // =================================================

    responder(200, [

        "status" => "success",

        "message" =>
            "Promocion obtenida correctamente",

        "promocion" => $promocion

    ]);

} catch (PDOException $e) {

    error_log(
        "Error al consultar promocion: " .
        $e->getMessage()
    );

    responder(500, [

        "status" => "error",

        "message" =>
            "Error al consultar promocion"

    ]);
}