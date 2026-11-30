package com.example.loginandroid.model;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;

import org.junit.Test;

public class FreshMarketModelsTest {
    private final Producto producto = new Producto(
            1,
            1,
            "Leche",
            5.2f,
            10,
            "https://example.com/leche.png"
    );

    @Test
    public void itemCarritoCalculaSubtotalSegunCantidad() {
        ItemCarrito item = new ItemCarrito(producto, 2);

        assertEquals(2.30, item.getSubtotal(), 0.001);
    }

    @Test
    public void pedidoSumaElTotalDeSusItems() {
        Producto segundoProducto = new Producto(
                2,
                2,
                producto.getName(),
                producto.getPrice(),
                10,
                producto.getImage()
        );
        Pedido pedido = new Pedido(
                1,
                "Laura",
                "Calle Mayor 14",
                Arrays.asList(
                        new ItemCarrito(producto, 2),
                        new ItemCarrito(segundoProducto, 1)
                )
        );

        assertEquals(5.19, pedido.getSize(), 0.001);
    }
}
