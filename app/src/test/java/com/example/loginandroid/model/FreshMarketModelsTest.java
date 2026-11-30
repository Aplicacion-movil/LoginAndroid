package com.example.loginandroid.model;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;

import org.junit.Test;

public class FreshMarketModelsTest {
    private final Producto producto = new Producto(
            1,
            "Leche",
            "Lácteos",
            1.15,
            "https://example.com/leche.png",
            8
    );

    @Test
    public void itemCarritoCalculaSubtotalSegunCantidad() {
        ItemCarrito item = new ItemCarrito(producto, 2);

        assertEquals(2.30, item.getSubtotal(), 0.001);
    }

    @Test
    public void pedidoCalculaBaseIvaYTotal() {
        Producto segundoProducto = new Producto(
                2,
                producto.getNombre(),
                producto.getCategoria(),
                2.89,
                producto.getImagenUrl(),
                producto.getStock()
        );
        Pedido pedido = new Pedido(
                "Laura Martínez",
                "Calle Mayor 14",
                Arrays.asList(
                        new ItemCarrito(producto, 2),
                        new ItemCarrito(segundoProducto, 1)
                )
        );

        assertEquals(5.19, pedido.getBase(), 0.001);
        assertEquals(0.52, pedido.getIva(), 0.001);
        assertEquals(5.71, pedido.getTotal(), 0.001);
    }

    @Test
    public void pedidoRedondeaElIvaSobreLaBaseTotal() {
        Producto productoBarato = new Producto(
                3, "Producto", "Prueba", 0.05, "https://example.com/producto.png", 8
        );
        Pedido pedido = new Pedido(
                "Cliente", "Dirección",
                Arrays.asList(new ItemCarrito(productoBarato, 1))
        );

        assertEquals(0.05, pedido.getBase(), 0.001);
        assertEquals(0.01, pedido.getIva(), 0.001);
        assertEquals(0.06, pedido.getTotal(), 0.001);

        Pedido dosItems = new Pedido(
                "Cliente", "Dirección",
                Arrays.asList(new ItemCarrito(productoBarato, 2))
        );
        assertEquals(0.10, dosItems.getBase(), 0.001);
        assertEquals(0.01, dosItems.getIva(), 0.001);
        assertEquals(0.11, dosItems.getTotal(), 0.001);
    }
}
