<?php

declare(strict_types=1);

const DB_HOST = '127.0.0.1';
const DB_PORT = 3307;
const DB_NAME = 'freshmarket_db';
const DB_USER = 'root';
const DB_PASSWORD = '';

function configuracionBD(string $nombre, string $valorPorDefecto): string
{
    $valor = getenv($nombre);
    return $valor === false ? $valorPorDefecto : $valor;
}

header('Content-Type: application/json; charset=UTF-8');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Headers: Content-Type');
header('Access-Control-Allow-Methods: GET, POST, OPTIONS');

if (($_SERVER['REQUEST_METHOD'] ?? 'GET') === 'OPTIONS') {
    http_response_code(204);
    exit;
}

/** Devuelve una respuesta JSON y finaliza la petición. */
function responderJson(array $contenido, int $codigoHttp = 200): never
{
    http_response_code($codigoHttp);
    echo json_encode(
        $contenido,
        JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES | JSON_PRESERVE_ZERO_FRACTION
    );
    exit;
}

/** Comprueba que el endpoint se invoque con el método HTTP esperado. */
function exigirMetodo(string $metodoEsperado): void
{
    $metodoRecibido = $_SERVER['REQUEST_METHOD'] ?? 'GET';
    if ($metodoRecibido !== $metodoEsperado) {
        header('Allow: ' . $metodoEsperado);
        responderJson(
            [
                'estado' => 'error',
                'mensaje' => 'Método HTTP no permitido.',
            ],
            405
        );
    }
}

/** Lee y valida el objeto JSON enviado en el cuerpo de la petición. */
function leerCuerpoJson(): array
{
    $contenido = file_get_contents('php://input');
    if ($contenido === false || trim($contenido) === '') {
        responderJson(
            [
                'estado' => 'error',
                'mensaje' => 'El cuerpo JSON es obligatorio.',
            ],
            400
        );
    }

    try {
        $datos = json_decode($contenido, true, 512, JSON_THROW_ON_ERROR);
    } catch (JsonException $exception) {
        responderJson(
            [
                'estado' => 'error',
                'mensaje' => 'El cuerpo de la petición no contiene un JSON válido.',
            ],
            400
        );
    }

    if (!is_array($datos)) {
        responderJson(
            [
                'estado' => 'error',
                'mensaje' => 'El JSON debe ser un objeto.',
            ],
            400
        );
    }

    return $datos;
}

/** Abre una conexión PDO reutilizable con la base de datos local de XAMPP. */
function obtenerConexion(): PDO
{
    static $conexion = null;

    if ($conexion instanceof PDO) {
        return $conexion;
    }

    $dsn = sprintf(
        'mysql:host=%s;port=%s;dbname=%s;charset=utf8mb4',
        configuracionBD('FRESHMARKET_DB_HOST', DB_HOST),
        configuracionBD('FRESHMARKET_DB_PORT', (string) DB_PORT),
        configuracionBD('FRESHMARKET_DB_NAME', DB_NAME)
    );

    try {
        $conexion = new PDO(
            $dsn,
            configuracionBD('FRESHMARKET_DB_USER', DB_USER),
            configuracionBD('FRESHMARKET_DB_PASSWORD', DB_PASSWORD),
            [
                PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
                PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
                PDO::ATTR_EMULATE_PREPARES => false,
            ]
        );
    } catch (PDOException $exception) {
        error_log('FreshMarket - error de conexión: ' . $exception->getMessage());
        responderJson(
            [
                'estado' => 'error',
                'mensaje' => 'No se pudo conectar con la base de datos.',
            ],
            500
        );
    }

    return $conexion;
}
