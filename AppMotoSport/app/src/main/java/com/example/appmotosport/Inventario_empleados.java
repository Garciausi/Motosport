package com.example.appmotosport;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class Inventario_empleados extends AppCompatActivity {

    LinearLayout llContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventario_empleados);

        Button btnAgregarEmpleado = findViewById(R.id.btnAgregarEmpleado);
        llContainer = findViewById(R.id.llContainer);

        btnAgregarEmpleado.setOnClickListener(v -> {
            Toast.makeText(Inventario_empleados.this, "Abriendo formulario para agregar empleado", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(Inventario_empleados.this, Agregar_Empleados.class));
        });
        ImageButton btnCerrar = findViewById(R.id.btnCerrar);
        btnCerrar.setOnClickListener(v -> {
            Intent intent = new Intent(Inventario_empleados.this, Empleados_Gerente.class);
            startActivity(intent);
            finish();
        });

        traerEmpleados();
    }

    private void traerEmpleados() {
        StringRequest stringRequest = new StringRequest(Request.Method.GET, Constante.URL_GET_EMPLEADOS,
                response -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);

                            String idEmpleado = obj.getString("id_empleado");
                            String nombre = obj.getString("nombre");
                            String correo = obj.getString("correo");
                            String telefono = obj.getString("telefono");
                            String usuario = obj.getString("usuario");
                            String contrasena = obj.getString("contrasena");

                            agregarEmpleado(idEmpleado, nombre, correo, telefono, usuario, contrasena);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(Inventario_empleados.this, "Error al procesar datos: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                },
                error -> Toast.makeText(Inventario_empleados.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show());

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(stringRequest);
    }

    private void agregarEmpleado(String idEmpleado, String nombre, String correo, String telefono, String usuario, String contrasena) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View view = inflater.inflate(R.layout.activity_item_empleado, llContainer, false);

        TextView tvNombre = view.findViewById(R.id.tvNombre);
        TextView tvCorreo = view.findViewById(R.id.tvCorreo);
        TextView tvTelefono = view.findViewById(R.id.tvTelefono);
        TextView tvUsuario = view.findViewById(R.id.tvUsuario);
        TextView tvContrasena = view.findViewById(R.id.tvContrasena);
        Button btnModificar = view.findViewById(R.id.btnModificarEmpleado);
        Button btnEliminar = view.findViewById(R.id.btnEliminarEmpleado);

        tvNombre.setText("Nombre: " + nombre);
        tvCorreo.setText("Correo: " + correo);
        tvTelefono.setText("Teléfono: " + telefono);
        tvUsuario.setText("Usuario: " + usuario);
        tvContrasena.setText("Contraseña: " + contrasena);

        // Botón Modificar
        btnModificar.setOnClickListener(v -> {
            Intent intent = new Intent(Inventario_empleados.this, Modificar_empleado.class);
            intent.putExtra("id_empleado", idEmpleado);
            intent.putExtra("nombre", nombre);
            intent.putExtra("correo", correo);
            intent.putExtra("telefono", telefono);
            intent.putExtra("usuario", usuario);
            intent.putExtra("contrasena", contrasena);
            startActivity(intent);
        });

        // Botón Eliminar
        btnEliminar.setOnClickListener(v -> eliminarEmpleado(idEmpleado));

        llContainer.addView(view);
    }

    private void eliminarEmpleado(String idEmpleado) {
        StringRequest request = new StringRequest(Request.Method.POST, Constante.URL_ELIMINAR_USER,
                response -> {
                    if (response.trim().equalsIgnoreCase("Empleado eliminado correctamente")) {
                        Toast.makeText(this, "Empleado eliminado correctamente", Toast.LENGTH_SHORT).show();
                        recreate(); // Recargar lista
                    } else {
                        Toast.makeText(this, "Error: " + response, Toast.LENGTH_LONG).show();
                    }
                },
                error -> Toast.makeText(this, "Error de conexión: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> parametros = new HashMap<>();
                parametros.put("id_empleado", idEmpleado);
                return parametros;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }
}
