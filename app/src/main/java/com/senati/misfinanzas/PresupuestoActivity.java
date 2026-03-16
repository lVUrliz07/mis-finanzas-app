package com.senati.misfinanzas;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.HashMap;
import java.util.Map;

public class PresupuestoActivity extends AppCompatActivity {

    FirebaseFirestore db;
    TextView infoSaldo, infoGastado, infoBase;
    EditText inputMonto;
    double presupuestoActual = 0;
    double totalGastado = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_presupuesto);

        db = FirebaseFirestore.getInstance();
        infoSaldo = findViewById(R.id.infoSaldo);
        infoGastado = findViewById(R.id.infoGastado);
        infoBase = findViewById(R.id.infoBase);
        inputMonto = findViewById(R.id.inputMonto);

        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());
        findViewById(R.id.btnSumar).setOnClickListener(v -> guardar("sumar"));
        findViewById(R.id.btnReemplazar).setOnClickListener(v -> guardar("reemplazar"));

        cargarDatos();
    }

    void cargarDatos() {
        db.collection("usuarios").document("usuario_principal").get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists() && doc.contains("presupuesto")) {
                        Object val = doc.get("presupuesto");
                        if (val instanceof Number) presupuestoActual = ((Number) val).doubleValue();
                    }
                    db.collection("categorias").get()
                            .addOnSuccessListener(query -> {
                                totalGastado = 0;
                                for (var d : query.getDocuments()) {
                                    Object g = d.get("gastado");
                                    if (g instanceof Number) totalGastado += ((Number) g).doubleValue();
                                }
                                actualizarInfo();
                            });
                });
    }

    void actualizarInfo() {
        double saldo = presupuestoActual - totalGastado;
        infoSaldo.setText(String.format("S/ %.2f", saldo));
        infoGastado.setText(String.format("S/ %.2f", totalGastado));
        infoBase.setText(String.format("S/ %.2f", presupuestoActual));
    }

    void guardar(String modo) {
        String texto = inputMonto.getText().toString().trim();
        if (texto.isEmpty()) {
            Toast.makeText(this, "Ingresa un monto", Toast.LENGTH_SHORT).show();
            return;
        }
        double monto = Double.parseDouble(texto);
        if (monto <= 0) {
            Toast.makeText(this, "El monto debe ser mayor a 0", Toast.LENGTH_SHORT).show();
            return;
        }

        if (modo.equals("sumar")) {
            presupuestoActual += monto;
            guardarPresupuesto();
        } else {
            // Reemplazar: el nuevo presupuesto es el monto que el usuario quiere tener disponible
            // Pero primero reseteamos el gastado de todas las categorías a 0
            // porque el usuario está empezando de nuevo con un monto fresco
            resetearGastadoCategorias(monto);
        }
    }

    void resetearGastadoCategorias(double nuevoMonto) {
        db.collection("categorias").get()
                .addOnSuccessListener(query -> {
                    // Si no hay categorías simplemente guardamos el monto directo
                    if (query.isEmpty()) {
                        presupuestoActual = nuevoMonto;
                        guardarPresupuesto();
                        return;
                    }

                    // Reseteamos el gastado de cada categoría a 0
                    for (QueryDocumentSnapshot doc : query) {
                        Map<String, Object> actualizar = new HashMap<>();
                        actualizar.put("gastado", 0);
                        db.collection("categorias").document(doc.getId()).update(actualizar);
                    }

                    // El nuevo presupuesto es exactamente lo que el usuario escribió
                    presupuestoActual = nuevoMonto;
                    totalGastado = 0;
                    guardarPresupuesto();
                });
    }

    void guardarPresupuesto() {
        db.collection("usuarios").document("usuario_principal")
                .update("presupuesto", presupuestoActual)
                .addOnSuccessListener(v -> {
                    Toast.makeText(this, "Guardado", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }
}