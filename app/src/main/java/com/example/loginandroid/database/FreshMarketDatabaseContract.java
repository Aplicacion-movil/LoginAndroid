package com.example.loginandroid.database;

/** Nombres compartidos por la futura implementación de SQLite. */
public final class FreshMarketDatabaseContract {
    public static final String DATABASE_NAME = "freshmarket.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_CARRITO = "carrito";
    public static final String TABLE_FAVORITOS = "favoritos";
    public static final String TABLE_PEDIDOS = "pedidos";

    private FreshMarketDatabaseContract() {
    }
}
