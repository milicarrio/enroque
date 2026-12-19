package com.enroque.error;

/** Lo que se pidió no existe (404). */
public class NoEncontradoException extends RuntimeException {

    public NoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
