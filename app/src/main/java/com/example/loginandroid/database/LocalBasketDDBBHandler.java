package com.example.loginandroid.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import android.database.Cursor;

import com.example.loginandroid.model.Producto;
import java.util.ArrayList;
import java.util.List;

public class LocalBasketDDBBHandler extends SQLiteOpenHelper {
    public static final String DB_NAME = "freshmarket_local.db";

    public static final int DB_VERSION = 1;

    public static final String TABLE_NAME = "carrito_local";

    public static final String LOC_ID_COL = "id_local";

    public static final String PROD_ID_COL = "producto_id";

    public static final String NAME_COL = "nombre";

    public static final String PRICE_COL = "precio";

    public static final String QUANT_COL = "cantidad";

    public static final String IMG_COL = "imagen_url";

    public LocalBasketDDBBHandler(Context con) {
        super(con, DB_NAME, null, DB_VERSION);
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
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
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

    public List<Producto> getItems() {
        SQLiteDatabase db = this.getReadableDatabase();

        ArrayList<Producto> itemList = new ArrayList<>();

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
                    itemList.add(new Producto(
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
}
