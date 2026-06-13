package com.uth.appinventariopulpera;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.uth.appinventariopulpera.DAO.ProductsDAO;
import com.uth.appinventariopulpera.Models.Product;

public class MainActivity extends AppCompatActivity {

    // 1. Declaramos las variables para los campos del diseño XML
    private TextInputEditText txtBarcode, txtNombre, txtPrecio, txtStock, txtStockMinimo;
    private MaterialButton btnAgregar;
    private ProductsDAO productsDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main); // Debe apuntar a tu layout de registrar producto

        // 2. Enlazamos las variables con los ID del diseño XML optimizado
        txtBarcode = findViewById(R.id.txtbarcode);
        txtNombre = findViewById(R.id.txtnombre);
        txtPrecio = findViewById(R.id.txtprecio);
        txtStock = findViewById(R.id.txtstock);
        txtStockMinimo = findViewById(R.id.txtstockminimo);
        btnAgregar = findViewById(R.id.btnagregar);

        // 3. Inicializamos el DAO
        productsDAO = new ProductsDAO(this);

        // 4. Configuramos el evento clic del botón Guardar
        btnAgregar.setOnClickListener(v -> {

            // Validamos que los campos obligatorios no estén vacíos
            if (validarCampos()) {

                // Creamos el objeto Product con los datos del formulario
                Product nuevoProducto = new Product();
                nuevoProducto.setBarcode(txtBarcode.getText().toString().trim());
                nuevoProducto.setName(txtNombre.getText().toString().trim());
                nuevoProducto.setPrice(Double.parseDouble(txtPrecio.getText().toString()));
                nuevoProducto.setStock(Integer.parseInt(txtStock.getText().toString()));

                // Si el usuario no cambia el stock mínimo, por defecto guardamos 5
                String stockMinTexto = txtStockMinimo.getText().toString();
                int stockMin = stockMinTexto.isEmpty() ? 5 : Integer.parseInt(stockMinTexto);
                nuevoProducto.setStockMinimo(stockMin);

                // Llamamos al DAO para insertarlo en SQLite
                long resultado = productsDAO.insertar(nuevoProducto);

                if (resultado > 0) {
                    Toast.makeText(this, "Producto guardado con éxito", Toast.LENGTH_SHORT).show();
                    limpiarFormulario();
                    finish(); // Cierra esta pantalla y regresa automáticamente a MainStock
                } else {
                    Toast.makeText(this, "Error al guardar en la base de datos", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // Método para validar que el usuario no deje campos en blanco
    private boolean validarCampos() {
        if (txtNombre.getText().toString().trim().isEmpty()) {
            txtNombre.setError("El nombre es obligatorio");
            return false;
        }
        if (txtPrecio.getText().toString().trim().isEmpty()) {
            txtPrecio.setError("El precio es obligatorio");
            return false;
        }
        if (txtStock.getText().toString().trim().isEmpty()) {
            txtStock.setError("El stock inicial es obligatorio");
            return false;
        }
        return true;
    }

    // Método para limpiar las cajas de texto tras un guardado exitoso
    private void limpiarFormulario() {
        txtBarcode.setText("");
        txtNombre.setText("");
        txtPrecio.setText("");
        txtStock.setText("");
        txtStockMinimo.setText("5"); // Reseteamos al valor por defecto
    }
}