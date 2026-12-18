package tarea24;

import java.io.IOException;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class ResolutorPremium {

    private static final String RUTA_FICHERO = "dominios.txt";
    private static final int NUM_HILOS = 10;

    public static void main(String[] args) {
        mostrarInfoEquipoLocal();

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n--- MENÚ RESOLUTOR PREMIUM ---");
                System.out.println("1. Modo interactivo (consulta manual)");
                System.out.println("2. Modo lote (secuencial desde " + RUTA_FICHERO + ")");
                System.out.println("3. Modo lote concurrente (ExecutorService)");
                System.out.println("4. Comparativa directa (Secuencial vs Concurrente)");
                System.out.println("Escribe 'salir' para terminar.");
                System.out.print("Elige una opción: ");

                String opcion = scanner.nextLine().trim();

                if (opcion.equalsIgnoreCase("salir")) {
                    System.out.println("Programa finalizado.");
                    break;
                }

                switch (opcion) {
                    case "1" -> ejecutarModoInteractivo(scanner);
                    case "2" -> ejecutarModoLoteSecuencial();
                    case "3" -> ejecutarModoLoteConcurrente();
                    case "4" -> ejecutarComparativa();
                    default -> System.out.println("Opción no válida. Introduce 1, 2, 3, 4 o 'salir'.");
                }
            }
        }
    }

    private static void ejecutarModoInteractivo(Scanner scanner) {
        while (true) {
            System.out.print("\nIntroduce un dominio (o 'volver' para ir al menú): ");
            String entrada = scanner.nextLine().trim();

            if (entrada.equalsIgnoreCase("volver")) {
                break;
            }
            if (entrada.isEmpty()) {
                System.out.println("Por favor, introduce un dominio válido.");
                continue;
            }
            resolverDominio(entrada, true);
        }
    }

    private static long ejecutarModoLoteSecuencial() {
        List<String> dominios = leerDominios();
        if (dominios.isEmpty()) return 0;

        System.out.println("\n[MODO LOTE SECUENCIAL] Resolviendo " + dominios.size() + " dominios...");
        int resueltos = 0;
        int fallidos = 0;

        long inicio = System.nanoTime();

        for (String dominio : dominios) {
            if (resolverDominio(dominio, false)) {
                resueltos++;
            } else {
                fallidos++;
            }
        }

        long duracionMs = (System.nanoTime() - inicio) / 1_000_000;

        System.out.println("--- Resultados Secuencial ---");
        System.out.println("Resueltos: " + resueltos + " | Fallidos: " + fallidos);
        System.out.println("Tiempo total: " + duracionMs + " ms");
        return duracionMs;
    }

    private static long ejecutarModoLoteConcurrente() {
        List<String> dominios = leerDominios();
        if (dominios.isEmpty()) return 0;

        System.out.println("\n[MODO LOTE CONCURRENTE] Resolviendo " + dominios.size() + " dominios con " + NUM_HILOS + " hilos...");
        AtomicInteger resueltos = new AtomicInteger(0);
        AtomicInteger fallidos = new AtomicInteger(0);

        ExecutorService executor = Executors.newFixedThreadPool(NUM_HILOS);
        long inicio = System.nanoTime();

        for (String dominio : dominios) {
            executor.submit(() -> {
                if (resolverDominio(dominio, false)) {
                    resueltos.incrementAndGet();
                } else {
                    fallidos.incrementAndGet();
                }
            });
        }

        executor.shutdown();
        try {
            if (!executor.awaitTermination(1, TimeUnit.MINUTES)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        long duracionMs = (System.nanoTime() - inicio) / 1_000_000;

        System.out.println("--- Resultados Concurrente ---");
        System.out.println("Resueltos: " + resueltos.get() + " | Fallidos: " + fallidos.get());
        System.out.println("Tiempo total: " + duracionMs + " ms");
        return duracionMs;
    }

    private static void ejecutarComparativa() {
        long tiempoSecuencial = ejecutarModoLoteSecuencial();
        long tiempoConcurrente = ejecutarModoLoteConcurrente();

        if (tiempoSecuencial > 0 && tiempoConcurrente > 0) {
            double mejora = (double) tiempoSecuencial / tiempoConcurrente;
            System.out.printf("\n=== COMPARATIVA ===\nSecuencial: %d ms | Concurrente: %d ms\nLa versión concurrente fue %.2fx más rápida.\n",
                    tiempoSecuencial, tiempoConcurrente, mejora);
        }
    }

    private static List<String> leerDominios() {
        try (InputStream is = ResolutorPremium.class.getResourceAsStream(RUTA_FICHERO)) {
            if (is == null) {
                System.out.println("Error: No se encuentra '" + RUTA_FICHERO + "' junto a " + ResolutorPremium.class.getSimpleName() + ".java");
                return List.of();
            }

            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                return br.lines()
                        .map(String::trim)
                        .filter(linea -> !linea.isEmpty() && !linea.startsWith("#"))
                        .collect(Collectors.toList());
            }
        } catch (IOException e) {
            System.out.println("Error leyendo el fichero: " + e.getMessage());
            return List.of();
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

    private static boolean resolverDominio(String dominio, boolean mostrarDetalle) {
        try {
            InetAddress[] direcciones = InetAddress.getAllByName(dominio);
            if (mostrarDetalle) {
                System.out.println("Direcciones IP encontradas para '" + dominio + "':");
                for (InetAddress dir : direcciones) {
                    System.out.println("  - [" + obtenerTipoIp(dir) + "] " + dir.getHostAddress());
                }
            }
            return true;
        } catch (UnknownHostException e) {
            if (mostrarDetalle) {
                System.out.println("Error: No se ha podido resolver el dominio '" + dominio + "' (Host desconocido).");
            }
            return false;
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