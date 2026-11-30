package com.example.loginandroid.network;

import android.content.Context;

import com.example.loginandroid.database.DDBBHandler;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.loginandroid.model.Producto;
import java.util.ArrayList;
import java.util.List;

/** Configuración inicial para conectar el emulador con un servidor XAMPP local. */
public final class ApiConfig {
    public static final String DEFAULT_BASE_URL = "http://10.0.2.2/freshmarket_api/";

    private final DDBBHandler db;

    //Context -> MainActivity.this
    private ApiConfig(Context con) {
        db = new DDBBHandler(con);
    }

    private List<Producto> getItems() {
        List<Producto> itemList = new ArrayList<>();
        SQLiteDatabase ldb = db.getReadableDatabase();

        String selectQuery = "SELECT * FROM " + DDBBHandler.TABLE_NAME;
        Cursor cursor = ldb.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(DDBBHandler.LOC_ID_COL));
                long prodID = cursor.getLong(cursor.getColumnIndexOrThrow(DDBBHandler.PROD_ID_COL));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DDBBHandler.NAME_COL));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(DDBBHandler.PRICE_COL));
                int quantity = cursor.getInt(cursor.getColumnIndexOrThrow(DDBBHandler.QUANT_COL));
                String image = cursor.getString(cursor.getColumnIndexOrThrow(DDBBHandler.IMG_COL));

                // Create Producto & ItemCarrito models
                Producto producto = new Producto(id, prodID, name, price, quantity, image);

                itemList.add(producto);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return itemList;
    }
}
