package com.devst.app;

import android.content.Intent;
import android.net.Uri;
// Importar Settings
import android.provider.Settings;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.devst.app.MissionManager;

public class HomeActivity extends AppCompatActivity {

    private String emailUsuario = "";
    private MissionManager missionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        missionManager = new MissionManager(this);

        View btnPerfil = findViewById(R.id.btnPerfil);
        View btnBotones = findViewById(R.id.btnBotones);
        View btnControlWifi = findViewById(R.id.btnControlWifi);
        View btnLed = findViewById(R.id.btnLed);
        View btnCamara = findViewById(R.id.btnCamara);
        View btnMisiones = findViewById(R.id.btnMisiones);
        View btnAdminUsers = findViewById(R.id.btnAdminUsers);
        View btnGyroTest = findViewById(R.id.btnGyroTest);
        View btnReportError = findViewById(R.id.btnReportError);

        emailUsuario = getIntent().getStringExtra("email_usuario");
        if (emailUsuario == null) {
            emailUsuario = "";
        }

        // --- Listeners ---

        btnPerfil.setOnClickListener(v -> {
            Intent i = new Intent(HomeActivity.this, PerfilActivity.class);
            i.putExtra("email_usuario", emailUsuario);
            startActivity(i);
        });

        btnBotones.setOnClickListener(v -> {
            missionManager.incrementExcavatorUse();
            Intent i = new Intent(HomeActivity.this, BotonesActivity.class);
            startActivity(i);
        });

        // --- BOTÓN CORREGIDO ---
        // Botón de Control Wifi
        btnControlWifi.setOnClickListener(v -> {
            // Abre la configuración de Wi-Fi del sistema
            startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
        });
        // --- FIN DE LA CORRECCIÓN ---

        btnLed.setOnClickListener(v -> {
            missionManager.incrementLedControlUse();
            Intent i = new Intent(HomeActivity.this, LedControlActivity.class);
            startActivity(i);
        });

        btnCamara.setOnClickListener(v -> {
            missionManager.incrementCameraView();
            Intent i = new Intent(HomeActivity.this, CameraActivity.class);
            startActivity(i);
        });

        btnMisiones.setOnClickListener(v -> {
            Intent i = new Intent(HomeActivity.this, MisionesActivity.class);
            startActivity(i);
        });

        btnAdminUsers.setOnClickListener(v -> {
            Intent i = new Intent(HomeActivity.this, AdminUsersActivity.class);
            startActivity(i);
        });

        btnGyroTest.setOnClickListener(v -> {
            Intent i = new Intent(HomeActivity.this, GyroTestActivity.class);
            startActivity(i);
        });

        btnReportError.setOnClickListener(v -> {
            Intent i = new Intent(HomeActivity.this, ReportErrorActivity.class);
            i.putExtra("email_usuario", emailUsuario);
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