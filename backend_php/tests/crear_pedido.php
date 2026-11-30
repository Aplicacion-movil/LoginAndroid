<?php

declare(strict_types=1);

function comprobar(bool $condicion, string $mensaje): void
{
    if (!$condicion) {
        throw new RuntimeException($mensaje);
    }
}

function peticion(string $url, string $json = '', string $metodo = 'POST'): array
{
    $contexto = stream_context_create([
        'http' => [
            'method' => $metodo,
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
    return [(int) ($estado[1] ?? 0), $cuerpo, $http_response_header];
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
$exito = false;
$registro = tempnam(sys_get_temp_dir(), 'freshmarket_test_');
comprobar($registro !== false, 'No se pudo crear el registro del servidor de prueba.');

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
        [0 => ['pipe', 'r'], 1 => ['file', $registro, 'a'], 2 => ['file', $registro, 'a']],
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
    $urlHistorial = 'http://' . $direccion . '/historial_pedidos.php';

    [$codigo, $historial, $cabeceras] = peticion($urlHistorial, '', 'GET');
    comprobar($codigo === 200 && $historial['estado'] === 'ok'
        && $historial['total'] === 0 && $historial['pedidos'] === [], 'El historial vacío no es válido.');
    comprobar(
        in_array('Content-Type: application/json; charset=UTF-8', $cabeceras, true),
        'El historial debe devolver el tipo de contenido JSON.'
    );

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
    $primerPedidoId = (int) $cuerpo['pedido_id'];
    $despues = instantanea($conexion);
    comprobar($despues[0] === 1 && $despues[1] === 2, 'No se guardaron el pedido y sus líneas.');
    comprobar((int) $despues[2][0]['stock'] === 38 && (int) $despues[2][1]['stock'] === 24, 'El stock no se descontó correctamente.');
    comprobar((float) $conexion->query('SELECT total FROM pedidos')->fetchColumn() === 5.71, 'El total guardado no es correcto.');

    [$codigo, $historial] = peticion($urlHistorial, '', 'GET');
    comprobar($codigo === 200 && $historial['estado'] === 'ok' && $historial['total'] === 1, 'No aparece el pedido creado.');
    $registrado = $historial['pedidos'][0];
    $fechaGuardada = $conexion->query('SELECT fecha_pedido FROM pedidos')->fetchColumn();
    comprobar($registrado['id'] === $primerPedidoId
        && $registrado['fecha_pedido'] === $fechaGuardada
        && $registrado['cliente_nombre'] === $pedido['cliente_nombre']
        && $registrado['direccion'] === $pedido['direccion']
        && $registrado['numero_articulos'] === 3
        && (float) $registrado['total'] === 5.71, 'Los datos del pedido en el historial no coinciden.');
    comprobar(count($registrado['lineas']) === 2, 'El historial no incluye todas las líneas.');
    $primeraLinea = $registrado['lineas'][0];
    $segundaLinea = $registrado['lineas'][1];
    comprobar($primeraLinea['id'] > 0 && $primeraLinea['producto_id'] === 1
        && $primeraLinea['producto_nombre'] === 'Leche entera 1 L'
        && $primeraLinea['cantidad'] === 2 && (float) $primeraLinea['precio_unitario'] === 1.15
        && (float) $primeraLinea['subtotal'] === 2.30 && $primeraLinea['imagen_url'] !== '',
        'La primera línea del historial no coincide.');
    comprobar($segundaLinea['id'] > 0 && $segundaLinea['producto_id'] === 2
        && $segundaLinea['producto_nombre'] === 'Yogur natural pack 4'
        && $segundaLinea['cantidad'] === 1 && (float) $segundaLinea['precio_unitario'] === 2.89
        && (float) $segundaLinea['subtotal'] === 2.89, 'La segunda línea del historial no coincide.');
    [$codigo, $filtrado] = peticion($urlHistorial . '?cliente=prueba', '', 'GET');
    comprobar($codigo === 200 && $filtrado['total'] === 1
        && $filtrado['pedidos'][0]['id'] === $primerPedidoId, 'El filtro no encuentra al cliente.');
    [$codigo, $filtrado] = peticion($urlHistorial . '?cliente=inexistente', '', 'GET');
    comprobar($codigo === 200 && $filtrado['total'] === 0 && $filtrado['pedidos'] === [], 'El filtro de cliente no funciona.');
    [$codigo, $errorFiltro] = peticion($urlHistorial . '?cliente%5B%5D=valor', '', 'GET');
    comprobar($codigo === 400 && $errorFiltro['estado'] === 'error', 'El filtro inválido debe devolver un error controlado.');
    [$codigo, $errorMetodo] = peticion($urlHistorial);
    comprobar($codigo === 405 && $errorMetodo['estado'] === 'error', 'El historial debe rechazar métodos distintos de GET.');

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
    $pedidoDuplicadoId = $id;
    $consulta = $conexion->prepare('SELECT cantidad FROM lineas_pedido WHERE pedido_id = ?');
    $consulta->execute([$id]);
    $cantidades = $consulta->fetchAll(PDO::FETCH_COLUMN);
    comprobar(count($cantidades) === 1 && (int) $cantidades[0] === 2, 'No se agruparon las líneas repetidas.');

    $conexion->exec('UPDATE productos SET precio = 0.05 WHERE id = 1');
    $pedido['total'] = 0.06;
    $pedido['lineas'] = [['producto_id' => 1, 'cantidad' => 1, 'precio_unitario' => 0.05]];
    [$codigo, $cuerpo] = enviar($url, $pedido);
    comprobar($codigo === 201 && (float) $cuerpo['total'] === 0.06, 'No se redondeó el IVA de medio céntimo.');
    $pedidoRedondeadoId = (int) $cuerpo['pedido_id'];
    $pedido['total'] = 0.11;
    $pedido['lineas'][0]['cantidad'] = 2;
    [$codigo, $cuerpo] = enviar($url, $pedido);
    comprobar($codigo === 201 && (float) $cuerpo['total'] === 0.11, 'El IVA debe redondearse sobre la base total.');
    $ultimoPedidoId = (int) $cuerpo['pedido_id'];

    $actualizarFecha = $conexion->prepare('UPDATE pedidos SET fecha_pedido = ? WHERE id = ?');
    $actualizarFecha->execute(['2025-01-03 12:00:00', $primerPedidoId]);
    $actualizarFecha->execute(['2025-01-02 12:00:00', $pedidoDuplicadoId]);
    $actualizarFecha->execute(['2025-01-02 12:00:00', $pedidoRedondeadoId]);
    $actualizarFecha->execute(['2025-01-01 12:00:00', $ultimoPedidoId]);
    [$codigo, $historial] = peticion($urlHistorial, '', 'GET');
    comprobar($codigo === 200 && array_column($historial['pedidos'], 'id') === [
        $primerPedidoId, $pedidoRedondeadoId, $pedidoDuplicadoId, $ultimoPedidoId,
    ], 'El historial no está ordenado por fecha e ID descendentes.');
    comprobar($historial['pedidos'][2]['numero_articulos'] === 2
        && count($historial['pedidos'][2]['lineas']) === 1,
        'El número de artículos debe contar unidades, no líneas.');
    comprobar((float) $historial['pedidos'][0]['lineas'][0]['precio_unitario'] === 1.15,
        'El historial debe conservar el precio del pedido, no el precio actual.');

    $conexion->exec('RENAME TABLE pedidos TO pedidos_temporal');
    [$codigo, $errorBase] = peticion($urlHistorial, '', 'GET');
    comprobar($codigo === 500 && $errorBase['estado'] === 'error'
        && $errorBase['mensaje'] === 'No se pudo obtener el historial de pedidos.',
        'Un fallo de consulta debe devolver un error controlado.');
    $conexion->exec('RENAME TABLE pedidos_temporal TO pedidos');
    echo "Pruebas de creación e historial de pedidos superadas.\n";
    $exito = true;
} finally {
    if (is_resource($servidor)) {
        proc_terminate($servidor);
        foreach ($tuberias as $tuberia) {
            fclose($tuberia);
        }
        proc_close($servidor);
    }
    if (!$exito) {
        $contenidoRegistro = file_get_contents($registro);
        if ($contenidoRegistro !== false) {
            fwrite(STDERR, $contenidoRegistro);
        }
    }
    unlink($registro);
    if ($creada) {
        $conexion->exec("DROP DATABASE `$nombre`");
    }
}
