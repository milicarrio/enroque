package com.enroque.error;

/** Formato único de todos los errores de la API. */
public record ErrorResponse(int status, String mensaje) {
}
