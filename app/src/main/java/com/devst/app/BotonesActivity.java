package com.devst.app;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.webkit.WebView;
import android.widget.Button;
import android.util.Log;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import androidx.appcompat.app.AppCompatActivity;

// La Activity ahora debe implementar SensorEventListener
public class BotonesActivity extends AppCompatActivity implements SensorEventListener {

    // --- CONFIGURACIÓN DE RED ---
    private static final String NODEMCU_IP = "192.168.1.100";
    private static final int NODEMCU_PORT = 80;
    private static final String STREAM_URL = "http://192.168.1.100:81/stream";
    // -------------------------

    private NetworkClient networkClient;
    private WebView webViewCamara;

    // --- Variables de Sensores y Fusión ---
    private SensorManager sensorManager;
    private Sensor gyroscopeSensor;
    private Sensor accelerometerSensor;

    // Almacenamiento de datos y orientación calculada
    private final float[] gyroscopeData = new float[3];
    private final float[] accelerometerData = new float[3];
    private float pitch = 0.0f; // Brazo principal
    private float roll = 0.0f;  // Pala

    // Configuración del Filtro Complementario
    private static final float ALPHA = 0.98f;
    private long lastUpdateTime = 0;
    private static final float NS2S = 1.0f / 1000000000.0f;

    // Control de frecuencia de envío de comandos (para evitar saturación)
    private long lastCommandTime = 0;
    private static final long COMMAND_INTERVAL_MS = 100; // Enviar cada 100ms (10 veces/seg)

    // Variable para saber si el usuario está usando el control por botón
    private boolean controlPorBotonActivo = false;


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

        // 2. Configurar Sensores
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        gyroscopeSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        accelerometerSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        if (gyroscopeSensor == null || accelerometerSensor == null) {
            Log.e("EXCAVADORA", "Faltan sensores de movimiento. El control de posición no funcionará.");
        }


        // 3. Configurar Botón Volver
        Button btnVolver = findViewById(R.id.btnVolverHomeBotones);
        btnVolver.setOnClickListener(v -> finish());

        // 4. Configurar botones de control

        // **IMPORTANTE:** Solo configuramos los botones para Brazo y Pala.
        // El control de Movimiento (Adelante/Atrás/Giro) lo hará el giroscopio
        // a menos que el usuario esté presionando otro botón.

        // Movimiento: Se mantiene la configuración, pero su lógica de envío
        // debe ser modificada si quieres que el giroscopio controle el movimiento.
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
     * Configuración de botón original, modificado para detectar el uso manual.
     */
    @SuppressLint("ClickableViewAccessibility")
    private void configurarBoton(int buttonId, String comandoPresionar, String comandoSoltar) {
        Button boton = findViewById(buttonId);
        boton.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                // Botón presionado: ACTIVAR MODO MANUAL
                controlPorBotonActivo = true;
                enviarComando(comandoPresionar);
            } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                // Botón soltado: DESACTIVAR MODO MANUAL
                controlPorBotonActivo = false;
                enviarComando(comandoSoltar);
            }
            return false;
        });
    }

    // --- LÓGICA DE SENSORES Y FUSIÓN ---

    @Override
    public void onSensorChanged(SensorEvent event) {
        // 1. Almacenar datos crudos
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            System.arraycopy(event.values, 0, accelerometerData, 0, accelerometerData.length);
        } else if (event.sensor.getType() == Sensor.TYPE_GYROSCOPE) {
            System.arraycopy(event.values, 0, gyroscopeData, 0, gyroscopeData.length);
        }

        // 2. Controlar frecuencia y modo
        long currentTime = System.currentTimeMillis();
        if ((currentTime - lastCommandTime) < COMMAND_INTERVAL_MS || controlPorBotonActivo) {
            // Si es demasiado pronto O si el usuario está presionando un botón, ignorar el sensor.
            return;
        }

        // 3. Ejecutar Fusión y Control
        if (lastUpdateTime != 0) {
            final float dT = (event.timestamp - lastUpdateTime) * NS2S;

            // Integración del Giroscopio
            pitch += gyroscopeData[1] * dT;
            roll += gyroscopeData[0] * dT;
            float yaw_speed = gyroscopeData[2];

            // Corrección del Acelerómetro (para estabilidad)
            float accelPitch = (float) Math.atan2(accelerometerData[1],
                    Math.sqrt(accelerometerData[0]*accelerometerData[0] + accelerometerData[2]*accelerometerData[2]));
            float accelRoll = (float) Math.atan2(accelerometerData[0], accelerometerData[2]);

            // Filtro Complementario (Fusión)
            pitch = pitch * ALPHA + accelPitch * (1 - ALPHA);
            roll = roll * ALPHA + accelRoll * (1 - ALPHA);

            // Convertir a grados enteros para el NodeMCU
            int pitch_grados = (int) Math.toDegrees(pitch);
            int roll_grados = (int) Math.toDegrees(roll);
            int yaw_velocidad = (int) (Math.toDegrees(yaw_speed) * 10); // Escala para sensibilidad

            // Construcción y Envío del Comando de Excavadora
            // Formato de envío: ROLL,PITCH,YAW_SPEED (Ej: -15,45,10)
            String comandoExcavadora = roll_grados + "," + pitch_grados + "," + yaw_velocidad;

            enviarComando(comandoExcavadora);
            Log.d("EXCAVADORA_SENSOR", "Comando enviado: " + comandoExcavadora);
        }

        lastUpdateTime = event.timestamp;
        lastCommandTime = currentTime;
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // No implementamos lógica aquí.
    }

    // --- GESTIÓN DEL CICLO DE VIDA ---

    /**
     * Envía un comando al NodeMCU usando el NetworkClient.
     * @param comando El comando de texto.
     */
    private void enviarComando(String comando) {
        networkClient.enviarComando(NODEMCU_IP, NODEMCU_PORT, comando);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reanudar el WebView
        webViewCamara.onResume();

        // Activar ambos sensores para comenzar la lectura
        if (gyroscopeSensor != null) {
            sensorManager.registerListener(this, gyroscopeSensor, SensorManager.SENSOR_DELAY_GAME);
        }
        if (accelerometerSensor != null) {
            sensorManager.registerListener(this, accelerometerSensor, SensorManager.SENSOR_DELAY_GAME);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Pausar el WebView para ahorrar recursos
        webViewCamara.onPause();

        // Desactivar ambos sensores para ahorrar batería y CPU
        sensorManager.unregisterListener(this);
    }
}
