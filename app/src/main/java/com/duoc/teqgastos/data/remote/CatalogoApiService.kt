package com.duoc.teqgastos.data.remote

import com.duoc.teqgastos.data.remote.dto.CategoriaDto
import com.duoc.teqgastos.data.remote.dto.CentroCostoDto
import com.duoc.teqgastos.data.remote.dto.LoginRequest
import com.duoc.teqgastos.data.remote.dto.UsuarioDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/** Endpoints del microservicio propio ms-catalogo (puerto 8081). */
interface CatalogoApiService {

    @POST("api/usuarios/login")
    suspend fun login(@Body request: LoginRequest): Response<UsuarioDto>

    @GET("api/categorias")
    suspend fun listarCategorias(): Response<List<CategoriaDto>>

    @GET("api/centros-costo")
    suspend fun listarCentrosCosto(): Response<List<CentroCostoDto>>

    // tecnicos que dependen de una jefatura
    @GET("api/usuarios")
    suspend fun listarEquipo(@Query("jefatura") jefatura: String): Response<List<UsuarioDto>>
}
