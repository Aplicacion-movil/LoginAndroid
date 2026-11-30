<?php

declare(strict_types=1);

require_once __DIR__ . '/conexion.php';

exigirMetodo('POST');

final class PedidoInvalido extends RuntimeException
{
}

$datos = leerCuerpoJson();
$clienteNombre = trim((string) ($datos['cliente_nombre'] ?? ''));
$direccion = trim((string) ($datos['direccion'] ?? ''));
$lineasRecibidas = $datos['lineas'] ?? null;

if ($clienteNombre === '' || strlen($clienteNombre) > 100) {
    responderJson(
        [
            'estado' => 'error',
            'mensaje' => 'El nombre del cliente es obligatorio y admite hasta 100 caracteres.',
        ],
        422
    );
}

if ($direccion === '' || strlen($direccion) > 200) {
    responderJson(
        [
            'estado' => 'error',
            'mensaje' => 'La dirección es obligatoria y admite hasta 200 caracteres.',
        ],
        422
    );
}

if (!is_array($lineasRecibidas) || $lineasRecibidas === []) {
    responderJson(
        [
            'estado' => 'error',
            'mensaje' => 'El pedido debe contener al menos una línea de producto.',
        ],
        422
    );
}

// Agrupa productos repetidos para respetar la clave única de lineas_pedido.
$cantidadesPorProducto = [];
foreach ($lineasRecibidas as $linea) {
    if (!is_array($linea)) {
        responderJson(
            [
                'estado' => 'error',
                'mensaje' => 'Cada línea del pedido debe ser un objeto JSON.',
            ],
            422
        );
    }

    $productoId = filter_var(
        $linea['producto_id'] ?? null,
        FILTER_VALIDATE_INT,
        ['options' => ['min_range' => 1]]
    );
    $cantidad = filter_var(
        $linea['cantidad'] ?? null,
        FILTER_VALIDATE_INT,
        ['options' => ['min_range' => 1]]
    );

    if ($productoId === false || $cantidad === false) {
        responderJson(
            [
                'estado' => 'error',
                'mensaje' => 'producto_id y cantidad deben ser enteros positivos.',
            ],
            422
        );
    }

    $cantidadesPorProducto[$productoId] =
        ($cantidadesPorProducto[$productoId] ?? 0) + $cantidad;
}

$conexion = obtenerConexion();

try {
    $conexion->beginTransaction();

    $consultarProducto = $conexion->prepare(
        'SELECT id, nombre, precio, stock
         FROM productos
         WHERE id = :producto_id
         FOR UPDATE'
    );

    $productosDelPedido = [];
    $totalCentimos = 0;

    foreach ($cantidadesPorProducto as $productoId => $cantidad) {
        $consultarProducto->execute(['producto_id' => $productoId]);
        $producto = $consultarProducto->fetch();

        if ($producto === false) {
            throw new PedidoInvalido('No existe el producto con ID ' . $productoId . '.');
        }

        if ((int) $producto['stock'] < $cantidad) {
            throw new PedidoInvalido(
                'Stock insuficiente para ' . $producto['nombre'] . '.'
            );
        }

        $precioCentimos = (int) round(((float) $producto['precio']) * 100);
        $totalCentimos += $precioCentimos * $cantidad;
        $productosDelPedido[] = [
            'id' => (int) $productoId,
            'cantidad' => $cantidad,
            'precio' => number_format($precioCentimos / 100, 2, '.', ''),
        ];
    }

    $total = number_format($totalCentimos / 100, 2, '.', '');

    if (array_key_exists('total', $datos)) {
        if (!is_numeric($datos['total']) || abs((float) $datos['total'] - (float) $total) > 0.01) {
            throw new PedidoInvalido(
                'El total enviado no coincide con los precios actuales del catálogo.'
            );
        }
    }

    $insertarPedido = $conexion->prepare(
        'INSERT INTO pedidos (cliente_nombre, direccion, total)
         VALUES (:cliente_nombre, :direccion, :total)'
    );
    $insertarPedido->execute([
        'cliente_nombre' => $clienteNombre,
        'direccion' => $direccion,
        'total' => $total,
    ]);
    $pedidoId = (int) $conexion->lastInsertId();

    $insertarLinea = $conexion->prepare(
        'INSERT INTO lineas_pedido
            (pedido_id, producto_id, cantidad, precio_unitario)
         VALUES
            (:pedido_id, :producto_id, :cantidad, :precio_unitario)'
    );
    $descontarStock = $conexion->prepare(
        'UPDATE productos
         SET stock = stock - :cantidad_descontar
         WHERE id = :producto_id AND stock >= :cantidad_minima'
    );

    foreach ($productosDelPedido as $producto) {
        $insertarLinea->execute([
            'pedido_id' => $pedidoId,
            'producto_id' => $producto['id'],
            'cantidad' => $producto['cantidad'],
            'precio_unitario' => $producto['precio'],
        ]);

        $descontarStock->execute([
            'cantidad_descontar' => $producto['cantidad'],
            'cantidad_minima' => $producto['cantidad'],
            'producto_id' => $producto['id'],
        ]);

        if ($descontarStock->rowCount() !== 1) {
            throw new PedidoInvalido('El stock cambió mientras se confirmaba el pedido.');
        }
    }

    $conexion->commit();

    responderJson(
        [
            'estado' => 'ok',
            'mensaje' => 'Pedido creado correctamente.',
            'pedido_id' => $pedidoId,
            'total' => (float) $total,
        ],
        201
    );
} catch (PedidoInvalido $exception) {
    if ($conexion->inTransaction()) {
        $conexion->rollBack();
    }

    responderJson(
        [
            'estado' => 'error',
            'mensaje' => $exception->getMessage(),
        ],
        422
    );
} catch (Throwable $exception) {
    if ($conexion->inTransaction()) {
        $conexion->rollBack();
    }

    error_log('FreshMarket - error al crear el pedido: ' . $exception->getMessage());
    responderJson(
        [
            'estado' => 'error',
            'mensaje' => 'No se pudo crear el pedido.',
        ],
        500
    );
}
