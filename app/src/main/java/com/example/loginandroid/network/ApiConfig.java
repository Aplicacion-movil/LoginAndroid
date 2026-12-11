package com.example.loginandroid.network;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.loginandroid.model.Producto;
import java.util.ArrayList;
import java.util.List;

/** Configuración inicial para conectar el emulador con un servidor XAMPP local. */
public final class ApiConfig {
    public static final String DEFAULT_BASE_URL = "http://10.0.2.2/freshmarket_api/";

    //Context -> MainActivity.this
    private ApiConfig() {

    }

    /*private List<Producto> getItems() {
        List<Producto> itemList = new ArrayList<>();
        SQLiteDatabase ldb = db.getReadableDatabase();

        String selectQuery = "SELECT * FROM " + LocalCestDDBBHandler.TABLE_NAME;
        Cursor cursor = ldb.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(LocalCestDDBBHandler.LOC_ID_COL));
                long prodID = cursor.getLong(cursor.getColumnIndexOrThrow(LocalCestDDBBHandler.PROD_ID_COL));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(LocalCestDDBBHandler.NAME_COL));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(LocalCestDDBBHandler.PRICE_COL));
                int quantity = cursor.getInt(cursor.getColumnIndexOrThrow(LocalCestDDBBHandler.QUANT_COL));
                String image = cursor.getString(cursor.getColumnIndexOrThrow(LocalCestDDBBHandler.IMG_COL));

                // Create Producto model
                Producto producto = new Producto(id, prodID, name, price, quantity, image);

                itemList.add(producto);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return itemList;
    }*/
}