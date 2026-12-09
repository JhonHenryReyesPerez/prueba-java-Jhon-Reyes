package com.campuslands.tienda.exception;

/** Se lanza al intentar registrar un producto con un código que ya existe. */
public class ProductoDuplicadoException extends TiendaException {

    public ProductoDuplicadoException(String codigo) {
        super("Ya existe un producto con el código " + codigo);
    }
}
