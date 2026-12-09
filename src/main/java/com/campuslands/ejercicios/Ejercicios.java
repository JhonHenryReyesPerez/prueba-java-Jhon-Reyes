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
 * Parte 1: ejercicios de lógica. Cada ejercicio es un método estático
 * y el {@code main} los prueba con los datos de ejemplo del enunciado.
 */
public class Ejercicios {

    public static void main(String[] args) {
        System.out.println("1.1 Estadísticas de un arreglo");
        System.out.println("    [4, 9, 2, 7, 10] -> " + estadisticas(new int[]{4, 9, 2, 7, 10}));

        System.out.println("1.2 Palíndromo");
        System.out.println("    \"Anita lava la tina\" -> " + esPalindromo("Anita lava la tina"));
        System.out.println("    \"Java\" -> " + esPalindromo("Java"));

        System.out.println("1.3 Contador de palabras");
        System.out.println("    \"El perro y el gato\" -> " + contarPalabras("El perro y el gato"));

        System.out.println("1.4 Eliminar duplicados");
        System.out.println("    [3, 1, 3, 2, 1, 5] -> "
                + Arrays.toString(eliminarDuplicados(new int[]{3, 1, 3, 2, 1, 5})));

        System.out.println("1.5 Validar contraseña");
        System.out.println("    \"campus2026\" -> " + validarContrasena("campus2026"));
        System.out.println("    \"Campus2026\" -> " + validarContrasena("Campus2026"));
    }

    /**
     * 1.1 Calcula mayor, menor, promedio y cantidad de pares recorriendo el arreglo
     * una sola vez (sin streams ni Arrays.sort, como pide el enunciado).
     *
     * @return el resumen listo para mostrar, p. ej. "Mayor: 10 | Menor: 2 | Promedio: 6.40 | Pares: 3"
     * @throws IllegalArgumentException si el arreglo es nulo o vacío
     */
    public static String estadisticas(int[] numeros) {
        if (numeros == null || numeros.length == 0) {
            throw new IllegalArgumentException("El arreglo no puede estar vacío");
        }
        int mayor = numeros[0];
        int menor = numeros[0];
        int pares = 0;
        long suma = 0; // long para no desbordar con muchos enteros grandes

        for (int n : numeros) {
            if (n > mayor) mayor = n;
            if (n < menor) menor = n;
            if (n % 2 == 0) pares++;
            suma += n;
        }
        double promedio = (double) suma / numeros.length;
        // Locale.US para que el promedio use punto decimal (6.40) como en el enunciado
        return String.format(Locale.US, "Mayor: %d | Menor: %d | Promedio: %.2f | Pares: %d",
                mayor, menor, promedio, pares);
    }

    /**
     * 1.2 Indica si el texto se lee igual en ambos sentidos, ignorando mayúsculas y espacios.
     * Compara con dos índices que avanzan desde los extremos hacia el centro.
     */
    public static boolean esPalindromo(String texto) {
        if (texto == null) return false;
        String limpio = texto.replaceAll("\\s+", "").toLowerCase();

        int izquierda = 0;
        int derecha = limpio.length() - 1;
        while (izquierda < derecha) {
            if (limpio.charAt(izquierda) != limpio.charAt(derecha)) return false;
            izquierda++;
            derecha--;
        }
        return true;
    }

    /**
     * 1.3 Cuenta cuántas veces aparece cada palabra, sin distinguir mayúsculas.
     * Se ignoran los signos de puntuación. Usa LinkedHashMap para conservar el orden
     * de aparición, igual que en el ejemplo del enunciado.
     */
    public static Map<String, Integer> contarPalabras(String texto) {
        Map<String, Integer> conteo = new LinkedHashMap<>();
        if (texto == null) return conteo;

        String limpio = texto.toLowerCase().replaceAll("[^\\p{L}\\p{N}\\s]", " ");
        for (String palabra : limpio.trim().split("\\s+")) {
            if (!palabra.isEmpty()) {
                conteo.merge(palabra, 1, Integer::sum);
            }
        }
        return conteo;
    }

    /**
     * 1.4 Devuelve un arreglo nuevo sin repetidos, en el orden de primera aparición.
     * LinkedHashSet descarta duplicados y mantiene el orden de inserción.
     */
    public static int[] eliminarDuplicados(int[] numeros) {
        if (numeros == null) return new int[0];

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

    /**
     * 1.5 Valida que la contraseña tenga mínimo 8 caracteres, una mayúscula,
     * una minúscula y un número.
     *
     * @return "Válida", o "No válida: ..." con todas las reglas que no cumple
     */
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

        List<String> errores = new ArrayList<>();
        if (valor.length() < 8) errores.add("debe tener mínimo 8 caracteres");
        if (!tieneMayuscula) errores.add("falta una letra mayúscula");
        if (!tieneMinuscula) errores.add("falta una letra minúscula");
        if (!tieneNumero) errores.add("falta un número");

        return errores.isEmpty() ? "Válida" : "No válida: " + String.join(", ", errores);
    }
}
