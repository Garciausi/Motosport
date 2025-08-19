package com.example.appmotosport;

import androidx.annotation.NonNull;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import android.app.Dialog;
import android.graphics.Typeface;
import android.view.Gravity;
import androidx.core.content.ContextCompat;
import android.widget.ScrollView;
import android.content.DialogInterface;
import android.widget.Button;

public class CatalogoMotosActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MotosAdapter adapter;
    private ArrayList<Moto> listaMotos = new ArrayList<>();
    private ArrayList<Moto> listaFiltrada = new ArrayList<>();
    private String categoria;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catalogo_motos);

        // Obtener categoría
        categoria = getIntent().getStringExtra("categoria");
        if (categoria == null || categoria.isEmpty()) {
            Toast.makeText(this, "Categoría no especificada", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // ✅ Actualizar el título con la categoría
        TextView textViewCategoria = findViewById(R.id.textViewCategoria);
        textViewCategoria.setText(categoria.toUpperCase());
        textViewCategoria.setTextColor(Color.WHITE);
        textViewCategoria.setTextSize(20);
        textViewCategoria.setShadowLayer(4, 2, 2, Color.BLACK);

        // Configurar RecyclerView
        recyclerView = findViewById(R.id.recyclerViewMotos);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Usamos listaFiltrada para el adaptador
        adapter = new MotosAdapter(this, listaFiltrada);
        recyclerView.setAdapter(adapter);

        // Botón regresar
        ImageButton btnRegresar = findViewById(R.id.btnRegresar);
        btnRegresar.setOnClickListener(v -> finish());

        // Campo de búsqueda
        androidx.appcompat.widget.AppCompatEditText etBuscar = findViewById(R.id.etBuscar);
        etBuscar.setHint("  Buscar por nombre o modelo");
        etBuscar.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrar(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        // Cargar motos
        fetchAllMotos();
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchAllMotos(); // Recargar si se agregó/eliminó moto
    }

    private void fetchAllMotos() {
        String url = Constante.URL_VER_MOTO;
        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        if (jsonResponse.getBoolean("success")) {
                            JSONArray motosJson = jsonResponse.getJSONArray("motos");
                            listaMotos.clear();

                            for (int i = 0; i < motosJson.length(); i++) {
                                JSONObject motoObj = motosJson.getJSONObject(i);
                                String motoCategoria = motoObj.getString("categoria");

                                if (categoria.equalsIgnoreCase(motoCategoria)) {
                                    int id = motoObj.getInt("id_moto");
                                    String marca = motoObj.getString("marca");
                                    String modelo = motoObj.getString("modelo");
                                    int anio = motoObj.getInt("anio");
                                    double precio = motoObj.getDouble("precio");
                                    int stok = motoObj.getInt("stok");

                                    // Colores
                                    JSONArray coloresJson = motoObj.getJSONArray("colores");
                                    ArrayList<String> colores = new ArrayList<>();
                                    for (int k = 0; k < coloresJson.length(); k++) {
                                        JSONObject colorObj = coloresJson.getJSONObject(k);
                                        colores.add(colorObj.getString("color_nombre"));
                                    }

                                    // Imágenes
                                    JSONArray imagenesJson = motoObj.getJSONArray("imagenes");
                                    ArrayList<String> imagenesUrls = new ArrayList<>();
                                    for (int j = 0; j < imagenesJson.length(); j++) {
                                        JSONObject img = imagenesJson.getJSONObject(j);
                                        String nombreImagen = img.getString("nombre_imagen");
                                        if (nombreImagen.contains("?t=")) {
                                            nombreImagen = nombreImagen.split("\\?")[0];
                                        }
                                        String urlCompleta = Constante.BASE_URL_IMAGENES + nombreImagen;
                                        imagenesUrls.add(urlCompleta);
                                    }

                                    // 🔧 Especificaciones
                                    JSONObject especificaciones = motoObj.has("especificaciones") ? motoObj.getJSONObject("especificaciones") : null;
                                    Integer cilindrada = null, potencia = null, velocidadMaxima = null;
                                    String motor = null, transmision = null, combustible = null;
                                    Float peso = null;

                                    if (especificaciones != null) {
                                        if (!especificaciones.isNull("cilindrada")) cilindrada = especificaciones.getInt("cilindrada");
                                        if (!especificaciones.isNull("potencia")) potencia = especificaciones.getInt("potencia");
                                        if (!especificaciones.isNull("motor")) motor = especificaciones.getString("motor");
                                        if (!especificaciones.isNull("transmision")) transmision = especificaciones.getString("transmision");
                                        if (!especificaciones.isNull("peso")) peso = (float) especificaciones.getDouble("peso");
                                        if (!especificaciones.isNull("velocidad_maxima")) velocidadMaxima = especificaciones.getInt("velocidad_maxima");
                                        if (!especificaciones.isNull("combustible")) combustible = especificaciones.getString("combustible");
                                    }

                                    Moto moto = new Moto(
                                            id, marca, modelo, anio, precio, categoria, colores, imagenesUrls, stok,
                                            cilindrada, potencia, motor, transmision, peso, velocidadMaxima, combustible
                                    );
                                    listaMotos.add(moto);
                                }
                            }

                            // Actualizar y filtrar
                            filtrar(""); // Mostrar todas
                            if (listaMotos.isEmpty()) {
                                Toast.makeText(this, "No hay motos en esta categoría", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(this, "Error: " + jsonResponse.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error de datos: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(this, "Error de conexión: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                });

        queue.add(request);
    }

    // --- FILTRAR MOTOS POR NOMBRE O MODELO ---
    private void filtrar(String texto) {
        listaFiltrada.clear();
        String textoBusqueda = texto.toLowerCase().trim();

        for (Moto moto : listaMotos) {
            String marcaModelo = (moto.marca + " " + moto.modelo).toLowerCase();
            if (marcaModelo.contains(textoBusqueda)) {
                listaFiltrada.add(moto);
            }
        }

        adapter.notifyDataSetChanged();

        // Mensaje si no hay resultados
        if (textoBusqueda.length() > 0 && listaFiltrada.isEmpty()) {
            Toast.makeText(this, "No se encontraron motos con ese nombre", Toast.LENGTH_SHORT).show();
        }
    }

    // --- MODELO: MOTO (con especificaciones) ---
    public static class Moto {
        int id, anio, stok;
        double precio;
        String marca, modelo, categoria;
        ArrayList<String> colores;
        ArrayList<String> imagenesUrls;

        // 🔧 Especificaciones técnicas
        Integer cilindrada, potencia, velocidadMaxima;
        String motor, transmision, combustible;
        Float peso;

        public Moto(int id, String marca, String modelo, int anio, double precio,
                    String categoria, ArrayList<String> colores, ArrayList<String> imagenesUrls, int stok,
                    Integer cilindrada, Integer potencia, String motor, String transmision,
                    Float peso, Integer velocidadMaxima, String combustible) {
            this.id = id;
            this.marca = marca;
            this.modelo = modelo;
            this.anio = anio;
            this.precio = precio;
            this.categoria = categoria;
            this.colores = colores;
            this.imagenesUrls = imagenesUrls;
            this.stok = stok;
            this.cilindrada = cilindrada;
            this.potencia = potencia;
            this.motor = motor;
            this.transmision = transmision;
            this.peso = peso;
            this.velocidadMaxima = velocidadMaxima;
            this.combustible = combustible;
        }

        // Getters
        public int getId() { return id; }
        public int getStok() { return stok; }
        public Integer getCilindrada() { return cilindrada; }
        public Integer getPotencia() { return potencia; }
        public String getMotor() { return motor; }
        public String getTransmision() { return transmision; }
        public Float getPeso() { return peso; }
        public Integer getVelocidadMaxima() { return velocidadMaxima; }
        public String getCombustible() { return combustible; }
    }

    // --- ADAPTER: MOTOS (con botón WhatsApp y Ver Especificaciones) ---
    public static class MotosAdapter extends RecyclerView.Adapter<MotosAdapter.MotoViewHolder> {
        private final ArrayList<Moto> motos;
        private final Context context;

        public MotosAdapter(Context context, ArrayList<Moto> motos) {
            this.motos = motos;
            this.context = context;
        }

        @NonNull
        @Override
        public MotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_motocliente, parent, false);
            return new MotoViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull MotoViewHolder holder, int position) {
            Moto moto = motos.get(position);
            holder.tvNombreMoto.setText(moto.marca + " " + moto.modelo);
            holder.tvCategoria.setText("Categoría: " + moto.categoria);
            holder.tvAnio.setText("Año: " + moto.anio);
            holder.tvPrecio.setText(String.format("Precio: $%,.2f", moto.precio));
            holder.tvStok.setText("Stok: " + moto.getStok());

            // Color
            if (moto.colores != null && !moto.colores.isEmpty()) {
                try {
                    holder.viewColor.setBackgroundColor(android.graphics.Color.parseColor(moto.colores.get(0)));
                } catch (Exception e) {
                    holder.viewColor.setBackgroundColor(android.graphics.Color.GRAY);
                }
            } else {
                holder.viewColor.setBackgroundColor(android.graphics.Color.GRAY);
            }

            // ViewPager de imágenes
            ImagenesAdapter imagenesAdapter = new ImagenesAdapter(context, moto.imagenesUrls, moto);
            holder.viewPagerImagenes.setAdapter(imagenesAdapter);
            holder.viewPagerImagenes.setOffscreenPageLimit(1);

            // 🔹 CLICK EN WHATSAPP
            holder.ivWhatsapp.setOnClickListener(v -> {
                String message = String.format(
                        "Hola, estoy interesado en la moto %s %s.\n\n" +
                                "Especificaciones:\n" +
                                "• Categoría: %s\n" +
                                "• Año: %d\n" +
                                "• Precio: $%,.2f\n" +
                                "• Stock: %d\n" +
                                "• Cilindrada: %s cc\n" +
                                "• Potencia: %s HP\n" +
                                "• Motor: %s\n" +
                                "• Transmisión: %s\n" +
                                "• Peso: %s kg\n" +
                                "• Velocidad Máx: %s km/h\n" +
                                "• Combustible: %s L\n\n" +
                                "¿Ofrecen financiamiento o entrega a domicilio?\n\n" +
                                "¿Pueden enviarme más información?\n\n" +
                                "Quedo atento a su respuesta. ¡Gracias!",
                        moto.marca, moto.modelo,
                        moto.categoria,
                        moto.anio,
                        moto.precio,
                        moto.getStok(),
                        moto.getCilindrada() != null ? moto.getCilindrada().toString() : "N/A",
                        moto.getPotencia() != null ? moto.getPotencia().toString() : "N/A",
                        moto.getMotor() != null ? moto.getMotor() : "N/A",
                        moto.getTransmision() != null ? moto.getTransmision() : "N/A",
                        moto.getPeso() != null ? String.format("%.1f", moto.getPeso()) : "N/A",
                        moto.getVelocidadMaxima() != null ? moto.getVelocidadMaxima().toString() : "N/A",
                        moto.getCombustible() != null ? moto.getCombustible() : "N/A"
                );

                // ✅ Corregido: sin espacio en "wa.me/"
                String phoneNumber = "527447494306";
                Uri uri = Uri.parse("https://wa.me/" + phoneNumber + "?text=" + Uri.encode(message));
                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

                try {
                    context.startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(context, "No se pudo abrir WhatsApp. Asegúrate de tener la app instalada.", Toast.LENGTH_LONG).show();
                }
            });

            // 🔹 CLICK EN VER ESPECIFICACIONES (con diseño idéntico a DeportivaActivity)
            holder.btnVerEspec.setOnClickListener(v -> {
                // Crear layout con fondo gradiente
                LinearLayout layout = new LinearLayout(context);
                layout.setOrientation(LinearLayout.VERTICAL);
                layout.setPadding(48, 32, 48, 32);
                layout.setGravity(Gravity.CENTER);
                layout.setBackground(ContextCompat.getDrawable(context, R.drawable.fondo_login)); // ✅ Mismo fondo

                // Título
                TextView tvTitulo = new TextView(context);
                tvTitulo.setText("🏍️ " + moto.marca + " " + moto.modelo);
                tvTitulo.setTextSize(18);
                tvTitulo.setTypeface(null, Typeface.BOLD);
                tvTitulo.setTextColor(Color.BLACK);
                tvTitulo.setGravity(Gravity.CENTER);
                tvTitulo.setPadding(0, 0, 0, 24);
                layout.addView(tvTitulo);

                // Añadir especificaciones
                addSpec(layout, "Cilindrada:", moto.getCilindrada() != null ? moto.getCilindrada() + " cc" : "N/A", context);
                addSpec(layout, "Potencia:", moto.getPotencia() != null ? moto.getPotencia() + " HP" : "N/A", context);
                addSpec(layout, "Motor:", moto.getMotor() != null ? moto.getMotor() : "N/A", context);
                addSpec(layout, "Transmisión:", moto.getTransmision() != null ? moto.getTransmision() : "N/A", context);
                addSpec(layout, "Peso:", moto.getPeso() != null ? String.format("%.1f kg", moto.getPeso()) : "N/A", context);
                addSpec(layout, "Velocidad Máx:", moto.getVelocidadMaxima() != null ? moto.getVelocidadMaxima() + " km/h" : "N/A", context);
                addSpec(layout, "Combustible:", moto.getCombustible() != null ? moto.getCombustible() + " L" : "N/A", context);

                // ScrollView
                ScrollView scrollView = new ScrollView(context);
                scrollView.addView(layout);

                // Diálogo
                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setView(scrollView);
                builder.setPositiveButton("Cerrar", (dialog, which) -> dialog.dismiss());

                AlertDialog dialog = builder.create();

                // Fondo transparente para ver el gradiente
                dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
                dialog.show();

                // Estilo del botón Cerrar
                Button btnCerrar = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
                if (btnCerrar != null) {
                    btnCerrar.setTextColor(Color.BLACK);
                    btnCerrar.setBackgroundColor(Color.WHITE);
                    btnCerrar.setTypeface(null, Typeface.BOLD);
                    btnCerrar.setPadding(30, 10, 30, 10);
                }
            });
        }

        @Override
        public int getItemCount() {
            return motos.size();
        }

        static class MotoViewHolder extends RecyclerView.ViewHolder {
            TextView tvNombreMoto, tvCategoria, tvAnio, tvPrecio, tvStok;
            View viewColor;
            ViewPager2 viewPagerImagenes;
            ImageView ivWhatsapp;
            ImageButton btnVerEspec;

            public MotoViewHolder(@NonNull View itemView) {
                super(itemView);
                tvNombreMoto = itemView.findViewById(R.id.tvNombreMoto);
                tvCategoria = itemView.findViewById(R.id.tvCategoria);
                tvAnio = itemView.findViewById(R.id.tvAnio);
                tvPrecio = itemView.findViewById(R.id.tvPrecio);
                tvStok = itemView.findViewById(R.id.tvStok);
                viewColor = itemView.findViewById(R.id.viewColor);
                viewPagerImagenes = itemView.findViewById(R.id.viewPagerImagenes);
                ivWhatsapp = itemView.findViewById(R.id.ivWhatsapp);
                btnVerEspec = itemView.findViewById(R.id.btnVerEspec);
            }
        }

        // Método auxiliar para especificaciones (igual que en DeportivaActivity)
        private void addSpec(LinearLayout layout, String label, String value, Context context) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, 8, 0, 8);

            TextView lbl = new TextView(context);
            lbl.setText(label);
            lbl.setTextColor(Color.BLACK);
            lbl.setTextSize(14);
            lbl.setPadding(0, 0, 16, 0);
            lbl.setMinWidth(300);

            TextView val = new TextView(context);
            val.setText(value);
            val.setTextColor(Color.WHITE);
            val.setTextSize(15);
            val.setTypeface(null, Typeface.NORMAL);

            row.addView(lbl);
            row.addView(val);
            layout.addView(row);
        }
    }

    // --- ADAPTER: IMÁGENES (con clic para ver todas en pantalla completa) ---
    public static class ImagenesAdapter extends RecyclerView.Adapter<ImagenesAdapter.ImagenViewHolder> {
        private final ArrayList<String> imagenesUrls;
        private final Context context;
        private final Moto moto;

        public ImagenesAdapter(Context context, ArrayList<String> imagenesUrls, Moto moto) {
            this.context = context;
            this.imagenesUrls = imagenesUrls;
            this.moto = moto;
        }

        @NonNull
        @Override
        public ImagenViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_imagencliente, parent, false);
            return new ImagenViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ImagenViewHolder holder, int position) {
            String url = imagenesUrls.get(position);

            Glide.with(context)
                    .load(url + "?t=" + System.currentTimeMillis())
                    .placeholder(R.drawable.moto_deportiva)
                    .error(R.drawable.motos)
                    .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.ALL)
                    .into(holder.imageView);

            // 🔥 CLICK: Abrir todas las imágenes en pantalla completa
            holder.imageView.setOnClickListener(v -> {
                Dialog dialog = new Dialog(context);
                dialog.setContentView(R.layout.dialog_fullscreen_image);
                dialog.getWindow().setLayout(
                        WindowManager.LayoutParams.MATCH_PARENT,
                        WindowManager.LayoutParams.MATCH_PARENT
                );

                ViewPager2 viewPager = dialog.findViewById(R.id.viewPagerFullScreen);
                FullscreenImageAdapter adapter = new FullscreenImageAdapter(context, moto.imagenesUrls);
                viewPager.setAdapter(adapter);
                viewPager.setCurrentItem(position, false);

                dialog.show();
            });
        }

        @Override
        public int getItemCount() {
            return imagenesUrls.size();
        }

        static class ImagenViewHolder extends RecyclerView.ViewHolder {
            ImageView imageView;

            public ImagenViewHolder(@NonNull View itemView) {
                super(itemView);
                imageView = itemView.findViewById(R.id.ivImagenMoto);
            }
        }
    }

    // --- ADAPTER: IMÁGENES EN PANTALLA COMPLETA ---
    public static class FullscreenImageAdapter extends RecyclerView.Adapter<FullscreenImageAdapter.FullscreenImageViewHolder> {
        private final ArrayList<String> imagenesUrls;
        private final Context context;

        public FullscreenImageAdapter(Context context, ArrayList<String> imagenesUrls) {
            this.context = context;
            this.imagenesUrls = imagenesUrls;
        }

        @NonNull
        @Override
        public FullscreenImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_fullscreen_image, parent, false);
            return new FullscreenImageViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull FullscreenImageViewHolder holder, int position) {
            String url = imagenesUrls.get(position);
            Glide.with(context)
                    .load(url)
                    .placeholder(R.drawable.moto_deportiva)
                    .error(R.drawable.motos)
                    .into(holder.imageView);
        }

        @Override
        public int getItemCount() {
            return imagenesUrls.size();
        }

        static class FullscreenImageViewHolder extends RecyclerView.ViewHolder {
            com.example.appmotosport.ZoomImageView imageView;

            public FullscreenImageViewHolder(@NonNull View itemView) {
                super(itemView);
                imageView = itemView.findViewById(R.id.fullscreenImageView);
            }
        }
    }
}