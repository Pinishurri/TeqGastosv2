package com.duoc.teqgastos.gastos.exception;

/** Se transforma en HTTP 400. */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
