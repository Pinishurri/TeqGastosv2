package com.duoc.teqgastos.gastos.exception;

/** Se transforma en HTTP 409 (Conflict): RF2.2 deteccion de duplicados. */
public class GastoDuplicadoException extends RuntimeException {
    public GastoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
