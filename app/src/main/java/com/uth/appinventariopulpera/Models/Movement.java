package com.uth.appinventariopulpera.Models;

public class Movement {
    // 1. Atributos (Mismas columnas que tu tabla 'movements')
    private int id;
    private int productId;
    private int qty;
    private String type; // Debe ser siempre "ENTRADA" o "SALIDA"
    private String date; // Formato de fecha texto: "YYYY-MM-DD"

    // 2. Constructor vacío
    public Movement() {
    }

    // 3. Constructor con parámetros (Ideal para registrar entradas/salidas desde la interfaz)
    public Movement(int productId, int qty, String type, String date) {
        this.productId = productId;
        this.qty = qty;
        this.type = type;
        this.date = date;
    }

    // 4. Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}