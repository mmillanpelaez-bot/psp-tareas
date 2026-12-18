package tarea25;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ConnectException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ClienteHola {

    private static final String HOST = "localhost";
    private static final int PUERTO = 6666;

    public static void main(String[] args) {
        try (Socket socket = new Socket(HOST, PUERTO);
             BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter salida = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {

            String[] mensajes = {
                    "Hola, servidor. Soy el cliente.",
                    "¿Me escuchas bien?",
                    "Genial, este es mi último mensaje. Adiós."
            };

            for (int i = 0; i < mensajes.length; i++) {
                salida.println(mensajes[i]);
                String respuesta = entrada.readLine();
                if (respuesta == null) {
                    System.out.println("El servidor cerró la conexión inesperadamente.");
                    break;
                }
                System.out.println("Servidor (" + (i + 1) + "): " + respuesta);
            }

        } catch (ConnectException e) {
            System.err.println("No hay nadie escuchando en " + HOST + ":" + PUERTO);
        } catch (IOException e) {
            System.err.println("Error en el cliente: " + e.getMessage());
        }
    }
}