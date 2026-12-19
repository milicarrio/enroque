package com.enroque.error;

/** El usuario no puede hacer esta acción (403). */
public class SinPermisoException extends RuntimeException {

    public SinPermisoException(String mensaje) {
        super(mensaje);
    }
}
