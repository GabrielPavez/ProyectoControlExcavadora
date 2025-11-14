package com.devst.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

// Actividad para ver el perfil y permitir editar/eliminar la cuenta.
public class PerfilActivity extends AppCompatActivity {

    // Vistas y helpers
    private TextView tvEmailPerfil;
    private EditText etNuevaPassword;
    private Button btnCambiarPass, btnEliminarCuenta, btnVolverPerfil;

    private String emailUsuario;
    private UserDatabaseHelper adminDB;
    private MissionManager missionManager;

    // Se ejecuta al crear la actividad.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_perfil);

        // Inicializar Vistas
        tvEmailPerfil = findViewById(R.id.tvEmailPerfil);
        etNuevaPassword = findViewById(R.id.etNuevaPassword);
        btnCambiarPass = findViewById(R.id.btnCambiarPass);
        btnEliminarCuenta = findViewById(R.id.btnEliminarCuenta);
        btnVolverPerfil = findViewById(R.id.btnVolverPerfil);

        // Inicializar Helpers
        adminDB = new UserDatabaseHelper(this);
        missionManager = new MissionManager(this);

        // Obtiene el email y lo muestra en pantalla.
        emailUsuario = getIntent().getStringExtra("email_usuario");
        if (emailUsuario != null && !emailUsuario.isEmpty()) {
            tvEmailPerfil.setText(emailUsuario);
        } else {
            tvEmailPerfil.setText("Email no disponible");
            btnCambiarPass.setEnabled(false);
            btnEliminarCuenta.setEnabled(false);
        }

        // Configura los botones (Volver, Cambiar Pass, Eliminar).
        btnVolverPerfil.setOnClickListener(v -> {
            finish();
        });

        btnCambiarPass.setOnClickListener(v -> {
            cambiarContraseña();
        });

        btnEliminarCuenta.setOnClickListener(v -> {
            mostrarDialogoDeConfirmacion();
        });
    }

    // Valida la nueva contraseña y la actualiza en la BD.
    private void cambiarContraseña() {
        String nuevaPass = etNuevaPassword.getText().toString().trim();

        if (TextUtils.isEmpty(nuevaPass) || nuevaPass.length() < 6) {
            etNuevaPassword.setError("Mínimo 6 caracteres");
            return;
        }

        boolean ok = adminDB.actualizarContraseña(emailUsuario, nuevaPass);

        // Si se cambia bien, completa la misión de perfil.
        if (ok) {
            missionManager.completeProfileMission();
            Toast.makeText(this, "Contraseña actualizada. ¡Misión completada!", Toast.LENGTH_SHORT).show();
            etNuevaPassword.setText("");
        } else {
            Toast.makeText(this, "Error al actualizar la contraseña", Toast.LENGTH_SHORT).show();
        }
    }

    // Muestra una alerta antes de eliminar la cuenta.
    private void mostrarDialogoDeConfirmacion() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Cuenta")
                .setMessage("¿Estás seguro de que deseas eliminar tu cuenta? Esta acción no se puede deshacer.")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("ELIMINAR", (dialog, which) -> {
                    eliminarLaCuenta();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    // Elimina el usuario de la BD y regresa al Login.
    private void eliminarLaCuenta() {
        boolean ok = adminDB.eliminarUsuario(emailUsuario);

        if (ok) {
            Toast.makeText(this, "Cuenta eliminada", Toast.LENGTH_SHORT).show();

            // Regresa al Login y limpia el historial de actividades.
            Intent i = new Intent(PerfilActivity.this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        } else {
            Toast.makeText(this, "Error al eliminar la cuenta", Toast.LENGTH_SHORT).show();
        }
    }
}