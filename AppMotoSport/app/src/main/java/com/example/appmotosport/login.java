package com.example.appmotosport;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class login extends AppCompatActivity {

    TextInputEditText etUsuario, etContrasena;
    String str_user, str_pass;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsuario = findViewById(R.id.etUsuario);
        etContrasena = findViewById(R.id.etContrasena);

        ImageButton btnCerrar = findViewById(R.id.btnCerrar);
        btnCerrar.setOnClickListener(v -> {
            Intent intent = new Intent(login.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.btnIniciarSesion).setOnClickListener(v -> loginApp());
    }

    public void loginApp() {
        if (etUsuario.getText().toString().isEmpty()) {
            Toast.makeText(this, "Ingrese el usuario", Toast.LENGTH_SHORT).show();
            return;
        }
        if (etContrasena.getText().toString().isEmpty()) {
            Toast.makeText(this, "Ingrese la contraseña", Toast.LENGTH_SHORT).show();
            return;
        }

        final ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Por favor espera...");
        progressDialog.show();

        str_user = etUsuario.getText().toString().trim();
        str_pass = etContrasena.getText().toString().trim();

        StringRequest request = new StringRequest(Request.Method.POST, Constante.URL_LOGIN,
                response -> {
                    progressDialog.dismiss();
                    try {
                        JSONObject obj = new JSONObject(response);
                        if (obj.getBoolean("success")) {
                            String idCargo = obj.getString("id_cargo");

                            SharedPreferences prefs = getSharedPreferences("user_data", MODE_PRIVATE);
                            prefs.edit().putString("id_cargo", idCargo).apply();

                            Toast.makeText(login.this, "Ingreso correcto", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(login.this, Empleados_Gerente.class));
                            finish();
                        } else {
                            Toast.makeText(login.this, obj.getString("error"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(login.this, "Error parseando respuesta", Toast.LENGTH_SHORT).show();
                        e.printStackTrace();
                    }
                },
                error -> {
                    progressDialog.dismiss();
                    Toast.makeText(login.this, "Error de conexión: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String,String> params = new HashMap<>();
                params.put("usuario", str_user);
                params.put("contrasena", str_pass);
                return params;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(login.this);
        requestQueue.add(request);
    }
}
