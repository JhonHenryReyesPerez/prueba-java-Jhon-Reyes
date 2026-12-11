package com.campuslands.tienda.exception;

public class StockInsuficienteException extends TiendaException {

    public StockInsuficienteException(String nombreProducto, int disponible, int solicitado) {
        super("Stock insuficiente para " + nombreProducto
                + ": disponible " + disponible + ", solicitado " + solicitado);
    }
}
