package com.example.loginandroid.ui.adapters;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.loginandroid.network.dto.ProductoDto;
import com.google.gson.Gson;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CatalogFilterTest {
    private final Gson gson = new Gson();
    private final ProductoDto banana = gson.fromJson(
            "{\"id\":1,\"nombre\":\"Plátano de Canarias\",\"categoria\":\"Frutería\"}", ProductoDto.class
    );
    private final ProductoDto yogurt = gson.fromJson(
            "{\"id\":2,\"nombre\":\"Yogur de plátano\",\"categoria\":\"Lácteos\"}", ProductoDto.class
    );
    private final ProductoDto pear = gson.fromJson(
            "{\"id\":3,\"nombre\":\"Pera\",\"categoria\":\"Frutería\",\"descripcion\":\"Sin plátano\"}",
            ProductoDto.class
    );
    private final List<ProductoDto> catalog = Arrays.asList(banana, yogurt, pear);

    @Test
    public void searchMatchesOnlyNamesIgnoringCaseAccentsAndSurroundingSpaces() {
        assertEquals(Arrays.asList(banana, yogurt), CatalogFilter.apply(catalog, "  PLATANO  ", null));
    }

    @Test
    public void combinedFiltersAndClearingWorkFromTheFullCatalog() {
        assertEquals(Collections.singletonList(banana), CatalogFilter.apply(catalog, "platano", "Frutería"));
        assertEquals(Arrays.asList(banana, pear), CatalogFilter.apply(catalog, "", "Frutería"));
        assertEquals(Arrays.asList(banana, yogurt), CatalogFilter.apply(catalog, "platano", null));
        assertEquals(catalog, CatalogFilter.apply(catalog, "  ", null));
    }

    @Test
    public void incompatibleFiltersReturnAnEmptyList() {
        assertTrue(CatalogFilter.apply(catalog, "pera", "Lácteos").isEmpty());
    }
}
