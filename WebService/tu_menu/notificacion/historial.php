<?php

declare(strict_types=1);

header('Content-Type: application/json; charset=UTF-8');
header('Cache-Control: no-store, no-cache, must-revalidate');

date_default_timezone_set('America/El_Salvador');

// ==========================================
// VALIDAR METODO HTTP
// ==========================================

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {

    header('Allow: GET');

    http_response_code(405);

    echo json_encode([
        'status' => 'error',
        'message' => 'Metodo no permitido.'
    ], JSON_UNESCAPED_UNICODE);

    exit;
}

require_once __DIR__ . '/../auth.php';

// ==========================================
// FUNCION DE RESPUESTA
// ==========================================

function responderHistorial(
    int $codigo,
    array $datos
): void {

    http_response_code($codigo);

    echo json_encode(
        $datos,
        JSON_UNESCAPED_UNICODE |
        JSON_UNESCAPED_SLASHES
    );
}

try {

    // ==========================================
    // 1. VERIFICAR ADMINISTRADOR
    // ==========================================

    verificarAdmin($db);

    // ==========================================
    // 2. RECIBIR FILTROS
    // ==========================================

    $buscar = $_GET['buscar'] ?? '';

    $estado = $_GET['estado'] ?? 'todos';

    $idPromocion = $_GET['id_promocion'] ?? null;

    $pagina = $_GET['pagina'] ?? '1';

    $limite = $_GET['limite'] ?? '20';

    // ==========================================
    // 3. VALIDAR BUSQUEDA
    // ==========================================

    if (!is_string($buscar)) {

        responderHistorial(400, [
            'status' => 'error',
            'message' => 'Busqueda no valida.'
        ]);

        exit;
    }

    $buscar = trim($buscar);

    if (strlen($buscar) > 200) {

        responderHistorial(400, [
            'status' => 'error',
            'message' => 'La busqueda es demasiado larga.'
        ]);

        exit;
    }

    // ==========================================
    // 4. VALIDAR ESTADO
    // ==========================================

    $estadosPermitidos = [
        'todos',
        'pendiente',
        'procesando',
        'enviado',
        'fallido',
        'cancelado'
    ];

    if (
        !is_string($estado) ||
        !in_array(
            $estado,
            $estadosPermitidos,
            true
        )
    ) {

        responderHistorial(400, [
            'status' => 'error',
            'message' => 'Estado de envio no valido.'
        ]);

        exit;
    }

    // ==========================================
    // 5. VALIDAR IDENTIFICADOR DE PROMOCION
    // ==========================================

    if ($idPromocion !== null) {

        $idPromocion = filter_var(
            $idPromocion,
            FILTER_VALIDATE_INT,
            [
                'options' => [
                    'min_range' => 1,
                    'max_range' => 2147483647
                ]
            ]
        );

        if ($idPromocion === false) {

            responderHistorial(400, [
                'status' => 'error',
                'message' =>
                    'Identificador de promocion no valido.'
            ]);

            exit;
        }
    }

    // ==========================================
    // 6. VALIDAR PAGINACION
    // ==========================================

    $pagina = filter_var(
        $pagina,
        FILTER_VALIDATE_INT,
        [
            'options' => [
                'min_range' => 1,
                'max_range' => 1000000
            ]
        ]
    );

    $limite = filter_var(
        $limite,
        FILTER_VALIDATE_INT,
        [
            'options' => [
                'min_range' => 1,
                'max_range' => 100
            ]
        ]
    );

    if (
        $pagina === false ||
        $limite === false
    ) {

        responderHistorial(400, [
            'status' => 'error',
            'message' =>
                'Los parametros de paginacion no son validos.'
        ]);

        exit;
    }

    // ==========================================
    // 7. CONSTRUIR CONSULTA BASE
    // ==========================================

    $consultaBase = "
        FROM historial_envios AS h

        LEFT JOIN promociones AS p
            ON p.id_promocion = h.id_promocion

        LEFT JOIN usuarios AS u
            ON u.id_usuario = h.id_usuario
    ";

    $condiciones = [];

    $parametros = [];

    // ==========================================
    // 8. FILTRO DE PROMOCION
    // ==========================================

    if ($idPromocion !== null) {

        $condiciones[] = "h.id_promocion = ?";

        $parametros[] = $idPromocion;
    }

    // ==========================================
    // 9. FILTRO DE BUSQUEDA
    // ==========================================

    if ($buscar !== '') {

        $condiciones[] = "
            (
                LOCATE(?, h.correo_destino) > 0
                OR LOCATE(?, h.asunto) > 0
                OR LOCATE(?, u.nombre) > 0
                OR LOCATE(?, p.titulo) > 0
            )
        ";

        $parametros[] = $buscar;
        $parametros[] = $buscar;
        $parametros[] = $buscar;
        $parametros[] = $buscar;
    }

    // ==========================================
    // 10. FILTRO DE ESTADO
    // ==========================================

    if ($estado !== 'todos') {

        $condiciones[] = "h.estado = ?";

        $parametros[] = $estado;
    }

    $where = '';

    if (!empty($condiciones)) {

        $where = " WHERE " .
            implode(" AND ", $condiciones);
    }

    // Mantener una lectura consistente de los
    // registros, conteos y estadisticas.

    $db->exec(
        "SET TRANSACTION ISOLATION LEVEL REPEATABLE READ"
    );

    $db->beginTransaction();

    // ==========================================
    // 11. ESTADISTICAS GENERALES
    // ==========================================

    $sqlEstadisticas = "
        SELECT

            COUNT(*) AS total,

            COALESCE(SUM(
                CASE
                    WHEN estado = 'enviado'
                    THEN 1 ELSE 0
                END
            ), 0) AS enviados,

            COALESCE(SUM(
                CASE
                    WHEN estado = 'fallido'
                    THEN 1 ELSE 0
                END
            ), 0) AS fallidos,

            COALESCE(SUM(
                CASE
                    WHEN estado = 'pendiente'
                    THEN 1 ELSE 0
                END
            ), 0) AS pendientes,

            COALESCE(SUM(
                CASE
                    WHEN estado = 'procesando'
                    THEN 1 ELSE 0
                END
            ), 0) AS procesando,

            COALESCE(SUM(
                CASE
                    WHEN estado = 'cancelado'
                    THEN 1 ELSE 0
                END
            ), 0) AS cancelados,

            COALESCE(SUM(intentos), 0)
                AS total_intentos

        FROM historial_envios
    ";

    $stmtEstadisticas = $db->query(
        $sqlEstadisticas
    );

    $datosEstadisticas =
        $stmtEstadisticas->fetch(
            PDO::FETCH_ASSOC
        );

    $estadisticas = [

        'total' =>
            (int) ($datosEstadisticas['total'] ?? 0),

        'enviados' =>
            (int) ($datosEstadisticas['enviados'] ?? 0),

        'fallidos' =>
            (int) ($datosEstadisticas['fallidos'] ?? 0),

        'pendientes' =>
            (int) ($datosEstadisticas['pendientes'] ?? 0),

        'procesando' =>
            (int) ($datosEstadisticas['procesando'] ?? 0),

        'cancelados' =>
            (int) ($datosEstadisticas['cancelados'] ?? 0),

        'total_intentos' =>
            (int) ($datosEstadisticas['total_intentos'] ?? 0)
    ];

    // ==========================================
    // 12. CONTAR RESULTADOS FILTRADOS
    // ==========================================

    $sqlConteo = "
        SELECT COUNT(*)
        {$consultaBase}
        {$where}
    ";

    $stmtConteo = $db->prepare(
        $sqlConteo
    );

    $stmtConteo->execute(
        $parametros
    );

    $totalFiltrados =
        (int) $stmtConteo->fetchColumn();

    // ==========================================
    // 13. CALCULAR PAGINACION
    // ==========================================

    $totalPaginas = max(
        1,
        (int) ceil(
            $totalFiltrados / $limite
        )
    );

    $pagina = min(
        $pagina,
        $totalPaginas
    );

    $offset = ($pagina - 1) * $limite;

    // ==========================================
    // 14. CONSULTAR HISTORIAL
    // ==========================================

    $sqlHistorial = "
        SELECT

            h.id_envio,

            h.id_promocion,

            h.id_usuario,

            p.titulo AS titulo_promocion,

            u.nombre AS nombre_usuario,

            h.correo_destino,

            h.asunto,

            h.estado,

            h.intentos,

            h.mensaje_error,

            h.fecha_envio,

            h.ultimo_intento,

            h.fecha_creacion,

            h.fecha_actualizacion

        {$consultaBase}

        {$where}

        ORDER BY
            h.id_envio DESC

        LIMIT {$limite}

        OFFSET {$offset}
    ";

    $stmtHistorial = $db->prepare(
        $sqlHistorial
    );

    $stmtHistorial->execute(
        $parametros
    );

    $registros = $stmtHistorial->fetchAll(
        PDO::FETCH_ASSOC
    );

    // ==========================================
    // 15. NORMALIZAR DATOS
    // ==========================================

    $historial = [];

    foreach ($registros as $registro) {

        $historial[] = [

            'id_envio' =>
                (int) $registro['id_envio'],

            'id_promocion' =>
                (int) $registro['id_promocion'],

            'id_usuario' =>
                (int) $registro['id_usuario'],

            'titulo_promocion' =>
                $registro['titulo_promocion'],

            'nombre_usuario' =>
                $registro['nombre_usuario'],

            'correo_destino' =>
                $registro['correo_destino'],

            'asunto' =>
                $registro['asunto'],

            'estado' =>
                $registro['estado'],

            'intentos' =>
                (int) $registro['intentos'],

            'mensaje_error' =>
                $registro['mensaje_error'],

            'fecha_envio' =>
                $registro['fecha_envio'],

            'ultimo_intento' =>
                $registro['ultimo_intento'],

            'fecha_creacion' =>
                $registro['fecha_creacion'],

            'fecha_actualizacion' =>
                $registro['fecha_actualizacion']
        ];
    }

    $db->commit();

    // ==========================================
    // 16. RESPUESTA FINAL
    // ==========================================

    responderHistorial(200, [

        'status' => 'success',

        'message' =>
            'Historial obtenido correctamente.',

        'estadisticas' =>
            $estadisticas,

        'filtros' => [

            'buscar' => $buscar,

            'estado' => $estado,

            'id_promocion' => $idPromocion
        ],

        'paginacion' => [

            'pagina' => $pagina,

            'limite' => $limite,

            'total_registros' =>
                $totalFiltrados,

            'total_paginas' =>
                $totalPaginas,

            'tiene_anterior' =>
                $pagina > 1,

            'tiene_siguiente' =>
                $pagina < $totalPaginas
        ],

        'historial' =>
            $historial
    ]);

} catch (Throwable $e) {

    if ($db->inTransaction()) {

        $db->rollBack();
    }

    error_log(
        '[Tu Menu Historial Envios] ' .
        $e->getMessage()
    );

    responderHistorial(500, [

        'status' => 'error',

        'message' =>
            'No se pudo obtener el historial de envios.'
    ]);
}