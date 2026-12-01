package com.duoc.teqgastos.catalogo.dto;

import jakarta.validation.constraints.NotBlank;

public record CentroCostoRequest(
        @NotBlank(message = "El codigo es obligatorio") String codigo,
        @NotBlank(message = "El nombre es obligatorio") String nombre
) {
}
