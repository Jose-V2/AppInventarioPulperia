package com.uth.appinventariopulpera.Models;

public class Product {
    // 1. Atributos (Mismas columnas que tu tabla 'products')
    private int id;
    private String barcode;
    private String name;
    private double price;
    private int stock;
    private int stockMinimo;

    // 2. Constructor vacío (Obligatorio para que SQLite arme el objeto)
    public Product() {
    }

    // 3. Constructor con parámetros (Útil para registrar productos nuevos de forma rápida)
    public Product(String barcode, String name, double price, int stock, int stockMinimo) {
        this.barcode = barcode;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.stockMinimo = stockMinimo;
    }

    // 4. Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public int getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(int stockMinimo) { this.stockMinimo = stockMinimo; }

    // 5. Formato de texto para mostrar en el ListView
    @Override
    public String toString() {
        return name + " \nStock: " + stock + " | Precio: L. " + price;
    }
}