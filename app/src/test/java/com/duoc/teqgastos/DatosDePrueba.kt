package com.duoc.teqgastos

import com.duoc.teqgastos.data.remote.dto.CategoriaDto
import com.duoc.teqgastos.data.remote.dto.CentroCostoDto
import com.duoc.teqgastos.data.remote.dto.GastoDto
import com.duoc.teqgastos.data.remote.dto.GastoRequest
import com.duoc.teqgastos.data.remote.dto.RendicionDto
import com.duoc.teqgastos.data.remote.dto.UsuarioDto

/** Objetos de ejemplo reutilizados por varias pruebas. */
object DatosDePrueba {

    val tecnico = UsuarioDto(1, "tecnico", "Juan Pérez", "TECNICO")
    val jefatura = UsuarioDto(3, "jefatura", "Carla Soto", "JEFATURA")
    val finanzas = UsuarioDto(4, "finanzas", "Pablo Muñoz", "FINANZAS")

    val categorias = listOf(
        CategoriaDto(1, "Peaje", 10000, true),
        CategoriaDto(2, "Alimentación", 20000, true)
    )

    val rendicion = RendicionDto(1, "Gira Los Ángeles", "CC-102 - Comisiones de Servicio Macrozona Sur",
        "Tarjeta corporativa", "tecnico", "2026-12-01")

    val tecnico2 = UsuarioDto(2, "tecnico2", "María Rojas", "TECNICO", "jefatura")

    val centros = listOf(CentroCostoDto(1, "CC-101", "Servicio Técnico Gran Concepción"))

    fun gasto(id: Long = 1, estado: String = "PENDIENTE", monto: Long = 5000) = GastoDto(
        id = id,
        fecha = "2026-11-30",
        categoria = "Peaje",
        centroCosto = "CC-101 - Servicio Técnico Gran Concepción",
        rutProveedor = "96942400-2",
        folio = "100$id",
        monto = monto,
        monedaOriginal = "CLP",
        montoOriginal = null,
        origenFondo = "Reembolso",
        imagenBoletaUri = "content://boleta.jpg",
        observacion = null,
        tecnico = "tecnico",
        estado = estado,
        excedeTope = false,
        fueraDePlazo = false
    )

    fun request(monto: Long = 5000) = GastoRequest(
        fecha = "2026-11-30",
        categoria = "Peaje",
        centroCosto = "CC-101 - Servicio Técnico Gran Concepción",
        rutProveedor = "96942400-2",
        folio = "1001",
        monto = monto,
        origenFondo = "Reembolso",
        tecnico = "tecnico"
    )
}
