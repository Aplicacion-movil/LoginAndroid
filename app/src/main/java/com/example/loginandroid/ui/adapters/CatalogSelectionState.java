package com.example.loginandroid.ui.adapters;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Estado de cada fila identificado por producto, independiente del ViewHolder reciclado. */
public final class CatalogSelectionState {
    private static final int MINIMUM_QUANTITY = 1;

    private final Map<Long, Integer> quantities = new HashMap<>();
    private final Set<Long> favorites = new HashSet<>();

    public int getQuantity(long productId) {
        Integer quantity = quantities.get(productId);
        return quantity == null ? MINIMUM_QUANTITY : quantity;
    }

    public int increment(long productId, int stock) {
        int next = Math.min(getQuantity(productId) + 1, Math.max(stock, MINIMUM_QUANTITY));
        quantities.put(productId, next);
        return next;
    }

    public int decrement(long productId) {
        int next = Math.max(getQuantity(productId) - 1, MINIMUM_QUANTITY);
        quantities.put(productId, next);
        return next;
    }

    public void resetQuantity(long productId) {
        quantities.remove(productId);
    }

    public boolean toggleFavorite(long productId) {
        if (favorites.remove(productId)) {
            return false;
        }
        favorites.add(productId);
        return true;
    }

    public boolean isFavorite(long productId) {
        return favorites.contains(productId);
    }

    public void retainProducts(Collection<Long> productIds) {
        quantities.keySet().retainAll(productIds);
        favorites.retainAll(productIds);
    }
}
