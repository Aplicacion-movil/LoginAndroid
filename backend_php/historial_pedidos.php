<?php

declare(strict_types=1);

require_once __DIR__ . '/conexion.php';

exigirMetodo('GET');

$clienteRecibido = $_GET['cliente'] ?? '';
if (!is_string($clienteRecibido)) {
    responderJson(
        [
            'estado' => 'error',
            'mensaje' => 'El filtro de cliente debe ser texto.',
        ],
        400
    );
}
$cliente = trim($clienteRecibido);
$condicion = '';
$parametros = [];

if ($cliente !== '') {
    $condicion = 'WHERE p.cliente_nombre LIKE :cliente';
    $parametros['cliente'] = '%' . $cliente . '%';
}

$sql = sprintf(
    'SELECT
        p.id AS pedido_id,
        p.cliente_nombre,
        p.direccion,
        p.total,
        p.fecha_pedido,
        lp.id AS linea_id,
        lp.producto_id,
        lp.cantidad,
        lp.precio_unitario,
        pr.nombre AS producto_nombre,
        pr.imagen_url
     FROM pedidos p
     LEFT JOIN lineas_pedido lp ON lp.pedido_id = p.id
     LEFT JOIN productos pr ON pr.id = lp.producto_id
     %s
     ORDER BY p.fecha_pedido DESC, p.id DESC, lp.id ASC',
    $condicion
);

try {
    $sentencia = obtenerConexion()->prepare($sql);
    $sentencia->execute($parametros);
    $filas = $sentencia->fetchAll();

    $pedidos = [];
    foreach ($filas as $fila) {
        $pedidoId = (int) $fila['pedido_id'];

        if (!isset($pedidos[$pedidoId])) {
            $pedidos[$pedidoId] = [
                'id' => $pedidoId,
                'cliente_nombre' => $fila['cliente_nombre'],
                'direccion' => $fila['direccion'],
                'total' => (float) $fila['total'],
                'fecha_pedido' => $fila['fecha_pedido'],
                'numero_articulos' => 0,
                'lineas' => [],
            ];
        }

        if ($fila['linea_id'] !== null) {
            $cantidad = (int) $fila['cantidad'];
            $precioUnitario = (float) $fila['precio_unitario'];
            $pedidos[$pedidoId]['numero_articulos'] += $cantidad;
            $pedidos[$pedidoId]['lineas'][] = [
                'id' => (int) $fila['linea_id'],
                'producto_id' => (int) $fila['producto_id'],
                'producto_nombre' => $fila['producto_nombre'],
                'cantidad' => $cantidad,
                'precio_unitario' => $precioUnitario,
                'subtotal' => round($precioUnitario * $cantidad, 2),
                'imagen_url' => $fila['imagen_url'],
            ];
        }
    }

    $listaPedidos = array_values($pedidos);
    responderJson(
        [
            'estado' => 'ok',
            'total' => count($listaPedidos),
            'pedidos' => $listaPedidos,
        ]
    );
} catch (Throwable $exception) {
    error_log('FreshMarket - error al consultar pedidos: ' . $exception->getMessage());
    responderJson(
        [
            'estado' => 'error',
            'mensaje' => 'No se pudo obtener el historial de pedidos.',
        ],
        500
    );
}
