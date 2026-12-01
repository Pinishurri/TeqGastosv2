package com.duoc.teqgastos.util

import com.duoc.teqgastos.DatosDePrueba
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportadorErpTest {

    @Test
    fun `csv tiene encabezado y una linea por gasto separada por punto y coma`() {
        val gastos = listOf(DatosDePrueba.gasto(1, "APROBADO"), DatosDePrueba.gasto(2, "PAGADO"))

        val csv = ExportadorErp.aCsv(gastos)
        val lineas = csv.lines()

        assertEquals(3, lineas.size)
        assertEquals(ExportadorErp.ENCABEZADO_CSV, lineas[0])
        assertTrue(lineas[1].startsWith("1;2026-11-30;tecnico;Peaje"))
        assertTrue(lineas[2].endsWith(";PAGADO"))
    }

    @Test
    fun `un punto y coma dentro de un texto no rompe las columnas`() {
        val gasto = DatosDePrueba.gasto(1).copy(categoria = "Peaje;Ruta 5")

        val linea = ExportadorErp.aCsv(listOf(gasto)).lines()[1]

        assertEquals(10, linea.split(";").size)
    }

    @Test
    fun `json contiene los campos del gasto`() {
        val json = ExportadorErp.aJson(listOf(DatosDePrueba.gasto(7, "APROBADO")))

        assertTrue(json.contains("\"id\": 7"))
        assertTrue(json.contains("\"estado\": \"APROBADO\""))
    }
}
