package com.senati.misfinanzas;

import android.animation.ObjectAnimator;
import android.animation.AnimatorSet;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class LoadingActivity extends AppCompatActivity {

    ProgressBar barraProgreso;
    TextView textoEstado;
    View puntoVerde;
    int progreso = 0;
    Handler handler = new Handler(Looper.getMainLooper());
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loading);

        barraProgreso = findViewById(R.id.barraProgreso);
        textoEstado = findViewById(R.id.textoEstado);
        puntoVerde = findViewById(R.id.puntoVerde);
        db = FirebaseFirestore.getInstance();

        animarOlas();
        animarPunto();
        conectarFirebase();
    }

    void animarOlas() {
        ImageView ola1 = findViewById(R.id.ola1);
        ImageView ola2 = findViewById(R.id.ola2);
        ImageView ola3 = findViewById(R.id.ola3);

        TranslateAnimation mov1 = new TranslateAnimation(0, 0, 0, 35);
        mov1.setDuration(800);
        mov1.setRepeatCount(Animation.INFINITE);
        mov1.setRepeatMode(Animation.REVERSE);
        ola1.startAnimation(mov1);

        TranslateAnimation mov2 = new TranslateAnimation(0, 0, 0, 28);
        mov2.setDuration(600);
        mov2.setRepeatCount(Animation.INFINITE);
        mov2.setRepeatMode(Animation.REVERSE);
        ola2.startAnimation(mov2);

        TranslateAnimation mov3 = new TranslateAnimation(0, 0, 0, 20);
        mov3.setDuration(700);
        mov3.setRepeatCount(Animation.INFINITE);
        mov3.setRepeatMode(Animation.REVERSE);
        ola3.startAnimation(mov3);
    }

    void animarPunto() {
        ObjectAnimator escalaX = ObjectAnimator.ofFloat(puntoVerde, "scaleX", 1f, 1.8f, 1f);
        ObjectAnimator escalaY = ObjectAnimator.ofFloat(puntoVerde, "scaleY", 1f, 1.8f, 1f);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(puntoVerde, "alpha", 1f, 0.1f, 1f);

        escalaX.setDuration(700);
        escalaY.setDuration(700);
        alpha.setDuration(700);

        escalaX.setRepeatCount(ObjectAnimator.INFINITE);
        escalaY.setRepeatCount(ObjectAnimator.INFINITE);
        alpha.setRepeatCount(ObjectAnimator.INFINITE);

        AnimatorSet conjunto = new AnimatorSet();
        conjunto.playTogether(escalaX, escalaY, alpha);
        conjunto.start();
    }

    void conectarFirebase() {
        subirBarra();

        db.collection("usuarios")
                .document("usuario_principal")
                .get()
                .addOnSuccessListener(documento -> {
                    if (!documento.exists()) {
                        Map<String, Object> datos = new HashMap<>();
                        datos.put("presupuesto", 0);
                        db.collection("usuarios")
                                .document("usuario_principal")
                                .set(datos);
                    }
                    textoEstado.setText("Conectado a Firebase");
                })
                .addOnFailureListener(e -> {
                    textoEstado.setText("Sin conexion, modo local");
                });
    }

    void subirBarra() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                progreso += 2;
                barraProgreso.setProgress(progreso);

                if (progreso < 100) {
                    handler.postDelayed(this, 45);
                } else {
                    // Al llegar a 100 pasa inmediatamente sin espera
                    startActivity(new Intent(LoadingActivity.this, DashboardActivity.class));
                    finish();
                }
            }
        }, 45);
    }
}