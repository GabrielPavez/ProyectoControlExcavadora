package com.devst.app;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.webkit.WebView;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class BotonesActivity extends AppCompatActivity {

    // --- CONFIGURACIÓN DE RED ---
    private static final String NODEMCU_IP = "192.168.1.100";
    private static final int NODEMCU_PORT = 80;
    private static final String STREAM_URL = "http://192.168.1.100:81/stream";
    // -------------------------

    private NetworkClient networkClient;
    private WebView webViewCamara;

    @SuppressLint({"SetJavaScriptEnabled", "ClickableViewAccessibility"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_botones);

        networkClient = new NetworkClient();

        // 1. Configurar WebView para el stream de video
        webViewCamara = findViewById(R.id.webViewCamara);
        webViewCamara.getSettings().setJavaScriptEnabled(true);
        webViewCamara.getSettings().setLoadWithOverviewMode(true);
        webViewCamara.getSettings().setUseWideViewPort(true);
        webViewCamara.loadUrl(STREAM_URL);

        // 2. Configurar Botón Volver
        Button btnVolver = findViewById(R.id.btnVolverHomeBotones);
        btnVolver.setOnClickListener(v -> finish());

        // 3. Configurar todos los botones de control
        // Movimiento
        configurarBoton(R.id.btnAdelante, "MOTOR_FWD", "MOTOR_STOP");
        configurarBoton(R.id.btnAtras, "MOTOR_REV", "MOTOR_STOP");
        configurarBoton(R.id.btnIzquierda, "MOTOR_LEFT", "MOTOR_STOP");
        configurarBoton(R.id.btnDerecha, "MOTOR_RIGHT", "MOTOR_STOP");

        // Brazo
        configurarBoton(R.id.btnBrazoArriba, "BRAZO_UP", "BRAZO_STOP");
        configurarBoton(R.id.btnBrazoAbajo, "BRAZO_DOWN", "BRAZO_STOP");

        // Pala
        configurarBoton(R.id.btnPalaAbrir, "PALA_OPEN", "PALA_STOP");
        configurarBoton(R.id.btnPalaCerrar, "PALA_CLOSE", "PALA_STOP");
    }

    /**
     * Configura un OnTouchListener para un botón.
     * Envía 'comandoPresionar' cuando se presiona (ACTION_DOWN).
     * Envía 'comandoSoltar' cuando se suelta (ACTION_UP).
     *
     * @param buttonId ID del botón
     * @param comandoPresionar Comando a enviar al presionar (ej. "MOTOR_FWD")
     * @param comandoSoltar Comando a enviar al soltar (ej. "MOTOR_STOP")
     */
    @SuppressLint("ClickableViewAccessibility")
    private void configurarBoton(int buttonId, String comandoPresionar, String comandoSoltar) {
        Button boton = findViewById(buttonId);
        boton.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                // Botón presionado
                enviarComando(comandoPresionar);
            } else if (event.getAction() == MotionEvent.ACTION_UP) {
                // Botón soltado
                enviarComando(comandoSoltar);
            }
            return false; // Devuelve false para que el botón muestre su efecto visual
        });
    }

    /**
     * Envía un comando al NodeMCU usando el NetworkClient.
     * @param comando El comando de texto.
     */
    private void enviarComando(String comando) {
        networkClient.enviarComando(NODEMCU_IP, NODEMCU_PORT, comando);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Pausar el WebView para ahorrar recursos
        webViewCamara.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reanudar el WebView
        webViewCamara.onResume();
    }
}