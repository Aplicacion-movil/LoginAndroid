<?php

declare(strict_types=1);

require_once __DIR__ . '/conexion.php';

exigirMetodo('POST');

final class PedidoInvalido extends RuntimeException
{
}

function importeEnCentimos($valor): ?int
{
    if (!is_string($valor) && !is_int($valor) && !is_float($valor)) {
        return null;
    }

    $texto = (string) $valor;
    if (!preg_match('/\A([0-9]{1,8})(?:\.([0-9]{1,2}))?\z/', $texto, $partes)) {
        return null;
    }

    return (int) $partes[1] * 100 + (int) str_pad($partes[2] ?? '', 2, '0');
}

$datos = leerCuerpoJson();
$clienteNombre = is_string($datos['cliente_nombre'] ?? null) ? trim($datos['cliente_nombre']) : '';
$direccion = is_string($datos['direccion'] ?? null) ? trim($datos['direccion']) : '';
$lineasRecibidas = $datos['lineas'] ?? null;
$totalRecibido = importeEnCentimos($datos['total'] ?? null);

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

if (!is_array($lineasRecibidas) || !array_is_list($lineasRecibidas) || $lineasRecibidas === []) {
    responderJson(
        [
            'estado' => 'error',
            'mensaje' => 'El pedido debe contener al menos una línea de producto.',
        ],
        422
    );
}

if ($totalRecibido === null) {
    responderJson(
        [
            'estado' => 'error',
            'mensaje' => 'El total es obligatorio y debe tener como máximo dos decimales.',
        ],
        422
    );
}

$lineasPorProducto = [];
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
        ['options' => ['min_range' => 1, 'max_range' => 4294967295]]
    );
    $precioUnitario = importeEnCentimos($linea['precio_unitario'] ?? null);

    if ($productoId === false || $cantidad === false || $precioUnitario === null
        || is_bool($linea['producto_id'] ?? null) || is_bool($linea['cantidad'] ?? null)) {
        responderJson(
            [
                'estado' => 'error',
                'mensaje' => 'Cada línea requiere producto_id y cantidad positivos y un precio_unitario válido.',
            ],
            422
        );
    }

    if (isset($lineasPorProducto[$productoId])) {
        if ($lineasPorProducto[$productoId]['precio'] !== $precioUnitario
            || $cantidad > 4294967295 - $lineasPorProducto[$productoId]['cantidad']) {
            responderJson(
                [
                    'estado' => 'error',
                    'mensaje' => 'Las líneas repetidas tienen precios distintos o una cantidad demasiado grande.',
                ],
                422
            );
        }
        $lineasPorProducto[$productoId]['cantidad'] += $cantidad;
    } else {
        $lineasPorProducto[$productoId] = [
            'cantidad' => $cantidad,
            'precio' => $precioUnitario,
        ];
    }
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
    $baseCentimos = 0;

    // Bloquea los productos siempre en el mismo orden para reducir interbloqueos.
    ksort($lineasPorProducto, SORT_NUMERIC);
    foreach ($lineasPorProducto as $productoId => $linea) {
        $cantidad = $linea['cantidad'];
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

        $precioCentimos = importeEnCentimos($producto['precio']);
        if ($precioCentimos === null) {
            throw new RuntimeException('Precio de producto inválido en la base de datos.');
        }
        if ($precioCentimos !== $linea['precio']) {
            throw new PedidoInvalido('El precio de ' . $producto['nombre'] . ' ha cambiado.');
        }
        if ($precioCentimos > 0 && $cantidad > intdiv(9999999999 - $baseCentimos, $precioCentimos)) {
            throw new PedidoInvalido('El importe del pedido es demasiado grande.');
        }
        $baseCentimos += $precioCentimos * $cantidad;
        $productosDelPedido[] = [
            'id' => (int) $productoId,
            'cantidad' => $cantidad,
            'precio' => $producto['precio'],
        ];
    }

    $ivaCentimos = intdiv($baseCentimos + 5, 10);
    $totalCentimos = $baseCentimos + $ivaCentimos;
    if ($totalCentimos > 9999999999) {
        throw new PedidoInvalido('El importe del pedido es demasiado grande.');
    }
    $total = number_format($totalCentimos / 100, 2, '.', '');

    if ($totalRecibido !== $totalCentimos) {
        throw new PedidoInvalido(
            'El total enviado no coincide con los precios actuales y el IVA.'
        );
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
