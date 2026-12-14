package com.example.loginandroid.ui.adapters;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;

public class CatalogSelectionStateTest {
    @Test
    public void quantityNeverDropsBelowOneOrExceedsStock() {
        CatalogSelectionState state = new CatalogSelectionState();

        assertEquals(1, state.decrement(10));
        assertEquals(2, state.increment(10, 2));
        assertEquals(2, state.increment(10, 2));
    }

    @Test
    public void stateBelongsToProductIdInsteadOfRecycledPosition() {
        CatalogSelectionState state = new CatalogSelectionState();

        state.increment(10, 5);
        state.increment(10, 5);
        state.increment(20, 5);

        assertEquals(3, state.getQuantity(10));
        assertEquals(2, state.getQuantity(20));
        assertEquals(1, state.getQuantity(30));
    }

    @Test
    public void favoriteIsTransientAndRemovedWithMissingProduct() {
        CatalogSelectionState state = new CatalogSelectionState();

        assertTrue(state.toggleFavorite(10));
        assertTrue(state.isFavorite(10));

        state.retainProducts(Arrays.asList(20L, 30L));

        assertFalse(state.isFavorite(10));
    }
}
