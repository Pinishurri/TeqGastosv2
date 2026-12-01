package com.duoc.teqgastos.catalogo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Datos que llegan en el body para crear o editar una categoria. */
public record CategoriaRequest(
        @NotBlank(message = "El nombre es obligatorio") String nombre,
        @NotNull(message = "El tope es obligatorio") @Positive(message = "El tope debe ser mayor a 0") Long tope,
        Boolean requiereBoleta
) {
}
