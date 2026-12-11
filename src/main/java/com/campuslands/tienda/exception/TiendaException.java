package com.campuslands.tienda.exception;

// Clase base para las excepciones de la tienda. Así en el menú las atrapo todas con un solo catch.
// Es checked (extiende de Exception) para que el compilador obligue a manejarlas.
public abstract class TiendaException extends Exception {

    protected TiendaException(String mensaje) {
        super(mensaje);
    }
}
