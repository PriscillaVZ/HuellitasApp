
package com.example.huellitasapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ListarActivity extends AppCompatActivity {

    private RecyclerView recyclerViewMascotas;
    private Button btnAgregar;

    private MascotaAdapter adapter;
    private List<Mascota> listaMascotas;

    private FirebaseFirestore db;
    private ListenerRegistration listenerFirestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_listar);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top,
                    systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicializar elementos
        recyclerViewMascotas = findViewById(R.id.recyclerViewMascotas);
        btnAgregar = findViewById(R.id.btnAgregar);

        // Abrir formulario para agregar mascota
        btnAgregar.setOnClickListener(v -> {
            Intent intent = new Intent(ListarActivity.this, AgregarActivity.class);
            startActivity(intent);
        });

        // Conectar con Firebase
        db = FirebaseFirestore.getInstance();

        // Crear lista de mascotas
        listaMascotas = new ArrayList<>();

        // Configurar RecyclerView
        recyclerViewMascotas.setLayoutManager(
                new LinearLayoutManager(this));

        // Abrir detalles al seleccionar una mascota
        adapter = new MascotaAdapter(listaMascotas, mascota -> {

            Intent intent = new Intent(ListarActivity.this, VerActivity.class);

            // Enviar ID de Firestore
            intent.putExtra("id", mascota.getId());

            // Enviar datos de la mascota
            intent.putExtra("nombre", mascota.getNombre());
            intent.putExtra("especie", mascota.getEspecie());
            intent.putExtra("edad", mascota.getEdad());
            intent.putExtra("vacunado", mascota.isVacunado());
            intent.putExtra("estado", mascota.getEstado());
            intent.putExtra("descripcion", mascota.getDescripcion());

            startActivity(intent);
        });

        recyclerViewMascotas.setAdapter(adapter);

        // Cargar mascotas desde Firestore
        cargarMascotas();
    }

    private void cargarMascotas() {

        listenerFirestore = db.collection("mascotas")
                .addSnapshotListener((value, error) -> {

                    if (error != null) {
                        Toast.makeText(this,
                                "Error al cargar mascotas",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) {

                        listaMascotas.clear();

                        for (QueryDocumentSnapshot documento : value) {

                            Mascota mascota =
                                    documento.toObject(Mascota.class);

                            mascota.setId(documento.getId());

                            listaMascotas.add(mascota);
                        }

                        adapter.notifyDataSetChanged();
                    }
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (listenerFirestore != null) {
            listenerFirestore.remove();
        }
    }
}
