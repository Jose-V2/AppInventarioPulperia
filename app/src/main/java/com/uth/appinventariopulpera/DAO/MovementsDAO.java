package com.uth.appinventariopulpera.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import com.uth.appinventariopulpera.Database.DatabaseHelper;
import com.uth.appinventariopulpera.Models.Movement;

public class MovementsDAO {
    private DatabaseHelper dbHelper;

    public MovementsDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Registrar movimiento y actualizar stock automáticamente (La transacción)
    public boolean registrarMovimiento(Movement mov) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        boolean exito = false;

        // 1. Iniciamos la transacción segura
        db.beginTransaction();
        try {
            // A. Insertar el registro histórico en la tabla 'movements'
            ContentValues valores = new ContentValues();
            valores.put("product_id", mov.getProductId());
            valores.put("qty", mov.getQty());
            valores.put("type", mov.getType()); // "ENTRADA" o "SALIDA"
            valores.put("date", mov.getDate()); // Ejemplo: "2026-06-12"

            db.insert(DatabaseHelper.TABLA_MOVIMIENTOS, null, valores);

            // B. Actualizar el Stock en la tabla 'products'
            // Si es ENTRADA sumamos (+), si es SALIDA restamos (-)
            String operador = mov.getType().equals("ENTRADA") ? "+" : "-";

            String queryActualizarStock = "UPDATE " + DatabaseHelper.TABLA_PRODUCTOS +
                    " SET stock = stock " + operador + " " + mov.getQty() +
                    " WHERE id = " + mov.getProductId();

            db.execSQL(queryActualizarStock);

            // 2. Si ambas operaciones salieron bien, marcamos la transacción como exitosa
            db.setTransactionSuccessful();
            exito = true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // 3. Finaliza la transacción (guarda los cambios o hace un rollback si hubo error)
            db.endTransaction();
            db.close();
        }
        return exito;
    }
}