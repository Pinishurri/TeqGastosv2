package com.duoc.teqgastos.gastos.dto;

import jakarta.validation.constraints.NotBlank;

/** Body para aprobar, observar, rechazar o pagar un gasto. */
public record CambioEstadoRequest(
        @NotBlank(message = "El estado es obligatorio") String estado,
        @NotBlank(message = "El revisor es obligatorio") String revisor,
        String comentario
) {
}
