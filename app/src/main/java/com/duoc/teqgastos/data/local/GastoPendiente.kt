package com.duoc.teqgastos.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.duoc.teqgastos.data.remote.dto.GastoRequest

/**
 * RF1.4 Funcionamiento offline: si no hay conexion con el microservicio,
 * el gasto se guarda aqui (SQLite con Room) y se envia despues al sincronizar.
 */
@Entity(tableName = "gastos_pendientes")
data class GastoPendiente(
    @PrimaryKey(autoGenerate = true)
    val idLocal: Int = 0,
    val fecha: String,
    val categoria: String,
    val centroCosto: String,
    val rutProveedor: String,
    val folio: String,
    val monto: Long,
    val monedaOriginal: String,
    val montoOriginal: Double?,
    val origenFondo: String,
    val imagenBoletaUri: String?,
    val observacion: String?,
    val tecnico: String,
    val rendicionId: Long? = null
) {
    fun aRequest() = GastoRequest(
        fecha = fecha,
        categoria = categoria,
        centroCosto = centroCosto,
        rutProveedor = rutProveedor,
        folio = folio,
        monto = monto,
        monedaOriginal = monedaOriginal,
        montoOriginal = montoOriginal,
        origenFondo = origenFondo,
        imagenBoletaUri = imagenBoletaUri,
        observacion = observacion,
        tecnico = tecnico,
        rendicionId = rendicionId
    )

    companion object {
        fun desde(r: GastoRequest) = GastoPendiente(
            fecha = r.fecha,
            categoria = r.categoria,
            centroCosto = r.centroCosto,
            rutProveedor = r.rutProveedor,
            folio = r.folio,
            monto = r.monto,
            monedaOriginal = r.monedaOriginal,
            montoOriginal = r.montoOriginal,
            origenFondo = r.origenFondo,
            imagenBoletaUri = r.imagenBoletaUri,
            observacion = r.observacion,
            tecnico = r.tecnico,
            rendicionId = r.rendicionId
        )
    }
}
