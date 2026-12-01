package com.duoc.teqgastos.data.remote

import com.duoc.teqgastos.data.remote.dto.IndicadoresDto
import retrofit2.Response
import retrofit2.http.GET

/**
 * API EXTERNA (publica, no es nuestra): https://mindicador.cl/api
 * Solo la consultamos (GET); no podemos modificar sus datos ni su estructura.
 */
interface MindicadorApiService {

    @GET("api")
    suspend fun obtenerIndicadores(): Response<IndicadoresDto>
}
