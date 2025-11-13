package com.devst.app;

import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MisionesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_misiones);

        Button btnVolver = findViewById(R.id.btnVolverHomeMisiones);
        btnVolver.setOnClickListener(v -> finish());
    }
}