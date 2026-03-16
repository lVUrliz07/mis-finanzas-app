package com.senati.misfinanzas;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class HistorialGastosActivity extends AppCompatActivity {

    FirebaseFirestore db;
    RecyclerView recyclerGastos;
    GastoAdapter adapter;
    List<Gasto> listaGastos;
    TextView txtSinGastos;
    TextView txtNombreCategoria;
    String docId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial_gastos);

        db = FirebaseFirestore.getInstance();

        docId = getIntent().getStringExtra("docId");
        String nombre = getIntent().getStringExtra("nombre");

        txtNombreCategoria = findViewById(R.id.txtNombreCategoria);
        txtSinGastos = findViewById(R.id.txtSinGastos);
        recyclerGastos = findViewById(R.id.recyclerGastos);

        txtNombreCategoria.setText("Historial — " + nombre);

        listaGastos = new ArrayList<>();
        adapter = new GastoAdapter(listaGastos);

        recyclerGastos.setLayoutManager(new LinearLayoutManager(this));
        recyclerGastos.setAdapter(adapter);

        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());

        cargarHistorial();
    }

    void cargarHistorial() {
        db.collection("gastos")
                .whereEqualTo("categoriaId", docId)
                .get()
                .addOnSuccessListener(resultado -> {

                    listaGastos.clear();

                    for (QueryDocumentSnapshot doc : resultado) {
                        Gasto gasto = new Gasto(
                                doc.getId(),
                                doc.getString("categoriaId"),
                                doc.getDouble("monto") != null ? doc.getDouble("monto") : 0,
                                doc.getString("descripcion"),
                                doc.getString("fecha")
                        );
                        listaGastos.add(gasto);
                    }

                    adapter.notifyDataSetChanged();

                    if (listaGastos.isEmpty()) {
                        txtSinGastos.setVisibility(View.VISIBLE);
                        recyclerGastos.setVisibility(View.GONE);
                    } else {
                        txtSinGastos.setVisibility(View.GONE);
                        recyclerGastos.setVisibility(View.VISIBLE);
                    }
                });
    }
}