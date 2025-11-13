package com.devst.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast; // Asegúrate de importar Toast
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class HomeActivity extends AppCompatActivity {

    private String emailUsuario = "";

    // Todo el código de la cámara del teléfono ya fue eliminado

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        View btnPerfil = findViewById(R.id.btnPerfil);
        View btnBotones = findViewById(R.id.btnBotones);
        View btnControlWifi = findViewById(R.id.btnControlWifi);
        View btnLed = findViewById(R.id.btnLed);
        View btnCamara = findViewById(R.id.btnCamara);
        View btnMisiones = findViewById(R.id.btnMisiones);

        emailUsuario = getIntent().getStringExtra("email_usuario");
        if (emailUsuario == null) emailUsuario = "";

        // Botón de Perfil (Correcto)
        btnPerfil.setOnClickListener(v -> {
            Intent i = new Intent(HomeActivity.this, PerfilActivity.class);
            i.putExtra("email_usuario", emailUsuario);
            startActivity(i);
        });

        // MODIFICADO: Botón "Botones" ahora está inactivo
        // Los controles de botones están en la misma pantalla que la cámara.
        btnBotones.setOnClickListener(v -> {
            Toast.makeText(this, "Los controles están en 'Tomar Fotografía'", Toast.LENGTH_SHORT).show();
        });

        // MODIFICADO: Botón "Bluetooth" ahora está inactivo
        // El proyecto usa Wi-Fi, no Bluetooth.
        btnControlWifi.setOnClickListener(v -> {
            Toast.makeText(this, "Control por Wi-Fi, Bluetooth no aplica", Toast.LENGTH_SHORT).show();
        });

        // Botón de Control LED (Correcto)
        btnLed.setOnClickListener(v -> {
            Intent i = new Intent(HomeActivity.this, LedControlActivity.class);
            startActivity(i);
        });

        // Botón de Cámara (Correcto)
        // Este es ahora el botón principal para controlar la excavadora.
        btnCamara.setOnClickListener(v -> {
            Intent i = new Intent(HomeActivity.this, BotonesActivity.class);
            startActivity(i);
        });

        // Botón de Misiones (Correcto)
        btnMisiones.setOnClickListener(v -> {
            Intent i = new Intent(HomeActivity.this, MisionesActivity.class);
            startActivity(i);
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_perfil) {
            Intent i = new Intent(this, PerfilActivity.class);
            i.putExtra("email_usuario", emailUsuario);
            startActivity(i);
            return true;
        } else if (id == R.id.action_web) {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://developer.android.com")));
            return true;
        } else if (id == R.id.action_salir) {
            Intent i = new Intent(this, LoginActivity.class);
            startActivity(i);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}