package com.duoc.teqgastos.model

import com.duoc.teqgastos.data.remote.dto.BitacoraDto
import com.duoc.teqgastos.data.remote.dto.CategoriaDto
import com.duoc.teqgastos.data.remote.dto.CentroCostoDto
import com.duoc.teqgastos.data.remote.dto.GastoDto
import com.duoc.teqgastos.data.remote.dto.UsuarioDto
import com.duoc.teqgastos.data.repository.Indicadores
import com.duoc.teqgastos.util.Validaciones

/** Constantes del negocio. */
object Catalogos {
    val ORIGENES_FONDO = listOf("Fondo por rendir", "Tarjeta corporativa", "Reembolso")
    val MONEDAS = listOf("CLP", "UF", "USD")
}

object Roles {
    const val TECNICO = "TECNICO"
    const val JEFATURA = "JEFATURA"
    const val FINANZAS = "FINANZAS"
}

object Estados {
    const val PENDIENTE = "PENDIENTE"
    const val OBSERVADO = "OBSERVADO"
    const val APROBADO = "APROBADO"
    const val RECHAZADO = "RECHAZADO"
    const val PAGADO = "PAGADO"

    fun esEditable(estado: String) = estado == PENDIENTE || estado == OBSERVADO
}

/** Estado del formulario de registro / edicion de gasto. */
data class GastoFormState(
    val idEdicion: Long? = null,          // null = gasto nuevo; con valor = editando
    val rendicionId: Long? = null,
    val fecha: String = Validaciones.fechaHoy(),
    val moneda: String = "CLP",
    val monto: String = "",
    val categoria: String = "",
    val centroCosto: String = "",
    val rutProveedor: String = "",
    val folio: String = "",
    val origenFondo: String = Catalogos.ORIGENES_FONDO.first(),
    val imagenBoletaUri: String? = null,
    val observacion: String = "",
    val errores: Map<String, String> = emptyMap(),
    val guardando: Boolean = false,
    val guardadoOk: Boolean = false
)

data class ListaGastosState(
    val gastos: List<GastoDto> = emptyList(),
    val cargando: Boolean = false,
    val pendientesEnvio: Int = 0
)

data class CatalogoState(
    val categorias: List<CategoriaDto> = emptyList(),
    val centrosCosto: List<CentroCostoDto> = emptyList()
)

data class IndicadoresState(
    val indicadores: Indicadores? = null,
    val cargando: Boolean = false,
    val error: String? = null
)

data class BitacoraState(
    val gastoId: Long,
    val registros: List<BitacoraDto> = emptyList(),
    val cargando: Boolean = true
)

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
    val usuario: UsuarioDto? = null
)
