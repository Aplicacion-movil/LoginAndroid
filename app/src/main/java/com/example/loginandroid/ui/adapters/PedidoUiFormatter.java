package com.example.loginandroid.ui.adapters;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Formatos de presentación del contrato de historial PHP. */
public final class PedidoUiFormatter {
    private static final Locale SPANISH_LOCALE = Locale.forLanguageTag("es-ES");

    private PedidoUiFormatter() {
    }

    public static String formatCurrency(double amount) {
        return NumberFormat.getCurrencyInstance(SPANISH_LOCALE).format(amount);
    }

    public static String formatDate(String mysqlDateTime) {
        SimpleDateFormat input = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT);
        input.setLenient(false);
        try {
            Date parsed = input.parse(mysqlDateTime);
            if (parsed == null) {
                return mysqlDateTime;
            }
            return new SimpleDateFormat("dd/MM/yyyy HH:mm", SPANISH_LOCALE).format(parsed);
        } catch (ParseException error) {
            return mysqlDateTime;
        }
    }
}
