package com.devst.app;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

// Actividad para registrar nuevos usuarios.
public class RegistroActivity extends AppCompatActivity {

    // Vistas y helper de base de datos
    private EditText etEmailRegistro, etPasswordRegistro;
    private Button btnRegistrar;
    private TextView tvVolverLogin;
    private UserDatabaseHelper adminDB;

    // Se ejecuta al crear la actividad e inicializa las vistas.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        etEmailRegistro = findViewById(R.id.etEmailRegistro);
        etPasswordRegistro = findViewById(R.id.etPasswordRegistro);
        btnRegistrar = findViewById(R.id.btnRegistrar);
        tvVolverLogin = findViewById(R.id.tvVolverLogin);

        adminDB = new UserDatabaseHelper(this);

        // Configura los botones de registrar y volver.
        btnRegistrar.setOnClickListener(v -> registrarUsuario());

        tvVolverLogin.setOnClickListener(v -> {
            finish(); // Cierra esta actividad y vuelve al Login
        });
    }

    // Valida los datos y los inserta en la base de datos.
    private void registrarUsuario() {
        String email = etEmailRegistro.getText().toString().trim();
        String password = etPasswordRegistro.getText().toString().trim();

        // Validaciones de los campos.
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmailRegistro.setError("Correo inválido");
            return;
        }
        if (TextUtils.isEmpty(password) || password.length() < 6) {
            etPasswordRegistro.setError("Mínimo 6 caracteres");
            return;
        }

        // Intenta registrar al usuario en la BD.
        boolean registrado = adminDB.registrarUsuario(email, password);

        if (registrado) {
            Toast.makeText(this, "Usuario registrado con éxito", Toast.LENGTH_SHORT).show();
            finish(); // Vuelve al Login
        } else {
            Toast.makeText(this, "Error al registrar: el correo ya existe", Toast.LENGTH_SHORT).show();
        }
    }
}