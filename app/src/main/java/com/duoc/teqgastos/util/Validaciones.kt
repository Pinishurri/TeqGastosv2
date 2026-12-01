package com.duoc.teqgastos.util

import com.duoc.teqgastos.model.GastoFormState
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

/**
 * Reglas de validacion del formulario de gasto.
 * Es un "object" sin dependencias de Android: se puede probar con JUnit directo.
 */
object Validaciones {

    // ---------- RUT chileno (modulo 11) ----------

    /** true si el RUT tiene formato correcto y su digito verificador cuadra. Acepta "76.123.456-0" o "761234560". */
    fun rutValido(rut: String): Boolean {
        val limpio = limpiarRut(rut)
        if (limpio.length < 8) return false
        val cuerpo = limpio.dropLast(1)
        val dv = limpio.last()
        if (cuerpo.length !in 7..8 || !cuerpo.all { it.isDigit() }) return false
        return calcularDigitoVerificador(cuerpo) == dv
    }

    fun calcularDigitoVerificador(cuerpo: String): Char {
        var suma = 0
        var multiplicador = 2
        for (digito in cuerpo.reversed()) {
            suma += (digito - '0') * multiplicador
            multiplicador = if (multiplicador == 7) 2 else multiplicador + 1
        }
        return when (val resultado = 11 - (suma % 11)) {
            11 -> '0'
            10 -> 'K'
            else -> '0' + resultado
        }
    }

    /** Deja el RUT como "76123456-0" (sin puntos, con guion, K mayuscula). */
    fun normalizarRut(rut: String): String {
        val limpio = limpiarRut(rut)
        if (limpio.length < 2) return limpio
        return limpio.dropLast(1) + "-" + limpio.last()
    }

    private fun limpiarRut(rut: String) =
        rut.replace(".", "").replace("-", "").replace(" ", "").uppercase()

    // ---------- Fecha ----------

    private const val PATRON_FECHA = "yyyy-MM-dd"

    fun fechaHoy(): String = SimpleDateFormat(PATRON_FECHA, Locale.US).format(Date())

    /** Valida formato AAAA-MM-DD y que la fecha exista (ej: 2026-02-30 es invalida). */
    fun fechaValida(fecha: String): Boolean {
        if (!Regex("""\d{4}-\d{2}-\d{2}""").matches(fecha)) return false
        return try {
            SimpleDateFormat(PATRON_FECHA, Locale.US).apply { isLenient = false }.parse(fecha)
            true
        } catch (e: ParseException) {
            false
        }
    }

    /** En formato ISO las fechas se pueden comparar como texto. */
    fun esFechaFutura(fecha: String, hoy: String = fechaHoy()): Boolean = fecha > hoy

    // ---------- Montos y monedas (RF3.1) ----------

    /** "12.500" en CLP -> 12500.0 ; "1,5" en UF -> 1.5 ; texto invalido -> null */
    fun parsearMonto(texto: String, moneda: String): Double? {
        val limpio = texto.trim().replace("$", "").replace(" ", "")
        if (limpio.isEmpty()) return null
        val normalizado = if (moneda == "CLP") {
            limpio.replace(".", "").replace(",", "")
        } else {
            limpio.replace(",", ".")
        }
        return normalizado.toDoubleOrNull()?.takeIf { it > 0 }
    }

    /**
     * Convierte a pesos usando los valores de mindicador.cl.
     * Devuelve null si se necesita un indicador que no esta disponible.
     */
    fun convertirAClp(monto: Double, moneda: String, valorUf: Double?, valorDolar: Double?): Long? =
        when (moneda) {
            "CLP" -> monto.roundToLong()
            "UF" -> valorUf?.let { (monto * it).roundToLong() }
            "USD" -> valorDolar?.let { (monto * it).roundToLong() }
            else -> null
        }

    // ---------- Folio ----------

    fun folioValido(folio: String): Boolean =
        folio.trim().length in 1..12 && folio.trim().all { it.isDigit() }

    // ---------- Formulario completo ----------

    /**
     * Revisa todo el formulario y devuelve un mapa campo -> mensaje de error.
     * Si el mapa esta vacio, el formulario es valido.
     * @param montoClp monto ya convertido a pesos (null si no se pudo calcular)
     * @param tope tope de la categoria elegida (null si no se conoce)
     */
    fun validarGasto(form: GastoFormState, montoClp: Long?, tope: Long?, hoy: String = fechaHoy()): Map<String, String> {
        val errores = mutableMapOf<String, String>()

        if (!fechaValida(form.fecha)) {
            errores["fecha"] = "Fecha inválida, use AAAA-MM-DD"
        } else if (esFechaFutura(form.fecha, hoy)) {
            errores["fecha"] = "La fecha no puede ser futura"
        }

        if (parsearMonto(form.monto, form.moneda) == null) {
            errores["monto"] = "Ingrese un monto mayor a 0"
        } else if (montoClp == null) {
            errores["monto"] = "Sin valor de ${form.moneda} desde mindicador.cl: no se puede convertir"
        }

        if (form.rendicionId == null) errores["rendicion"] = "Seleccione una rendición"
        if (form.categoria.isBlank()) errores["categoria"] = "Seleccione una categoría"
        if (form.centroCosto.isBlank()) errores["centroCosto"] = "Seleccione un centro de costo"
        if (!rutValido(form.rutProveedor)) errores["rut"] = "RUT inválido (ej: 76.123.456-0)"
        if (!folioValido(form.folio)) errores["folio"] = "Folio numérico obligatorio (máx. 12 dígitos)"
        if (form.imagenBoletaUri.isNullOrBlank()) errores["foto"] = "La foto de la boleta es obligatoria"

        // RF2.1: sobre el tope solo se acepta con justificacion
        if (montoClp != null && tope != null && montoClp > tope && form.observacion.isBlank()) {
            errores["observacion"] = "Supera el tope de ${Formato.clp(tope)}: justifique el gasto"
        }
        return errores
    }
}
