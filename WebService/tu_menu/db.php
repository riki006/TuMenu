<?php

declare(strict_types=1);

if (PHP_SAPI !== 'cli' && !headers_sent()) {

    header("Content-Type: application/json; charset=UTF-8");
}

ini_set('display_errors', '0');
ini_set('log_errors', '1');

$db_server = "127.0.0.1";
$db_name = "tu_menu_db";
$db_user = "root";
$db_pass = "";

try {

    $db = new PDO(
        "mysql:host={$db_server};dbname={$db_name};charset=utf8mb4",
        $db_user,
        $db_pass,
        [
            PDO::ATTR_EMULATE_PREPARES => false,
            PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC
        ]
    );

} catch (PDOException $e) {

    error_log(
        "Tu Menu: Error de conexion a la base de datos. " .
        $e->getMessage()
    );

    if (PHP_SAPI !== 'cli') {

        http_response_code(500);
    }

    echo json_encode(
        [
            "status" => "error",
            "message" => "Error de conexión a la base de datos"
        ],
        JSON_UNESCAPED_UNICODE
    );

    exit(1);
}