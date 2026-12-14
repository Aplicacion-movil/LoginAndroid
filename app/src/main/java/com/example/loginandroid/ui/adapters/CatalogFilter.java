package com.example.loginandroid.ui.adapters;

import androidx.annotation.Nullable;

import com.example.loginandroid.network.dto.ProductoDto;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

final class CatalogFilter {
    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}+");

    private CatalogFilter() {
    }

    static List<ProductoDto> apply(List<ProductoDto> products, String query, @Nullable String category) {
        String normalizedQuery = normalize(query.trim());
        List<ProductoDto> matches = new ArrayList<>();
        for (ProductoDto product : products) {
            boolean matchesCategory = category == null || category.equals(product.getCategoria());
            if (matchesCategory && (normalizedQuery.isEmpty()
                    || normalize(product.getNombre()).contains(normalizedQuery))) {
                matches.add(product);
            }
        }
        return matches;
    }

    private static String normalize(String text) {
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFD);
        return DIACRITICS.matcher(decomposed).replaceAll("").toLowerCase(Locale.ROOT);
    }
}
