package com.senati.misfinanzas;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CalendarioActivity extends AppCompatActivity {

    FirebaseFirestore db;
    GridLayout gridDias;
    LinearLayout listaEventos;
    LinearLayout contenedorDotsCal;
    TextView txtMes;
    TextView txtTituloEventos;
    EditText inputEvento;
    Button btnNotasAnterior;
    Button btnNotasSiguiente;

    int mesActual;
    int anio;
    int diaSeleccionado = -1;
    int paginaNotas = 0;
    int notasPorPagina = 3;

    Map<String, List<String>> eventos = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendario);

        db = FirebaseFirestore.getInstance();

        gridDias = findViewById(R.id.gridDias);
        listaEventos = findViewById(R.id.listaEventos);
        contenedorDotsCal = findViewById(R.id.contenedorDotsCal);
        txtMes = findViewById(R.id.txtMes);
        txtTituloEventos = findViewById(R.id.txtTituloEventos);
        inputEvento = findViewById(R.id.inputEvento);
        btnNotasAnterior = findViewById(R.id.btnNotasAnterior);
        btnNotasSiguiente = findViewById(R.id.btnNotasSiguiente);

        Calendar hoy = Calendar.getInstance();
        mesActual = hoy.get(Calendar.MONTH) + 1;
        anio = hoy.get(Calendar.YEAR);

        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());

        findViewById(R.id.btnMesAnterior).setOnClickListener(v -> {
            mesActual--;
            if (mesActual < 1) { mesActual = 12; anio--; }
            diaSeleccionado = -1;
            paginaNotas = 0;
            gridDias.post(() -> renderCalendario());
            renderEventos();
        });

        findViewById(R.id.btnMesSiguiente).setOnClickListener(v -> {
            mesActual++;
            if (mesActual > 12) { mesActual = 1; anio++; }
            diaSeleccionado = -1;
            paginaNotas = 0;
            gridDias.post(() -> renderCalendario());
            renderEventos();
        });

        findViewById(R.id.btnAgregarEvento).setOnClickListener(v -> agregarEvento());

        btnNotasAnterior.setOnClickListener(v -> {
            if (paginaNotas > 0) {
                paginaNotas--;
                renderEventos();
            }
        });

        btnNotasSiguiente.setOnClickListener(v -> {
            List<String> notas = obtenerNotasActuales();
            int total = (int) Math.ceil((double) notas.size() / notasPorPagina);
            if (paginaNotas < total - 1) {
                paginaNotas++;
                renderEventos();
            }
        });

        cargarEventosFirebase();
    }

    // Retorna las notas del día seleccionado, o todas las del mes si no hay día seleccionado
    List<String> obtenerNotasActuales() {
        List<String> notas = new ArrayList<>();
        if (diaSeleccionado == -1) {
            for (Map.Entry<String, List<String>> entry : eventos.entrySet()) {
                if (entry.getKey().startsWith(anio + "-" + String.format("%02d", mesActual))) {
                    String dia = entry.getKey().substring(8);
                    for (String nota : entry.getValue()) {
                        notas.add(dia + " — " + nota);
                    }
                }
            }
        } else {
            String c = clave(diaSeleccionado);
            if (eventos.containsKey(c)) {
                notas.addAll(eventos.get(c));
            }
        }
        return notas;
    }

    void cargarEventosFirebase() {
        // GET — leemos todos los eventos del calendario desde Firebase
        db.collection("eventos").get()
                .addOnSuccessListener(query -> {
                    for (var doc : query.getDocuments()) {
                        String clave = doc.getId();
                        Object val = doc.get("notas");
                        if (val instanceof List) {
                            List<String> lista = new ArrayList<>();
                            for (Object item : (List<?>) val) {
                                lista.add(item.toString());
                            }
                            eventos.put(clave, lista);
                        }
                    }
                    gridDias.post(() -> renderCalendario());
                    renderEventos();
                });
    }

    String clave(int dia) {
        return anio + "-" + String.format("%02d", mesActual) + "-" + String.format("%02d", dia);
    }

    void renderCalendario() {
        gridDias.removeAllViews();

        int screenWidth = gridDias.getWidth();
        if (screenWidth == 0) {
            screenWidth = getResources().getDisplayMetrics().widthPixels
                    - (int)(getResources().getDisplayMetrics().density * 32);
        }
        int tamano = screenWidth / 7;

        String[] cabeceras = {"Lu","Ma","Mi","Ju","Vi","Sa","Do"};
        for (String cab : cabeceras) {
            TextView t = new TextView(this);
            t.setText(cab);
            t.setTextSize(11);
            t.setTextColor(0xFF718096);
            t.setGravity(android.view.Gravity.CENTER);
            t.setTypeface(null, android.graphics.Typeface.BOLD);
            GridLayout.LayoutParams p = new GridLayout.LayoutParams();
            p.width = tamano;
            p.height = tamano;
            p.setMargins(0, 0, 0, 0);
            t.setLayoutParams(p);
            gridDias.addView(t);
        }

        Calendar cal = Calendar.getInstance();
        cal.set(anio, mesActual - 1, 1);
        int primerDia = cal.get(Calendar.DAY_OF_WEEK);
        int offset = (primerDia == Calendar.SUNDAY) ? 6 : primerDia - 2;
        int diasEnMes = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

        Calendar hoy = Calendar.getInstance();
        int diaHoy = hoy.get(Calendar.DAY_OF_MONTH);
        int mesHoy = hoy.get(Calendar.MONTH) + 1;
        int anioHoy = hoy.get(Calendar.YEAR);

        for (int i = 0; i < offset; i++) {
            TextView vacio = new TextView(this);
            GridLayout.LayoutParams p = new GridLayout.LayoutParams();
            p.width = tamano;
            p.height = tamano;
            p.setMargins(0, 0, 0, 0);
            vacio.setLayoutParams(p);
            gridDias.addView(vacio);
        }

        for (int d = 1; d <= diasEnMes; d++) {
            final int dia = d;
            boolean esHoy = (d == diaHoy && mesActual == mesHoy && anio == anioHoy);
            boolean esInstituto = (d == 5 || d == 6);
            boolean tieneNota = eventos.containsKey(clave(d));
            boolean esSeleccionado = (d == diaSeleccionado);

            TextView celda = new TextView(this);
            celda.setText(String.valueOf(d));
            celda.setGravity(android.view.Gravity.CENTER);
            celda.setTextSize(13);

            GridLayout.LayoutParams p = new GridLayout.LayoutParams();
            p.width = tamano;
            p.height = tamano;
            p.setMargins(0, 2, 0, 2);
            celda.setLayoutParams(p);

            if (esSeleccionado) {
                celda.setBackgroundResource(R.drawable.circulo_turquesa);
                celda.setTextColor(0xFFFFFFFF);
                celda.setTypeface(null, android.graphics.Typeface.BOLD);
            } else if (esHoy) {
                celda.setBackgroundResource(R.drawable.circulo_verde);
                celda.setTextColor(0xFFFFFFFF);
                celda.setTypeface(null, android.graphics.Typeface.BOLD);
            } else if (esInstituto) {
                celda.setBackgroundResource(R.drawable.celda_instituto);
                celda.setTextColor(0xFFcc6600);
            } else if (tieneNota) {
                celda.setBackgroundResource(R.drawable.fondo_paginacion);
                celda.setTextColor(0xFF0077be);
            } else {
                celda.setTextColor(0xFF1a2a3a);
            }

            celda.setOnClickListener(v -> {
                diaSeleccionado = dia;
                paginaNotas = 0;
                gridDias.post(() -> renderCalendario());
                renderEventos();
            });

            gridDias.addView(celda);
        }

        String[] meses = {"Enero","Febrero","Marzo","Abril","Mayo","Junio",
                "Julio","Agosto","Septiembre","Octubre","Noviembre","Diciembre"};
        txtMes.setText(meses[mesActual - 1] + " " + anio);
    }

    void renderEventos() {
        listaEventos.removeAllViews();
        contenedorDotsCal.removeAllViews();

        List<String> notas = obtenerNotasActuales();

        String titulo;
        if (diaSeleccionado == -1) {
            titulo = "EVENTOS DE " + nombreMes().toUpperCase();
        } else {
            titulo = diaSeleccionado + " DE " + nombreMes().toUpperCase();
        }
        txtTituloEventos.setText(titulo);

        if (notas.isEmpty()) {
            TextView sinNotas = new TextView(this);
            sinNotas.setText("Sin notas");
            sinNotas.setTextColor(0xFFB0C4CE);
            sinNotas.setTextSize(13);
            sinNotas.setPadding(0, 10, 0, 10);
            listaEventos.addView(sinNotas);
            btnNotasAnterior.setVisibility(View.GONE);
            btnNotasSiguiente.setVisibility(View.GONE);
            contenedorDotsCal.setVisibility(View.GONE);
            return;
        }

        int totalPaginas = (int) Math.ceil((double) notas.size() / notasPorPagina);
        int inicio = paginaNotas * notasPorPagina;
        int fin = Math.min(inicio + notasPorPagina, notas.size());

        for (int i = inicio; i < fin; i++) {
            String nota = notas.get(i);
            int indiceReal = i;

            LinearLayout fila = new LinearLayout(this);
            fila.setOrientation(LinearLayout.HORIZONTAL);
            fila.setGravity(android.view.Gravity.CENTER_VERTICAL);
            fila.setPadding(0, 10, 0, 10);
            LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            fila.setLayoutParams(fp);

            View punto = new View(this);
            LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(16, 16);
            pp.setMargins(0, 0, 12, 0);
            punto.setLayoutParams(pp);
            punto.setBackgroundResource(R.drawable.circulo_turquesa);
            fila.addView(punto);

            TextView txtNota = new TextView(this);
            txtNota.setText(nota);
            txtNota.setTextSize(13);
            txtNota.setTextColor(0xFF1a2a3a);
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            txtNota.setLayoutParams(tp);
            fila.addView(txtNota);

            // Solo mostramos el botón eliminar si hay un día seleccionado
            // En la vista general del mes no se puede eliminar porque el índice
            // mezclaría notas de diferentes días
            if (diaSeleccionado != -1) {
                TextView btnBorrar = new TextView(this);
                btnBorrar.setText("✕");
                btnBorrar.setTextColor(0xFFCBD5E0);
                btnBorrar.setTextSize(14);
                btnBorrar.setPadding(8, 0, 0, 0);
                btnBorrar.setOnClickListener(v -> eliminarNota(indiceReal));
                fila.addView(btnBorrar);
            }

            listaEventos.addView(fila);
        }

        if (totalPaginas > 1) {
            btnNotasAnterior.setVisibility(View.VISIBLE);
            btnNotasSiguiente.setVisibility(View.VISIBLE);
            contenedorDotsCal.setVisibility(View.VISIBLE);
            btnNotasAnterior.setEnabled(paginaNotas > 0);
            btnNotasSiguiente.setEnabled(paginaNotas < totalPaginas - 1);
            for (int i = 0; i < totalPaginas; i++) {
                View dot = new View(this);
                LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(20, 20);
                dp.setMargins(6, 0, 6, 0);
                dot.setLayoutParams(dp);
                dot.setBackgroundResource(i == paginaNotas ?
                        R.drawable.circulo_turquesa : R.drawable.circulo_blanco);
                contenedorDotsCal.addView(dot);
            }
        } else {
            btnNotasAnterior.setVisibility(View.GONE);
            btnNotasSiguiente.setVisibility(View.GONE);
            contenedorDotsCal.setVisibility(View.GONE);
        }
    }

    void eliminarNota(int indiceReal) {
        // Solo se puede eliminar cuando hay un día seleccionado
        if (diaSeleccionado == -1) return;

        String c = clave(diaSeleccionado);
        if (!eventos.containsKey(c)) return;

        List<String> lista = eventos.get(c);
        if (indiceReal >= lista.size()) return;

        lista.remove(indiceReal);

        if (lista.isEmpty()) {
            // DELETE — el día ya no tiene notas, eliminamos el documento de Firebase
            eventos.remove(c);
            db.collection("eventos").document(c).delete()
                    .addOnSuccessListener(v -> {
                        diaSeleccionado = -1;
                        paginaNotas = 0;
                        gridDias.post(() -> renderCalendario());
                        renderEventos();
                    });
        } else {
            // PUT — actualizamos el documento con la lista sin la nota eliminada
            eventos.put(c, lista);
            Map<String, Object> datos = new HashMap<>();
            datos.put("notas", lista);
            db.collection("eventos").document(c).set(datos)
                    .addOnSuccessListener(v -> {
                        if (paginaNotas > 0 && paginaNotas * notasPorPagina >= lista.size()) {
                            paginaNotas--;
                        }
                        gridDias.post(() -> renderCalendario());
                        renderEventos();
                    });
        }
    }

    void agregarEvento() {
        String texto = inputEvento.getText().toString().trim();
        if (texto.isEmpty()) return;
        if (diaSeleccionado == -1) return;

        String c = clave(diaSeleccionado);
        if (!eventos.containsKey(c)) {
            eventos.put(c, new ArrayList<>());
        }
        eventos.get(c).add(texto);

        // POST — guardamos la nota en Firebase
        Map<String, Object> datos = new HashMap<>();
        datos.put("notas", eventos.get(c));
        db.collection("eventos").document(c).set(datos)
                .addOnSuccessListener(v -> {
                    inputEvento.setText("");
                    paginaNotas = (int) Math.ceil((double) eventos.get(c).size() / notasPorPagina) - 1;
                    gridDias.post(() -> renderCalendario());
                    renderEventos();
                });
    }

    String nombreMes() {
        String[] meses = {"Enero","Febrero","Marzo","Abril","Mayo","Junio",
                "Julio","Agosto","Septiembre","Octubre","Noviembre","Diciembre"};
        return meses[mesActual - 1];
    }
}