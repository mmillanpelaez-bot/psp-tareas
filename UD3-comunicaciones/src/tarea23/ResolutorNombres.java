package tarea23;

import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Scanner;

public class ResolutorNombres {

    public static void main(String[] args) {
        mostrarInfoEquipoLocal();

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("\nIntroduce un nombre de dominio (o escribe 'salir' para terminar): ");
                String entrada = scanner.nextLine().trim();

                if (entrada.equalsIgnoreCase("salir")) {
                    System.out.println("Programa finalizado.");
                    break;
                }

                if (entrada.isEmpty()) {
                    System.out.println("Por favor, introduce un dominio válido.");
                    continue;
                }

                resolverDominio(entrada);
            }
        }
    }

    private static void mostrarInfoEquipoLocal() {
        try {
            InetAddress equipoLocal = InetAddress.getLocalHost();
            System.out.println("=== INFORMACIÓN DEL EQUIPO LOCAL ===");
            System.out.println("Nombre del equipo: " + equipoLocal.getHostName());
            System.out.println("Dirección IP: " + equipoLocal.getHostAddress());
            System.out.println("====================================");
        } catch (UnknownHostException e) {
            System.out.println("No se pudo obtener la información del equipo local: " + e.getMessage());
        }
    }

    private static void resolverDominio(String dominio) {
        try {
            InetAddress[] direcciones = InetAddress.getAllByName(dominio);
            System.out.println("Direcciones IP encontradas para '" + dominio + "':");

            for (InetAddress dir : direcciones) {
                String tipoIp = obtenerTipoIp(dir);
                System.out.println("  - [" + tipoIp + "] " + dir.getHostAddress());
            }
        } catch (UnknownHostException e) {
            System.out.println("Error: No se ha podido resolver el dominio '" + dominio + "' (Host desconocido).");
        }
    }

    private static String obtenerTipoIp(InetAddress direccion) {
        if (direccion instanceof Inet4Address) {
            return "IPv4";
        } else if (direccion instanceof Inet6Address) {
            return "IPv6";
        }
        return "Desconocido";
    }
}