package com.senati.misfinanzas;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DashboardActivity extends AppCompatActivity {

    FirebaseFirestore db;
    WebView webViewGestion;
    LinearLayout contenedorCategorias;
    LinearLayout contenedorTareas;
    LinearLayout contenedorPaginacion;
    LinearLayout contenedorDots;
    LinearLayout contenedorPaginacionTareas;
    LinearLayout contenedorDotsTareas;
    TextView txtSaldo;
    TextView txtGastado;
    EditText inputNuevaTarea;
    Button btnAnterior;
    Button btnSiguiente;
    Button btnTareasAnterior;
    Button btnTareasSiguiente;

    List<String> tareas = new ArrayList<>();
    int paginaTareas = 0;
    int tareasPorPagina = 3;

    double presupuesto = 0;
    List<Map<String, Object>> categorias = new ArrayList<>();
    int paginaActual = 0;
    int categoriasPorPagina = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        db = FirebaseFirestore.getInstance();

        txtSaldo = findViewById(R.id.txtSaldo);
        txtGastado = findViewById(R.id.txtGastado);
        contenedorCategorias = findViewById(R.id.contenedorCategorias);
        contenedorTareas = findViewById(R.id.contenedorTareas);
        contenedorPaginacion = findViewById(R.id.contenedorPaginacion);
        contenedorDots = findViewById(R.id.contenedorDots);
        contenedorPaginacionTareas = findViewById(R.id.contenedorPaginacionTareas);
        contenedorDotsTareas = findViewById(R.id.contenedorDotsTareas);
        inputNuevaTarea = findViewById(R.id.inputNuevaTarea);
        btnAnterior = findViewById(R.id.btnAnterior);
        btnSiguiente = findViewById(R.id.btnSiguiente);
        btnTareasAnterior = findViewById(R.id.btnTareasAnterior);
        btnTareasSiguiente = findViewById(R.id.btnTareasSiguiente);

        webViewGestion = findViewById(R.id.webViewGestion);
        webViewGestion.getSettings().setJavaScriptEnabled(true);
        webViewGestion.getSettings().setDomStorageEnabled(true);
        webViewGestion.getSettings().setUseWideViewPort(true);
        webViewGestion.getSettings().setLoadWithOverviewMode(true);
        webViewGestion.setWebViewClient(new WebViewClient());
        webViewGestion.loadUrl("https://gestion.pe/");

        findViewById(R.id.btnGestion).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://gestion.pe/"));
            startActivity(intent);
        });

        findViewById(R.id.btnCalendario).setOnClickListener(v ->
                startActivity(new Intent(this, CalendarioActivity.class)));

        findViewById(R.id.btnPresupuesto).setOnClickListener(v ->
                startActivity(new Intent(this, PresupuestoActivity.class)));

        findViewById(R.id.fabNuevaCategoria).setOnClickListener(v ->
                startActivity(new Intent(this, NuevaCategoriaActivity.class)));

        findViewById(R.id.btnAgregarTarea).setOnClickListener(v -> agregarTarea());

        btnAnterior.setOnClickListener(v -> {
            if (paginaActual > 0) {
                paginaActual--;
                renderCategorias();
            }
        });

        btnSiguiente.setOnClickListener(v -> {
            int total = (int) Math.ceil((double) categorias.size() / categoriasPorPagina);
            if (paginaActual < total - 1) {
                paginaActual++;
                renderCategorias();
            }
        });

        btnTareasAnterior.setOnClickListener(v -> {
            if (paginaTareas > 0) {
                paginaTareas--;
                renderTareas();
            }
        });

        btnTareasSiguiente.setOnClickListener(v -> {
            int total = (int) Math.ceil((double) tareas.size() / tareasPorPagina);
            if (paginaTareas < total - 1) {
                paginaTareas++;
                renderTareas();
            }
        });

        renderTareas();
        cargarDesdeFirebase();
    }

    int obtenerIcono(String nombre) {
        switch (nombre) {
            case "comida":      return R.drawable.comida;
            case "transporte":  return R.drawable.transporte;
            case "salud":       return R.drawable.salud;
            case "ropa":        return R.drawable.ropa;
            case "hogar":       return R.drawable.hogar;
            case "ocio":        return R.drawable.ocio;
            case "tecnologia":  return R.drawable.tecnologia;
            case "trabajo":     return R.drawable.trabajo;
            case "viaje":       return R.drawable.viaje;
            case "mascotas":    return R.drawable.mascotas;
            case "deporte":     return R.drawable.deporte;
            case "estudio":     return R.drawable.estudio;
            case "regalos":     return R.drawable.regalos;
            case "subcrip":     return R.drawable.subcrip;
            case "banco":       return R.drawable.banco;
            case "calentar":    return R.drawable.calentar;
            default:            return R.drawable.gasto;
        }
    }

    void cargarDesdeFirebase() {
        db.collection("usuarios").document("usuario_principal").get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists() && doc.contains("presupuesto")) {
                        Object val = doc.get("presupuesto");
                        if (val instanceof Number) presupuesto = ((Number) val).doubleValue();
                    }
                    db.collection("categorias").get()
                            .addOnSuccessListener(query -> {
                                categorias.clear();
                                for (var docCat : query.getDocuments()) {
                                    Map<String, Object> cat = new HashMap<>(docCat.getData());
                                    cat.put("docId", docCat.getId());
                                    categorias.add(cat);
                                }
                                actualizarUI();
                                renderCategorias();
                            });
                });
    }

    void actualizarUI() {
        double gastado = 0;
        for (Map<String, Object> cat : categorias) {
            Object g = cat.get("gastado");
            if (g instanceof Number) gastado += ((Number) g).doubleValue();
        }
        double saldo = presupuesto - gastado;
        txtSaldo.setText(String.format("S/ %.2f", saldo));
        if (saldo < 0) {
            txtSaldo.setTextColor(0xFFFF5252);
        } else {
            txtSaldo.setTextColor(0xFFFFFFFF);
        }
        txtGastado.setText(String.format("Total gastado: S/ %.2f", gastado));
    }

    void eliminarCategoria(String docId, double gastoDeCategoria) {
        if (docId == null || docId.isEmpty()) {
            Toast.makeText(this, "Error: categoría sin ID", Toast.LENGTH_SHORT).show();
            return;
        }
        double nuevoPresupuesto = presupuesto - gastoDeCategoria;
        db.collection("usuarios").document("usuario_principal")
                .update("presupuesto", nuevoPresupuesto)
                .addOnSuccessListener(v -> {
                    db.collection("categorias").document(docId).delete()
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(this, "Categoría eliminada", Toast.LENGTH_SHORT).show();
                                cargarDesdeFirebase();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Error al eliminar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al actualizar saldo", Toast.LENGTH_SHORT).show();
                });
    }

    void renderCategorias() {
        contenedorCategorias.removeAllViews();
        contenedorDots.removeAllViews();

        if (categorias.isEmpty()) {
            TextView vacio = new TextView(this);
            vacio.setText("Toca + para añadir categorías");
            vacio.setTextColor(0xFFB0C4CE);
            vacio.setTextSize(13);
            vacio.setPadding(14, 30, 14, 30);
            vacio.setGravity(android.view.Gravity.CENTER);
            contenedorCategorias.addView(vacio);
            contenedorPaginacion.setVisibility(View.GONE);
            return;
        }

        int totalPaginas = (int) Math.ceil((double) categorias.size() / categoriasPorPagina);
        int inicio = paginaActual * categoriasPorPagina;
        int fin = Math.min(inicio + categoriasPorPagina, categorias.size());

        for (int i = inicio; i < fin; i++) {
            Map<String, Object> cat = categorias.get(i);
            String nombre = (String) cat.getOrDefault("nombre", "Categoría");
            String icono = (String) cat.getOrDefault("icono", "gasto");
            double gastado = 0;
            Object g = cat.get("gastado");
            if (g instanceof Number) gastado = ((Number) g).doubleValue();
            String docId = (String) cat.get("docId");
            double gastoFinal = gastado;

            LinearLayout tarjeta = new LinearLayout(this);
            tarjeta.setOrientation(LinearLayout.HORIZONTAL);
            tarjeta.setBackgroundResource(R.drawable.tarjeta_blanca);
            tarjeta.setPadding(30, 24, 30, 24);
            tarjeta.setGravity(android.view.Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, 0, 16);
            tarjeta.setLayoutParams(params);

            LinearLayout fondoIcono = new LinearLayout(this);
            fondoIcono.setGravity(android.view.Gravity.CENTER);
            fondoIcono.setBackgroundResource(R.drawable.fondo_paginacion);
            LinearLayout.LayoutParams fondoP = new LinearLayout.LayoutParams(90, 90);
            fondoP.setMargins(0, 0, 24, 0);
            fondoIcono.setLayoutParams(fondoP);

            android.widget.ImageView icImg = new android.widget.ImageView(this);
            icImg.setImageResource(obtenerIcono(icono));
            LinearLayout.LayoutParams icParams = new LinearLayout.LayoutParams(60, 60);
            icImg.setLayoutParams(icParams);
            fondoIcono.addView(icImg);
            tarjeta.addView(fondoIcono);

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            info.setLayoutParams(infoParams);

            TextView txtNombre = new TextView(this);
            txtNombre.setText(nombre);
            txtNombre.setTextColor(0xFF1a2a3a);
            txtNombre.setTextSize(15);
            txtNombre.setTypeface(null, android.graphics.Typeface.BOLD);
            info.addView(txtNombre);

            TextView txtGastoItem = new TextView(this);
            txtGastoItem.setText(String.format("Gastado: S/ %.2f", gastoFinal));
            txtGastoItem.setTextColor(0xFF718096);
            txtGastoItem.setTextSize(12);
            info.addView(txtGastoItem);

            tarjeta.addView(info);

            android.widget.ImageView btnEliminarCat = new android.widget.ImageView(this);
            btnEliminarCat.setImageResource(R.drawable.container);
            btnEliminarCat.setColorFilter(0xFFCBD5E0);
            LinearLayout.LayoutParams trashParams = new LinearLayout.LayoutParams(50, 50);
            trashParams.setMargins(8, 0, 0, 0);
            btnEliminarCat.setLayoutParams(trashParams);
            btnEliminarCat.setOnClickListener(v -> eliminarCategoria(docId, gastoFinal));
            tarjeta.addView(btnEliminarCat);

            tarjeta.setOnClickListener(v -> {
                Intent intent = new Intent(this, RegistrarGastoActivity.class);
                intent.putExtra("docId", docId);
                intent.putExtra("nombre", nombre);
                intent.putExtra("icono", icono);
                startActivity(intent);
            });

            contenedorCategorias.addView(tarjeta);
        }

        if (totalPaginas > 1) {
            contenedorPaginacion.setVisibility(View.VISIBLE);
            for (int i = 0; i < totalPaginas; i++) {
                View dot = new View(this);
                LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(20, 20);
                dotParams.setMargins(6, 0, 6, 0);
                dot.setLayoutParams(dotParams);
                dot.setBackgroundResource(i == paginaActual ?
                        R.drawable.circulo_verde : R.drawable.circulo_blanco);
                contenedorDots.addView(dot);
            }
            btnAnterior.setEnabled(paginaActual > 0);
            btnSiguiente.setEnabled(paginaActual < totalPaginas - 1);
        } else {
            contenedorPaginacion.setVisibility(View.GONE);
        }
    }

    void renderTareas() {
        contenedorTareas.removeAllViews();
        contenedorDotsTareas.removeAllViews();

        if (tareas.isEmpty()) {
            TextView vacio = new TextView(this);
            vacio.setText("No hay tareas aún");
            vacio.setTextColor(0xFFB0C4CE);
            vacio.setTextSize(13);
            vacio.setPadding(14, 30, 14, 30);
            vacio.setGravity(android.view.Gravity.CENTER);
            contenedorTareas.addView(vacio);
            contenedorPaginacionTareas.setVisibility(View.GONE);
            return;
        }

        int totalPaginas = (int) Math.ceil((double) tareas.size() / tareasPorPagina);
        int inicio = paginaTareas * tareasPorPagina;
        int fin = Math.min(inicio + tareasPorPagina, tareas.size());

        for (int i = inicio; i < fin; i++) {
            String texto = tareas.get(i);
            int indice = i;

            LinearLayout fila = new LinearLayout(this);
            fila.setOrientation(LinearLayout.HORIZONTAL);
            fila.setGravity(android.view.Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, 0, 2);
            fila.setLayoutParams(params);
            fila.setPadding(0, 22, 0, 22);

            View checkbox = new View(this);
            LinearLayout.LayoutParams cbParams = new LinearLayout.LayoutParams(44, 44);
            cbParams.setMargins(0, 0, 20, 0);
            checkbox.setLayoutParams(cbParams);
            checkbox.setBackgroundResource(R.drawable.fondo_paginacion);
            fila.addView(checkbox);

            TextView txtTarea = new TextView(this);
            txtTarea.setText(texto);
            txtTarea.setTextSize(14);
            txtTarea.setTextColor(0xFF1a2a3a);
            LinearLayout.LayoutParams txtParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            txtTarea.setLayoutParams(txtParams);
            fila.addView(txtTarea);

            TextView btnEliminar = new TextView(this);
            btnEliminar.setText("✕");
            btnEliminar.setTextColor(0xFFCBD5E0);
            btnEliminar.setTextSize(16);
            btnEliminar.setPadding(8, 0, 0, 0);
            fila.addView(btnEliminar);

            checkbox.setOnClickListener(v -> {
                boolean hecha = checkbox.getTag() != null && (boolean) checkbox.getTag();
                if (hecha) {
                    checkbox.setBackgroundResource(R.drawable.fondo_paginacion);
                    txtTarea.setPaintFlags(txtTarea.getPaintFlags() &
                            ~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
                    txtTarea.setTextColor(0xFF1a2a3a);
                    checkbox.setTag(false);
                } else {
                    checkbox.setBackgroundResource(R.drawable.circulo_verde);
                    txtTarea.setPaintFlags(txtTarea.getPaintFlags() |
                            android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
                    txtTarea.setTextColor(0xFF00E3F8);
                    checkbox.setTag(true);
                }
            });

            btnEliminar.setOnClickListener(v -> {
                tareas.remove(indice);
                if (paginaTareas > 0 && paginaTareas * tareasPorPagina >= tareas.size()) {
                    paginaTareas--;
                }
                renderTareas();
            });

            contenedorTareas.addView(fila);
        }

        if (totalPaginas > 1) {
            contenedorPaginacionTareas.setVisibility(View.VISIBLE);
            for (int i = 0; i < totalPaginas; i++) {
                View dot = new View(this);
                LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(20, 20);
                dotParams.setMargins(6, 0, 6, 0);
                dot.setLayoutParams(dotParams);
                dot.setBackgroundResource(i == paginaTareas ?
                        R.drawable.circulo_verde : R.drawable.circulo_blanco);
                contenedorDotsTareas.addView(dot);
            }
            btnTareasAnterior.setEnabled(paginaTareas > 0);
            btnTareasSiguiente.setEnabled(paginaTareas < totalPaginas - 1);
        } else {
            contenedorPaginacionTareas.setVisibility(View.GONE);
        }
    }

    void agregarTarea() {
        String texto = inputNuevaTarea.getText().toString().trim();
        if (texto.isEmpty()) return;
        tareas.add(texto);
        paginaTareas = (int) Math.ceil((double) tareas.size() / tareasPorPagina) - 1;
        renderTareas();
        inputNuevaTarea.setText("");
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarDesdeFirebase();
    }
}