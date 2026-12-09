package com.campuslands.tienda.exception;

/**
 * Base de las excepciones de negocio de la tienda. Es verificada (checked) para que
 * quien llame a los servicios esté obligado a manejar estos casos.
 */
public abstract class TiendaException extends Exception {

    protected TiendaException(String mensaje) {
        super(mensaje);
    }
}
