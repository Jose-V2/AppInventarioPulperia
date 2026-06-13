package com.uth.appinventariopulpera;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.uth.appinventariopulpera.DAO.MovementsDAO;
import com.uth.appinventariopulpera.DAO.ProductsDAO;
import com.uth.appinventariopulpera.Models.Movement;
import com.uth.appinventariopulpera.Models.Product;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class ActivityMovements extends AppCompatActivity {

    // 1. Elementos de la interfaz y DAOs
    private Spinner spinnerProductos;
    private RadioGroup rgTipoMovimiento;
    private RadioButton rbEntrada, rbSalida;
    private TextInputEditText txtCantidad;
    private MaterialButton btnRegistrarMovimiento;

    private ProductsDAO productsDAO;
    private MovementsDAO movementsDAO;
    private ArrayList<Product> listaProductos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_movements); // Asegúrate de que coincida con tu XML

        // 2. Inicializar componentes XML
        spinnerProductos = findViewById(R.id.spinnerProductos);
        rgTipoMovimiento = findViewById(R.id.rgTipoMovimiento);
        rbEntrada = findViewById(R.id.rbEntrada);
        rbSalida = findViewById(R.id.rbSalida);
        txtCantidad = findViewById(R.id.txtCantidad);
        btnRegistrarMovimiento = findViewById(R.id.btnRegistrarMovimiento);

        // 3. Inicializar los DAOs
        productsDAO = new ProductsDAO(this);
        movementsDAO = new MovementsDAO(this);

        // 4. Llenar el Spinner con los productos de la base de datos
        cargarSpinnerProductos();

        // 5. Evento de guardar el movimiento
        btnRegistrarMovimiento.setOnClickListener(v -> {
            if (validarCampos()) {

                // A. Obtener el producto seleccionado en el Spinner
                Product productoSeleccionado = (Product) spinnerProductos.getSelectedItem();

                // B. Obtener la cantidad ingresada
                int cantidad = Integer.parseInt(txtCantidad.getText().toString());

                // C. Determinar si es Entrada o Salida
                String tipo = rbEntrada.isChecked() ? "ENTRADA" : "SALIDA";

                // Validación extra: Si es salida, verificar que haya suficiente stock disponible
                if (tipo.equals("SALIDA") && productoSeleccionado.getStock() < cantidad) {
                    txtCantidad.setError("Stock insuficiente. Disponible: " + productoSeleccionado.getStock());
                    return;
                }

                // D. Capturar la fecha actual del sistema (Formato: Año-Mes-Día)
                String fechaActual = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

                // E. Armar el objeto de movimiento
                Movement nuevoMovimiento = new Movement();
                nuevoMovimiento.setProductId(productoSeleccionado.getId());
                nuevoMovimiento.setQty(cantidad);
                nuevoMovimiento.setType(tipo);
                nuevoMovimiento.setDate(fechaActual);

                // F. Ejecutar la transacción en la base de datos
                boolean exito = movementsDAO.registrarMovimiento(nuevoMovimiento);

                if (exito) {
                    Toast.makeText(this, "Movimiento e inventario actualizados", Toast.LENGTH_SHORT).show();
                    txtCantidad.setText(""); // Limpiar campo
                    cargarSpinnerProductos(); // Recargar spinner para ver el stock actualizado en el menú
                    finish(); // Regresa a la pantalla anterior
                } else {
                    Toast.makeText(this, "Error al procesar el movimiento", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // Método para consultar los productos y meterlos al Spinner
    private void cargarSpinnerProductos() {
        listaProductos = productsDAO.listar();

        if (listaProductos.isEmpty()) {
            Toast.makeText(this, "Primero debe registrar productos en el inventario", Toast.LENGTH_LONG).show();
            btnRegistrarMovimiento.setEnabled(false); // Desactiva el botón si no hay productos
            return;
        }

        // El adaptador usa de nuevo el toString() del modelo Product para mostrar la información en el menú
        ArrayAdapter<Product> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listaProductos);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerProductos.setAdapter(adapter);
        btnRegistrarMovimiento.setEnabled(true);
    }

    // Validar que se digite una cantidad válida
    private boolean validarCampos() {
        String cantTexto = txtCantidad.getText().toString().trim();
        if (cantTexto.isEmpty()) {
            txtCantidad.setError("Debe ingresar una cantidad");
            return false;
        }
        if (Integer.parseInt(cantTexto) <= 0) {
            txtCantidad.setError("La cantidad debe ser mayor a 0");
            return false;
        }
        return true;
    }
}