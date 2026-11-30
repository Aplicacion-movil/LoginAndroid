<?php

declare(strict_types=1);

require_once __DIR__ . '/conexion.php';

exigirMetodo('GET');

$categoria = trim((string) ($_GET['categoria'] ?? ''));
$busqueda = trim((string) ($_GET['q'] ?? ''));

$condiciones = ['stock > 0'];
$parametros = [];

if ($categoria !== '') {
    $condiciones[] = 'categoria = :categoria';
    $parametros['categoria'] = $categoria;
}

if ($busqueda !== '') {
    $condiciones[] = '(nombre LIKE :busqueda_nombre OR descripcion LIKE :busqueda_descripcion)';
    $parametros['busqueda_nombre'] = '%' . $busqueda . '%';
    $parametros['busqueda_descripcion'] = '%' . $busqueda . '%';
}

$sql = sprintf(
    'SELECT id, nombre, descripcion, categoria, precio, stock, imagen_url
     FROM productos
     WHERE %s
     ORDER BY categoria ASC, nombre ASC',
    implode(' AND ', $condiciones)
);

try {
    $sentencia = obtenerConexion()->prepare($sql);
    $sentencia->execute($parametros);
    $productos = $sentencia->fetchAll();

    foreach ($productos as &$producto) {
        $producto['id'] = (int) $producto['id'];
        $producto['precio'] = (float) $producto['precio'];
        $producto['stock'] = (int) $producto['stock'];
    }
    unset($producto);

    responderJson(
        [
            'estado' => 'ok',
            'total' => count($productos),
            'productos' => $productos,
        ]
    );
} catch (Throwable $exception) {
    error_log('FreshMarket - error al consultar productos: ' . $exception->getMessage());
    responderJson(
        [
            'estado' => 'error',
            'mensaje' => 'No se pudo obtener el catálogo de productos.',
        ],
        500
    );
}
