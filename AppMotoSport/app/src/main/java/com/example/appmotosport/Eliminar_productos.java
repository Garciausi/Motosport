package com.example.appmotosport;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class Eliminar_productos extends AppCompatActivity {

    Button btnEliminar;
    int idMoto;
    String categoriaOrigen;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_eliminar_productos);

        btnEliminar = findViewById(R.id.btnEliminar);
        idMoto = getIntent().getIntExtra("id_moto", -1);
        categoriaOrigen = getIntent().getStringExtra("categoria_origen");

        if (idMoto == -1) {
            Toast.makeText(this, "Error: ID de moto no válido", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        btnEliminar.setOnClickListener(v -> {
            new AlertDialog.Builder(Eliminar_productos.this)
                    .setTitle("Confirmar eliminación")
                    .setMessage("¿Estás seguro que deseas eliminar esta moto?")
                    .setPositiveButton("Sí", (dialog, which) -> eliminarMoto(idMoto))
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
    }

    private void eliminarMoto(int id) {
        new EliminarMotoTask().execute(id);
    }

    class EliminarMotoTask extends AsyncTask<Integer, Void, Boolean> {
        private String message = "Error desconocido";

        @Override
        protected Boolean doInBackground(Integer... params) {
            int motoId = params[0];
            HttpURLConnection conn = null;
            try {
                URL url = new URL(Constante.URL_ELIMINAR_MOTO);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                String data = "id_moto=" + URLEncoder.encode(String.valueOf(motoId), "UTF-8");

                OutputStream os = conn.getOutputStream();
                os.write(data.getBytes("UTF-8"));
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    // Leer respuesta
                    java.util.Scanner s = new java.util.Scanner(conn.getInputStream()).useDelimiter("\\A");
                    String response = s.hasNext() ? s.next() : "";
                    s.close();
                    try {
                        org.json.JSONObject json = new org.json.JSONObject(response);
                        message = json.optString("message", "Moto eliminada correctamente");
                        return json.getBoolean("success");
                    } catch (Exception e) {
                        e.printStackTrace();
                        return false;
                    }
                } else {
                    message = "Error HTTP: " + responseCode;
                    return false;
                }

            } catch (Exception e) {
                e.printStackTrace();
                message = e.getMessage();
                return false;
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            if (success) {
                Toast.makeText(Eliminar_productos.this, "Moto eliminada correctamente", Toast.LENGTH_SHORT).show();
                navegarSegunCategoria();
            } else {
                Toast.makeText(Eliminar_productos.this, "Error al eliminar: " + message, Toast.LENGTH_LONG).show();
            }
        }

        private void navegarSegunCategoria() {
            Intent intent;
            if (categoriaOrigen != null) {
                switch (categoriaOrigen.toLowerCase()) {
                    case "urbana":
                        intent = new Intent(Eliminar_productos.this, UrbanaActivity.class);
                        break;
                    case "deportiva":
                        intent = new Intent(Eliminar_productos.this, DeportivaActivity.class);
                        break;
                    case "chopper":
                        intent = new Intent(Eliminar_productos.this, ChopperActivity.class);
                        break;
                    case "doble proposito":
                    case "doblepropósito":
                        intent = new Intent(Eliminar_productos.this, DoblepropositoActivity.class);
                        break;
                    default:
                        intent = new Intent(Eliminar_productos.this, Empleados_Gerente.class);
                        break;
                }
            } else {
                intent = new Intent(Eliminar_productos.this, Empleados_Gerente.class);
            }
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        }
    }
}