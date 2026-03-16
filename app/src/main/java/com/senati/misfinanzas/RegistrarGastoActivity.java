package com.senati.misfinanzas;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class RegistrarGastoActivity extends AppCompatActivity {

    FirebaseFirestore db;
    String docId;
    String nombreCategoria;
    double gastoActual = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registrar_gasto);

        db = FirebaseFirestore.getInstance();

        docId = getIntent().getStringExtra("docId");
        nombreCategoria = getIntent().getStringExtra("nombre");
        String icono = getIntent().getStringExtra("icono");

        TextView txtNombre = findViewById(R.id.nombreCategoria);
        ImageView imgIcono = findViewById(R.id.iconoCategoria);
        txtNombre.setText(nombreCategoria);

        int iconoRes = getResources().getIdentifier(icono, "drawable", getPackageName());
        if (iconoRes != 0) imgIcono.setImageResource(iconoRes);

        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());

        findViewById(R.id.btnVerHistorial).setOnClickListener(v -> {
            Intent intent = new Intent(this, HistorialGastosActivity.class);
            intent.putExtra("docId", docId);
            intent.putExtra("nombre", nombreCategoria);
            startActivity(intent);
        });

        db.collection("categorias").document(docId).get()
                .addOnSuccessListener(doc -> {
                    Object g = doc.get("gastado");
                    if (g instanceof Number) gastoActual = ((Number) g).doubleValue();
                });

        findViewById(R.id.btnRestar).setOnClickListener(v -> registrarGasto());
    }

    void registrarGasto() {
        EditText inputMonto = findViewById(R.id.inputMonto);
        EditText inputDescripcion = findViewById(R.id.inputDescripcion);

        String texto = inputMonto.getText().toString().trim();
        String descripcion = inputDescripcion.getText().toString().trim();

        if (texto.isEmpty()) {
            Toast.makeText(this, "Ingresa un monto", Toast.LENGTH_SHORT).show();
            return;
        }

        double monto;
        try {
            monto = Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Monto inválido", Toast.LENGTH_SHORT).show();
            return;
        }

        if (monto <= 0) {
            Toast.makeText(this, "El monto debe ser mayor a 0", Toast.LENGTH_SHORT).show();
            return;
        }

        double nuevoGasto = gastoActual + monto;

        db.collection("categorias").document(docId)
                .update("gastado", nuevoGasto)
                .addOnSuccessListener(v -> {

                    String fechaHoy = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

                    Map<String, Object> gastoIndividual = new HashMap<>();
                    gastoIndividual.put("categoriaId", docId);
                    gastoIndividual.put("monto", monto);
                    gastoIndividual.put("descripcion", descripcion.isEmpty() ? "Sin descripción" : descripcion);
                    gastoIndividual.put("fecha", fechaHoy);

                    db.collection("gastos").add(gastoIndividual)
                            .addOnSuccessListener(ref -> {
                                Toast.makeText(this, "Gasto registrado", Toast.LENGTH_SHORT).show();
                                gastoActual = nuevoGasto;
                                inputMonto.setText("");
                                inputDescripcion.setText("");
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Error al guardar gasto", Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al actualizar categoría", Toast.LENGTH_SHORT).show();
                });
    }
}