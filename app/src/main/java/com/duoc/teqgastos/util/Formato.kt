package com.duoc.teqgastos.util

import java.text.NumberFormat
import java.util.Locale

object Formato {

    private val localeChile = Locale("es", "CL")

    /** 12500 -> "$12.500" */
    fun clp(monto: Long): String =
        "$" + NumberFormat.getIntegerInstance(localeChile).format(monto)

    /** 38123.45 -> "$38.123,45" */
    fun decimal(valor: Double): String =
        "$" + NumberFormat.getNumberInstance(localeChile).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }.format(valor)
}
