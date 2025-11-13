package com.devst.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import androidx.appcompat.app.AppCompatActivity;

public class LedControlActivity extends AppCompatActivity {

    // --- CONFIGURACIÓN DE RED ---
    private static final String NODEMCU_IP = "192.168.1.100";
    private static final int NODEMCU_PORT = 80;
    // -------------------------

    private NetworkClient networkClient;
    private SeekBar seekBarRed, seekBarGreen, seekBarBlue, seekBarIntensity;

    // Almacena los valores actuales
    private int red = 0, green = 0, blue = 0, intensity = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_led_control);

        networkClient = new NetworkClient();

        // 1. Configurar Botón Volver
        Button btnVolver = findViewById(R.id.btnVolverHomeLed);
        btnVolver.setOnClickListener(v -> finish());

        // 2. Referenciar SeekBars
        seekBarRed = findViewById(R.id.seekBarRed);
        seekBarGreen = findViewById(R.id.seekBarGreen);
        seekBarBlue = findViewById(R.id.seekBarBlue);
        seekBarIntensity = findViewById(R.id.seekBarIntensity);

        // 3. Crear el listener
        SeekBar.OnSeekBarChangeListener listener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    actualizarValoresYEnviarComando();
                }
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        };

        // 4. Asignar el listener
        seekBarRed.setOnSeekBarChangeListener(listener);
        seekBarGreen.setOnSeekBarChangeListener(listener);
        seekBarBlue.setOnSeekBarChangeListener(listener);
        seekBarIntensity.setOnSeekBarChangeListener(listener);
    }

    /**
     * Lee los valores actuales de todos los SeekBars y envía el comando.
     */
    private void actualizarValoresYEnviarComando() {
        red = seekBarRed.getProgress();
        green = seekBarGreen.getProgress();
        blue = seekBarBlue.getProgress();
        intensity = seekBarIntensity.getProgress();

        // Formato del comando: "LED,1,R,G,B,I" (Led 1, Red, Green, Blue, Intensity)
        // Debes programar tu NodeMCU para que entienda este formato.
        // Aquí solo controlo 1 LED, para 4 LEDs deberías diferenciar el comando.
        String comando = String.format("LED1,%d,%d,%d,%d", red, green, blue, intensity);

        networkClient.enviarComando(NODEMCU_IP, NODEMCU_PORT, comando);
    }
}