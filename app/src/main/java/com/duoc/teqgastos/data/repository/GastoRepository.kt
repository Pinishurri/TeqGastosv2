package com.duoc.teqgastos.data.repository

import com.duoc.teqgastos.data.local.GastoPendiente
import com.duoc.teqgastos.data.local.GastoPendienteDao
import com.duoc.teqgastos.data.remote.GastoApiService
import com.duoc.teqgastos.data.remote.dto.BitacoraDto
import com.duoc.teqgastos.data.remote.dto.CambioEstadoRequest
import com.duoc.teqgastos.data.remote.dto.GastoDto
import com.duoc.teqgastos.data.remote.dto.GastoRequest
import com.duoc.teqgastos.data.remote.dto.RendicionDto
import com.duoc.teqgastos.data.remote.dto.RendicionRequest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

// Interfaz del repositorio (en los tests se reemplaza por un mock)
interface GastoRepository {
    suspend fun listarGastos(tecnico: String? = null, estado: String? = null): Resultado<List<GastoDto>>
    suspend fun crearGasto(request: GastoRequest): Resultado<Boolean>   // true = se envio, false = quedo offline
    suspend fun actualizarGasto(id: Long, request: GastoRequest): Resultado<GastoDto>
    suspend fun eliminarGasto(id: Long): Resultado<Boolean>
    suspend fun cambiarEstado(id: Long, cambio: CambioEstadoRequest): Resultado<GastoDto>
    suspend fun obtenerBitacora(id: Long): Resultado<List<BitacoraDto>>
    suspend fun contarPendientesDeEnvio(): Int
    suspend fun sincronizarPendientes(): Resultado<Int>
    suspend fun listarRendiciones(tecnico: String? = null): Resultado<List<RendicionDto>>
    suspend fun crearRendicion(request: RendicionRequest): Resultado<RendicionDto>
    suspend fun eliminarRendicion(id: Long): Resultado<Boolean>
}

// Usa el microservicio ms-gastos y Room para guardar lo que no se pudo enviar
// leerImagen: funcion que lee la foto del telefono (la pasa el AppContainer porque necesita el Context)
class GastoRepositoryImpl(
    private val api: GastoApiService,
    private val dao: GastoPendienteDao,
    private val leerImagen: (String) -> ByteArray? = { null }
) : GastoRepository {

    override suspend fun listarGastos(tecnico: String?, estado: String?): Resultado<List<GastoDto>> {
        return ejecutarLlamada { api.listarGastos(tecnico, estado) }
    }

    override suspend fun crearGasto(request: GastoRequest): Resultado<Boolean> {
        val resultado = ejecutarLlamada { api.crearGasto(request) }
        if (resultado is Resultado.Exito) {
            subirFoto(resultado.datos.id, request.imagenBoletaUri)
            return Resultado.Exito(true)
        }
        val error = resultado as Resultado.Error
        if (error.codigo == SIN_CONEXION) {
            // no hay conexion: lo guardo en el telefono para mandarlo despues (RF1.4)
            dao.insertar(GastoPendiente.desde(request))
            return Resultado.Exito(false)
        }
        // si es duplicado, tope, etc. no se guarda, se muestra el error
        return error
    }

    override suspend fun actualizarGasto(id: Long, request: GastoRequest): Resultado<GastoDto> {
        val resultado = ejecutarLlamada { api.actualizarGasto(id, request) }
        if (resultado is Resultado.Exito) {
            subirFoto(id, request.imagenBoletaUri)
        }
        return resultado
    }

    // Sube la foto al microservicio para que jefatura y finanzas la puedan ver.
    // Si falla no pasa nada grave: el gasto ya quedo guardado.
    private suspend fun subirFoto(idGasto: Long, uri: String?) {
        if (uri == null || !uri.startsWith("content://")) return
        val bytes = leerImagen(uri) ?: return
        val cuerpo = bytes.toRequestBody("image/jpeg".toMediaType())
        val parte = MultipartBody.Part.createFormData("archivo", "boleta_$idGasto.jpg", cuerpo)
        ejecutarLlamada { api.subirBoleta(idGasto, parte) }
    }

    override suspend fun eliminarGasto(id: Long): Resultado<Boolean> {
        // el DELETE responde 204 sin body, por eso no uso ejecutarLlamada
        try {
            val respuesta = api.eliminarGasto(id)
            if (respuesta.isSuccessful) {
                return Resultado.Exito(true)
            }
            return Resultado.Error(leerMensajeError(respuesta), respuesta.code())
        } catch (e: IOException) {
            return Resultado.Error(MENSAJE_SIN_CONEXION, SIN_CONEXION)
        }
    }

    override suspend fun cambiarEstado(id: Long, cambio: CambioEstadoRequest): Resultado<GastoDto> {
        return ejecutarLlamada { api.cambiarEstado(id, cambio) }
    }

    override suspend fun obtenerBitacora(id: Long): Resultado<List<BitacoraDto>> {
        return ejecutarLlamada { api.obtenerBitacora(id) }
    }

    override suspend fun contarPendientesDeEnvio(): Int {
        return dao.contar()
    }

    // Manda los gastos guardados offline y devuelve cuantos se enviaron
    override suspend fun sincronizarPendientes(): Resultado<Int> {
        var enviados = 0
        val pendientes = dao.obtenerTodos()
        for (pendiente in pendientes) {
            val resultado = ejecutarLlamada { api.crearGasto(pendiente.aRequest()) }
            if (resultado is Resultado.Exito) {
                subirFoto(resultado.datos.id, pendiente.imagenBoletaUri)
                dao.eliminar(pendiente)
                enviados++
            } else {
                val error = resultado as Resultado.Error
                if (error.codigo == SIN_CONEXION) {
                    return error   // sigue sin conexion, se intenta mas tarde
                }
                if (error.codigo in 400..499) {
                    dao.eliminar(pendiente)   // duplicado o datos malos, lo saco de la cola
                }
            }
        }
        return Resultado.Exito(enviados)
    }

    // ---------- Rendiciones (RF1.1) ----------

    override suspend fun listarRendiciones(tecnico: String?): Resultado<List<RendicionDto>> {
        return ejecutarLlamada { api.listarRendiciones(tecnico) }
    }

    override suspend fun crearRendicion(request: RendicionRequest): Resultado<RendicionDto> {
        return ejecutarLlamada { api.crearRendicion(request) }
    }

    override suspend fun eliminarRendicion(id: Long): Resultado<Boolean> {
        try {
            val respuesta = api.eliminarRendicion(id)
            if (respuesta.isSuccessful) {
                return Resultado.Exito(true)
            }
            return Resultado.Error(leerMensajeError(respuesta), respuesta.code())
        } catch (e: IOException) {
            return Resultado.Error(MENSAJE_SIN_CONEXION, SIN_CONEXION)
        }
    }
}
