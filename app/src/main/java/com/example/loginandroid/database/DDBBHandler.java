package com.example.loginandroid.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DDBBHandler extends SQLiteOpenHelper {
    private static final String DB_NAME = "freshmarket_local.db";

    private static final int DB_VERSION = 1;

    private static final String TABLE_NAME = "carrito_local";

    private static final String LOC_ID_COL = "id_local";

    private static final String PROD_ID_COL = "producto_id";

    private static final String NAME_COL = "nombre";

    private static final String PRICE_COL = "precio";

    private static final String QUANT_COL = "cantidad";

    private static final String IMG_COL = "imagen_url";

    public DDBBHandler(Context con) {
        super(con, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String query = "CREATE TABLE " + TABLE_NAME + " ("
                + LOC_ID_COL + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + PROD_ID_COL + "INTEGER UNIQUE,"
                + NAME_COL + " TEXT,"
                + PRICE_COL + "REAL,"
                + QUANT_COL + " INTEGER,"
                + IMG_COL + "TEXT"
                + ")";

        db.execSQL(query);
    }

    public void addNewItem(int prodId, String itemName, float quant, String img) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(PROD_ID_COL, prodId);
        values.put(NAME_COL, itemName);
        values.put(QUANT_COL, quant);
        values.put(IMG_COL, img);

        db.insert(TABLE_NAME, null, values);
        db.close();
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }
}