CREATE DATABASE IF NOT EXISTS freshmarket_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE freshmarket_db;

CREATE TABLE IF NOT EXISTS productos (
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT NOT NULL,
    categoria VARCHAR(50) NOT NULL,
    precio DECIMAL(10,2) UNSIGNED NOT NULL,
    stock INT UNSIGNED NOT NULL DEFAULT 0,
    imagen_url VARCHAR(255) NOT NULL,

    PRIMARY KEY (id),
    INDEX idx_productos_categoria (categoria)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pedidos (
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    cliente_nombre VARCHAR(100) NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    total DECIMAL(10,2) UNSIGNED NOT NULL,
    fecha_pedido DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    INDEX idx_pedidos_fecha (fecha_pedido)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS lineas_pedido (
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    pedido_id INT UNSIGNED NOT NULL,
    producto_id INT UNSIGNED NOT NULL,
    cantidad INT UNSIGNED NOT NULL,
    precio_unitario DECIMAL(10,2) UNSIGNED NOT NULL,

    PRIMARY KEY (id),
    UNIQUE KEY uq_linea_pedido_producto (pedido_id, producto_id),
    INDEX idx_lineas_producto (producto_id),

    CONSTRAINT fk_lineas_pedido
        FOREIGN KEY (pedido_id)
        REFERENCES pedidos (id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT fk_lineas_producto
        FOREIGN KEY (producto_id)
        REFERENCES productos (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

START TRANSACTION;

INSERT INTO productos
    (nombre, descripcion, categoria, precio, stock, imagen_url)
VALUES
    (
        'Leche entera 1 L',
        'Leche entera de origen nacional.',
        'Lácteos',
        1.15,
        40,
        'https://placehold.co/600x400/146C43/FFFFFF/png?text=Leche+entera'
    ),
    (
        'Yogur natural pack 4',
        'Pack de cuatro yogures naturales.',
        'Lácteos',
        2.89,
        25,
        'https://placehold.co/600x400/146C43/FFFFFF/png?text=Yogur+natural'
    ),
    (
        'Queso manchego 250 g',
        'Queso manchego semicurado.',
        'Lácteos',
        4.75,
        18,
        'https://placehold.co/600x400/146C43/FFFFFF/png?text=Queso+manchego'
    ),
    (
        'Manzana Golden 1 kg',
        'Manzana Golden dulce y crujiente.',
        'Frutería',
        2.35,
        35,
        'https://placehold.co/600x400/E67E22/FFFFFF/png?text=Manzana+Golden'
    ),
    (
        'Plátano de Canarias 1 kg',
        'Plátanos maduros de Canarias.',
        'Frutería',
        2.10,
        30,
        'https://placehold.co/600x400/E67E22/FFFFFF/png?text=Platano'
    ),
    (
        'Tomate en rama 1 kg',
        'Tomate fresco en rama.',
        'Frutería',
        2.49,
        28,
        'https://placehold.co/600x400/E67E22/FFFFFF/png?text=Tomate'
    ),
    (
        'Pan integral 500 g',
        'Pan elaborado con harina integral.',
        'Panadería',
        1.85,
        20,
        'https://placehold.co/600x400/A66A3F/FFFFFF/png?text=Pan+integral'
    ),
    (
        'Croissants pack 4',
        'Cuatro croissants de mantequilla.',
        'Panadería',
        2.50,
        16,
        'https://placehold.co/600x400/A66A3F/FFFFFF/png?text=Croissants'
    ),
    (
        'Agua mineral 1.5 L',
        'Agua mineral natural.',
        'Bebidas',
        0.69,
        60,
        'https://placehold.co/600x400/3498DB/FFFFFF/png?text=Agua+mineral'
    ),
    (
        'Zumo de naranja 1 L',
        'Zumo de naranja sin azúcares añadidos.',
        'Bebidas',
        1.95,
        24,
        'https://placehold.co/600x400/3498DB/FFFFFF/png?text=Zumo+naranja'
    ),
    (
        'Arroz redondo 1 kg',
        'Arroz redondo para paellas y guisos.',
        'Despensa',
        1.79,
        45,
        'https://placehold.co/600x400/F1C40F/333333/png?text=Arroz'
    ),
    (
        'Espaguetis 500 g',
        'Pasta de sémola de trigo duro.',
        'Despensa',
        1.25,
        50,
        'https://placehold.co/600x400/F1C40F/333333/png?text=Espaguetis'
    ),
    (
        'Aceite de oliva virgen extra 1 L',
        'Aceite de oliva virgen extra.',
        'Despensa',
        8.95,
        22,
        'https://placehold.co/600x400/F1C40F/333333/png?text=Aceite+de+oliva'
    ),
    (
        'Pechuga de pollo 1 kg',
        'Pechuga de pollo fresca.',
        'Carnicería',
        7.49,
        15,
        'https://placehold.co/600x400/C0392B/FFFFFF/png?text=Pechuga+pollo'
    ),
    (
        'Gel de ducha 750 ml',
        'Gel de ducha dermatológicamente probado.',
        'Higiene',
        3.25,
        19,
        'https://placehold.co/600x400/8E44AD/FFFFFF/png?text=Gel+de+ducha'
    );

COMMIT;
