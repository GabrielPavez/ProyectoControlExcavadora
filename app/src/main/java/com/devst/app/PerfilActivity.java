package com.devst.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class PerfilActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_perfil);

        TextView tvEmailPerfil = findViewById(R.id.tvEmailPerfil);
        Button btnCerrarPerfil = findViewById(R.id.btnCerrarPerfil);

        String email = getIntent().getStringExtra("email_usuario");

        if (email != null && !email.isEmpty()) {
            tvEmailPerfil.setText(email);
        } else {
            tvEmailPerfil.setText("Email no disponible");
        }

        btnCerrarPerfil.setOnClickListener(v -> {
            finish();
        });
    }
}