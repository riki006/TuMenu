<?php

declare(strict_types=1);

final class PlantillaPromocion
{
    private static function escapar($valor): string
    {
        return htmlspecialchars(
            (string) ($valor ?? ''),
            ENT_QUOTES | ENT_SUBSTITUTE,
            'UTF-8'
        );
    }

    private static function formatearFecha(
        $fecha
    ): string {

        if (empty($fecha)) {
            return 'No especificada';
        }

        try {

            $fechaObjeto = new DateTimeImmutable(
                (string) $fecha,
                new DateTimeZone('America/El_Salvador')
            );

            return $fechaObjeto->format('d/m/Y H:i');

        } catch (Throwable $e) {

            return (string) $fecha;
        }
    }

    private static function urlHttpsValida(
        string $url
    ): bool {

        if (!filter_var($url, FILTER_VALIDATE_URL)) {
            return false;
        }

        $partes = parse_url($url);

        if ($partes === false) {
            return false;
        }

        return
            strtolower($partes['scheme'] ?? '') === 'https' &&
            !empty($partes['host']) &&
            !isset($partes['user']) &&
            !isset($partes['pass']);
    }

    public static function generar(
        array $cliente,
        array $promocion,
        ?string $urlImagen = null,
        ?string $urlCancelar = null
    ): array {

        $nombreOriginal =
            $cliente['nombre'] ?? 'Cliente';

        $tituloOriginal =
            $promocion['titulo'] ?? 'Promoción especial';

        $descripcionOriginal =
            $promocion['descripcion'] ?? '';

        $codigoOriginal =
            $promocion['codigo_promocional'] ?? '';

        $condicionesOriginal =
            $promocion['condiciones'] ?? '';

        $inicioOriginal = self::formatearFecha(
            $promocion['fecha_inicio'] ?? null
        );

        $finOriginal = self::formatearFecha(
            $promocion['fecha_fin'] ?? null
        );

        $nombre = self::escapar($nombreOriginal);

        $titulo = self::escapar($tituloOriginal);

        $descripcion = nl2br(
            self::escapar($descripcionOriginal)
        );

        $codigo = self::escapar($codigoOriginal);

        $condiciones = nl2br(
            self::escapar($condicionesOriginal)
        );

        $inicio = self::escapar($inicioOriginal);

        $fin = self::escapar($finOriginal);

        $esExclusiva =
            (int) ($promocion['exclusiva'] ?? 0) === 1;

        $bloqueExclusiva = '';

        if ($esExclusiva) {

            $bloqueExclusiva = '
                <div style="
                    background:#FFEDDF;
                    color:#B84A00;
                    padding:12px;
                    border-radius:8px;
                    font-weight:bold;
                    text-align:center;
                    margin-bottom:20px;
                ">
                    Beneficio exclusivo para clientes registrados
                </div>
            ';
        }

        $bloqueImagen = '';

        if (
            $urlImagen !== null &&
            self::urlHttpsValida($urlImagen)
        ) {

            $imagenSegura = self::escapar($urlImagen);

            $bloqueImagen = '
                <img
                    src="' . $imagenSegura . '"
                    alt="' . $titulo . '"
                    width="540"
                    style="
                        width:100%;
                        max-width:540px;
                        height:auto;
                        display:block;
                        border-radius:12px;
                        margin-bottom:20px;
                    "
                >
            ';
        }

        $bloqueCodigo = '';

        if (trim((string) $codigoOriginal) !== '') {

            $bloqueCodigo = '
                <div style="
                    background:#FFEDDF;
                    border-radius:12px;
                    padding:20px;
                    text-align:center;
                    margin:24px 0;
                ">
                    <div style="
                        color:#85766E;
                        font-size:12px;
                        letter-spacing:2px;
                    ">
                        CÓDIGO PROMOCIONAL
                    </div>

                    <div style="
                        color:#FF6900;
                        font-size:28px;
                        font-weight:bold;
                        margin-top:8px;
                    ">
                        ' . $codigo . '
                    </div>
                </div>
            ';
        }

        $bloqueCondiciones = '';

        if (trim((string) $condicionesOriginal) !== '') {

            $bloqueCondiciones = '
                <div style="
                    background:#FDF8F3;
                    padding:16px;
                    border-radius:8px;
                    margin-top:20px;
                ">
                    <strong>Condiciones de la promoción</strong>

                    <p style="
                        color:#85766E;
                        font-size:13px;
                        line-height:1.6;
                        margin-bottom:0;
                    ">
                        ' . $condiciones . '
                    </p>
                </div>
            ';
        }

        $bloqueCancelar = '
            <p style="
                color:#FFEDDF;
                font-size:12px;
                line-height:1.6;
            ">
                Puedes cancelar tu suscripción desde
                tu perfil en la aplicación Tu Menú.
            </p>
        ';

        if (
            $urlCancelar !== null &&
            self::urlHttpsValida($urlCancelar)
        ) {

            $cancelarSeguro =
                self::escapar($urlCancelar);

            $bloqueCancelar .= '
                <p>
                    <a
                        href="' . $cancelarSeguro . '"
                        style="
                            color:#FFEDDF;
                            font-size:12px;
                            text-decoration:underline;
                        "
                    >
                        Cancelar suscripción
                    </a>
                </p>
            ';
        }

        $html = <<<HTML
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta
        name="viewport"
        content="width=device-width, initial-scale=1.0"
    >
    <title>{$titulo}</title>
</head>

<body style="
    margin:0;
    padding:0;
    background:#FDF8F3;
    font-family:Arial,Helvetica,sans-serif;
    color:#382419;
">

<table
    role="presentation"
    width="100%"
    cellspacing="0"
    cellpadding="0"
    style="background:#FDF8F3;"
>
    <tr>
        <td align="center" style="padding:24px 12px;">

            <table
                role="presentation"
                width="600"
                cellspacing="0"
                cellpadding="0"
                style="
                    width:100%;
                    max-width:600px;
                    background:#FFFFFF;
                    border-radius:16px;
                "
            >

                <tr>
                    <td style="
                        background:#FF6900;
                        color:#FFFFFF;
                        text-align:center;
                        padding:32px 20px;
                        border-radius:16px 16px 0 0;
                    ">

                        <h1 style="
                            margin:0;
                            font-size:34px;
                        ">
                            Tu Menú
                        </h1>

                        <p style="
                            margin:8px 0 0;
                            font-size:15px;
                        ">
                            Promociones y beneficios
                        </p>

                    </td>
                </tr>

                <tr>
                    <td style="padding:30px;">

                        <h2 style="
                            font-size:24px;
                            margin-top:0;
                        ">
                            ¡Hola, {$nombre}!
                        </h2>

                        <p style="
                            color:#85766E;
                            line-height:1.6;
                        ">
                            Tenemos una promoción especial
                            para ti.
                        </p>

                        {$bloqueExclusiva}

                        {$bloqueImagen}

                        <h2 style="
                            color:#382419;
                            font-size:26px;
                        ">
                            {$titulo}
                        </h2>

                        <p style="
                            color:#85766E;
                            font-size:16px;
                            line-height:1.7;
                        ">
                            {$descripcion}
                        </p>

                        {$bloqueCodigo}

                        <div style="
                            border:1px solid #FFEDDF;
                            padding:16px;
                            border-radius:8px;
                        ">

                            <strong>
                                Vigencia de la promoción
                            </strong>

                            <p style="
                                color:#85766E;
                                font-size:14px;
                                line-height:1.6;
                            ">
                                Desde: {$inicio}
                                <br>
                                Hasta: {$fin}
                            </p>

                        </div>

                        {$bloqueCondiciones}

                        <div style="
                            background:#FF6900;
                            color:#FFFFFF;
                            text-align:center;
                            padding:16px;
                            border-radius:10px;
                            font-weight:bold;
                            margin-top:24px;
                        ">
                            ¡Te esperamos en el restaurante!
                        </div>

                    </td>
                </tr>

                <tr>
                    <td style="
                        background:#382419;
                        color:#FFFFFF;
                        text-align:center;
                        padding:24px;
                        border-radius:0 0 16px 16px;
                    ">

                        <strong style="font-size:20px;">
                            Tu Menú
                        </strong>

                        <p style="
                            color:#FFEDDF;
                            font-size:12px;
                            line-height:1.6;
                        ">
                            Recibes este correo porque autorizaste
                            el envío de promociones y beneficios.
                        </p>

                        {$bloqueCancelar}

                    </td>
                </tr>

            </table>

        </td>
    </tr>
</table>

</body>
</html>
HTML;

        $asunto = 'Tu Menú | ' .
            preg_replace(
                '/[\r\n]+/',
                ' ',
                (string) $tituloOriginal
            );

        $texto =
            "Tu Menú\n\n" .
            "¡Hola, {$nombreOriginal}!\n\n" .
            "{$tituloOriginal}\n\n" .
            "{$descripcionOriginal}\n\n";

        if ($esExclusiva) {

            $texto .=
                "Beneficio exclusivo para clientes registrados.\n\n";
        }

        if (trim((string) $codigoOriginal) !== '') {

            $texto .=
                "Código promocional: {$codigoOriginal}\n\n";
        }

        $texto .=
            "Desde: {$inicioOriginal}\n" .
            "Hasta: {$finOriginal}\n\n";

        if (trim((string) $condicionesOriginal) !== '') {

            $texto .=
                "Condiciones:\n{$condicionesOriginal}\n\n";
        }

        $texto .=
            "¡Te esperamos en el restaurante!\n\n" .
            "Recibes este correo porque autorizaste " .
            "el envío de promociones.\n\n" .
            "Puedes cancelar tu suscripción desde " .
            "tu perfil en Tu Menú.";

        if (
            $urlCancelar !== null &&
            self::urlHttpsValida($urlCancelar)
        ) {
            $texto .=
                "\n\nCancelar suscripción: {$urlCancelar}";
        }

        return [
            'asunto' => $asunto,
            'html' => $html,
            'texto' => $texto
        ];
    }
}