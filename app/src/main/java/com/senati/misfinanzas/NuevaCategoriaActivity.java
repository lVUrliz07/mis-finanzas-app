package com.senati.misfinanzas;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class NuevaCategoriaActivity extends AppCompatActivity {

    FirebaseFirestore db;
    EditText inputNombre;
    GridLayout gridIconos;
    String iconoSeleccionado = "comida";

    String[] iconos = {
            "comida","transporte","hogar","salud","deporte",
            "ropa","estudio","ocio","viaje","regalos",
            "tecnologia","subcrip","mascotas","trabajo","arrow"
    };
    String[] etiquetas = {
            "Comida","Transporte","Hogar","Salud","Deporte",
            "Ropa","Estudio","Ocio","Viaje","Regalos",
            "Tecnología","Suscripc.","Mascotas","Trabajo","Otro"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nueva_categoria);

        db = FirebaseFirestore.getInstance();
        inputNombre = findViewById(R.id.inputNombre);
        gridIconos = findViewById(R.id.gridIconos);

        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());
        findViewById(R.id.btnCrear).setOnClickListener(v -> crearCategoria());

        gridIconos.post(() -> construirGrid());
    }

    void construirGrid() {
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int paddingLateral = (int)(getResources().getDisplayMetrics().density * 44);
        int margen = (int)(getResources().getDisplayMetrics().density * 4);
        int tamano = (screenWidth - paddingLateral - (margen * 2 * 5)) / 5;

        for (int i = 0; i < iconos.length; i++) {
            String icono = iconos[i];
            String etiqueta = etiquetas[i];
            boolean esSeleccionado = icono.equals(iconoSeleccionado);

            LinearLayout celda = new LinearLayout(this);
            celda.setOrientation(LinearLayout.VERTICAL);
            celda.setGravity(android.view.Gravity.CENTER);
            celda.setPadding(4, 8, 4, 8);
            celda.setTag(icono);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = tamano;
            params.height = tamano + (int)(getResources().getDisplayMetrics().density * 18);
            params.setMargins(margen, margen, margen, margen);
            celda.setLayoutParams(params);
            celda.setBackgroundResource(esSeleccionado ?
                    R.drawable.fondo_arena : R.drawable.tarjeta_blanca);

            ImageView img = new ImageView(this);
            int res = getResources().getIdentifier(icono, "drawable", getPackageName());
            if (res != 0) img.setImageResource(res);
            int iconSize = (int)(getResources().getDisplayMetrics().density * 28);
            LinearLayout.LayoutParams imgP = new LinearLayout.LayoutParams(iconSize, iconSize);
            img.setLayoutParams(imgP);
            img.setScaleType(ImageView.ScaleType.FIT_CENTER);
            celda.addView(img);

            TextView txt = new TextView(this);
            txt.setText(etiqueta);
            txt.setTextSize(7.5f);
            txt.setTextColor(0xFF718096);
            txt.setGravity(android.view.Gravity.CENTER);
            txt.setSingleLine(true);
            LinearLayout.LayoutParams txtP = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            txt.setLayoutParams(txtP);
            celda.addView(txt);

            celda.setOnClickListener(v -> {
                iconoSeleccionado = icono;
                for (int j = 0; j < gridIconos.getChildCount(); j++) {
                    View hijo = gridIconos.getChildAt(j);
                    if (icono.equals(hijo.getTag())) {
                        hijo.setBackgroundResource(R.drawable.fondo_arena);
                    } else {
                        hijo.setBackgroundResource(R.drawable.tarjeta_blanca);
                    }
                }
            });

            gridIconos.addView(celda);
        }
    }

    void crearCategoria() {
        String nombre = inputNombre.getText().toString().trim();
        if (nombre.isEmpty()) {
            Toast.makeText(this, "Escribe un nombre", Toast.LENGTH_SHORT).show();
            return;
        }
        Map<String, Object> datos = new HashMap<>();
        datos.put("nombre", nombre);
        datos.put("icono", iconoSeleccionado);
        datos.put("gastado", 0);

        db.collection("categorias").add(datos)
                .addOnSuccessListener(ref -> {
                    Toast.makeText(this, "Categoría creada", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }
}