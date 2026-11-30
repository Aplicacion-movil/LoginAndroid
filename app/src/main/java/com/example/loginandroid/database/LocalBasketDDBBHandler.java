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
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(PROD_ID_COL, prodId);
        values.put(NAME_COL, name);
        values.put(PRICE_COL, price);
        values.put(QUANT_COL, quant);
        values.put(IMG_COL, img);

        db.insert(TABLE_NAME, null, values);
        db.close();
    }

    public List<Producto> getItems() {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursorCourses = db.rawQuery("SELECT * FROM " + TABLE_NAME, null);

        ArrayList<Producto> itemList = new ArrayList<>();

        if (cursorCourses.moveToFirst()) {
            do {
                itemList.add(new Producto(
                        cursorCourses.getLong(1),
                        cursorCourses.getLong(4),
                        cursorCourses.getString(2),
                        cursorCourses.getFloat(3),
                        cursorCourses.getInt(4),
                        cursorCourses.getString(5)
                        ));
            } while (cursorCourses.moveToNext());
        }

        cursorCourses.close();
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