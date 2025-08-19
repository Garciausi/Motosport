package com.example.appmotosport;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Typeface;
import android.view.Gravity;
import androidx.core.content.ContextCompat;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import android.content.DialogInterface;
import android.app.Dialog;
import android.widget.ScrollView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class UrbanaActivity extends AppCompatActivity {

    private RecyclerView recyclerViewMotos;
    private MotosUrbanasAdapter adapter;
    private ArrayList<Moto> listaMotos = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_urbana);

        View rootView = findViewById(R.id.layoutUrbana);
        if (rootView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        recyclerViewMotos = findViewById(R.id.recyclerViewMotos);
        recyclerViewMotos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MotosUrbanasAdapter(this, listaMotos);
        recyclerViewMotos.setAdapter(adapter);

        // Botón para regresar
        ImageButton btnRegresar = findViewById(R.id.btnRegresar);
        btnRegresar.setOnClickListener(v -> {
            Intent intent = new Intent(UrbanaActivity.this, Empleados_Gerente.class);
            startActivity(intent);
            finish();
        });

        // Botón para agregar moto
        ImageButton btnAgregar = findViewById(R.id.btnAgregar);
        btnAgregar.setOnClickListener(v -> {
            Intent intent = new Intent(UrbanaActivity.this, Insertar_producto.class);
            intent.putExtra("categoria_origen", "Urbana");
            startActivity(intent);
        });

        // --- BUSCADOR ---
        EditText etBuscar = findViewById(R.id.etBuscar);
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (adapter != null) {
                    adapter.filtrar(s.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        fetchMotosUrbanas();
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchMotosUrbanas();
    }

    private void fetchMotosUrbanas() {
        String url = Constante.URL_VER_MOTOS;
        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        if (jsonObject.getBoolean("success")) {
                            JSONArray motosJson = jsonObject.getJSONArray("motos");
                            listaMotos.clear();
                            for (int i = 0; i < motosJson.length(); i++) {
                                JSONObject motoObj = motosJson.getJSONObject(i);
                                String categoria = motoObj.getString("categoria");
                                if ("Urbana".equalsIgnoreCase(categoria)) {
                                    JSONArray coloresJson = motoObj.getJSONArray("colores");
                                    ArrayList<String> colores = new ArrayList<>();
                                    for (int k = 0; k < coloresJson.length(); k++) {
                                        JSONObject colorObj = coloresJson.getJSONObject(k);
                                        colores.add(colorObj.getString("color_nombre"));
                                    }

                                    JSONArray imagenesJson = motoObj.getJSONArray("imagenes");
                                    ArrayList<String> imagenesUrls = new ArrayList<>();
                                    for (int j = 0; j < imagenesJson.length(); j++) {
                                        JSONObject img = imagenesJson.getJSONObject(j);
                                        String nombreImagen = img.getString("nombre_imagen");
                                        String urlCompleta = Constante.BASE_URL_IMAGENES + nombreImagen;
                                        imagenesUrls.add(urlCompleta);
                                    }

                                    int stok = motoObj.getInt("stok");

                                    // Leer especificaciones
                                    JSONObject especificaciones = motoObj.has("especificaciones") ? motoObj.getJSONObject("especificaciones") : null;
                                    Integer cilindrada = especificaciones != null && !especificaciones.isNull("cilindrada") ? especificaciones.getInt("cilindrada") : null;
                                    Integer potencia = especificaciones != null && !especificaciones.isNull("potencia") ? especificaciones.getInt("potencia") : null;
                                    String motor = especificaciones != null && !especificaciones.isNull("motor") ? especificaciones.getString("motor") : null;
                                    String transmision = especificaciones != null && !especificaciones.isNull("transmision") ? especificaciones.getString("transmision") : null;
                                    Float peso = especificaciones != null && !especificaciones.isNull("peso") ? (float) especificaciones.getDouble("peso") : null;
                                    Integer velocidadMaxima = especificaciones != null && !especificaciones.isNull("velocidad_maxima") ? especificaciones.getInt("velocidad_maxima") : null;
                                    String combustible = especificaciones != null && !especificaciones.isNull("combustible") ? especificaciones.getString("combustible") : null;

                                    Moto moto = new Moto(
                                            motoObj.getInt("id_moto"),
                                            motoObj.getString("marca"),
                                            motoObj.getString("modelo"),
                                            motoObj.getInt("anio"),
                                            motoObj.getDouble("precio"),
                                            categoria,
                                            colores,
                                            imagenesUrls,
                                            stok,
                                            cilindrada, potencia, motor, transmision, peso, velocidadMaxima, combustible
                                    );
                                    listaMotos.add(moto);
                                }
                            }
                            adapter.actualizarLista(listaMotos);
                        } else {
                            Toast.makeText(this, "Error al obtener datos", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error JSON: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(this, "Error de conexión: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                });
        queue.add(request);
    }

    // --- MODELO DE DATOS ---
    public static class Moto {
        int id, anio, stok;
        double precio;
        String marca, modelo, categoria;
        ArrayList<String> colores;
        ArrayList<String> imagenesUrls;

        // Campos técnicos
        Integer cilindrada;
        Integer potencia;
        String motor;
        String transmision;
        Float peso;
        Integer velocidadMaxima;
        String combustible;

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

        public int getId() {
            return id;
        }

        public int getStok() {
            return stok;
        }

        public Integer getCilindrada() {
            return cilindrada;
        }

        public Integer getPotencia() {
            return potencia;
        }

        public String getMotor() {
            return motor;
        }

        public String getTransmision() {
            return transmision;
        }

        public Float getPeso() {
            return peso;
        }

        public Integer getVelocidadMaxima() {
            return velocidadMaxima;
        }

        public String getCombustible() {
            return combustible;
        }
    }

    // --- ADAPTER DEL RECYCLERVIEW ---
    public class MotosUrbanasAdapter extends RecyclerView.Adapter<MotosUrbanasAdapter.MotoViewHolder> {
        private Context context;
        private ArrayList<Moto> motos;
        private ArrayList<Moto> listaOriginal;

        public MotosUrbanasAdapter(Context context, ArrayList<Moto> motos) {
            this.context = context;
            this.motos = new ArrayList<>(motos);
            this.listaOriginal = new ArrayList<>(motos);
        }

        public void filtrar(String texto) {
            motos.clear();
            if (texto.isEmpty()) {
                motos.addAll(listaOriginal);
            } else {
                texto = texto.toLowerCase();
                for (Moto m : listaOriginal) {
                    if (m.marca.toLowerCase().contains(texto) || m.modelo.toLowerCase().contains(texto)) {
                        motos.add(m);
                    }
                }
            }
            notifyDataSetChanged();
        }

        public void actualizarLista(ArrayList<Moto> nuevaLista) {
            listaOriginal.clear();
            listaOriginal.addAll(nuevaLista);
            motos.clear();
            motos.addAll(nuevaLista);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public MotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_moto_deportiva, parent, false);
            return new MotoViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull MotoViewHolder holder, int position) {
            Moto moto = motos.get(position);
            holder.tvNombreMoto.setText(moto.marca + " " + moto.modelo);
            holder.tvCategoria.setText("Categoría: " + moto.categoria);
            holder.tvAnio.setText("Año: " + moto.anio);
            holder.tvPrecio.setText("Precio: $" + moto.precio);

            // ✅ Mostrar stok en azul si hay stock, rojo si está agotado
            if (moto.getStok() > 0) {
                holder.tvStok.setText("Stok: " + moto.getStok());
                holder.tvStok.setTextColor(Color.parseColor("#2196F3")); // Azul
            } else {
                holder.tvStok.setText("Agotado");
                holder.tvStok.setTextColor(Color.RED);
            }

            if (moto.colores != null && !moto.colores.isEmpty()) {
                try {
                    holder.viewColor.setBackgroundColor(Color.parseColor(moto.colores.get(0)));
                } catch (Exception e) {
                    holder.viewColor.setBackgroundColor(Color.GRAY);
                }
            } else {
                holder.viewColor.setBackgroundColor(Color.GRAY);
            }

            // ✅ PASAR LA MOTO COMPLETA PARA ZOOM
            ImagenesAdapter imagenesAdapter = new ImagenesAdapter(moto.imagenesUrls, moto);
            holder.viewPagerImagenes.setAdapter(imagenesAdapter);
            holder.viewPagerImagenes.setOffscreenPageLimit(1);

            // Botón Ver Especificaciones
            holder.btnVerEspec.setOnClickListener(v -> {
                LinearLayout layout = new LinearLayout(context);
                layout.setOrientation(LinearLayout.VERTICAL);
                layout.setPadding(48, 32, 48, 32);
                layout.setGravity(Gravity.CENTER);
                layout.setBackground(ContextCompat.getDrawable(context, R.drawable.fondo_login));

                TextView tvTitulo = new TextView(context);
                tvTitulo.setText("🏍️ " + moto.marca + " " + moto.modelo);
                tvTitulo.setTextSize(18);
                tvTitulo.setTypeface(null, Typeface.BOLD);
                tvTitulo.setTextColor(Color.BLACK);
                tvTitulo.setGravity(Gravity.CENTER);
                tvTitulo.setPadding(0, 0, 0, 24);
                layout.addView(tvTitulo);

                addSpec(layout, "Cilindrada:", moto.getCilindrada() != null ? moto.getCilindrada() + " cc" : "N/A", context);
                addSpec(layout, "Potencia:", moto.getPotencia() != null ? moto.getPotencia() + " HP" : "N/A", context);
                addSpec(layout, "Motor:", moto.getMotor() != null ? moto.getMotor() : "N/A", context);
                addSpec(layout, "Transmisión:", moto.getTransmision() != null ? moto.getTransmision() : "N/A", context);
                addSpec(layout, "Peso:", moto.getPeso() != null ? String.format("%.1f kg", moto.getPeso()) : "N/A", context);
                addSpec(layout, "Velocidad Máx:", moto.getVelocidadMaxima() != null ? moto.getVelocidadMaxima() + " km/h" : "N/A", context);
                addSpec(layout, "Combustible:", moto.getCombustible() != null ? moto.getCombustible() + " L" : "N/A", context);

                ScrollView scrollView = new ScrollView(context);
                scrollView.addView(layout);

                androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(context);
                builder.setView(scrollView);
                builder.setPositiveButton("Cerrar", (dialog, which) -> dialog.dismiss());

                androidx.appcompat.app.AlertDialog dialog = builder.create();
                dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
                dialog.show();

                Button btnCerrar = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
                btnCerrar.setTextColor(Color.BLACK);
                btnCerrar.setBackgroundColor(Color.WHITE);
                btnCerrar.setTypeface(null, Typeface.BOLD);
                btnCerrar.setPadding(30, 10, 30, 10);
            });

            holder.btnModificar.setOnClickListener(v -> {
                Intent intent = new Intent(UrbanaActivity.this, Modificar_productos.class);
                intent.putExtra("categoria_origen", "Urbana");
                intent.putExtra("id_moto", moto.getId());
                intent.putExtra("marca", moto.marca);
                intent.putExtra("modelo", moto.modelo);
                intent.putExtra("anio", String.valueOf(moto.anio));
                intent.putExtra("precio", String.valueOf(moto.precio));
                intent.putExtra("stok", String.valueOf(moto.stok));
                intent.putExtra("categoria", moto.categoria);

                if (moto.imagenesUrls != null && !moto.imagenesUrls.isEmpty()) {
                    String[] urls = moto.imagenesUrls.toArray(new String[0]);
                    intent.putExtra("imagenes_urls", urls);
                }

                if (moto.getCilindrada() != null) intent.putExtra("cilindrada", String.valueOf(moto.getCilindrada()));
                if (moto.getPotencia() != null) intent.putExtra("potencia", String.valueOf(moto.getPotencia()));
                if (moto.getMotor() != null) intent.putExtra("motor", moto.getMotor());
                if (moto.getTransmision() != null) intent.putExtra("transmision", moto.getTransmision());
                if (moto.getPeso() != null) intent.putExtra("peso", String.valueOf(moto.getPeso()));
                if (moto.getVelocidadMaxima() != null) intent.putExtra("velocidad_maxima", String.valueOf(moto.getVelocidadMaxima()));
                if (moto.getCombustible() != null) intent.putExtra("combustible", moto.getCombustible());

                context.startActivity(intent);
            });

            holder.btnEliminar.setOnClickListener(v -> {
                Intent intent = new Intent(context, Eliminar_productos.class);
                intent.putExtra("id_moto", moto.getId());
                intent.putExtra("categoria_origen", "Urbana");
                context.startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return motos.size();
        }

        class MotoViewHolder extends RecyclerView.ViewHolder {
            TextView tvNombreMoto, tvCategoria, tvAnio, tvPrecio, tvStok; // ✅ tvStok añadido
            View viewColor;
            ViewPager2 viewPagerImagenes;
            Button btnModificar, btnEliminar;
            ImageButton btnVerEspec;

            public MotoViewHolder(@NonNull View itemView) {
                super(itemView);
                tvNombreMoto = itemView.findViewById(R.id.tvNombreMoto);
                tvCategoria = itemView.findViewById(R.id.tvCategoria);
                tvAnio = itemView.findViewById(R.id.tvAnio);
                tvPrecio = itemView.findViewById(R.id.tvPrecio);
                tvStok = itemView.findViewById(R.id.tvStok); // ✅ Enlazado
                viewColor = itemView.findViewById(R.id.viewColor);
                viewPagerImagenes = itemView.findViewById(R.id.viewPagerImagenes);
                btnModificar = itemView.findViewById(R.id.btnModificar);
                btnEliminar = itemView.findViewById(R.id.btnEliminar);
                btnVerEspec = itemView.findViewById(R.id.btnVerEspec);
            }
        }

        // Método auxiliar para agregar filas en el diálogo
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

    // --- ADAPTER DEL VIEWPAGER2 (con zoom al hacer clic) ---
    public static class ImagenesAdapter extends RecyclerView.Adapter<ImagenesAdapter.ImagenViewHolder> {
        private ArrayList<String> imagenesUrls;
        private Context context;
        private Moto moto; // Para abrir todas las imágenes

        public ImagenesAdapter(ArrayList<String> imagenesUrls, Moto moto) {
            this.imagenesUrls = imagenesUrls != null ? new ArrayList<>(imagenesUrls) : new ArrayList<>();
            this.moto = moto;
        }

        @NonNull
        @Override
        public ImagenViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            context = parent.getContext();
            View view = LayoutInflater.from(context).inflate(R.layout.item_imagen, parent, false);
            return new ImagenViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ImagenViewHolder holder, int position) {
            String url = imagenesUrls.get(position);
            Glide.with(context)
                    .load(url + "?t=" + System.currentTimeMillis())
                    .placeholder(R.drawable.moto_deportiva)
                    .error(R.drawable.motos)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(holder.imageView);

            // ✅ CLICK: Abrir en pantalla completa con zoom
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
            ZoomImageView imageView;

            public FullscreenImageViewHolder(@NonNull View itemView) {
                super(itemView);
                imageView = itemView.findViewById(R.id.fullscreenImageView);
            }
        }
    }
}