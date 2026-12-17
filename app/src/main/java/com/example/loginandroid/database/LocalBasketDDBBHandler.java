package com.example.loginandroid.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import android.database.Cursor;

import com.example.loginandroid.model.ItemCarrito;
import com.example.loginandroid.model.ProductoFavorito;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LocalBasketDDBBHandler extends SQLiteOpenHelper {
    public static final String DB_NAME = "freshmarket_local.db";

    public static final int DB_VERSION = 2;

    public static final String TABLE_NAME = "carrito_local";

    public static final String LOC_ID_COL = "id_local";

    public static final String PROD_ID_COL = "producto_id";

    public static final String NAME_COL = "nombre";

    public static final String PRICE_COL = "precio";

    public static final String QUANT_COL = "cantidad";

    public static final String IMG_COL = "imagen_url";
    private static final String FAVORITES_TABLE = "favoritos_local";
    private static final String CATEGORY_COL = "categoria";

    public LocalBasketDDBBHandler(Context con) {
        this(con, DB_NAME);
    }

    LocalBasketDDBBHandler(Context context, String databaseName) {
        super(context, databaseName, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String query = "CREATE TABLE " + TABLE_NAME + " ("
                + LOC_ID_COL + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + PROD_ID_COL + " INTEGER UNIQUE, "
                + NAME_COL + " TEXT, "
                + PRICE_COL + " REAL, "
                + QUANT_COL + " INTEGER, "
                + IMG_COL + " TEXT"
                + ")";

        db.execSQL(query);
        createFavoritesTable(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            createFavoritesTable(db);
        }
    }

    private static void createFavoritesTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + FAVORITES_TABLE + " ("
                + PROD_ID_COL + " INTEGER PRIMARY KEY, "
                + NAME_COL + " TEXT, "
                + PRICE_COL + " REAL, "
                + CATEGORY_COL + " TEXT, "
                + IMG_COL + " TEXT)");
    }

    public void setFavorite(ProductoFavorito product, boolean favorite) {
        SQLiteDatabase db = getWritableDatabase();
        if (!favorite) {
            db.delete(FAVORITES_TABLE, PROD_ID_COL + " = ?", new String[]{String.valueOf(product.getId())});
            return;
        }

        ContentValues values = new ContentValues();
        values.put(PROD_ID_COL, product.getId());
        values.put(NAME_COL, product.getNombre());
        values.put(PRICE_COL, product.getPrecio());
        values.put(CATEGORY_COL, product.getCategoria());
        values.put(IMG_COL, product.getImagenUrl());
        db.replaceOrThrow(FAVORITES_TABLE, null, values);
    }

    public Set<Long> getFavoriteIds() {
        Set<Long> ids = new HashSet<>();
        try (Cursor cursor = getReadableDatabase().query(
                FAVORITES_TABLE, new String[]{PROD_ID_COL}, null, null, null, null, null
        )) {
            while (cursor.moveToNext()) {
                ids.add(cursor.getLong(0));
            }
        }
        return ids;
    }

    public List<ProductoFavorito> getFavorites() {
        List<ProductoFavorito> favorites = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(
                FAVORITES_TABLE, new String[]{PROD_ID_COL, NAME_COL, PRICE_COL, CATEGORY_COL, IMG_COL},
                null, null, null, null, NAME_COL + " COLLATE NOCASE, " + PROD_ID_COL
        )) {
            while (cursor.moveToNext()) {
                favorites.add(new ProductoFavorito(
                        cursor.getLong(0), cursor.getString(1), cursor.getDouble(2),
                        cursor.getString(3), cursor.getString(4)
                ));
            }
        }
        return favorites;
    }

    public void insertItem(int prodId, String name, float price, int quant, String img) {
        addOrAccumulateItem(prodId, name, price, quant, img);
    }

    /**
     * Inserta el producto o acumula la cantidad si ya existe en la cesta.
     * La lectura y la escritura se realizan dentro de la misma transacción.
     *
     * @return cantidad total que queda guardada para el producto.
     */
    public int addOrAccumulateItem(
            long productId,
            String name,
            double price,
            int quantity,
            String imageUrl
    ) {
        if (productId <= 0 || quantity <= 0) {
            throw new IllegalArgumentException("El producto y la cantidad deben ser positivos.");
        }

        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            int storedQuantity = 0;
            boolean productExists = false;
            try (Cursor cursor = db.query(
                    TABLE_NAME,
                    new String[]{QUANT_COL},
                    PROD_ID_COL + " = ?",
                    new String[]{String.valueOf(productId)},
                    null,
                    null,
                    null
            )) {
                if (cursor.moveToFirst()) {
                    productExists = true;
                    storedQuantity = cursor.getInt(0);
                }
            }

            int resultingQuantity = Math.addExact(storedQuantity, quantity);
            ContentValues values = createProductValues(
                    productId,
                    name,
                    price,
                    resultingQuantity,
                    imageUrl
            );

            if (!productExists) {
                db.insertOrThrow(TABLE_NAME, null, values);
            } else {
                int updatedRows = db.update(
                        TABLE_NAME,
                        values,
                        PROD_ID_COL + " = ?",
                        new String[]{String.valueOf(productId)}
                );
                if (updatedRows != 1) {
                    throw new IllegalStateException("No se pudo actualizar el producto de la cesta.");
                }
            }

            db.setTransactionSuccessful();
            return resultingQuantity;
        } finally {
            db.endTransaction();
        }
    }

    public long getNextProductId() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT COALESCE(MAX(" + PROD_ID_COL + "), 0) FROM " + TABLE_NAME, null)) {
            return cursor.moveToFirst() ? cursor.getLong(0) + 1 : 1;
        }
    }

    public int getTotalQuantity() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT COALESCE(SUM(" + QUANT_COL + "), 0) FROM " + TABLE_NAME,
                null
        )) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    private static ContentValues createProductValues(
            long productId,
            String name,
            double price,
            int quantity,
            String imageUrl
    ) {
        ContentValues values = new ContentValues();
        values.put(PROD_ID_COL, productId);
        values.put(NAME_COL, name);
        values.put(PRICE_COL, price);
        values.put(QUANT_COL, quantity);
        values.put(IMG_COL, imageUrl);
        return values;
    }

    public List<ItemCarrito> getItems() {
        SQLiteDatabase db = this.getReadableDatabase();

        ArrayList<ItemCarrito> itemList = new ArrayList<>();

        try (Cursor cursor = db.query(
                TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                LOC_ID_COL + " ASC"
        )) {
            if (cursor.moveToFirst()) {
                do {
                    itemList.add(new ItemCarrito(
                            cursor.getLong(cursor.getColumnIndexOrThrow(LOC_ID_COL)),
                            cursor.getLong(cursor.getColumnIndexOrThrow(PROD_ID_COL)),
                            cursor.getString(cursor.getColumnIndexOrThrow(NAME_COL)),
                            cursor.getDouble(cursor.getColumnIndexOrThrow(PRICE_COL)),
                            cursor.getInt(cursor.getColumnIndexOrThrow(QUANT_COL)),
                            cursor.getString(cursor.getColumnIndexOrThrow(IMG_COL))
                    ));
                } while (cursor.moveToNext());
            }
        }
        return itemList;
    }

    public void setBasketQuantity(long localId, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("La cantidad de la cesta no puede ser negativa.");
        }
        SQLiteDatabase db = getWritableDatabase();
        String[] args = {String.valueOf(localId)};
        if (quantity == 0) {
            db.delete(TABLE_NAME, LOC_ID_COL + " = ?", args);
            return;
        }
        ContentValues values = new ContentValues();
        values.put(QUANT_COL, quantity);
        db.update(TABLE_NAME, values, LOC_ID_COL + " = ?", args);
    }

    public void removeOrderedItems(List<ItemCarrito> orderedItems) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            for (ItemCarrito product : orderedItems) {
                Object[] args = {product.getQuantity(), product.getId()};
                db.execSQL("UPDATE " + TABLE_NAME + " SET " + QUANT_COL + " = MAX(0, " + QUANT_COL
                        + " - ?) WHERE " + LOC_ID_COL + " = ?", args);
                db.delete(TABLE_NAME, LOC_ID_COL + " = ? AND " + QUANT_COL + " <= 0",
                        new String[]{String.valueOf(product.getId())});
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public void updateProduct(int id, String name, float price, int quant, String img) {
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues values = new ContentValues();

            values.put(NAME_COL, name);
            values.put(PRICE_COL, price);
            values.put(QUANT_COL, quant);
            values.put(IMG_COL, img);

            db.update(TABLE_NAME, values, "id_local=?", new String[]{Integer.toString(id)});
            db.close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteProduct(int id) {
        try {
            SQLiteDatabase db = this.getWritableDatabase();

            db.delete(TABLE_NAME, "id_local=?", new String[]{Integer.toString(id)});
            db.close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void clearBasket() {
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            db.delete(TABLE_NAME, null, null);
            db.close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
