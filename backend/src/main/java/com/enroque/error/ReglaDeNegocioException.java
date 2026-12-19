package com.enroque.error;

/** Se rompe una regla de negocio, por ejemplo un pedido duplicado (409). */
public class ReglaDeNegocioException extends RuntimeException {

    public ReglaDeNegocioException(String mensaje) {
        super(mensaje);
    }
}
