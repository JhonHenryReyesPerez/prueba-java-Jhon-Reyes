package com.campuslands.tienda.exception;

/** Se lanza cuando una operación dejaría el stock de un producto en negativo. */
public class StockInsuficienteException extends TiendaException {

    public StockInsuficienteException(String nombreProducto, int disponible, int solicitado) {
        super("Stock insuficiente para " + nombreProducto
                + ": disponible " + disponible + ", solicitado " + solicitado);
    }
}
