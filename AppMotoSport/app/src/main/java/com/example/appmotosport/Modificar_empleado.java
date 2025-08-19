package com.example.appmotosport;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;

import java.util.HashMap;
import java.util.Map;

public class Modificar_empleado extends AppCompatActivity {

    TextInputEditText etIdEmpleado, etIdCargo, etNombre, etCorreo, etTelefono, etUsuario, etContrasena;
    Button btnModificarEmpleado;
    ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modificar_empleado);

        etIdEmpleado = findViewById(R.id.etIdEmpleado);
        etIdCargo = findViewById(R.id.etIdCargo);
        etNombre = findViewById(R.id.etNombre);
        etCorreo = findViewById(R.id.etCorreo);
        etTelefono = findViewById(R.id.etTelefono);
        etUsuario = findViewById(R.id.etUsuario);
        etContrasena = findViewById(R.id.etContrasena);
        btnModificarEmpleado = findViewById(R.id.btnModificarEmpleado);
        progressBar = findViewById(R.id.progressBar);

        // Recibir datos
        Intent intent = getIntent();
        if (intent != null) {
            etIdEmpleado.setText(intent.getStringExtra("id_empleado"));
            etIdCargo.setText(intent.getStringExtra("id_cargo"));
            etNombre.setText(intent.getStringExtra("nombre"));
            etCorreo.setText(intent.getStringExtra("correo"));
            etTelefono.setText(intent.getStringExtra("telefono"));
            etUsuario.setText(intent.getStringExtra("usuario"));
            etContrasena.setText(intent.getStringExtra("contrasena"));
        }

        btnModificarEmpleado.setOnClickListener(v -> {
            if (validarCampos()) {
                modificarEmpleado();
            } else {
                Toast.makeText(this, "Todos los campos son obligatorios. El correo debe contener '@' y terminar con '.com'. El teléfono debe tener 10 números.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private boolean validarCampos() {
        boolean isValid = true;

        String correo = etCorreo.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();

        if (etIdCargo.getText().toString().trim().isEmpty()) {
            etIdCargo.setError("Campo obligatorio");
            isValid = false;
        }
        if (etNombre.getText().toString().trim().isEmpty()) {
            etNombre.setError("Campo obligatorio");
            isValid = false;
        }
        if (correo.isEmpty()) {
            etCorreo.setError("Campo obligatorio");
            isValid = false;
        } else if (!correo.contains("@") || !correo.endsWith(".com")) {
            etCorreo.setError("El correo debe contener '@' y terminar con '.com'");
            isValid = false;
        }
        if (telefono.isEmpty()) {
            etTelefono.setError("Campo obligatorio");
            isValid = false;
        } else if (telefono.length() != 10 || !telefono.matches("\\d+")) {
            etTelefono.setError("El teléfono debe tener exactamente 10 números");
            isValid = false;
        }
        if (etUsuario.getText().toString().trim().isEmpty()) {
            etUsuario.setError("Campo obligatorio");
            isValid = false;
        }
        if (etContrasena.getText().toString().trim().isEmpty()) {
            etContrasena.setError("Campo obligatorio");
            isValid = false;
        }

        return isValid;
    }

    private void modificarEmpleado() {
        final String idEmpleado = etIdEmpleado.getText().toString().trim();
        final String idCargo = etIdCargo.getText().toString().trim();
        final String nombre = etNombre.getText().toString().trim();
        final String correo = etCorreo.getText().toString().trim();
        final String telefono = etTelefono.getText().toString().trim();
        final String usuario = etUsuario.getText().toString().trim();
        final String contrasena = etContrasena.getText().toString().trim();

        progressBar.setVisibility(View.VISIBLE);

        StringRequest request = new StringRequest(Request.Method.POST, Constante.URL_MODIFICAR_USER,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    Log.d("Servidor", "Respuesta: " + response);

                    if (response.trim().equalsIgnoreCase("Empleado modificado correctamente")) {
                        Toast.makeText(Modificar_empleado.this, "Modificación exitosa", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(Modificar_empleado.this, Inventario_empleados.class));
                        finish();
                    } else {
                        Toast.makeText(Modificar_empleado.this, "Error: " + response, Toast.LENGTH_LONG).show();
                        Log.e("Servidor", "Error recibido: " + response);
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(Modificar_empleado.this, "Error de conexión: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e("VolleyError", error.toString());
                }
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> parametros = new HashMap<>();
                parametros.put("id_empleado", idEmpleado);
                parametros.put("id_cargo", idCargo);
                parametros.put("nombre", nombre);
                parametros.put("correo", correo);
                parametros.put("telefono", telefono);
                parametros.put("usuario", usuario);
                parametros.put("contrasena", contrasena);
                return parametros;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }
}
