package com.duoc.teqgastos.util

import com.duoc.teqgastos.model.GastoFormState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas de funciones puras: no necesitan mocks porque no dependen de nada externo. */
class ValidacionesTest {

    // ---------- RUT ----------

    @Test
    fun `rut con puntos y guion y digito correcto es valido`() {
        assertTrue(Validaciones.rutValido("76.123.456-0"))
        assertTrue(Validaciones.rutValido("96942400-2"))
    }

    @Test
    fun `rut con digito verificador K es valido en minuscula o mayuscula`() {
        val cuerpo = "10000013"
        assertEquals('K', Validaciones.calcularDigitoVerificador(cuerpo))
        assertTrue(Validaciones.rutValido("10.000.013-k"))
    }

    @Test
    fun `rut con digito verificador incorrecto es invalido`() {
        assertFalse(Validaciones.rutValido("76.123.456-9"))
    }

    @Test
    fun `rut con letras o muy corto es invalido`() {
        assertFalse(Validaciones.rutValido("abc"))
        assertFalse(Validaciones.rutValido("12-3"))
        assertFalse(Validaciones.rutValido(""))
    }

    @Test
    fun `normalizar rut quita puntos y deja guion`() {
        assertEquals("76123456-0", Validaciones.normalizarRut("76.123.456-0"))
        assertEquals("10000013-K", Validaciones.normalizarRut("10000013k"))
    }

    // ---------- Fecha ----------

    @Test
    fun `fecha con formato correcto es valida y una inexistente no`() {
        assertTrue(Validaciones.fechaValida("2026-11-30"))
        assertFalse(Validaciones.fechaValida("2026-02-30"))
        assertFalse(Validaciones.fechaValida("30/11/2026"))
    }

    @Test
    fun `fecha posterior a hoy es futura`() {
        assertTrue(Validaciones.esFechaFutura("2026-12-02", hoy = "2026-12-01"))
        assertFalse(Validaciones.esFechaFutura("2026-12-01", hoy = "2026-12-01"))
    }

    // ---------- Montos y monedas ----------

    @Test
    fun `parsear monto en CLP acepta puntos de miles`() {
        assertEquals(12500.0, Validaciones.parsearMonto("12.500", "CLP")!!, 0.0)
    }

    @Test
    fun `parsear monto en UF acepta coma decimal`() {
        assertEquals(1.5, Validaciones.parsearMonto("1,5", "UF")!!, 0.0)
    }

    @Test
    fun `monto cero negativo o texto devuelve null`() {
        assertNull(Validaciones.parsearMonto("0", "CLP"))
        assertNull(Validaciones.parsearMonto("-500", "CLP"))
        assertNull(Validaciones.parsearMonto("hola", "CLP"))
        assertNull(Validaciones.parsearMonto("", "CLP"))
    }

    @Test
    fun `convertir UF y USD a pesos usa el valor del indicador`() {
        assertEquals(76000L, Validaciones.convertirAClp(2.0, "UF", 38000.0, 950.0))
        assertEquals(9500L, Validaciones.convertirAClp(10.0, "USD", 38000.0, 950.0))
        assertEquals(1000L, Validaciones.convertirAClp(1000.0, "CLP", null, null))
    }

    @Test
    fun `convertir sin indicador disponible devuelve null`() {
        assertNull(Validaciones.convertirAClp(2.0, "UF", null, 950.0))
        assertNull(Validaciones.convertirAClp(2.0, "EUR", 38000.0, 950.0))
    }

    @Test
    fun `folio solo acepta numeros`() {
        assertTrue(Validaciones.folioValido("123456"))
        assertFalse(Validaciones.folioValido("A-12"))
        assertFalse(Validaciones.folioValido(""))
    }

    // ---------- Formulario completo ----------

    private fun formularioValido() = GastoFormState(
        rendicionId = 1,
        fecha = "2026-11-30",
        monto = "5000",
        categoria = "Peaje",
        centroCosto = "CC-101",
        rutProveedor = "96.942.400-2",
        folio = "1234",
        imagenBoletaUri = "content://foto.jpg"
    )

    @Test
    fun `formulario completo y correcto no tiene errores`() {
        val errores = Validaciones.validarGasto(formularioValido(), 5000, 10000, hoy = "2026-12-01")
        assertTrue(errores.isEmpty())
    }

    @Test
    fun `formulario vacio marca todos los campos obligatorios`() {
        val errores = Validaciones.validarGasto(GastoFormState(fecha = "2026-12-01"), null, null, hoy = "2026-12-01")
        assertEquals(setOf("rendicion", "monto", "categoria", "centroCosto", "rut", "folio", "foto"), errores.keys)
    }

    @Test
    fun `sin foto de boleta no se puede guardar`() {
        val errores = Validaciones.validarGasto(formularioValido().copy(imagenBoletaUri = null), 5000, 10000, hoy = "2026-12-01")
        assertTrue(errores.containsKey("foto"))
    }

    @Test
    fun `monto sobre el tope sin observacion exige justificacion`() {
        val errores = Validaciones.validarGasto(formularioValido(), 25000, 20000, hoy = "2026-12-01")
        assertTrue(errores.containsKey("observacion"))
    }

    @Test
    fun `monto sobre el tope con observacion es aceptado`() {
        val form = formularioValido().copy(observacion = "Almuerzo con cliente")
        val errores = Validaciones.validarGasto(form, 25000, 20000, hoy = "2026-12-01")
        assertTrue(errores.isEmpty())
    }

    @Test
    fun `fecha futura es rechazada`() {
        val errores = Validaciones.validarGasto(formularioValido().copy(fecha = "2027-01-01"), 5000, 10000, hoy = "2026-12-01")
        assertEquals("La fecha no puede ser futura", errores["fecha"])
    }

    @Test
    fun `moneda extranjera sin indicador muestra error en monto`() {
        val form = formularioValido().copy(moneda = "UF", monto = "2")
        val errores = Validaciones.validarGasto(form, null, 10000, hoy = "2026-12-01")
        assertTrue(errores["monto"]!!.contains("UF"))
    }
}
