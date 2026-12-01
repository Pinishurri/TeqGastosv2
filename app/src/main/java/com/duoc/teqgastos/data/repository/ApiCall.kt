package com.duoc.teqgastos.data.repository

import com.duoc.teqgastos.data.remote.dto.ErrorDto
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException

// codigo 0 = no se pudo conectar con el servidor
const val SIN_CONEXION = 0
const val MENSAJE_SIN_CONEXION = "Sin conexión con el servidor"

// Hace la llamada a la API y la convierte en Exito o Error
suspend fun <T> ejecutarLlamada(llamada: suspend () -> Response<T>): Resultado<T> {
    try {
        val respuesta = llamada()
        val body = respuesta.body()
        if (respuesta.isSuccessful && body != null) {
            return Resultado.Exito(body)
        }
        return Resultado.Error(leerMensajeError(respuesta), respuesta.code())
    } catch (e: IOException) {
        // pasa cuando el microservicio esta apagado o no hay internet
        return Resultado.Error(MENSAJE_SIN_CONEXION, SIN_CONEXION)
    }
}

// El backend manda los errores asi: {"mensaje": "..."}
fun leerMensajeError(respuesta: Response<*>): String {
    val texto = respuesta.errorBody()?.string()
    if (texto.isNullOrBlank()) {
        return "Error ${respuesta.code()} del servidor"
    }
    return try {
        Gson().fromJson(texto, ErrorDto::class.java).mensaje ?: "Error ${respuesta.code()} del servidor"
    } catch (e: Exception) {
        "Error ${respuesta.code()} del servidor"
    }
}
