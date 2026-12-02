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
// VALIDAR CAMPOS DE TEXTO
// =====================================================

function obtenerTexto(
    $datos,
    $campo,
    $maximo,
    $obligatorio = false
) {

    $valor = $datos[$campo] ?? '';

    if (!is_string($valor)) {

        responder(400, [
            "status" => "error",
            "message" => "Campo no valido: " . $campo
        ]);
    }

    $valor = trim($valor);

    if (
        ($obligatorio && $valor === '') ||
        mb_strlen($valor, 'UTF-8') > $maximo
    ) {

        responder(400, [
            "status" => "error",
            "message" => "Verifique el campo: " . $campo
        ]);
    }

    return $valor === '' ? null : $valor;
}

// =====================================================
// VALIDAR IDENTIFICADORES
// =====================================================

function validarIdentificador($valor)
{

    if (!is_int($valor) && !is_string($valor)) {
        return false;
    }

    return filter_var(
        $valor,
        FILTER_VALIDATE_INT,
        [
            'options' => [
                'min_range' => 1,
                'max_range' => 2147483647
            ]
        ]
    );
}

// =====================================================
// VALIDAR FECHAS
// =====================================================

function validarFecha($valor)
{

    if (!is_string($valor)) {
        return false;
    }

    $zona = new DateTimeZone(
        'America/El_Salvador'
    );

    $fecha = DateTimeImmutable::createFromFormat(
        '!Y-m-d H:i:s',
        $valor,
        $zona
    );

    if ($fecha === false) {
        return false;
    }

    if ($fecha->format('Y-m-d H:i:s') !== $valor) {
        return false;
    }

    if ((int) $fecha->format('Y') < 1000) {
        return false;
    }

    return $fecha;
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

    $id_promocion = validarIdentificador(
        $datos['id_promocion'] ?? null
    );

    if ($id_promocion === false) {

        responder(400, [
            "status" => "error",
            "message" =>
            "Identificador de promocion no valido"
        ]);
    }

    // =================================================
    // VERIFICAR CAMPOS DEL FORMULARIO
    // =================================================

    $campos = [
        'id_platillo',
        'titulo',
        'descripcion',
        'imagen',
        'codigo_promocional',
        'condiciones',
        'fecha_inicio',
        'fecha_fin',
        'exclusiva',
        'activa'
    ];

    foreach ($campos as $campo) {

        if (!array_key_exists($campo, $datos)) {

            responder(400, [
                "status" => "error",
                "message" =>
                "Falta el campo: " . $campo
            ]);
        }
    }

    // =================================================
    // OBTENER INFORMACION DE LA PROMOCION
    // =================================================

    $titulo = obtenerTexto(
        $datos,
        'titulo',
        150,
        true
    );

    $descripcion = obtenerTexto(
        $datos,
        'descripcion',
        10000,
        true
    );

    $imagen = obtenerTexto(
        $datos,
        'imagen',
        1000
    );

    $codigo_promocional = obtenerTexto(
        $datos,
        'codigo_promocional',
        50
    );

    $condiciones = obtenerTexto(
        $datos,
        'condiciones',
        10000
    );

    // =================================================
    // VALIDAR IMAGEN PROMOCIONAL
    // =================================================

    if ($imagen !== null) {

        if (
            !preg_match(
                '/^fotos_promociones\/[a-f0-9]{32}\.(jpg|png|webp)$/D',
                $imagen
            )
        ) {

            responder(400, [
                "status" => "error",
                "message" => "Ruta de imagen no valida"
            ]);
        }

        $rutaImagen = __DIR__ . '/../' . $imagen;

        if (!is_file($rutaImagen)) {

            responder(400, [
                "status" => "error",
                "message" => "La imagen no existe"
            ]);
        }
    }

    // =================================================
    // VALIDAR PLATILLO RELACIONADO
    // =================================================

    $id_platillo = $datos['id_platillo'];

    if ($id_platillo !== null && $id_platillo !== '') {

        $id_platillo = validarIdentificador(
            $id_platillo
        );

        if ($id_platillo === false) {

            responder(400, [
                "status" => "error",
                "message" =>
                "Identificador de platillo no valido"
            ]);
        }
    } else {

        $id_platillo = null;
    }

    // =================================================
    // VALIDAR TIPO Y ESTADO
    // =================================================

    $exclusiva = $datos['exclusiva'];

    $activa = $datos['activa'];

    if (
        !in_array(
            $exclusiva,
            [0, 1, '0', '1'],
            true
        ) ||
        !in_array(
            $activa,
            [0, 1, '0', '1'],
            true
        )
    ) {

        responder(400, [
            "status" => "error",
            "message" =>
            "Estado de promocion no valido"
        ]);
    }

    $exclusiva = (int) $exclusiva;

    $activa = (int) $activa;

    // =================================================
    // VALIDAR FECHAS DE VIGENCIA
    // =================================================

    $inicio = validarFecha(
        $datos['fecha_inicio']
    );

    $fin = validarFecha(
        $datos['fecha_fin']
    );

    if ($inicio === false || $fin === false) {

        responder(400, [
            "status" => "error",
            "message" =>
            "Las fechas deben tener el formato YYYY-MM-DD HH:MM:SS"
        ]);
    }

    if ($fin <= $inicio) {

        responder(400, [
            "status" => "error",
            "message" =>
            "La fecha final debe ser posterior a la fecha inicial"
        ]);
    }

    // =================================================
    // VALIDAR PROMOCIONES ACTIVAS
    // =================================================

    $ahora = new DateTimeImmutable(
        'now',
        new DateTimeZone('America/El_Salvador')
    );

    if ($activa === 1 && $fin <= $ahora) {

        responder(400, [
            "status" => "error",
            "message" =>
            "Una promocion activa debe tener una fecha final futura"
        ]);
    }

    // =================================================
    // INICIAR TRANSACCION
    // =================================================

    $db->beginTransaction();

    // =================================================
    // VERIFICAR EXISTENCIA DE LA PROMOCION
    // =================================================

    $sqlExiste = "SELECT
                        id_promocion,
                        imagen
                  FROM promociones
                  WHERE id_promocion = ?
                  FOR UPDATE";

    $stmtExiste = $db->prepare($sqlExiste);

    $stmtExiste->execute([
        $id_promocion
    ]);

    $promocionActual = $stmtExiste->fetch(
        PDO::FETCH_ASSOC
    );

    if (!$promocionActual) {

        $db->rollBack();

        responder(404, [
            "status" => "error",
            "message" => "La promocion no existe"
        ]);
    }

    // =================================================
    // VERIFICAR EXISTENCIA DEL PLATILLO
    // =================================================

    if ($id_platillo !== null) {

        $sqlPlatillo = "SELECT id_platillo
                        FROM platillos
                        WHERE id_platillo = ?
                        LIMIT 1";

        $stmtPlatillo = $db->prepare(
            $sqlPlatillo
        );

        $stmtPlatillo->execute([
            $id_platillo
        ]);

        if (!$stmtPlatillo->fetch(PDO::FETCH_ASSOC)) {

            $db->rollBack();

            responder(404, [
                "status" => "error",
                "message" =>
                "El platillo seleccionado no existe"
            ]);
        }
    }

    // =================================================
    // ACTUALIZAR PROMOCION
    // =================================================

    $sql = "UPDATE promociones

            SET

                id_platillo = ?,

                titulo = ?,

                descripcion = ?,

                imagen = ?,

                codigo_promocional = ?,

                condiciones = ?,

                fecha_inicio = ?,

                fecha_fin = ?,

                exclusiva = ?,

                activa = ?

            WHERE id_promocion = ?";

    $stmt = $db->prepare($sql);

    $stmt->execute([

        $id_platillo,

        $titulo,

        $descripcion,

        $imagen,

        $codigo_promocional,

        $condiciones,

        $inicio->format('Y-m-d H:i:s'),

        $fin->format('Y-m-d H:i:s'),

        $exclusiva,

        $activa,

        $id_promocion

    ]);

    // =================================================
    // CONFIRMAR CAMBIOS
    // =================================================

    $db->commit();

    // =================================================
    // RESPUESTA EXITOSA
    // =================================================

    responder(200, [

        "status" => "success",

        "message" =>
        "Promocion actualizada correctamente",

        "id_promocion" => $id_promocion

    ]);
} catch (PDOException $e) {

    if ($db->inTransaction()) {

        $db->rollBack();
    }

    error_log(
        "Error al actualizar promocion: " .
            $e->getMessage()
    );

    if ($e->getCode() === '23000') {

        responder(409, [

            "status" => "error",

            "message" =>
            "Verifique los datos de la promocion"

        ]);
    }

    responder(500, [

        "status" => "error",

        "message" =>
        "Error al actualizar promocion"

    ]);
} catch (Throwable $e) {

    if ($db->inTransaction()) {

        $db->rollBack();
    }

    error_log(
        "Error interno al editar promocion: " .
            $e->getMessage()
    );

    responder(500, [

        "status" => "error",

        "message" => "Error interno del servidor"

    ]);
}
