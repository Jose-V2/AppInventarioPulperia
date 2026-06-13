package com.uth.appinventariopulpera;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.uth.appinventariopulpera.DAO.ProductsDAO;
import com.uth.appinventariopulpera.Models.Product;

import java.util.ArrayList;
import java.util.Locale;

public class SummaryActivity extends AppCompatActivity {

    private TextView txtTotalValue;
    private ListView listLowStock;
    private MaterialButton btnBack;
    private ProductsDAO productsDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_summary);

        txtTotalValue = findViewById(R.id.txtTotalValue);
        listLowStock = findViewById(R.id.listLowStock);
        btnBack = findViewById(R.id.btnBack);

        productsDAO = new ProductsDAO(this);

        cargarResumen();

        btnBack.setOnClickListener(v -> finish());
    }

    private void cargarResumen() {
        // 1. Mostrar valor total
        double total = productsDAO.obtenerValorTotalInventario();
        txtTotalValue.setText(String.format(Locale.getDefault(), "L. %.2f", total));

        // 2. Mostrar productos con stock bajo
        ArrayList<Product> stockBajo = productsDAO.verificarStockBajo();
        ArrayAdapter<Product> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                stockBajo
        );
        listLowStock.setAdapter(adapter);
    }
}
