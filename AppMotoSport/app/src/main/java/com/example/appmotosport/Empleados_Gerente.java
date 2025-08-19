package com.example.appmotosport;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import androidx.appcompat.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

public class Empleados_Gerente extends AppCompatActivity {

    ImageButton btnEmpleado;
    ImageView imgDeportiva, imgUrbana, imgDoble, imgChopper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_empleados_gerente);

        btnEmpleado = findViewById(R.id.btnEmpleado);
        imgDeportiva = findViewById(R.id.imgDeportiva);
        imgUrbana = findViewById(R.id.imgUrbana);
        imgDoble = findViewById(R.id.imgDoble);
        imgChopper = findViewById(R.id.imgChopper);

        // Leer el id_cargo de SharedPreferences
        SharedPreferences prefs = getSharedPreferences("user_data", MODE_PRIVATE);
        String idCargo = prefs.getString("id_cargo", "");

        // Si es empleado (id_cargo == 2), ocultar el botón o deshabilitarlo
        if ("2".equals(idCargo)) {
            btnEmpleado.setVisibility(View.GONE);
        }
        ImageButton btnCerrar = findViewById(R.id.btnCerrar);
        btnCerrar.setOnClickListener(v -> {
            new AlertDialog.Builder(Empleados_Gerente.this)
                    .setTitle("Cerrar sesión")
                    .setMessage("¿Estás seguro de cerrar sesión?")
                    .setPositiveButton("Sí", (dialog, which) -> {
                        Intent intent = new Intent(Empleados_Gerente.this, login.class);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Cancelar", (dialog, which) -> {
                        dialog.dismiss(); // Cierra el cuadro de diálogo sin hacer nada
                    })
                    .show();
        });

        btnEmpleado.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Empleados_Gerente.this, Inventario_empleados.class);
                startActivity(intent);
            }
        });

        // Listener para imagen Deportiva
        imgDeportiva.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Empleados_Gerente.this, DeportivaActivity.class);
                startActivity(intent);
            }
        });

        // Listener para imagen Urbana
        imgUrbana.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Empleados_Gerente.this, UrbanaActivity.class);
                startActivity(intent);
            }
        });

        // Listener para imagen Doble Propósito
        imgDoble.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Empleados_Gerente.this, DoblepropositoActivity.class);
                startActivity(intent);
            }
        });

        // Listener para imagen Chopper
        imgChopper.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Empleados_Gerente.this, ChopperActivity.class);
                startActivity(intent);
            }
        });
    }
}
