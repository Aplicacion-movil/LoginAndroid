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
    public void pedidoSumaElTotalDeSusItems() {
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

        assertEquals(5.19, pedido.getTotal(), 0.001);
    }
}
