package com.campuslands.tienda.model;

import java.time.LocalDateTime;
import java.util.List;

/** Venta registrada: número consecutivo, fecha y sus detalles. Es inmutable. */
public class Venta {

    private final int numero;
    private final LocalDateTime fecha;
    private final List<DetalleVenta> detalles;

    public Venta(int numero, List<DetalleVenta> detalles) {
        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalArgumentException("La venta debe tener al menos un detalle");
        }
        this.numero = numero;
        this.fecha = LocalDateTime.now();
        this.detalles = List.copyOf(detalles); // copia para que nadie la modifique desde fuera
    }

    public int getNumero() {
        return numero;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public List<DetalleVenta> getDetalles() {
        return detalles;
    }

    public double getTotal() {
        double total = 0;
        for (DetalleVenta detalle : detalles) {
            total += detalle.getSubtotal();
        }
        return total;
    }
}
