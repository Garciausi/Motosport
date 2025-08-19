package com.example.appmotosport;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;
import com.skydoves.colorpickerview.ColorEnvelope;
import com.skydoves.colorpickerview.listeners.ColorEnvelopeListener;
import com.skydoves.colorpickerview.ColorPickerDialog;

import org.json.JSONArray;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Insertar_producto extends AppCompatActivity {

    // Campos existentes
    TextInputEditText etMarca, etModelo, etAnio, etPrecio, etStok;

    // 👇 Nuevos campos técnicos
    TextInputEditText etCilindrada, etPotencia, etMotor, etTransmision, etPeso, etVelocidadMaxima, etCombustible;

    Spinner spCategoria;
    Button btnInsertarMoto, btnAgregarImagen, btnAgregarColor;
    ProgressBar progressBar;
    LinearLayout layoutImagenes, layoutColores;

    ArrayList<String> imagenesBase64 = new ArrayList<>();
    ArrayList<String> coloresNombres = new ArrayList<>();

    ActivityResultLauncher<String> pickImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_insertar_producto);

        // Inicializar campos existentes
        etMarca = findViewById(R.id.etMarca);
        etModelo = findViewById(R.id.etModelo);
        etAnio = findViewById(R.id.etAnio);
        etPrecio = findViewById(R.id.etPrecio);
        etStok = findViewById(R.id.etStok);

        // Inicializar nuevos campos técnicos
        etCilindrada = findViewById(R.id.etCilindrada);
        etPotencia = findViewById(R.id.etPotencia);
        etMotor = findViewById(R.id.etMotor);
        etTransmision = findViewById(R.id.etTransmision);
        etPeso = findViewById(R.id.etPeso);
        etVelocidadMaxima = findViewById(R.id.etVelocidadMaxima);
        etCombustible = findViewById(R.id.etCombustible);

        // Otros componentes
        spCategoria = findViewById(R.id.spCategoria);
        btnInsertarMoto = findViewById(R.id.btnInsertarMoto);
        btnAgregarImagen = findViewById(R.id.btnAgregarImagen);
        btnAgregarColor = findViewById(R.id.btnAgregarColor);
        progressBar = findViewById(R.id.progressBar);
        layoutImagenes = findViewById(R.id.layoutImagenes);
        layoutColores = findViewById(R.id.layoutColores);

        // Configurar Spinner
        String[] categorias = {"Deportiva", "Urbana", "Doble Proposito", "Chopper"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categorias
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategoria.setAdapter(adapter);

        // Preseleccionar categoría si viene de otra actividad
        String categoriaOrigen = getIntent().getStringExtra("categoria_origen");
        if (categoriaOrigen != null) {
            int spinnerPosition = adapter.getPosition(categoriaOrigen);
            if (spinnerPosition >= 0) {
                spCategoria.setSelection(spinnerPosition);
                spCategoria.setEnabled(false);
            }
        }

        // Configurar selector de imágenes
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        if (imagenesBase64.size() < 3) {
                            String base64 = uriToBase64(uri);
                            if (base64 != null) {
                                imagenesBase64.add(base64);
                                mostrarImagen(uri);
                                if (imagenesBase64.size() == 3) {
                                    btnAgregarImagen.setEnabled(false);
                                }
                            } else {
                                Toast.makeText(this, "No se pudo procesar la imagen", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(this, "Ya has agregado 3 imágenes", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        btnAgregarImagen.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        // Configurar selector de colores
        btnAgregarColor.setOnClickListener(v -> {
            new ColorPickerDialog.Builder(this)
                    .setTitle("Selecciona un color")
                    .setPositiveButton("Seleccionar", (ColorEnvelopeListener) (envelope, fromUser) -> {
                        String hexColor = "#" + envelope.getHexCode();
                        coloresNombres.add(hexColor);
                        mostrarColor(hexColor);
                    })
                    .setNegativeButton("Cancelar", (dialogInterface, i) -> dialogInterface.dismiss())
                    .attachAlphaSlideBar(false)
                    .attachBrightnessSlideBar(true)
                    .show();
        });

        // Botón para insertar moto
        btnInsertarMoto.setOnClickListener(v -> {
            if (validarCampos()) {
                if (imagenesBase64.size() != 3) {
                    Toast.makeText(this, "Debes subir exactamente 3 imágenes", Toast.LENGTH_SHORT).show();
                } else {
                    insertarMoto();
                }
            } else {
                Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Validación básica (puedes mejorarla si necesitas validar números, etc.)
    private boolean validarCampos() {
        boolean isValid = true;

        if (etMarca.getText().toString().trim().isEmpty()) { etMarca.setError("Obligatorio"); isValid = false; }
        if (etModelo.getText().toString().trim().isEmpty()) { etModelo.setError("Obligatorio"); isValid = false; }
        if (etAnio.getText().toString().trim().isEmpty()) { etAnio.setError("Obligatorio"); isValid = false; }
        if (etPrecio.getText().toString().trim().isEmpty()) { etPrecio.setError("Obligatorio"); isValid = false; }
        if (etStok.getText().toString().trim().isEmpty()) { etStok.setError("Obligatorio"); isValid = false; }

        return isValid;
    }

    private void mostrarImagen(Uri uri) {
        ImageView imageView = new ImageView(this);
        imageView.setImageURI(uri);
        int size = (int) getResources().getDimension(R.dimen.miniatura_size);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
        params.setMargins(8, 8, 8, 8);
        imageView.setLayoutParams(params);
        layoutImagenes.addView(imageView);
    }

    private void mostrarColor(String colorString) {
        View colorView = new View(this);
        try {
            colorView.setBackgroundColor(android.graphics.Color.parseColor(colorString));
        } catch (IllegalArgumentException e) {
            colorView.setBackgroundColor(android.graphics.Color.GRAY);
        }
        int size = (int) getResources().getDimension(R.dimen.miniatura_size);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
        params.setMargins(8, 8, 8, 8);
        colorView.setLayoutParams(params);
        layoutColores.addView(colorView);
    }

    private String uriToBase64(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            byte[] bytes = new byte[inputStream.available()];
            inputStream.read(bytes);
            inputStream.close();
            return Base64.encodeToString(bytes, Base64.NO_WRAP);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void insertarMoto() {
        final String marca = etMarca.getText().toString().trim();
        final String modelo = etModelo.getText().toString().trim();
        final String anio = etAnio.getText().toString().trim();
        final String precio = etPrecio.getText().toString().trim();
        final String stok = etStok.getText().toString().trim();
        final String categoria = spCategoria.getSelectedItem().toString();

        // Obtener valores técnicos
        final String cilindradaStr = etCilindrada.getText().toString().trim();
        final String potenciaStr = etPotencia.getText().toString().trim();
        final String motor = etMotor.getText().toString().trim();
        final String transmision = etTransmision.getText().toString().trim();
        final String pesoStr = etPeso.getText().toString().trim();
        final String velocidadMaximaStr = etVelocidadMaxima.getText().toString().trim();
        final String combustible = etCombustible.getText().toString().trim();

        JSONArray imagenes = new JSONArray(imagenesBase64);
        JSONArray colores = new JSONArray(coloresNombres);

        progressBar.setVisibility(View.VISIBLE);

        StringRequest request = new StringRequest(Request.Method.POST, Constante.URL_INSERTAR_MOTO,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    Log.d("Servidor", "Respuesta: " + response);
                    if (response.contains("\"success\":true")) {
                        Toast.makeText(this, "Moto insertada correctamente", Toast.LENGTH_SHORT).show();
                        Intent intent;
                        switch (categoria) {
                            case "Urbana":
                                intent = new Intent(this, UrbanaActivity.class);
                                break;
                            case "Doble Proposito":
                                intent = new Intent(this, DoblepropositoActivity.class);
                                break;
                            case "Chopper":
                                intent = new Intent(this, ChopperActivity.class);
                                break;
                            case "Deportiva":
                            default:
                                intent = new Intent(this, DeportivaActivity.class);
                                break;
                        }
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(this, "Error del servidor: " + response, Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Error de conexión: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> parametros = new HashMap<>();
                parametros.put("marca", marca);
                parametros.put("modelo", modelo);
                parametros.put("anio", anio);
                parametros.put("precio", precio);
                parametros.put("stok", stok);
                parametros.put("categoria", categoria);
                parametros.put("imagenes", imagenes.toString());
                parametros.put("colores", colores.toString());

                // 👉 Enviar campos técnicos
                parametros.put("cilindrada", cilindradaStr.isEmpty() ? "" : cilindradaStr);
                parametros.put("potencia", potenciaStr.isEmpty() ? "" : potenciaStr);
                parametros.put("motor", motor);
                parametros.put("transmision", transmision);
                parametros.put("peso", pesoStr.isEmpty() ? "" : pesoStr);
                parametros.put("velocidad_maxima", velocidadMaximaStr.isEmpty() ? "" : velocidadMaximaStr);
                parametros.put("combustible", combustible);

                return parametros;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}