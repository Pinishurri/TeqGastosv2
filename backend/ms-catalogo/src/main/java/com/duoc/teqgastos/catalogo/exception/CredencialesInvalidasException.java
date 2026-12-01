package com.duoc.teqgastos.catalogo.exception;

/** Se transforma en HTTP 401. */
public class CredencialesInvalidasException extends RuntimeException {
    public CredencialesInvalidasException() {
        super("Usuario o contrasena incorrectos");
    }
}
