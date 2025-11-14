package com.devst.app;

import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.List;

// Actividad para administradores. Muestra una lista de todos los usuarios.
public class AdminUsersActivity extends AppCompatActivity {

    // Vistas y helper de BD.
    private ListView lvUsuarios;
    private UserDatabaseHelper adminDB;
    private ArrayAdapter<String> adapter;
    private List<String> userEmailList;

    // Se ejecuta al crear la actividad.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_users);

        Toolbar toolbar = findViewById(R.id.toolbar_admin);
        lvUsuarios = findViewById(R.id.lvUsuarios);

        adminDB = new UserDatabaseHelper(this);

        toolbar.setNavigationOnClickListener(v -> finish());

        // Configura el listener de la lista (clic en un usuario).
        lvUsuarios.setOnItemClickListener((parent, view, position, id) -> {
            String emailSeleccionado = userEmailList.get(position);
            mostrarDialogoDeOpciones(emailSeleccionado);
        });
    }

    // Se llama al volver a la app, recarga la lista.
    @Override
    protected void onResume() {
        super.onResume();
        cargarListaDeUsuarios();
    }

    // Obtiene los correos de la BD y los pone en la lista.
    private void cargarListaDeUsuarios() {
        userEmailList = adminDB.getAllUserEmails();
        // Usa un layout custom para que el texto sea blanco.
        adapter = new ArrayAdapter<>(this, R.layout.list_item_user, userEmailList);
        lvUsuarios.setAdapter(adapter);
    }

    // Muestra el menú (Editar, Eliminar) al hacer clic.
    private void mostrarDialogoDeOpciones(String email) {
        final CharSequence[] opciones = {"Editar Contraseña", "Eliminar Cuenta", "Cancelar"};

        new AlertDialog.Builder(this)
                .setTitle("Acciones para: " + email)
                .setItems(opciones, (dialog, item) -> {
                    if (opciones[item].equals("Editar Contraseña")) {
                        mostrarDialogoEditar(email);
                    } else if (opciones[item].equals("Eliminar Cuenta")) {
                        mostrarDialogoEliminar(email);
                    } else if (opciones[item].equals("Cancelar")) {
                        dialog.dismiss();
                    }
                })
                .show();
    }

    // Pide la nueva contraseña y actualiza la BD.
    private void mostrarDialogoEditar(String email) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Nueva Contraseña para " + email);

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        input.setHint("Mínimo 6 caracteres");
        builder.setView(input);

        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String nuevaPass = input.getText().toString().trim();
            if (TextUtils.isEmpty(nuevaPass) || nuevaPass.length() < 6) {
                Toast.makeText(this, "Contraseña inválida, mínimo 6 caracteres", Toast.LENGTH_SHORT).show();
            } else {
                adminDB.actualizarContraseña(email, nuevaPass);
                Toast.makeText(this, "Contraseña actualizada", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    // Pide confirmación y elimina el usuario de la BD.
    private void mostrarDialogoEliminar(String email) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Cuenta")
                .setMessage("¿Seguro que deseas eliminar a " + email + "?")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("ELIMINAR", (dialog, which) -> {
                    adminDB.eliminarUsuario(email);
                    Toast.makeText(this, "Usuario eliminado", Toast.LENGTH_SHORT).show();
                    cargarListaDeUsuarios(); // Recarga la lista
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}