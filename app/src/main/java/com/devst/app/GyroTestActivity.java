package com.devst.app;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.Locale;

// Actividad de prueba para visualizar los datos del giroscopio.
public class GyroTestActivity extends AppCompatActivity implements SensorEventListener {

    // Manager de sensores y variables de fusión.
    private SensorManager sensorManager;
    private Sensor gyroscopeSensor;
    private Sensor accelerometerSensor;

    // Textos para mostrar los valores (Pitch, Roll, Yaw).
    private TextView tvPitchValue, tvRollValue, tvYawValue;

    // Variables del Filtro Complementario
    private final float[] gyroscopeData = new float[3];
    private final float[] accelerometerData = new float[3];
    private float pitch = 0.0f;
    private float roll = 0.0f;
    private static final float ALPHA = 0.98f;
    private long lastUpdateTime = 0;
    private static final float NS2S = 1.0f / 1000000000.0f;

    // Se ejecuta al crear la actividad.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gyro_test);

        // Configura la barra de herramientas (Toolbar).
        Toolbar toolbar = findViewById(R.id.toolbar_gyro);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Inicializa vistas y sensores.
        tvPitchValue = findViewById(R.id.tvPitchValue);
        tvRollValue = findViewById(R.id.tvRollValue);
        tvYawValue = findViewById(R.id.tvYawValue);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        gyroscopeSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        accelerometerSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        if (gyroscopeSensor == null || accelerometerSensor == null) {
            Toast.makeText(this, "Sensores de movimiento no disponibles", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    // Registra y des-registra los listeners de sensores.
    @Override
    protected void onResume() {
        super.onResume();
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
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // No implementado.
    }

    // Se llama con cada actualización de sensores.
    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            System.arraycopy(event.values, 0, accelerometerData, 0, accelerometerData.length);
        } else if (event.sensor.getType() == Sensor.TYPE_GYROSCOPE) {
            System.arraycopy(event.values, 0, gyroscopeData, 0, gyroscopeData.length);
        }

        // Realiza la fusión de sensores (filtro complementario).
        if (lastUpdateTime != 0) {
            final float dT = (event.timestamp - lastUpdateTime) * NS2S;

            float yaw_speed = gyroscopeData[2]; // Velocidad de giro
            pitch += gyroscopeData[1] * dT;
            roll += gyroscopeData[0] * dT;

            float accelPitch = (float) Math.atan2(accelerometerData[1],
                    Math.sqrt(accelerometerData[0] * accelerometerData[0] + accelerometerData[2] * accelerometerData[2]));
            float accelRoll = (float) Math.atan2(accelerometerData[0], accelerometerData[2]);

            // Fusión
            pitch = pitch * ALPHA + accelPitch * (1 - ALPHA);
            roll = roll * ALPHA + accelRoll * (1 - ALPHA);

            // Convierte a grados para mostrar.
            float pitch_grados = (float) Math.toDegrees(pitch);
            float roll_grados = (float) Math.toDegrees(roll);

            // Actualiza los TextViews con los grados.
            tvPitchValue.setText(String.format(Locale.getDefault(), "%.2f°", pitch_grados));
            tvRollValue.setText(String.format(Locale.getDefault(), "%.2f°", roll_grados));
            tvYawValue.setText(String.format(Locale.getDefault(), "%.2f rad/s", yaw_speed));
        }

        lastUpdateTime = event.timestamp;
    }
}