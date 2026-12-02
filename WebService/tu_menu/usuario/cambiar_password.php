
<?php

require_once __DIR__ . '/../auth.php';

header('Content-Type: application/json; charset=utf-8');

// ==========================================
// RESPUESTAS JSON
// ==========================================

function responderPassword($codigo, $mensaje) {

    http_response_code($codigo);

    echo json_encode([
        "status" => "error",
        "message" => $mensaje
    ], JSON_UNESCAPED_UNICODE);

    exit;
}

// ==========================================
// VERIFICAR METODO POST
// ==========================================

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {

    responderPassword(
        405,
        "Método no permitido"
    );
}

try {

    // ==========================================
    // VERIFICAR SESION
    // ==========================================

    $usuario = verificarToken($db);

    $id_usuario = (int) $usuario['id_usuario'];

    // ==========================================
    // RECIBIR DATOS
    // ==========================================

    $datos = json_decode(
        file_get_contents("php://input"),
        true
    );

    if (!is_array($datos)) {

        $datos = $_POST;
    }

    // ==========================================
    // VALIDAR TIPOS DE DATOS
    // ==========================================

    if (
        !isset(
            $datos['password_actual'],
            $datos['password_nueva'],
            $datos['confirmar_password']
        ) ||
        !is_string($datos['password_actual']) ||
        !is_string($datos['password_nueva']) ||
        !is_string($datos['confirmar_password'])
    ) {

        responderPassword(
            400,
            "Complete todos los campos correctamente"
        );
    }

    $passwordActual =
        $datos['password_actual'];

    $passwordNueva =
        $datos['password_nueva'];

    $confirmarPassword =
        $datos['confirmar_password'];

    // ==========================================
    // VALIDAR CAMPOS VACIOS
    // ==========================================

    if (
        $passwordActual === '' ||
        $passwordNueva === '' ||
        $confirmarPassword === ''
    ) {

        responderPassword(
            400,
            "Complete todos los campos"
        );
    }

    // ==========================================
    // VALIDAR CONTRASENA ACTUAL
    // ==========================================

    if (
        strlen($passwordActual) > 72 ||
        strpos($passwordActual, "\0") !== false
    ) {

        responderPassword(
            400,
            "Contraseña actual no válida"
        );
    }

    // ==========================================
    // VALIDAR NUEVA CONTRASENA
    // ==========================================

    if (
        !mb_check_encoding($passwordNueva, 'UTF-8') ||
        mb_strlen($passwordNueva, 'UTF-8') < 8 ||
        strlen($passwordNueva) > 72 ||
        strpos($passwordNueva, "\0") !== false
    ) {

        responderPassword(
            400,
            "La nueva contraseña debe tener al menos 8 caracteres y un máximo de 72 bytes"
        );
    }

    if (trim($passwordNueva) === '') {

        responderPassword(
            400,
            "La contraseña no puede contener solamente espacios"
        );
    }

    // ==========================================
    // CONFIRMAR NUEVA CONTRASENA
    // ==========================================

    if ($passwordNueva !== $confirmarPassword) {

        responderPassword(
            400,
            "Las nuevas contraseñas no coinciden"
        );
    }

    // ==========================================
    // INICIAR TRANSACCION
    // ==========================================

    $db->beginTransaction();

    // ==========================================
    // CONSULTAR CONTRASENA ACTUAL
    // ==========================================

    $sql = "SELECT id_usuario, password
            FROM usuarios
            WHERE id_usuario = ?
            FOR UPDATE";

    $stmt = $db->prepare($sql);

    $stmt->execute([
        $id_usuario
    ]);

    $perfil = $stmt->fetch(PDO::FETCH_ASSOC);

    if (!$perfil) {

        $db->rollBack();

        responderPassword(
            404,
            "Usuario no encontrado"
        );
    }

    // ==========================================
    // VERIFICAR CONTRASENA ACTUAL
    // ==========================================

    if (
        !password_verify(
            $passwordActual,
            $perfil['password']
        )
    ) {

        $db->rollBack();

        responderPassword(
            403,
            "La contraseña actual es incorrecta"
        );
    }

    // ==========================================
    // EVITAR REUTILIZAR LA MISMA CONTRASENA
    // ==========================================

    if (
        password_verify(
            $passwordNueva,
            $perfil['password']
        )
    ) {

        $db->rollBack();

        responderPassword(
            400,
            "La nueva contraseña debe ser diferente a la actual"
        );
    }

    // ==========================================
    // GENERAR HASH SEGURO
    // ==========================================

    $passwordHash = password_hash(
        $passwordNueva,
        PASSWORD_DEFAULT
    );

    if ($passwordHash === false) {

        $db->rollBack();

        responderPassword(
            500,
            "No se pudo proteger la nueva contraseña"
        );
    }

    // ==========================================
    // ACTUALIZAR CONTRASENA
    // ==========================================

    $sql = "UPDATE usuarios
            SET password = ?
            WHERE id_usuario = ?";

    $stmt = $db->prepare($sql);

    $stmt->execute([
        $passwordHash,
        $id_usuario
    ]);

    // ==========================================
    // INVALIDAR TODAS LAS SESIONES ANTERIORES
    // ==========================================

    $sql = "DELETE FROM sesiones
            WHERE id_usuario = ?";

    $stmt = $db->prepare($sql);

    $stmt->execute([
        $id_usuario
    ]);

    // ==========================================
    // CONFIRMAR CAMBIOS
    // ==========================================

    $db->commit();

    // ==========================================
    // RESPUESTA EXITOSA
    // ==========================================

    http_response_code(200);

    echo json_encode([

        "status" => "success",

        "message" =>
            "Contraseña actualizada correctamente. Inicia sesión nuevamente.",

        "cerrar_sesion" => true

    ], JSON_UNESCAPED_UNICODE);

} catch (Throwable $e) {

    if ($db->inTransaction()) {

        $db->rollBack();
    }

    error_log($e->getMessage());

    responderPassword(
        500,
        "Error al cambiar la contraseña"
    );
}
