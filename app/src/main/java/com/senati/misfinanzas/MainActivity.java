package com.senati.misfinanzas;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button boton = findViewById(R.id.btnComenzar);

        boton.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, LoadingActivity.class));
            finish();
        });
    }
}