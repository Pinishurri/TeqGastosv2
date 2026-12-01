package com.duoc.teqgastos.data.repository

import com.duoc.teqgastos.data.remote.MindicadorApiService

data class Indicadores(val valorUf: Double, val valorDolar: Double, val fecha: String)

interface IndicadorRepository {
    suspend fun obtenerIndicadores(): Resultado<Indicadores>
}

// API externa mindicador.cl, solo sacamos la UF y el dolar
class IndicadorRepositoryImpl(private val api: MindicadorApiService) : IndicadorRepository {

    override suspend fun obtenerIndicadores(): Resultado<Indicadores> {
        val resultado = ejecutarLlamada { api.obtenerIndicadores() }
        if (resultado is Resultado.Error) {
            return resultado
        }
        val datos = (resultado as Resultado.Exito).datos
        val uf = datos.uf
        val dolar = datos.dolar
        if (uf == null || dolar == null) {
            return Resultado.Error("mindicador.cl no devolvió UF o dólar")
        }
        // la fecha viene "2026-12-01T03:00:00.000Z", dejo solo la parte del dia
        return Resultado.Exito(Indicadores(uf.valor, dolar.valor, uf.fecha.take(10)))
    }
}
