package com.duoc.teqgastos.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Respuesta de la API externa https://mindicador.cl/api
 * (trae muchos indicadores; solo mapeamos los que usamos: UF y dolar).
 */
data class IndicadoresDto(
    val uf: IndicadorDto?,
    val dolar: IndicadorDto?
)

data class IndicadorDto(
    val codigo: String,
    val nombre: String,
    @SerializedName("unidad_medida") val unidadMedida: String,
    val fecha: String,
    val valor: Double
)
