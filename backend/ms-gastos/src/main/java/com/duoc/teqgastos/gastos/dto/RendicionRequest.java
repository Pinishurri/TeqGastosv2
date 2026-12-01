package com.duoc.teqgastos.gastos.dto;

import jakarta.validation.constraints.NotBlank;

public record RendicionRequest(
        @NotBlank(message = "El nombre de la rendición es obligatorio") String nombre,
        @NotBlank(message = "El centro de costo es obligatorio") String centroCosto,
        @NotBlank(message = "El origen de fondos es obligatorio") String origenFondo,
        @NotBlank(message = "El técnico es obligatorio") String tecnico
) {
}
