<?php

declare(strict_types=1);

if (PHP_SAPI !== 'cli') {

    http_response_code(403);

    header('Content-Type: application/json; charset=UTF-8');

    echo json_encode([
        'status' => 'error',
        'message' => 'Acceso no permitido.'
    ], JSON_UNESCAPED_UNICODE);

    exit;
}

date_default_timezone_set('America/El_Salvador');

require_once __DIR__ . '/ServicioCorreo.php';

require_once __DIR__ . '/PlantillaPromocion.php';

try {

    $correoDestino = trim($argv[1] ?? '');

    if (
        !filter_var(
            $correoDestino,
            FILTER_VALIDATE_EMAIL
        )
    ) {

        throw new InvalidArgumentException(
            'Debes proporcionar un correo de destino válido.'
        );
    }

    $cliente = [
        'nombre' => 'Cliente de prueba',
        'correo' => $correoDestino
    ];

    $promocion = [
        'id_promocion' => 0,

        'titulo' => 'Prueba de promociones Tu Menú',

        'descripcion' =>
            'Este es un correo de prueba del sistema ' .
            'de notificaciones de Tu Menú. ' .
            'Si recibiste este mensaje, la conexión ' .
            'con Gmail SMTP está funcionando.',

        'codigo_promocional' => 'TESTCORREO',

        'condiciones' =>
            'Correo exclusivamente de prueba. ' .
            'No representa una promoción real ' .
            'ni puede canjearse en el restaurante.',

        'fecha_inicio' => date('Y-m-d H:i:s'),

        'fecha_fin' => date(
            'Y-m-d H:i:s',
            strtotime('+1 day')
        ),

        'exclusiva' => 0,

        'activa' => 1
    ];

    $plantilla = PlantillaPromocion::generar(
        $cliente,
        $promocion
    );

    $servicioCorreo = new ServicioCorreo();

    echo "====================================\n";
    echo "TU MENU - PRUEBA DE CORREO SMTP\n";
    echo "====================================\n\n";

    echo "Destino: {$correoDestino}\n";

    echo "Conectando con Gmail SMTP...\n\n";

    $resultado = $servicioCorreo->enviar(
        $correoDestino,
        $cliente['nombre'],
        $plantilla['asunto'],
        $plantilla['html'],
        $plantilla['texto']
    );

    echo json_encode(
        $resultado,
        JSON_PRETTY_PRINT |
        JSON_UNESCAPED_UNICODE |
        JSON_UNESCAPED_SLASHES
    );

    echo "\n\n";

    if ($resultado['status'] === 'success') {

        echo "CORREO ACEPTADO POR GMAIL SMTP.\n";

        echo "Revisa la bandeja de entrada y spam.\n";

        exit(0);
    }

    echo "NO SE PUDO CONFIRMAR EL ENVIO.\n";

    exit(1);

} catch (Throwable $e) {

    echo json_encode([
        'status' => 'error',
        'message' => $e->getMessage()
    ], JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE);

    echo "\n";

    exit(1);
}