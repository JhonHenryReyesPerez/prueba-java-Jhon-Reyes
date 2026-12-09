package com.campuslands.tienda.model;

import com.campuslands.tienda.util.Formato;

/**
 * Producto del inventario.
 * <p>
 * Código, nombre y categoría no cambian después de crearse (identifican al producto);
 * precio y stock sí, por eso solo ellos tienen setter. Toda modificación se valida.
 */
public class Producto {

    private final String codigo;
    private final String nombre;
    private final Categoria categoria;
    private double precio;
    private int stock;

    /**
     * @throws IllegalArgumentException si código o nombre están vacíos, falta la categoría,
     *                                  el precio no es mayor que 0 o el stock es negativo
     */
    public Producto(String codigo, String nombre, Categoria categoria, double precio, int stock) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        if (categoria == null) {
            throw new IllegalArgumentException("La categoría es obligatoria");
        }
        validarPrecio(precio);
        validarStock(stock);

        this.codigo = normalizarCodigo(codigo);
        this.nombre = nombre.trim();
        this.categoria = categoria;
        this.precio = precio;
        this.stock = stock;
    }

    /** Lleva el código a mayúsculas y sin espacios, para que "p001" y "P001" sean el mismo. */
    public static String normalizarCodigo(String codigo) {
        return codigo == null ? "" : codigo.trim().toUpperCase();
    }

    private static void validarPrecio(double precio) {
        if (!(precio > 0)) { // también descarta NaN
            throw new IllegalArgumentException("El precio debe ser mayor que 0");
        }
    }

    private static void validarStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        validarPrecio(precio);
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        validarStock(stock);
        this.stock = stock;
    }

    @Override
    public String toString() {
        return String.format("%-5s | %-20s | %-10s | %10s | Stock: %d",
                codigo, nombre, categoria, Formato.moneda(precio), stock);
    }
}
