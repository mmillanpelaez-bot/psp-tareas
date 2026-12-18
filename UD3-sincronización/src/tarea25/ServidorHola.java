package tarea25;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ServidorHola {

    private static final int PUERTO = 6666;
    private static final int NUM_MENSAJES = 3;

    public static void main(String[] args) {
        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("Servidor escuchando en el puerto " + PUERTO + "...");

            try (Socket cliente = servidor.accept();
                 BufferedReader entrada = new BufferedReader(
                         new InputStreamReader(cliente.getInputStream(), StandardCharsets.UTF_8));
                 PrintWriter salida = new PrintWriter(
                         new OutputStreamWriter(cliente.getOutputStream(), StandardCharsets.UTF_8), true)) {

                System.out.println("Conectado desde " + cliente.getInetAddress() + ":" + cliente.getPort());

                String[] respuestas = {
                        "Hola, cliente. Mensaje 1 recibido.",
                        "Perfecto, he recibido tu segundo mensaje.",
                        "Recibido el tercero. ¡Hasta luego!"
                };

                for (int i = 0; i < NUM_MENSAJES; i++) {
                    String mensajeCliente = entrada.readLine();
                    if (mensajeCliente == null) {
                        System.out.println("El cliente cerró la conexión antes de terminar.");
                        break;
                    }
                    System.out.println("Cliente dice (" + (i + 1) + "): " + mensajeCliente);
                    salida.println(respuestas[i]);
                }
            }
        } catch (IOException e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        }
    }
}