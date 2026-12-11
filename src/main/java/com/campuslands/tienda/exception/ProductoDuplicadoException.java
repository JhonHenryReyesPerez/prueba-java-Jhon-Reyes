package com.campuslands.tienda.exception;

public class ProductoDuplicadoException extends TiendaException {

    public ProductoDuplicadoException(String codigo) {
        super("Ya existe un producto con el código " + codigo);
    }
}
