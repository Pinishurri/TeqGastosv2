package com.duoc.teqgastos.gastos.model;

// Estados del gasto:
// PENDIENTE -> APROBADO, OBSERVADO o RECHAZADO (lo decide jefatura)
// OBSERVADO -> PENDIENTE (cuando el tecnico lo corrige)
// APROBADO  -> PAGADO (finanzas)
public enum EstadoGasto {
    PENDIENTE,
    OBSERVADO,
    APROBADO,
    RECHAZADO,
    PAGADO;

    public boolean puedeCambiarA(EstadoGasto nuevo) {
        if (this == PENDIENTE) {
            return nuevo == APROBADO || nuevo == OBSERVADO || nuevo == RECHAZADO;
        }
        if (this == OBSERVADO) {
            return nuevo == PENDIENTE;
        }
        if (this == APROBADO) {
            return nuevo == PAGADO;
        }
        return false; // RECHAZADO y PAGADO ya no cambian
    }

    // solo se puede editar o borrar si todavia no lo aprueban
    public boolean esEditable() {
        return this == PENDIENTE || this == OBSERVADO;
    }
}
