
package com.example.huellitasapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AgregarActivity extends AppCompatActivity {

    private EditText edtNombre, edtEspecie, edtEdad;
    private EditText edtEstado, edtDescripcion;
    private RadioGroup radioGroupVacunado;
    private Button btnGuardar;

    private FirebaseFirestore db;
    private String idMascota;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_agregar);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicializar campos del formulario
        edtNombre = findViewById(R.id.edtNombre);
        edtEspecie = findViewById(R.id.edtEspecie);
        edtEdad = findViewById(R.id.edtEdad);
        edtEstado = findViewById(R.id.edtEstado);
        edtDescripcion = findViewById(R.id.edtDescripcion);

        radioGroupVacunado = findViewById(R.id.radioGroupVacunado);
        btnGuardar = findViewById(R.id.btnGuardar);

        // Conectar con Firebase
        db = FirebaseFirestore.getInstance();

        // Comprobar si se está editando una mascota
        idMascota = getIntent().getStringExtra("id");

        if (idMascota != null) {
            cargarDatosMascota();
            btnGuardar.setText("Actualizar mascota");
        }

        // Botón para guardar o actualizar
        btnGuardar.setOnClickListener(v -> guardarMascota());
    }

    private void cargarDatosMascota() {

        edtNombre.setText(getIntent().getStringExtra("nombre"));
        edtEspecie.setText(getIntent().getStringExtra("especie"));

        int edad = getIntent().getIntExtra("edad", 0);
        edtEdad.setText(String.valueOf(edad));

        boolean vacunado = getIntent().getBooleanExtra("vacunado", false);

        if (vacunado) {
            radioGroupVacunado.check(R.id.radioSi);
        } else {
            radioGroupVacunado.check(R.id.radioNo);
        }

        edtEstado.setText(getIntent().getStringExtra("estado"));
        edtDescripcion.setText(getIntent().getStringExtra("descripcion"));
    }

    private void guardarMascota() {

        String nombre = edtNombre.getText().toString().trim();
        String especie = edtEspecie.getText().toString().trim();
        String edadTexto = edtEdad.getText().toString().trim();
        String estado = edtEstado.getText().toString().trim();
        String descripcion = edtDescripcion.getText().toString().trim();

        // Validar campos
        if (nombre.isEmpty() || especie.isEmpty()
                || edadTexto.isEmpty() || estado.isEmpty()
                || descripcion.isEmpty()) {

            Toast.makeText(this,
                    "Completa todos los campos",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Validar selección de vacunación
        if (radioGroupVacunado.getCheckedRadioButtonId() == -1) {

            Toast.makeText(this,
                    "Selecciona si la mascota está vacunada",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        boolean vacunado = radioGroupVacunado.getCheckedRadioButtonId() == R.id.radioSi;

        int edad;

        try {
            edad = Integer.parseInt(edadTexto);

            if (edad < 0) {
                Toast.makeText(this,
                        "La edad no puede ser negativa",
                        Toast.LENGTH_SHORT).show();
                return;
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this,
                    "Ingresa una edad válida",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Crear los datos de la mascota
        Map<String, Object> mascota = new HashMap<>();

        mascota.put("nombre", nombre);
        mascota.put("especie", especie);
        mascota.put("edad", edad);
        mascota.put("vacunado", vacunado);
        mascota.put("estado", estado);
        mascota.put("descripcion", descripcion);

        // Comprobar si se debe registrar o actualizar
        if (idMascota == null) {

            // Registrar mascota nueva
            db.collection("mascotas")
                    .add(mascota)
                    .addOnSuccessListener(documentReference -> {

                        Toast.makeText(this,
                                "Mascota registrada correctamente",
                                Toast.LENGTH_SHORT).show();

                        finish();
                    })
                    .addOnFailureListener(e -> {

                        Toast.makeText(this,
                                "Error al guardar: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });

        } else {

            // Actualizar mascota existente
            db.collection("mascotas")
                    .document(idMascota)
                    .update(mascota)
                    .addOnSuccessListener(unused -> {

                        Toast.makeText(this,
                                "Mascota actualizada correctamente",
                                Toast.LENGTH_SHORT).show();

                        finish();
                    })
                    .addOnFailureListener(e -> {

                        Toast.makeText(this,
                                "Error al actualizar: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });
        }
    }
}
