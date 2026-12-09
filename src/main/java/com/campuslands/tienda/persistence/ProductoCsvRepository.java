package com.campuslands.tienda.persistence;

import com.campuslands.tienda.model.Categoria;
import com.campuslands.tienda.model.Producto;
import com.campuslands.tienda.model.ProductoPerecedero;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Guarda y carga los productos en un archivo CSV (Parte 3).
 * <p>
 * Formato: {@code codigo;nombre;categoria;precio;stock;fechaVencimiento}.
 * Se usa ';' como separador porque los nombres pueden llevar coma ("Gaseosa 1,5 L").
 * La fecha va vacía si el producto no es perecedero.
 */
public class ProductoCsvRepository {

    private static final String SEPARADOR = ";";
    private static final String ENCABEZADO = "codigo;nombre;categoria;precio;stock;fechaVencimiento";

    private final Path archivo;

    public ProductoCsvRepository(Path archivo) {
        this.archivo = archivo;
    }

    public Path getArchivo() {
        return archivo;
    }

    public boolean existe() {
        return Files.exists(archivo);
    }

    public void guardar(Collection<Producto> productos) throws IOException {
        List<String> lineas = new ArrayList<>();
        lineas.add(ENCABEZADO);
        for (Producto producto : productos) {
            lineas.add(aLinea(producto));
        }
        Files.write(archivo, lineas, StandardCharsets.UTF_8);
    }

    /** @throws IOException si no se puede leer o alguna línea tiene un formato inválido */
    public List<Producto> cargar() throws IOException {
        List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        if (lineas.isEmpty() || !lineas.get(0).trim().equals(ENCABEZADO)) {
            throw new IOException("el archivo no tiene el encabezado esperado: " + ENCABEZADO);
        }
        List<Producto> productos = new ArrayList<>();
        for (int i = 1; i < lineas.size(); i++) { // i = 1: se salta el encabezado
            String linea = lineas.get(i);
            if (linea.isBlank()) continue;
            try {
                productos.add(desdeLinea(linea));
            } catch (RuntimeException e) {
                throw new IOException("Línea " + (i + 1) + " inválida (" + e.getMessage() + ")", e);
            }
        }
        return productos;
    }

    private String aLinea(Producto p) {
        String fecha = p instanceof ProductoPerecedero perecedero
                ? perecedero.getFechaVencimiento().toString()
                : "";
        // El nombre no puede contener el separador; se reemplaza para no romper el archivo
        return String.join(SEPARADOR, p.getCodigo(), p.getNombre().replace(SEPARADOR, ","),
                p.getCategoria().name(), String.valueOf(p.getPrecio()), String.valueOf(p.getStock()), fecha);
    }

    private Producto desdeLinea(String linea) {
        String[] campos = linea.split(SEPARADOR, -1); // -1 conserva la fecha vacía del final
        if (campos.length != 6) {
            throw new IllegalArgumentException("se esperaban 6 campos y hay " + campos.length);
        }
        String codigo = campos[0];
        String nombre = campos[1];
        Categoria categoria = Categoria.valueOf(campos[2].trim());
        double precio = Double.parseDouble(campos[3].trim());
        int stock = Integer.parseInt(campos[4].trim());

        if (campos[5].isBlank()) {
            return new Producto(codigo, nombre, categoria, precio, stock);
        }
        return new ProductoPerecedero(codigo, nombre, categoria, precio, stock, LocalDate.parse(campos[5].trim()));
    }
}
