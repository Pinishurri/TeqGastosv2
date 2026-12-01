package com.duoc.teqgastos.catalogo.exception;

/** Se transforma en HTTP 400 (datos validos en forma, pero que rompen una regla). */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
