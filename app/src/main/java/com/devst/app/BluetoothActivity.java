package com.devst.app;

import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class BluetoothActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bluetooth);
        Button btnVolver = findViewById(R.id.btnVolverHomeBluetooth);
        btnVolver.setOnClickListener(v -> finish());
    }
}