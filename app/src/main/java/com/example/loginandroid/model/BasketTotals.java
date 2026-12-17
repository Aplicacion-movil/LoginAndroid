package com.example.loginandroid.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public final class BasketTotals {
    private static final BigDecimal VAT_RATE = new BigDecimal("0.10");

    public final BigDecimal base;
    public final BigDecimal vat;
    public final BigDecimal total;

    public BasketTotals(List<ItemCarrito> products) {
        BigDecimal subtotal = BigDecimal.ZERO.setScale(2);
        for (ItemCarrito product : products) {
            subtotal = subtotal.add(lineSubtotal(product));
        }
        base = subtotal;
        vat = base.multiply(VAT_RATE).setScale(2, RoundingMode.HALF_UP);
        total = base.add(vat);
    }

    public static BigDecimal unitPrice(ItemCarrito product) {
        // Older basket edits stored prices as floats. Restore their original cents.
        return BigDecimal.valueOf(product.getPrice()).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal lineSubtotal(ItemCarrito product) {
        return unitPrice(product).multiply(BigDecimal.valueOf(product.getQuantity()));
    }
}
