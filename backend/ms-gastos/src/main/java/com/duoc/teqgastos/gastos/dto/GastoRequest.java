package com.duoc.teqgastos.gastos.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

/** Body que envia la app para crear (POST) o editar (PUT) un gasto. */
public record GastoRequest(
        @NotNull(message = "La fecha es obligatoria") LocalDate fecha,
        @NotBlank(message = "La categoria es obligatoria") String categoria,
        @NotBlank(message = "El centro de costo es obligatorio") String centroCosto,
        @NotBlank(message = "El RUT del proveedor es obligatorio") String rutProveedor,
        @NotBlank(message = "El folio es obligatorio") String folio,
        @NotNull(message = "El monto es obligatorio") @Positive(message = "El monto debe ser mayor a 0") Long monto,
        String monedaOriginal,
        Double montoOriginal,
        @NotBlank(message = "El origen de fondos es obligatorio") String origenFondo,
        String imagenBoletaUri,
        String observacion,
        @NotBlank(message = "El tecnico es obligatorio") String tecnico,
        Long rendicionId
) {
}
