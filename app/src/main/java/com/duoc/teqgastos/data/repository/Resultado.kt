package com.duoc.teqgastos.data.repository

// Lo que devuelven los repositorios: o salio bien (Exito) o salio mal (Error)
sealed class Resultado<out T> {
    data class Exito<out T>(val datos: T) : Resultado<T>()
    data class Error(val mensaje: String, val codigo: Int = 0) : Resultado<Nothing>()
}
