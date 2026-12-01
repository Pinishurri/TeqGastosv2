package com.duoc.teqgastos.gastos.dto;

/** Lo que nos responde ms-catalogo al pedir una categoria. */
public record CategoriaDto(Long id, String nombre, Long tope, boolean requiereBoleta) {
}
