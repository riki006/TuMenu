<?php

declare(strict_types=1);

use PHPMailer\PHPMailer\PHPMailer;

require_once __DIR__ . '/../vendor/autoload.php';

final class ServicioCorreo
{
    private array $config;

    public function __construct()
    {
        $rutaConfiguracion =
            dirname(__DIR__, 3)
            . DIRECTORY_SEPARATOR
            . 'tu_menu_privado'
            . DIRECTORY_SEPARATOR
            . 'config_correo.php';

        if (!is_file($rutaConfiguracion)) {
            throw new RuntimeException(
                'No se encontró la configuración del correo.'
            );
        }

        $config = require $rutaConfiguracion;

        if (!is_array($config)) {
            throw new RuntimeException(
                'La configuración del correo no es válida.'
            );
        }

        $this->config = $config;

        $this->validarConfiguracion();
    }

    private function validarConfiguracion(): void
    {
        $camposObligatorios = [
            'host',
            'port',
            'encryption',
            'username',
            'password',
            'from_email',
            'from_name'
        ];

        foreach ($camposObligatorios as $campo) {

            if (
                !isset($this->config[$campo]) ||
                trim((string) $this->config[$campo]) === ''
            ) {
                throw new RuntimeException(
                    'Configuración incompleta del correo.'
                );
            }
        }

        if (
            !filter_var(
                $this->config['username'],
                FILTER_VALIDATE_EMAIL
            )
        ) {
            throw new RuntimeException(
                'El correo SMTP no es válido.'
            );
        }

        if (
            !filter_var(
                $this->config['from_email'],
                FILTER_VALIDATE_EMAIL
            )
        ) {
            throw new RuntimeException(
                'El correo remitente no es válido.'
            );
        }

        if (
            $this->config['username'] === 'TU_CORREO@gmail.com' ||
            $this->config['password'] ===
                'TU_CONTRASENA_DE_APLICACION'
        ) {
            throw new RuntimeException(
                'Debes configurar las credenciales reales.'
            );
        }

        if (
            !in_array(
                $this->config['encryption'],
                ['tls', 'ssl'],
                true
            )
        ) {
            throw new RuntimeException(
                'El cifrado SMTP no es válido.'
            );
        }

        if (
            $this->config['from_email'] !==
            $this->config['username']
        ) {
            throw new RuntimeException(
                'El remitente debe coincidir con la cuenta SMTP.'
            );
        }
    }

    private function crearMailer(): PHPMailer
    {
        $mail = new PHPMailer(true);

        $mail->isSMTP();

        $mail->Host = $this->config['host'];

        $mail->SMTPAuth = true;

        $mail->Username = $this->config['username'];

        $mail->Password = str_replace(
            ' ',
            '',
            $this->config['password']
        );

        $mail->Port = (int) $this->config['port'];

        $mail->SMTPSecure =
            $this->config['encryption'] === 'ssl'
                ? PHPMailer::ENCRYPTION_SMTPS
                : PHPMailer::ENCRYPTION_STARTTLS;

        $mail->SMTPAutoTLS = true;

        $mail->SMTPDebug = 0;

        $mail->Timeout =
            (int) ($this->config['timeout'] ?? 30);

        $mail->CharSet =
            $this->config['charset'] ?? 'UTF-8';

        $mail->Encoding = 'base64';

        $mail->setFrom(
            $this->config['from_email'],
            $this->config['from_name']
        );

        $correoRespuesta =
            $this->config['reply_to_email'] ?? '';

        if (
            filter_var(
                $correoRespuesta,
                FILTER_VALIDATE_EMAIL
            )
        ) {
            $mail->addReplyTo(
                $correoRespuesta,
                $this->config['reply_to_name'] ?? 'Tu Menú'
            );
        }

        $mail->isHTML(true);

        return $mail;
    }

    public function enviar(
        string $correoDestino,
        string $nombreDestino,
        string $asunto,
        string $contenidoHtml,
        string $contenidoTexto = ''
    ): array {

        $correoDestino = trim($correoDestino);
        $nombreDestino = trim($nombreDestino);
        $asunto = trim($asunto);

        if (
            !filter_var(
                $correoDestino,
                FILTER_VALIDATE_EMAIL
            )
        ) {
            return [
                'status' => 'error',
                'message' => 'El correo de destino no es válido.'
            ];
        }

        if (
            $asunto === '' ||
            preg_match('/[\r\n]/', $asunto)
        ) {
            return [
                'status' => 'error',
                'message' => 'El asunto no es válido.'
            ];
        }

        if (trim($contenidoHtml) === '') {
            return [
                'status' => 'error',
                'message' => 'El contenido del correo está vacío.'
            ];
        }

        try {

            $mail = $this->crearMailer();

            $mail->addAddress(
                $correoDestino,
                $nombreDestino
            );

            $mail->Subject = $asunto;

            $mail->Body = $contenidoHtml;

            $mail->AltBody =
                trim($contenidoTexto) !== ''
                    ? $contenidoTexto
                    : html_entity_decode(
                        strip_tags($contenidoHtml),
                        ENT_QUOTES | ENT_HTML5,
                        'UTF-8'
                    );

            $mail->send();

            return [
                'status' => 'success',
                'message' =>
                    'Correo aceptado por el servidor SMTP.',
                'message_id' => $mail->getLastMessageID()
            ];

        } catch (Throwable $e) {

            error_log(
                '[Tu Menu SMTP] ' .
                $e->getMessage()
            );

            return [
                'status' => 'error',
                'message' =>
                    'No se pudo confirmar el envío del correo.'
            ];
        }
    }
}