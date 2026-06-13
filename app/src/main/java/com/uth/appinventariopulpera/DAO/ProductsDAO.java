package com.uth.appinventariopulpera.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.uth.appinventariopulpera.Database.DatabaseHelper;
import com.uth.appinventariopulpera.Models.Product; // Usamos Product (en inglés) para que coincida con tu modelo

import java.util.ArrayList;

public class ProductsDAO {
    private DatabaseHelper dbHelper;

    public ProductsDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // INSERTAR
    public long insertar(Product prod) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("barcode", prod.getBarcode());
        v.put("name", prod.getName());
        v.put("price", prod.getPrice());
        v.put("stock", prod.getStock());
        v.put("stock_minimo", prod.getStockMinimo());

        long id = db.insert(DatabaseHelper.TABLA_PRODUCTOS, null, v);
        db.close();
        return id;
    }

    // LISTAR TODOS
    public ArrayList<Product> listar() {
        ArrayList<Product> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLA_PRODUCTOS, null);

        if(c.moveToFirst()) {
            do {
                Product p = new Product();
                p.setId(c.getInt(0));
                p.setBarcode(c.getString(1));
                p.setName(c.getString(2));
                p.setPrice(c.getDouble(3));
                p.setStock(c.getInt(4));
                p.setStockMinimo(c.getInt(5));
                lista.add(p);
            } while(c.moveToNext());
        }
        c.close();
        db.close();
        return lista;
    }

    // ACTUALIZAR (¡Corregido para Productos!)
    public int actualizar(Product prod) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues valores = new ContentValues();

        valores.put("barcode", prod.getBarcode());
        valores.put("name", prod.getName());
        valores.put("price", prod.getPrice());
        valores.put("stock", prod.getStock());
        valores.put("stock_minimo", prod.getStockMinimo());

        int filas = db.update(
                DatabaseHelper.TABLA_PRODUCTOS,
                valores,
                "id=?",
                new String[]{ String.valueOf(prod.getId()) }
        );
        db.close();
        return filas;
    }

    // ELIMINAR
    public int eliminar(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int filas = db.delete(DatabaseHelper.TABLA_PRODUCTOS, "id=?", new String[]{String.valueOf(id)});
        db.close();
        return filas;
    }

    // Obtener el Valor Total del Inventario
    public double obtenerValorTotalInventario() {
        double total = 0;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT SUM(price * stock) FROM " + DatabaseHelper.TABLA_PRODUCTOS, null);
        if(c.moveToFirst()) {
            total = c.getDouble(0);
        }
        c.close();
        db.close();
        return total;
    }

    // Obtener Top 5 productos con mayor valor
    public ArrayList<Product> obtenerTop5MasValiosos() {
        ArrayList<Product> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLA_PRODUCTOS +
                " ORDER BY (price * stock) DESC LIMIT 5", null);

        if(c.moveToFirst()) {
            do {
                Product p = new Product();
                p.setId(c.getInt(0));
                p.setBarcode(c.getString(1));
                p.setName(c.getString(2));
                p.setPrice(c.getDouble(3));
                p.setStock(c.getInt(4));
                p.setStockMinimo(c.getInt(5));
                lista.add(p);
            } while(c.moveToNext());
        }
        c.close();
        db.close();
        return lista;
    }

    // Buscar productos con Stock Crítico (Para las Alertas)
    public ArrayList<Product> verificarStockBajo() {
        ArrayList<Product> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLA_PRODUCTOS +
                " WHERE stock <= stock_minimo", null);

        if(c.moveToFirst()) {
            do {
                Product p = new Product();
                p.setId(c.getInt(0));
                p.setBarcode(c.getString(1));
                p.setName(c.getString(2));
                p.setPrice(c.getDouble(3));
                p.setStock(c.getInt(4));
                p.setStockMinimo(c.getInt(5));
                lista.add(p);
            } while(c.moveToNext());
        }
        c.close();
        db.close();
        return lista;
    }
}