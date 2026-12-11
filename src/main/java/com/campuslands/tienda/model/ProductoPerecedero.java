package com.campuslands.tienda.model;

import java.time.LocalDate;

// Parte 3 - herencia: un producto normal pero con fecha de vencimiento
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

    // true si vence entre hoy y hoy + dias (incluidos). Los que ya vencieron no cuentan.
    // Recibe "hoy" como parámetro para poder probarlo con una fecha fija.
    public boolean venceEnLosProximos(int dias, LocalDate hoy) {
        return !fechaVencimiento.isBefore(hoy) && !fechaVencimiento.isAfter(hoy.plusDays(dias));
    }

    @Override
    public String toString() {
        return super.toString() + " | Vence: " + fechaVencimiento;
    }
}
