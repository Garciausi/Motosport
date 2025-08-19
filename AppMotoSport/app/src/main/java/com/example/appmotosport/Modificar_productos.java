package com.example.appmotosport;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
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
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputEditText;
import com.skydoves.colorpickerview.ColorEnvelope;
import com.skydoves.colorpickerview.ColorPickerDialog;
import com.skydoves.colorpickerview.listeners.ColorEnvelopeListener;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Modificar_productos extends AppCompatActivity {
    // Vistas
    TextInputEditText etMarca, etModelo, etAnio, etPrecio, etStok,
            etCilindrada, etPotencia, etMotor, etTransmision, etPeso, etVelocidadMaxima, etCombustible;
    Spinner spCategoria;
    Button btnModificarMoto, btnAgregarColor;
    ProgressBar progressBar;
    LinearLayout layoutImagenes, layoutColores;

    // Datos
    ArrayList<String> imagenesUrlsActuales = new ArrayList<>();
    String[] imagenesBase64Modificadas = new String[3];
    ArrayList<String> coloresNombres = new ArrayList<>();

    // Otros
    ActivityResultLauncher<String> replaceImageLauncher;
    String idMoto;
    String categoriaOrigen;
    private int currentReplaceIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modificar_productos);

        // Vincular vistas
        etMarca = findViewById(R.id.editTextMarcaProd);
        etModelo = findViewById(R.id.editTextModeloProd);
        etAnio = findViewById(R.id.editTextAnioProd);
        etPrecio = findViewById(R.id.editTextPrecioProd);
        etStok = findViewById(R.id.editTextStockProd);
        etCilindrada = findViewById(R.id.editTextCilindrada);
        etPotencia = findViewById(R.id.editTextPotencia);
        etMotor = findViewById(R.id.editTextMotor);
        etTransmision = findViewById(R.id.editTextTransmision);
        etPeso = findViewById(R.id.editTextPeso);
        etVelocidadMaxima = findViewById(R.id.editTextVelocidadMaxima);
        etCombustible = findViewById(R.id.editTextCombustible);

        spCategoria = findViewById(R.id.spinnerCategoriaMod);
        btnModificarMoto = findViewById(R.id.btnActualizarMoto);
        btnAgregarColor = findViewById(R.id.btnElegirColor);
        progressBar = findViewById(R.id.progressCargaMod);
        layoutImagenes = findViewById(R.id.layoutFotosProducto);
        layoutColores = findViewById(R.id.layoutPaletaColores);

        // Cargar spinner
        String[] categorias = {"Deportiva", "Urbana", "Doble Proposito", "Chopper"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categorias);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategoria.setAdapter(adapter);

        // Recibir datos
        Intent intent = getIntent();
        if (intent != null) {
            int idMotoInt = intent.getIntExtra("id_moto", -1);
            if (idMotoInt == -1) {
                Toast.makeText(this, "Error: ID no recibido", Toast.LENGTH_LONG).show();
                finish();
                return;
            }
            idMoto = String.valueOf(idMotoInt);

            categoriaOrigen = intent.getStringExtra("categoria_origen");
            if (categoriaOrigen == null) {
                categoriaOrigen = "Deportiva";
            }

            etMarca.setText(intent.getStringExtra("marca"));
            etModelo.setText(intent.getStringExtra("modelo"));
            etAnio.setText(intent.getStringExtra("anio"));
            etPrecio.setText(intent.getStringExtra("precio"));
            etStok.setText(intent.getStringExtra("stok"));

            String categoria = intent.getStringExtra("categoria");
            if (categoria != null) {
                int pos = adapter.getPosition(categoria);
                if (pos >= 0) spCategoria.setSelection(pos);
            }
            spCategoria.setEnabled(false);

            // Cargar especificaciones
            etCilindrada.setText(intent.getStringExtra("cilindrada"));
            etPotencia.setText(intent.getStringExtra("potencia"));
            etMotor.setText(intent.getStringExtra("motor"));
            etTransmision.setText(intent.getStringExtra("transmision"));
            etPeso.setText(intent.getStringExtra("peso"));
            etVelocidadMaxima.setText(intent.getStringExtra("velocidad_maxima"));
            etCombustible.setText(intent.getStringExtra("combustible"));

            // Cargar imágenes
            String[] urls = intent.getStringArrayExtra("imagenes_urls");
            if (urls != null) {
                imagenesUrlsActuales.clear();
                for (String url : urls) {
                    if (url != null && !url.trim().isEmpty()) {
                        imagenesUrlsActuales.add(url);
                    }
                }
                while (imagenesUrlsActuales.size() < 3) {
                    imagenesUrlsActuales.add(null);
                }
                mostrarImagenesActuales();
            }

            for (int i = 0; i < 3; i++) {
                imagenesBase64Modificadas[i] = null;
            }
        }

        // Launcher para cambiar imagen
        replaceImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null && currentReplaceIndex != -1) {
                        String base64 = uriToBase64(uri);
                        if (base64 != null) {
                            LinearLayout container = (LinearLayout) layoutImagenes.getChildAt(currentReplaceIndex);
                            ImageView imageView = (ImageView) container.getChildAt(0);
                            Glide.with(this)
                                    .load(uri)
                                    .placeholder(R.drawable.moto_deportiva)
                                    .error(R.drawable.motos)
                                    .into(imageView);

                            imagenesBase64Modificadas[currentReplaceIndex] = base64;
                            Toast.makeText(this, "Imagen " + (currentReplaceIndex + 1) + " cambiada", Toast.LENGTH_SHORT).show();
                        }
                        currentReplaceIndex = -1;
                    }
                });

        // Botón Agregar Color
        btnAgregarColor.setOnClickListener(v -> {
            new ColorPickerDialog.Builder(this)
                    .setTitle("Selecciona un color")
                    .setPositiveButton("Seleccionar", new ColorEnvelopeListener() {
                        @Override
                        public void onColorSelected(ColorEnvelope envelope, boolean fromUser) {
                            String hexColor = "#" + envelope.getHexCode();
                            coloresNombres.add(hexColor);
                            mostrarColor(hexColor);
                        }
                    })
                    .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                    .attachAlphaSlideBar(false)
                    .attachBrightnessSlideBar(true)
                    .show();
        });

        // Botón Modificar
        btnModificarMoto.setOnClickListener(v -> {
            if (validarCampos()) {
                modificarMoto();
            } else {
                Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean validarCampos() {
        return !etMarca.getText().toString().trim().isEmpty()
                && !etModelo.getText().toString().trim().isEmpty()
                && !etAnio.getText().toString().trim().isEmpty()
                && !etPrecio.getText().toString().trim().isEmpty()
                && !etStok.getText().toString().trim().isEmpty();
    }

    private void mostrarImagenesActuales() {
        layoutImagenes.removeAllViews();
        for (int i = 0; i < 3; i++) {
            LinearLayout container = new LinearLayout(this);
            container.setOrientation(LinearLayout.VERTICAL);
            container.setGravity(android.view.Gravity.CENTER);

            ImageView imageView = new ImageView(this);
            if (i < imagenesUrlsActuales.size() && imagenesUrlsActuales.get(i) != null) {
                String url = imagenesUrlsActuales.get(i);
                Glide.with(this)
                        .load(url)
                        .placeholder(R.drawable.moto_deportiva)
                        .error(R.drawable.motos)
                        .into(imageView);
            } else {
                imageView.setImageResource(R.drawable.motos);
            }

            int size = (int) getResources().getDimension(R.dimen.miniatura_size);
            LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(size, size);
            imageView.setLayoutParams(imgParams);

            Button btnCambiar = new Button(this);
            btnCambiar.setText("Cambiar");
            btnCambiar.setTextSize(12);
            btnCambiar.setTextColor(getResources().getColor(android.R.color.white));
            btnCambiar.setBackgroundResource(R.drawable.btn_style);
            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            btnParams.setMargins(0, 8, 0, 0);
            btnCambiar.setLayoutParams(btnParams);

            final int index = i;
            btnCambiar.setOnClickListener(v -> {
                currentReplaceIndex = index;
                replaceImageLauncher.launch("image/*");
            });

            container.addView(imageView);
            container.addView(btnCambiar);
            layoutImagenes.addView(container);
        }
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
        try (InputStream inputStream = getContentResolver().openInputStream(uri)) {
            byte[] bytes = new byte[inputStream.available()];
            inputStream.read(bytes);
            return Base64.encodeToString(bytes, Base64.NO_WRAP);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void modificarMoto() {
        final String marca = etMarca.getText().toString().trim();
        final String modelo = etModelo.getText().toString().trim();
        final String anio = etAnio.getText().toString().trim();
        final String precio = etPrecio.getText().toString().trim();
        final String stok = etStok.getText().toString().trim();
        final String categoria = spCategoria.getSelectedItem().toString();

        // Especificaciones
        final String cilindrada = etCilindrada.getText().toString().trim();
        final String potencia = etPotencia.getText().toString().trim();
        final String motor = etMotor.getText().toString().trim();
        final String transmision = etTransmision.getText().toString().trim();
        final String peso = etPeso.getText().toString().trim();
        final String velocidadMaxima = etVelocidadMaxima.getText().toString().trim();
        final String combustible = etCombustible.getText().toString().trim();

        // Enviar imágenes
        JSONArray imagenes = new JSONArray();
        for (int i = 0; i < 3; i++) {
            if (imagenesBase64Modificadas[i] != null) {
                imagenes.put(imagenesBase64Modificadas[i]);
            } else {
                imagenes.put(org.json.JSONObject.NULL);
            }
        }

        JSONArray colores = new JSONArray();
        for (String color : coloresNombres) {
            if (color != null && !color.isEmpty()) {
                colores.put(color);
            }
        }

        progressBar.setVisibility(View.VISIBLE);
        StringRequest request = new StringRequest(Request.Method.POST, Constante.URL_MODIFICAR_MOTO,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    try {
                        // ✅ Depuración: muestra la respuesta completa
                        // Toast.makeText(this, "Respuesta: " + response, Toast.LENGTH_LONG).show();

                        JSONObject res = new JSONObject(response);
                        if (res.getBoolean("success")) {
                            Toast.makeText(this, "Moto modificada correctamente", Toast.LENGTH_SHORT).show();
                            Intent intent;
                            switch (categoriaOrigen) {
                                case "Urbana":
                                    intent = new Intent(Modificar_productos.this, UrbanaActivity.class);
                                    break;
                                case "Chopper":
                                    intent = new Intent(Modificar_productos.this, ChopperActivity.class);
                                    break;
                                case "Doble Proposito":
                                    intent = new Intent(Modificar_productos.this, DoblepropositoActivity.class);
                                    break;
                                case "Deportiva":
                                default:
                                    intent = new Intent(Modificar_productos.this, DeportivaActivity.class);
                                    break;
                            }
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                            startActivity(intent);
                            finish();
                        } else {
                            String message = res.getString("message");
                            Toast.makeText(this, "Error: " + message, Toast.LENGTH_LONG).show();
                        }
                    } catch (Exception e) {
                        // ✅ Mostrar la respuesta cruda si falla el JSON
                        Toast.makeText(this, "Error al procesar respuesta. Respuesta: " + response, Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        String rawResponse = new String(error.networkResponse.data);
                        Toast.makeText(this, "Error (crudo): " + rawResponse, Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "Error de red: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id_moto", idMoto);
                params.put("marca", marca);
                params.put("modelo", modelo);
                params.put("anio", anio);
                params.put("precio", precio);
                params.put("stok", stok);
                params.put("categoria", categoria);
                params.put("imagenes", imagenes.toString());
                params.put("colores", colores.toString());

                // ✅ Especificaciones técnicas - evitar null
                params.put("cilindrada", cilindrada.isEmpty() ? "" : cilindrada);
                params.put("potencia", potencia.isEmpty() ? "" : potencia);
                params.put("motor", motor.isEmpty() ? "" : motor);
                params.put("transmision", transmision.isEmpty() ? "" : transmision);
                params.put("peso", peso.isEmpty() ? "" : peso);
                params.put("velocidad_maxima", velocidadMaxima.isEmpty() ? "" : velocidadMaxima);
                params.put("combustible", combustible.isEmpty() ? "" : combustible);

                return params;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }
}