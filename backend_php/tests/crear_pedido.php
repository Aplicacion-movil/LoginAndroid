<?php

declare(strict_types=1);

function comprobar(bool $condicion, string $mensaje): void
{
    if (!$condicion) {
        throw new RuntimeException($mensaje);
    }
}

function peticion(string $url, string $json): array
{
    $contexto = stream_context_create([
        'http' => [
            'method' => 'POST',
            'header' => "Content-Type: application/json\r\n",
            'content' => $json,
            'ignore_errors' => true,
            'timeout' => 5,
        ],
    ]);
    $respuesta = file_get_contents($url, false, $contexto);
    comprobar($respuesta !== false, 'No se pudo consultar el servidor de prueba.');
    comprobar(isset($http_response_header[0]), 'Falta el estado HTTP.');
    preg_match('/\s(\d{3})\s/', $http_response_header[0], $estado);
    $cuerpo = json_decode($respuesta, true, 512, JSON_THROW_ON_ERROR);
    return [(int) ($estado[1] ?? 0), $cuerpo];
}

function enviar(string $url, array $pedido): array
{
    return peticion($url, json_encode($pedido, JSON_THROW_ON_ERROR));
}

function instantanea(PDO $conexion): array
{
    return [
        (int) $conexion->query('SELECT COUNT(*) FROM pedidos')->fetchColumn(),
        (int) $conexion->query('SELECT COUNT(*) FROM lineas_pedido')->fetchColumn(),
        $conexion->query('SELECT id, stock FROM productos ORDER BY id')->fetchAll(PDO::FETCH_ASSOC),
    ];
}

$host = getenv('FRESHMARKET_DB_HOST') !== false ? getenv('FRESHMARKET_DB_HOST') : '127.0.0.1';
$puerto = getenv('FRESHMARKET_DB_PORT') !== false ? getenv('FRESHMARKET_DB_PORT') : '3307';
$usuario = getenv('FRESHMARKET_DB_USER') !== false ? getenv('FRESHMARKET_DB_USER') : 'root';
$clave = getenv('FRESHMARKET_DB_PASSWORD') !== false ? getenv('FRESHMARKET_DB_PASSWORD') : '';
$nombre = 'freshmarket_test_' . bin2hex(random_bytes(8));
$conexion = new PDO(
    "mysql:host=$host;port=$puerto;charset=utf8mb4",
    $usuario,
    $clave,
    [PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION, PDO::MYSQL_ATTR_MULTI_STATEMENTS => true]
);
$servidor = null;
$tuberias = [];
$creada = false;

try {
    $conexion->exec("CREATE DATABASE `$nombre` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
    $creada = true;
    $sql = file_get_contents(__DIR__ . '/../freshmarket_db.sql');
    comprobar($sql !== false, 'No se pudo leer el script SQL.');
    $conexion->exec(str_replace('freshmarket_db', $nombre, $sql));
    $conexion->exec("USE `$nombre`");

    $socket = stream_socket_server('tcp://127.0.0.1:0', $errno, $error);
    comprobar($socket !== false, 'No se pudo reservar un puerto de prueba.');
    $direccion = stream_socket_get_name($socket, false);
    fclose($socket);

    $entorno = getenv();
    $entorno['FRESHMARKET_DB_HOST'] = $host;
    $entorno['FRESHMARKET_DB_PORT'] = $puerto;
    $entorno['FRESHMARKET_DB_NAME'] = $nombre;
    $entorno['FRESHMARKET_DB_USER'] = $usuario;
    $entorno['FRESHMARKET_DB_PASSWORD'] = $clave;
    $servidor = proc_open(
        [PHP_BINARY, '-S', $direccion, '-t', dirname(__DIR__)],
        [0 => ['pipe', 'r'], 1 => ['pipe', 'w'], 2 => ['pipe', 'w']],
        $tuberias,
        null,
        $entorno
    );
    comprobar(is_resource($servidor), 'No se pudo iniciar el servidor de prueba.');
    fclose($tuberias[0]);
    unset($tuberias[0]);
    $conectado = false;
    for ($intento = 0; $intento < 50; $intento++) {
        $conexionServidor = @stream_socket_client('tcp://' . $direccion, $errno, $error, 0.1);
        if ($conexionServidor !== false) {
            fclose($conexionServidor);
            $conectado = true;
            break;
        }
        usleep(100000);
    }
    comprobar($conectado, 'El servidor de prueba no arrancó.');
    $url = 'http://' . $direccion . '/crear_pedido.php';

    $pedido = [
        'cliente_nombre' => 'Cliente de prueba',
        'direccion' => 'Dirección de prueba',
        'total' => 5.71,
        'lineas' => [
            ['producto_id' => 1, 'cantidad' => 2, 'precio_unitario' => 1.15],
            ['producto_id' => 2, 'cantidad' => 1, 'precio_unitario' => 2.89],
        ],
    ];
    $antes = instantanea($conexion);
    [$codigo] = peticion($url, '{');
    comprobar($codigo === 400, 'El JSON inválido debe devolver 400.');
    $invalidos = [];
    $caso = $pedido; $caso['lineas'] = []; $invalidos[] = $caso;
    $caso = $pedido; $caso['lineas'][0]['cantidad'] = 0; $invalidos[] = $caso;
    $caso = $pedido; $caso['lineas'][0]['cantidad'] = true; $invalidos[] = $caso;
    $caso = $pedido; $caso['lineas'][0]['producto_id'] = 999999; $invalidos[] = $caso;
    $caso = $pedido; $caso['lineas'][0]['cantidad'] = 9999; $invalidos[] = $caso;
    $caso = $pedido; $caso['lineas'][0]['precio_unitario'] = 1.14; $invalidos[] = $caso;
    $caso = $pedido; unset($caso['lineas'][0]['precio_unitario']); $invalidos[] = $caso;
    $caso = $pedido; $caso['lineas'][0]['precio_unitario'] = 1.151; $invalidos[] = $caso;
    $caso = $pedido; $caso['total'] = 5.70; $invalidos[] = $caso;
    $caso = $pedido; unset($caso['total']); $invalidos[] = $caso;
    $caso = $pedido; $caso['cliente_nombre'] = []; $invalidos[] = $caso;
    $caso = $pedido; $caso['lineas'][] = ['producto_id' => 1, 'cantidad' => 1, 'precio_unitario' => 1.14]; $invalidos[] = $caso;
    foreach ($invalidos as $caso) {
        [$codigo, $cuerpo] = enviar($url, $caso);
        comprobar($codigo === 422 && $cuerpo['estado'] === 'error', 'Un pedido inválido no fue rechazado.');
        comprobar(instantanea($conexion) === $antes, 'Un pedido rechazado alteró los datos.');
    }

    [$codigo, $cuerpo] = enviar($url, $pedido);
    comprobar($codigo === 201 && $cuerpo['estado'] === 'ok' && $cuerpo['pedido_id'] > 0, 'Falló el pedido válido.');
    comprobar((float) $cuerpo['total'] === 5.71, 'El total con IVA no es correcto.');
    $despues = instantanea($conexion);
    comprobar($despues[0] === 1 && $despues[1] === 2, 'No se guardaron el pedido y sus líneas.');
    comprobar((int) $despues[2][0]['stock'] === 38 && (int) $despues[2][1]['stock'] === 24, 'El stock no se descontó correctamente.');
    comprobar((float) $conexion->query('SELECT total FROM pedidos')->fetchColumn() === 5.71, 'El total guardado no es correcto.');

    $conexion->exec("CREATE TRIGGER fallar_linea BEFORE INSERT ON lineas_pedido FOR EACH ROW
        BEGIN IF NEW.producto_id = 2 THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'fallo de prueba'; END IF; END");
    [$codigo, $cuerpo] = enviar($url, $pedido);
    comprobar($codigo === 500 && $cuerpo['estado'] === 'error', 'No se detectó el fallo de escritura.');
    comprobar(instantanea($conexion) === $despues, 'El fallo de escritura no revirtió el pedido y el stock.');
    $conexion->exec('DROP TRIGGER fallar_linea');

    $pedido['total'] = 2.53;
    $pedido['lineas'] = [
        ['producto_id' => 1, 'cantidad' => 1, 'precio_unitario' => 1.15],
        ['producto_id' => 1, 'cantidad' => 1, 'precio_unitario' => 1.15],
    ];
    [$codigo, $cuerpo] = enviar($url, $pedido);
    comprobar($codigo === 201, 'No se aceptaron las líneas repetidas.');
    $id = (int) $cuerpo['pedido_id'];
    $consulta = $conexion->prepare('SELECT cantidad FROM lineas_pedido WHERE pedido_id = ?');
    $consulta->execute([$id]);
    $cantidades = $consulta->fetchAll(PDO::FETCH_COLUMN);
    comprobar(count($cantidades) === 1 && (int) $cantidades[0] === 2, 'No se agruparon las líneas repetidas.');

    $conexion->exec('UPDATE productos SET precio = 0.05 WHERE id = 1');
    $pedido['total'] = 0.06;
    $pedido['lineas'] = [['producto_id' => 1, 'cantidad' => 1, 'precio_unitario' => 0.05]];
    [$codigo, $cuerpo] = enviar($url, $pedido);
    comprobar($codigo === 201 && (float) $cuerpo['total'] === 0.06, 'No se redondeó el IVA de medio céntimo.');
    $pedido['total'] = 0.11;
    $pedido['lineas'][0]['cantidad'] = 2;
    [$codigo, $cuerpo] = enviar($url, $pedido);
    comprobar($codigo === 201 && (float) $cuerpo['total'] === 0.11, 'El IVA debe redondearse sobre la base total.');
    echo "Pruebas de creación de pedidos superadas.\n";
} finally {
    if (is_resource($servidor)) {
        proc_terminate($servidor);
        foreach ($tuberias as $tuberia) {
            fclose($tuberia);
        }
        proc_close($servidor);
    }
    if ($creada) {
        $conexion->exec("DROP DATABASE `$nombre`");
    }
}
