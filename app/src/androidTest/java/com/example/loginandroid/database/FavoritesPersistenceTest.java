package com.example.loginandroid.database;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.loginandroid.model.ProductoFavorito;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Collections;
import java.util.UUID;

@RunWith(AndroidJUnit4.class)
public class FavoritesPersistenceTest {
    @Test
    public void upgradingFromVersionOnePreservesTheBasketAndAddsPersistentFavorites() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "favorites-test-" + UUID.randomUUID() + ".db";
        ProductoFavorito product = new ProductoFavorito(42L, "Peras", 2.45, "Frutería", "https://example.com/pear.png");

        try {
            try (SQLiteDatabase legacy = context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null)) {
                legacy.execSQL("CREATE TABLE carrito_local (id_local INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "producto_id INTEGER UNIQUE, nombre TEXT, precio REAL, cantidad INTEGER, imagen_url TEXT)");
                legacy.execSQL("INSERT INTO carrito_local VALUES (7, 42, 'Peras', 2.45, 3, '')");
                legacy.setVersion(1);
            }

            try (LocalBasketDDBBHandler database = new LocalBasketDDBBHandler(context, databaseName)) {
                assertTrue(database.getFavorites().isEmpty());
                assertEquals(2, database.getReadableDatabase().getVersion());
                assertEquals(3, database.getTotalQuantity());
                database.setFavorite(product, true);
                database.setFavorite(product, true);
            }

            try (LocalBasketDDBBHandler database = new LocalBasketDDBBHandler(context, databaseName)) {
                assertEquals(Collections.singleton(product.getId()), database.getFavoriteIds());
                assertEquals(1, database.getFavorites().size());
                ProductoFavorito saved = database.getFavorites().get(0);
                assertEquals(product.getNombre(), saved.getNombre());
                assertEquals(product.getCategoria(), saved.getCategoria());
                assertEquals(product.getImagenUrl(), saved.getImagenUrl());
                assertEquals(product.getPrecio(), saved.getPrecio(), 0.001);
                assertEquals(4, database.addOrAccumulateItem(
                        saved.getId(), saved.getNombre(), saved.getPrecio(), 1, saved.getImagenUrl()
                ));
                database.setFavorite(saved, false);
            }

            try (LocalBasketDDBBHandler database = new LocalBasketDDBBHandler(context, databaseName)) {
                assertTrue(database.getFavoriteIds().isEmpty());
                assertEquals(1, database.getItems().size());
                assertEquals(4, database.getTotalQuantity());
            }
        } finally {
            context.deleteDatabase(databaseName);
        }
    }
}
