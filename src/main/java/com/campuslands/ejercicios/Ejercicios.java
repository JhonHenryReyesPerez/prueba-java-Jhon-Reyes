package com.campuslands.ejercicios;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Parte 1 - Ejercicios de lógica.
 * Cada ejercicio es un método estático y el main los prueba con los datos de ejemplo.
 */
public class Ejercicios {

    public static void main(String[] args) {
        System.out.println("=== 1.1 Estadísticas de un arreglo ===");
        System.out.println(estadisticas(new int[]{4, 9, 2, 7, 10}));

        System.out.println("\n=== 1.2 Palíndromo ===");
        System.out.println("\"Anita lava la tina\" -> " + esPalindromo("Anita lava la tina"));
        System.out.println("\"Java\" -> " + esPalindromo("Java"));

        System.out.println("\n=== 1.3 Contador de palabras ===");
        System.out.println(contarPalabras("El perro y el gato"));

        System.out.println("\n=== 1.4 Eliminar duplicados ===");
        System.out.println(Arrays.toString(eliminarDuplicados(new int[]{3, 1, 3, 2, 1, 5})));

        System.out.println("\n=== 1.5 Validar contraseña ===");
        System.out.println("\"campus2026\" -> " + validarContrasena("campus2026"));
        System.out.println("\"Campus2026\" -> " + validarContrasena("Campus2026"));
    }

    // ---------------------------------------------------------------
    // 1.1 Estadísticas de un arreglo (sin streams ni Arrays.sort)
    // ---------------------------------------------------------------
    public static String estadisticas(int[] numeros) {
        if (numeros == null || numeros.length == 0) {
            throw new IllegalArgumentException("El arreglo no puede estar vacío");
        }
        int mayor = numeros[0];
        int menor = numeros[0];
        int pares = 0;
        long suma = 0; // long por si la suma se pasa del rango de int

        for (int n : numeros) {
            if (n > mayor) mayor = n;
            if (n < menor) menor = n;
            if (n % 2 == 0) pares++;
            suma += n;
        }
        double promedio = (double) suma / numeros.length;

        // Locale.US para que salga 6.40 y no 6,40
        return String.format(Locale.US, "Mayor: %d | Menor: %d | Promedio: %.2f | Pares: %d",
                mayor, menor, promedio, pares);
    }

    // ---------------------------------------------------------------
    // 1.2 Palíndromo
    // ---------------------------------------------------------------
    public static boolean esPalindromo(String texto) {
        if (texto == null) return false;
        String limpio = texto.replaceAll("\\s+", "").toLowerCase();

        // comparo el primer caracter con el último y voy cerrando hacia el centro
        int i = 0;
        int j = limpio.length() - 1;
        while (i < j) {
            if (limpio.charAt(i) != limpio.charAt(j)) return false;
            i++;
            j--;
        }
        return true;
    }

    // ---------------------------------------------------------------
    // 1.3 Contador de palabras
    // ---------------------------------------------------------------
    public static Map<String, Integer> contarPalabras(String texto) {
        // LinkedHashMap para que las palabras salgan en el orden en que aparecen
        Map<String, Integer> conteo = new LinkedHashMap<>();
        if (texto == null) return conteo;

        // quito signos de puntuación para que "gato." y "gato" cuenten igual
        String limpio = texto.toLowerCase().replaceAll("[^\\p{L}\\p{N}\\s]", " ");
        for (String palabra : limpio.trim().split("\\s+")) {
            if (!palabra.isEmpty()) {
                conteo.merge(palabra, 1, Integer::sum);
            }
        }
        return conteo;
    }

    // ---------------------------------------------------------------
    // 1.4 Eliminar duplicados
    // ---------------------------------------------------------------
    public static int[] eliminarDuplicados(int[] numeros) {
        if (numeros == null) return new int[0];

        // el Set no deja repetir y el Linked conserva el orden de llegada
        Set<Integer> unicos = new LinkedHashSet<>();
        for (int n : numeros) {
            unicos.add(n);
        }

        int[] resultado = new int[unicos.size()];
        int i = 0;
        for (int n : unicos) {
            resultado[i++] = n;
        }
        return resultado;
    }

    // ---------------------------------------------------------------
    // 1.5 Validar contraseña
    // Mínimo 8 caracteres, una mayúscula, una minúscula y un número.
    // ---------------------------------------------------------------
    public static String validarContrasena(String contrasena) {
        String valor = contrasena == null ? "" : contrasena;
        boolean tieneMayuscula = false;
        boolean tieneMinuscula = false;
        boolean tieneNumero = false;

        for (char c : valor.toCharArray()) {
            if (Character.isUpperCase(c)) tieneMayuscula = true;
            else if (Character.isLowerCase(c)) tieneMinuscula = true;
            else if (Character.isDigit(c)) tieneNumero = true;
        }

        // junto todas las reglas que fallan para mostrarlas de una vez
        List<String> errores = new ArrayList<>();
        if (valor.length() < 8) errores.add("debe tener mínimo 8 caracteres");
        if (!tieneMayuscula) errores.add("falta una letra mayúscula");
        if (!tieneMinuscula) errores.add("falta una letra minúscula");
        if (!tieneNumero) errores.add("falta un número");

        return errores.isEmpty() ? "Válida" : "No válida: " + String.join(", ", errores);
    }
}
