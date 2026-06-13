package com.uth.appinventariopulpera;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.uth.appinventariopulpera.DAO.ProductsDAO;
import com.uth.appinventariopulpera.Models.Product;

import java.util.ArrayList;

public class MainStock extends AppCompatActivity {

    private ListView listaProductos;
    private FloatingActionButton fabAgregarProducto;
    private com.google.android.material.button.MaterialButton btnVerResumen;
    private ProductsDAO productsDAO;
    private ArrayList<Product> listaDeProductos;
    private ArrayAdapter<Product> adaptador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_stock);

        listaProductos = findViewById(R.id.listaProductos);
        fabAgregarProducto = findViewById(R.id.fabAgregarProducto);
        btnVerResumen = findViewById(R.id.btnVerResumen);
        productsDAO = new ProductsDAO(this);

        actualizarLista();

        // 1. Botón Flotante: Nos manda a crear un producto totalmente NUEVO
        fabAgregarProducto.setOnClickListener(v -> {
            Intent intent = new Intent(MainStock.this, MainActivity.class);
            startActivity(intent);
        });

        // Nuevo: Botón para ver el resumen
        btnVerResumen.setOnClickListener(v -> {
            Intent intent = new Intent(MainStock.this, SummaryActivity.class);
            startActivity(intent);
        });

        // 2. NUEVO: Clic normal en un producto de la lista -> Ir a registrar Movimiento (Entrada/Salida)
        listaProductos.setOnItemClickListener((parent, view, position, id) -> {
            // Pasamos a la pantalla de movimientos
            Intent intent = new Intent(MainStock.this, ActivityMovements.class);
            startActivity(intent);
        });

        // 3. Clic largo: Sigue funcionando igual para eliminar el producto
        listaProductos.setOnItemLongClickListener((parent, view, position, id) -> {
            Product productoSeleccionado = listaDeProductos.get(position);

            new AlertDialog.Builder(this)
                    .setTitle("Eliminar Producto")
                    .setMessage("¿Estás seguro de que deseas eliminar " + productoSeleccionado.getName() + "?")
                    .setPositiveButton("Sí, Eliminar", (dialog, which) -> {
                        int filasBorradas = productsDAO.eliminar(productoSeleccionado.getId());
                        if (filasBorradas > 0) {
                            Toast.makeText(this, "Producto eliminado con éxito", Toast.LENGTH_SHORT).show();
                            actualizarLista();
                        } else {
                            Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();

            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualizarLista(); // Si regresamos de meter un movimiento o producto, la lista se refresca sola
    }

    private void actualizarLista() {
        listaDeProductos = productsDAO.listar();
        adaptador = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                listaDeProductos
        );
        listaProductos.setAdapter(adaptador);
    }
}