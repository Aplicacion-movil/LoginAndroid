package com.example.loginandroid.ui.adapters;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PedidoUiFormatterTest {
    @Test
    public void formatsMysqlDateForTheInterface() {
        assertEquals(
                "30/11/2026 16:37",
                PedidoUiFormatter.formatDate("2026-11-30 16:37:16")
        );
    }

    @Test
    public void keepsUnknownDateInsteadOfCrashing() {
        assertEquals("fecha desconocida", PedidoUiFormatter.formatDate("fecha desconocida"));
    }

    @Test
    public void formatsCurrencyInEuros() {
        String formatted = PedidoUiFormatter.formatCurrency(5.71);
        assertTrue(formatted.contains("5,71"));
        assertTrue(formatted.contains("€"));
    }
}
