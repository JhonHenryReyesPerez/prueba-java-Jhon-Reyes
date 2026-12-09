package com.campuslands.tienda.exception;

/** Se lanza cuando se busca un código que no existe en el inventario. */
public class ProductoNoEncontradoException extends TiendaException {

    public ProductoNoEncontradoException(String codigo) {
        super("No existe un producto con el código " + codigo);
    }
}
