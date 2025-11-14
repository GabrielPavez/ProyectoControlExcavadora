package com.devst.app;

import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class MisionesActivity extends AppCompatActivity {

    // Barras de progreso
    private ProgressBar progressBarGeneral;
    private ProgressBar progressBarMision1, progressBarMision2, progressBarMision3;
    private ProgressBar progressBarMision4, progressBarMision5, progressBarMision6;

    // TextViews de progreso
    private TextView tvProgresoGeneral, tvMisionesCompletadas;
    private TextView tvProgresoMision1, tvProgresoMision2, tvProgresoMision3;
    private TextView tvProgresoMision4, tvProgresoMision5, tvProgresoMision6;

    // Datos de misiones (en una app real, esto vendría de una base de datos o SharedPreferences)
    private static class Mision {
        int progreso;
        int maximo;
        boolean completada;

        Mision(int progreso, int maximo) {
            this.progreso = progreso;
            this.maximo = maximo;
            this.completada = progreso >= maximo;
        }

        int getPorcentaje() {
            return (int) ((progreso * 100.0) / maximo);
        }
    }

    private Mision[] misiones = {
        new Mision(1, 1),   // Misión 1: Iniciar sesión (completada)
        new Mision(3, 5),   // Misión 2: Tomar 5 fotografías (3/5)
        new Mision(3, 10),  // Misión 3: Controlar excavadora 10 veces (3/10)
        new Mision(0, 7),   // Misión 4: Días consecutivos (0/7)
        new Mision(5, 20),  // Misión 5: Control LED 20 veces (5/20)
        new Mision(0, 1)    // Misión 6: Completar perfil (0/1)
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_misiones);

        // Configurar Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Inicializar vistas
        inicializarVistas();
        
        // Actualizar progreso
        actualizarProgreso();
    }

    private void inicializarVistas() {
        // Barra de progreso general
        progressBarGeneral = findViewById(R.id.progressBarGeneral);
        tvProgresoGeneral = findViewById(R.id.tvProgresoGeneral);
        tvMisionesCompletadas = findViewById(R.id.tvMisionesCompletadas);

        // Barras de progreso individuales
        progressBarMision1 = findViewById(R.id.progressBarMision1);
        progressBarMision2 = findViewById(R.id.progressBarMision2);
        progressBarMision3 = findViewById(R.id.progressBarMision3);
        progressBarMision4 = findViewById(R.id.progressBarMision4);
        progressBarMision5 = findViewById(R.id.progressBarMision5);
        progressBarMision6 = findViewById(R.id.progressBarMision6);

        // TextViews de progreso individuales
        tvProgresoMision1 = findViewById(R.id.tvProgresoMision1);
        tvProgresoMision2 = findViewById(R.id.tvProgresoMision2);
        tvProgresoMision3 = findViewById(R.id.tvProgresoMision3);
        tvProgresoMision4 = findViewById(R.id.tvProgresoMision4);
        tvProgresoMision5 = findViewById(R.id.tvProgresoMision5);
        tvProgresoMision6 = findViewById(R.id.tvProgresoMision6);
    }

    private void actualizarProgreso() {
        // Actualizar misiones individuales
        actualizarMision(0, progressBarMision1, tvProgresoMision1);
        actualizarMision(1, progressBarMision2, tvProgresoMision2);
        actualizarMision(2, progressBarMision3, tvProgresoMision3);
        actualizarMision(3, progressBarMision4, tvProgresoMision4);
        actualizarMision(4, progressBarMision5, tvProgresoMision5);
        actualizarMision(5, progressBarMision6, tvProgresoMision6);

        // Calcular y actualizar progreso general
        int totalCompletadas = 0;
        int totalMisiones = misiones.length;
        int sumaPorcentajes = 0;

        for (Mision mision : misiones) {
            if (mision.completada) {
                totalCompletadas++;
            }
            sumaPorcentajes += mision.getPorcentaje();
        }

        int porcentajeGeneral = sumaPorcentajes / totalMisiones;
        progressBarGeneral.setProgress(porcentajeGeneral);
        tvProgresoGeneral.setText(porcentajeGeneral + "%");
        tvMisionesCompletadas.setText(totalCompletadas + " de " + totalMisiones + " misiones completadas");
    }

    private void actualizarMision(int indice, ProgressBar progressBar, TextView tvProgreso) {
        Mision mision = misiones[indice];
        int porcentaje = mision.getPorcentaje();

        progressBar.setProgress(porcentaje);
        tvProgreso.setText(porcentaje + "%");

        // Cambiar color del texto según el estado
        if (mision.completada) {
            tvProgreso.setTextColor(getResources().getColor(R.color.tile_green, getTheme()));
        } else if (porcentaje > 0) {
            tvProgreso.setTextColor(getResources().getColor(R.color.brand_primary, getTheme()));
        } else {
            tvProgreso.setTextColor(getResources().getColor(R.color.text_dim, getTheme()));
        }
    }

    // Método público para actualizar el progreso de una misión (puede ser llamado desde otras actividades)
    public void actualizarProgresoMision(int indiceMision, int nuevoProgreso) {
        if (indiceMision >= 0 && indiceMision < misiones.length) {
            misiones[indiceMision].progreso = nuevoProgreso;
            misiones[indiceMision].completada = misiones[indiceMision].progreso >= misiones[indiceMision].maximo;
            actualizarProgreso();
        }
    }
}