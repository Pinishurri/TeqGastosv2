package com.duoc.teqgastos.data.remote.dto

/** JSON de ms-catalogo. */
data class CategoriaDto(
    val id: Long,
    val nombre: String,
    val tope: Long,
    val requiereBoleta: Boolean
)

data class CentroCostoDto(
    val id: Long,
    val codigo: String,
    val nombre: String
) {
    /** Texto que se guarda en el gasto y se muestra en el formulario. */
    fun etiqueta(): String = "$codigo - $nombre"
}

data class LoginRequest(val username: String, val password: String)

data class UsuarioDto(
    val id: Long,
    val username: String,
    val nombre: String,
    val rol: String,   // TECNICO, JEFATURA o FINANZAS
    val jefatura: String? = null
)
