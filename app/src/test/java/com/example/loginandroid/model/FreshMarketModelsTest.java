package com.example.loginandroid.model;

import static org.junit.Assert.assertEquals;

import java.math.BigDecimal;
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
    public void pedidoCuentaSusItems() {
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
                        producto,
                        segundoProducto
                )
        );

        assertEquals(2.0, pedido.getSize(), 0.001);
    }

    @Test
    public void basketRoundsVatOnceAndNormalizesPreviouslyStoredFloatPrices() {
        ItemCarrito leche = new ItemCarrito(1, 1, "Leche", 1.15f, 1, "");
        ItemCarrito yogur = new ItemCarrito(2, 2, "Yogur", 0.35, 1, "");
        ItemCarrito bolsa = new ItemCarrito(3, 3, "Bolsa", 0.01, 5, "");
        BasketTotals totals = new BasketTotals(Arrays.asList(leche, yogur, bolsa));

        assertEquals(new BigDecimal("1.15"), BasketTotals.unitPrice(leche));
        assertEquals(new BigDecimal("0.05"), BasketTotals.lineSubtotal(bolsa));
        assertEquals(new BigDecimal("1.55"), totals.base);
        assertEquals(new BigDecimal("0.16"), totals.vat);
        assertEquals(new BigDecimal("1.71"), totals.total);
    }
}
