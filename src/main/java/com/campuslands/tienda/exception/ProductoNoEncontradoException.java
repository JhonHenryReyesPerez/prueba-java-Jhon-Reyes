package com.campuslands.tienda.exception;

public class ProductoNoEncontradoException extends TiendaException {

    public ProductoNoEncontradoException(String codigo) {
        super("No existe un producto con el código " + codigo);
    }
}
