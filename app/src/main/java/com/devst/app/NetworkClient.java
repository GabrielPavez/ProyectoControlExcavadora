package com.devst.app;

import android.util.Log;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NetworkClient {

    private static final String TAG = "NetworkClient";
    // Usamos un pool de hilos para no bloquear la UI con tareas de red
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    /**
     * Envía un comando de texto al servidor (NodeMCU) en un hilo separado.
     * @param ip La IP del NodeMCU
     * @param port El puerto del servidor en el NodeMCU
     * @param comando El comando de texto a enviar (ej. "MOTOR_FWD")
     */
    public void enviarComando(String ip, int port, String comando) {
        executorService.submit(() -> {
            try (Socket socket = new Socket(ip, port);
                 OutputStream out = socket.getOutputStream();
                 PrintWriter writer = new PrintWriter(out, true)) {

                // Enviamos el comando
                writer.println(comando);
                Log.d(TAG, "Comando enviado: " + comando);

            } catch (Exception e) {
                Log.e(TAG, "Error al enviar comando: " + e.getMessage());
                // Aquí podrías manejar el error (ej. mostrar un Toast)
                // Nota: Para mostrar un Toast, necesitas pasar el Context.
            }
        });
    }
}