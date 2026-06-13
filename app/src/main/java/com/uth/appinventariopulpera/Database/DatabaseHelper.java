package com.uth.appinventariopulpera.Database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "pulperias_inventario.db";
    private static final int DATABASE_VERSION = 1;

    // Nombres de las tablas
    public static final String TABLA_PRODUCTOS = "products";
    public static final String TABLA_MOVIMIENTOS = "movements";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Crear tabla de productos (Incluye código de barra y stock mínimo para las alertas)
        String sqlProductos = "CREATE TABLE " + TABLA_PRODUCTOS + "(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "barcode TEXT," +
                "name TEXT," +
                "price REAL," + // REAL se usa para números decimales
                "stock INTEGER," +
                "stock_minimo INTEGER DEFAULT 5" +
                ")";

        // 2. Crear tabla de movimientos (Relacionada con productos)
        String sqlMovimientos = "CREATE TABLE " + TABLA_MOVIMIENTOS + "(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "product_id INTEGER," +
                "qty INTEGER," +
                "type TEXT," + // "ENTRADA" o "SALIDA"
                "date TEXT," + // Guardaremos la fecha como texto (YYYY-MM-DD)
                "FOREIGN KEY(product_id) REFERENCES " + TABLA_PRODUCTOS + "(id) ON DELETE CASCADE" +
                ")";

        db.execSQL(sqlProductos);
        db.execSQL(sqlMovimientos);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_MOVIMIENTOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_PRODUCTOS);
        onCreate(db);
    }
}
