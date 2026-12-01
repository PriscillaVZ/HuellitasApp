
package com.example.huellitasapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

public class VerActivity extends AppCompatActivity {

    private TextView txtNombreDetalle;
    private TextView txtEspecieDetalle;
    private TextView txtEdadDetalle;
    private TextView txtVacunadoDetalle;
    private TextView txtEstadoDetalle;
    private TextView txtDescripcionDetalle;

    private Button btnVolver;
    private Button btnEditar;
    private Button btnEliminar;

    private String idMascota;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver);

        // Conectar con Firebase
        db = FirebaseFirestore.getInstance();

        // Inicializar elementos
        txtNombreDetalle = findViewById(R.id.txtNombreDetalle);
        txtEspecieDetalle = findViewById(R.id.txtEspecieDetalle);
        txtEdadDetalle = findViewById(R.id.txtEdadDetalle);
        txtVacunadoDetalle = findViewById(R.id.txtVacunadoDetalle);
        txtEstadoDetalle = findViewById(R.id.txtEstadoDetalle);
        txtDescripcionDetalle = findViewById(R.id.txtDescripcionDetalle);

        btnVolver = findViewById(R.id.btnVolver);
        btnEditar = findViewById(R.id.btnEditar);
        btnEliminar = findViewById(R.id.btnEliminar);

        // Recibir identificador de Firestore
        idMascota = getIntent().getStringExtra("id");

        // Recibir datos de la mascota
        String nombre = getIntent().getStringExtra("nombre");
        String especie = getIntent().getStringExtra("especie");
        int edad = getIntent().getIntExtra("edad", 0);
        boolean vacunado = getIntent().getBooleanExtra("vacunado", false);
        String estado = getIntent().getStringExtra("estado");
        String descripcion = getIntent().getStringExtra("descripcion");

        // Mostrar información
        txtNombreDetalle.setText(nombre);
        txtEspecieDetalle.setText("Especie: " + especie);
        txtEdadDetalle.setText("Edad: " + edad + " años");
        txtVacunadoDetalle.setText("Vacunado: " + (vacunado ? "Sí" : "No"));
        txtEstadoDetalle.setText("Estado: " + estado);
        txtDescripcionDetalle.setText("Descripción: " + descripcion);

        // Botón editar
        btnEditar.setOnClickListener(v -> {

            Intent intent = new Intent(VerActivity.this, AgregarActivity.class);

            intent.putExtra("id", idMascota);
            intent.putExtra("nombre", nombre);
            intent.putExtra("especie", especie);
            intent.putExtra("edad", edad);
            intent.putExtra("vacunado", vacunado);
            intent.putExtra("estado", estado);
            intent.putExtra("descripcion", descripcion);

            startActivity(intent);
            finish();
        });

        // Botón eliminar
        btnEliminar.setOnClickListener(v -> confirmarEliminacion());

        // Botón volver
        btnVolver.setOnClickListener(v -> finish());
    }

    private void confirmarEliminacion() {

        new AlertDialog.Builder(this)
                .setTitle("Eliminar mascota")
                .setMessage("¿Estás seguro de que deseas eliminar esta mascota?")
                .setPositiveButton("Eliminar", (dialog, which) -> eliminarMascota())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarMascota() {

        db.collection("mascotas")
                .document(idMascota)
                .delete()
                .addOnSuccessListener(aVoid -> {

                    Toast.makeText(this,
                            "Mascota eliminada correctamente",
                            Toast.LENGTH_SHORT).show();

                    finish();
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(this,
                            "Error al eliminar mascota",
                            Toast.LENGTH_SHORT).show();
                });
    }
}
