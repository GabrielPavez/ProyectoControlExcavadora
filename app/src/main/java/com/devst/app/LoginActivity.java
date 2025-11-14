package com.devst.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.util.Patterns;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

// Actividad principal, maneja el inicio de sesión del usuario.
public class LoginActivity extends AppCompatActivity {

    // Vistas (campos de texto y botón)
    private EditText edtEmail, edtPass;
    private Button btnLogin;

    // Helpers para la base de datos y misiones
    private UserDatabaseHelper adminDB;
    private MissionManager missionManager;

    // Se ejecuta al crear la actividad.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        // Inicializa las vistas y helpers.
        edtEmail = findViewById(R.id.edtEmail);
        edtPass  = findViewById(R.id.edtPass);
        btnLogin = findViewById(R.id.btnLogin);

        adminDB = new UserDatabaseHelper(this);
        missionManager = new MissionManager(this); // Inicializar

        // Configura los clics de los botones (Login, Crear Cuenta, etc).
        btnLogin.setOnClickListener(v -> intentoInicioSesion());
        findViewById(R.id.tvRecuperarpass).setOnClickListener(v ->
                Toast.makeText(this, "Función pendiente: recuperar contraseña", Toast.LENGTH_SHORT).show());

        findViewById(R.id.tvCrear).setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegistroActivity.class);
            startActivity(intent);
        });
    }

    // Valida los datos y verifica al usuario.
    private void intentoInicioSesion() {
        String email = edtEmail.getText().toString().trim();
        String pass  = edtPass.getText().toString();

        // Validaciones básicas de los campos.
        if (TextUtils.isEmpty(email)) {
            edtEmail.setError("Ingresa tu correo");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Correo inválido");
            return;
        }
        if (TextUtils.isEmpty(pass)) {
            edtPass.setError("Ingresa tu contraseña");
            return;
        }

        // Verifica las credenciales en la base de datos.
        boolean ok = adminDB.verificarUsuario(email, pass);

        // Si el login es correcto, actualiza misiones y va al Home.
        if (ok) {
            Toast.makeText(this, "¡Bienvenido!", Toast.LENGTH_SHORT).show();

            // Actualiza las misiones de Login y Días Consecutivos.
            missionManager.handleLogin();

            // Inicia la siguiente actividad (Home).
            Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
            intent.putExtra("email_usuario", email);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
        }
    }
}