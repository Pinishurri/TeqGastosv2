package com.duoc.teqgastos.data.repository

import com.duoc.teqgastos.data.remote.CatalogoApiService
import com.duoc.teqgastos.data.remote.dto.CategoriaDto
import com.duoc.teqgastos.data.remote.dto.CentroCostoDto
import com.duoc.teqgastos.data.remote.dto.LoginRequest
import com.duoc.teqgastos.data.remote.dto.UsuarioDto

interface CatalogoRepository {
    suspend fun login(username: String, password: String): Resultado<UsuarioDto>
    suspend fun obtenerCategorias(): Resultado<List<CategoriaDto>>
    suspend fun obtenerCentrosCosto(): Resultado<List<CentroCostoDto>>
    suspend fun obtenerEquipo(jefatura: String): Resultado<List<UsuarioDto>>
}

class CatalogoRepositoryImpl(private val api: CatalogoApiService) : CatalogoRepository {

    override suspend fun login(username: String, password: String): Resultado<UsuarioDto> {
        val usuario = username.trim().lowercase()
        return ejecutarLlamada { api.login(LoginRequest(usuario, password)) }
    }

    override suspend fun obtenerCategorias(): Resultado<List<CategoriaDto>> {
        return ejecutarLlamada { api.listarCategorias() }
    }

    override suspend fun obtenerCentrosCosto(): Resultado<List<CentroCostoDto>> {
        return ejecutarLlamada { api.listarCentrosCosto() }
    }

    override suspend fun obtenerEquipo(jefatura: String): Resultado<List<UsuarioDto>> {
        return ejecutarLlamada { api.listarEquipo(jefatura) }
    }
}
