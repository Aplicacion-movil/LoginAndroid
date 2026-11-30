package com.example.loginandroid.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DDBBHandler extends SQLiteOpenHelper {
    private static final String DB_NAME = "coursedb";               //ADD

    private static final int DB_VERSION = 1;                        //ADD

    private static final String TABLE_NAME = "mycourses";           //ADD

    private static final String ID_COL = "id";                      //ADD

    private static final String NAME_COL = "name";                  //ADD

    //Note, for each row add another variable
    private static final String VAL_COL = "description";            //ADD

    public DDBBHandler(Context con) {
        super(con, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String query = "CREATE TABLE " + TABLE_NAME + " ("
                + ID_COL + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + NAME_COL + " TEXT,"
                + VAL_COL + " TEXT"
                + ")";

        db.execSQL(query);
    }

    public void addNewItem(String itemName, String itemVal) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(NAME_COL, itemName);
        values.put(VAL_COL, itemVal);

        db.insert(TABLE_NAME, null, values);
        db.close();
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }
}