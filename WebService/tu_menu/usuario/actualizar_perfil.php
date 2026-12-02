
<?php

require_once __DIR__ . '/../auth.php';

header('Content-Type: application/json; charset=utf-8');

function responderPerfil($codigo, $mensaje) {

    http_response_code($codigo);

    echo json_encode([
        "status" => "error",
        "message" => $mensaje
    ], JSON_UNESCAPED_UNICODE);

    exit;
}

// VERIFICAR METODO

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {

    responderPerfil(
        405,
        "Método no permitido"
    );
}

try {

    // VERIFICAR SESION

    $usuario = verificarToken($db);

    $id_usuario = (int) $usuario['id_usuario'];

    // RECIBIR DATOS

    $datos = json_decode(
        file_get_contents("php://input"),
        true
    );

    if (!is_array($datos)) {
        $datos = $_POST;
    }

    // VALIDAR TIPOS DE DATOS

    if (
        !isset(
            $datos['nombre'],
            $datos['correo'],
            $datos['password_actual']
        ) ||
        !is_string($datos['nombre']) ||
        !is_string($datos['correo']) ||
        !is_string($datos['password_actual'])
    ) {

        responderPerfil(
            400,
            "Complete todos los campos correctamente"
        );
    }

    $nombre = trim($datos['nombre']);

    $correo = trim($datos['correo']);

    $passwordActual = $datos['password_actual'];

    // VALIDAR CAMPOS VACIOS

    if (
        $nombre === '' ||
        $correo === '' ||
        $passwordActual === ''
    ) {

        responderPerfil(
            400,
            "Complete todos los campos"
        );
    }

    // VALIDAR NOMBRE

    if (
        mb_strlen($nombre, 'UTF-8') < 2 ||
        mb_strlen($nombre, 'UTF-8') > 100
    ) {

        responderPerfil(
            400,
            "El nombre debe tener entre 2 y 100 caracteres"
        );
    }

    // VALIDAR CORREO SEGUN MYSQL

    if (
        !filter_var($correo, FILTER_VALIDATE_EMAIL) ||
        strlen($correo) > 150
    ) {

        responderPerfil(
            400,
            "Correo electrónico no válido o demasiado largo"
        );
    }

    // VALIDAR CONTRASENA

    if (
        strlen($passwordActual) > 72 ||
        strpos($passwordActual, "\0") !== false
    ) {

        responderPerfil(
            400,
            "Contraseña actual no válida"
        );
    }

    // INICIAR TRANSACCION

    $db->beginTransaction();

    // CONSULTAR USUARIO

    $sql = "SELECT id_usuario,
                   nombre,
                   correo,
                   password,
                   rol,
                   foto_perfil,
                   fecha_registro
            FROM usuarios
            WHERE id_usuario = ?
            FOR UPDATE";

    $stmt = $db->prepare($sql);

    $stmt->execute([$id_usuario]);

    $perfil = $stmt->fetch(PDO::FETCH_ASSOC);

    if (!$perfil) {

        $db->rollBack();

        responderPerfil(
            404,
            "Usuario no encontrado"
        );
    }

    // COMPROBAR CONTRASENA ACTUAL

    if (
        !password_verify(
            $passwordActual,
            $perfil['password']
        )
    ) {

        $db->rollBack();

        responderPerfil(
            403,
            "La contraseña actual es incorrecta"
        );
    }

    // VERIFICAR CORREO DUPLICADO

    $sql = "SELECT id_usuario
            FROM usuarios
            WHERE correo = ?
            AND id_usuario <> ?
            LIMIT 1";

    $stmt = $db->prepare($sql);

    $stmt->execute([
        $correo,
        $id_usuario
    ]);

    if ($stmt->fetch(PDO::FETCH_ASSOC)) {

        $db->rollBack();

        responderPerfil(
            409,
            "El correo electrónico ya está registrado"
        );
    }

    // ACTUALIZAR INFORMACION

    $sql = "UPDATE usuarios
            SET nombre = ?,
                correo = ?
            WHERE id_usuario = ?";

    $stmt = $db->prepare($sql);

    $stmt->execute([
        $nombre,
        $correo,
        $id_usuario
    ]);

    // OBTENER PERFIL ACTUALIZADO

    $sql = "SELECT id_usuario,
                   nombre,
                   correo,
                   rol,
                   foto_perfil,
                   fecha_registro
            FROM usuarios
            WHERE id_usuario = ?";

    $stmt = $db->prepare($sql);

    $stmt->execute([$id_usuario]);

    $perfilActualizado =
        $stmt->fetch(PDO::FETCH_ASSOC);

    if (!$perfilActualizado) {

        $db->rollBack();

        responderPerfil(
            500,
            "No se pudo obtener el perfil actualizado"
        );
    }

    $db->commit();

    // RESPUESTA EXITOSA

    http_response_code(200);

    echo json_encode([

        "status" => "success",

        "message" => "Información personal actualizada correctamente",

        "user" => [

            "id_usuario" =>
                (int) $perfilActualizado['id_usuario'],

            "nombre" =>
                $perfilActualizado['nombre'],

            "correo" =>
                $perfilActualizado['correo'],

            "rol" =>
                $perfilActualizado['rol'],

            "foto_perfil" =>
                $perfilActualizado['foto_perfil'],

            "fecha_registro" =>
                $perfilActualizado['fecha_registro']
        ]

    ], JSON_UNESCAPED_UNICODE);

} catch (PDOException $e) {

    if ($db->inTransaction()) {
        $db->rollBack();
    }

    if (
        isset($e->errorInfo[1]) &&
        (int) $e->errorInfo[1] === 1062
    ) {

        responderPerfil(
            409,
            "El correo electrónico ya está registrado"
        );
    }

    error_log($e->getMessage());

    responderPerfil(
        500,
        "Error al actualizar la información personal"
    );

} catch (Throwable $e) {

    if ($db->inTransaction()) {
        $db->rollBack();
    }

    error_log($e->getMessage());

    responderPerfil(
        500,
        "Ocurrió un error inesperado"
    );
}
