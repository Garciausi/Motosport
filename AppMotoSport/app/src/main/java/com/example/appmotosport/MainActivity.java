package com.example.appmotosport;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Botón de administrador
        ImageButton btnAdmi = findViewById(R.id.btnAdmi);
        btnAdmi.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, login.class);
            startActivity(intent);
        });

        // Categorías de motos - Asignar clic a cada imagen
        ImageView imgDeportiva = findViewById(R.id.imgDeportiva);
        ImageView imgUrbana = findViewById(R.id.imgUrbana);
        ImageView imgDoble = findViewById(R.id.imgDoble);
        ImageView imgChopper = findViewById(R.id.imgChopper);

        // Listener para Deportiva
        // En MainActivity, en cada ImageView
        imgDeportiva.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CatalogoMotosActivity.class);
            intent.putExtra("categoria", "Deportiva");
            startActivity(intent);
        });

        imgUrbana.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CatalogoMotosActivity.class);
            intent.putExtra("categoria", "Urbana");
            startActivity(intent);
        });

        imgDoble.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CatalogoMotosActivity.class);
            intent.putExtra("categoria", "Doble Proposito"); // ← OJO: Nombre debe coincidir con DB
            startActivity(intent);
        });

        imgChopper.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CatalogoMotosActivity.class);
            intent.putExtra("categoria", "Chopper");
            startActivity(intent);
        });
    }
}