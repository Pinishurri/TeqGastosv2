package com.duoc.teqgastos.data.remote.dto

/**
 * DTOs = "Data Transfer Objects": clases que representan el JSON que viaja
 * entre la app y el microservicio ms-gastos. Gson las convierte automaticamente.
 */

/** Gasto tal como lo devuelve ms-gastos (GET /api/gastos). */
data class GastoDto(
    val id: Long,
    val fecha: String,              // "2026-12-01"
    val categoria: String,
    val centroCosto: String,
    val rutProveedor: String,
    val folio: String,
    val monto: Long,                // siempre en CLP
    val monedaOriginal: String?,
    val montoOriginal: Double?,
    val origenFondo: String,
    val imagenBoletaUri: String?,
    val observacion: String?,
    val tecnico: String,
    val estado: String,             // PENDIENTE, OBSERVADO, APROBADO, RECHAZADO, PAGADO
    val excedeTope: Boolean,
    val fueraDePlazo: Boolean,
    val rendicionId: Long? = null,
    val tieneBoleta: Boolean = false
)

/** Body que enviamos en POST /api/gastos y PUT /api/gastos/{id}. */
data class GastoRequest(
    val fecha: String,
    val categoria: String,
    val centroCosto: String,
    val rutProveedor: String,
    val folio: String,
    val monto: Long,
    val monedaOriginal: String = "CLP",
    val montoOriginal: Double? = null,
    val origenFondo: String,
    val imagenBoletaUri: String? = null,
    val observacion: String? = null,
    val tecnico: String,
    val rendicionId: Long? = null
)

/** Body de PUT /api/gastos/{id}/estado (aprobar, observar, rechazar, pagar). */
data class CambioEstadoRequest(
    val estado: String,
    val revisor: String,
    val comentario: String? = null
)

/** Registro de la bitacora (GET /api/gastos/{id}/bitacora). */
data class BitacoraDto(
    val id: Long,
    val gastoId: Long,
    val estadoAnterior: String?,
    val estadoNuevo: String,
    val revisor: String,
    val comentario: String?,
    val fechaHora: String
)

/** Formato de error de nuestros microservicios: {"mensaje": "..."} */
data class ErrorDto(val mensaje: String?)

/** Rendicion = carpeta que agrupa gastos (RF1.1). */
data class RendicionDto(
    val id: Long,
    val nombre: String,
    val centroCosto: String,
    val origenFondo: String,
    val tecnico: String,
    val fechaCreacion: String
)

data class RendicionRequest(
    val nombre: String,
    val centroCosto: String,
    val origenFondo: String,
    val tecnico: String
)
