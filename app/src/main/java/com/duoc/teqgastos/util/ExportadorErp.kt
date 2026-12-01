package com.duoc.teqgastos.util

import com.duoc.teqgastos.data.remote.dto.GastoDto
import com.google.gson.GsonBuilder

/** RF3.3: genera el archivo batch para el ERP en CSV o JSON. */
object ExportadorErp {

    const val ENCABEZADO_CSV =
        "id;fecha;tecnico;categoria;centroCosto;rutProveedor;folio;monto;origenFondo;estado"

    fun aCsv(gastos: List<GastoDto>): String {
        val lineas = gastos.map { g ->
            listOf(
                g.id.toString(), g.fecha, g.tecnico, g.categoria, g.centroCosto,
                g.rutProveedor, g.folio, g.monto.toString(), g.origenFondo, g.estado
            ).joinToString(";") { it.replace(";", ",") }
        }
        return (listOf(ENCABEZADO_CSV) + lineas).joinToString("\n")
    }

    fun aJson(gastos: List<GastoDto>): String =
        GsonBuilder().setPrettyPrinting().create().toJson(gastos)
}
