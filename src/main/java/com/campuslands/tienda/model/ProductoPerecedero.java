package com.campuslands.tienda.model;

import java.time.LocalDate;

/** Producto con fecha de vencimiento (Parte 3: herencia). */
public class ProductoPerecedero extends Producto {

    private final LocalDate fechaVencimiento;

    public ProductoPerecedero(String codigo, String nombre, Categoria categoria,
                              double precio, int stock, LocalDate fechaVencimiento) {
        super(codigo, nombre, categoria, precio, stock);
        if (fechaVencimiento == null) {
            throw new IllegalArgumentException("La fecha de vencimiento es obligatoria");
        }
        this.fechaVencimiento = fechaVencimiento;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    /**
     * Indica si vence entre {@code hoy} y {@code hoy + dias}, ambos incluidos.
     * Recibe la fecha de hoy como parámetro para poder probarlo sin depender del reloj.
     */
    public boolean venceEnLosProximos(int dias, LocalDate hoy) {
        return !fechaVencimiento.isBefore(hoy) && !fechaVencimiento.isAfter(hoy.plusDays(dias));
    }

    @Override
    public String toString() {
        return super.toString() + " | Vence: " + fechaVencimiento;
    }
}
