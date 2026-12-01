package com.duoc.teqgastos.data.remote

import com.duoc.teqgastos.data.remote.dto.BitacoraDto
import com.duoc.teqgastos.data.remote.dto.CambioEstadoRequest
import com.duoc.teqgastos.data.remote.dto.GastoDto
import com.duoc.teqgastos.data.remote.dto.GastoRequest
import com.duoc.teqgastos.data.remote.dto.RendicionDto
import com.duoc.teqgastos.data.remote.dto.RendicionRequest
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoints del microservicio propio ms-gastos (puerto 8082). */
interface GastoApiService {

    @GET("api/gastos")
    suspend fun listarGastos(
        @Query("tecnico") tecnico: String? = null,
        @Query("estado") estado: String? = null
    ): Response<List<GastoDto>>

    @POST("api/gastos")
    suspend fun crearGasto(@Body gasto: GastoRequest): Response<GastoDto>

    @PUT("api/gastos/{id}")
    suspend fun actualizarGasto(@Path("id") id: Long, @Body gasto: GastoRequest): Response<GastoDto>

    @DELETE("api/gastos/{id}")
    suspend fun eliminarGasto(@Path("id") id: Long): Response<Unit>

    @PUT("api/gastos/{id}/estado")
    suspend fun cambiarEstado(@Path("id") id: Long, @Body cambio: CambioEstadoRequest): Response<GastoDto>

    @GET("api/gastos/{id}/bitacora")
    suspend fun obtenerBitacora(@Path("id") id: Long): Response<List<BitacoraDto>>

    // Foto de la boleta (multipart)
    @Multipart
    @POST("api/gastos/{id}/boleta")
    suspend fun subirBoleta(@Path("id") id: Long, @Part archivo: MultipartBody.Part): Response<GastoDto>

    // Rendiciones (RF1.1)
    @GET("api/rendiciones")
    suspend fun listarRendiciones(@Query("tecnico") tecnico: String? = null): Response<List<RendicionDto>>

    @POST("api/rendiciones")
    suspend fun crearRendicion(@Body rendicion: RendicionRequest): Response<RendicionDto>

    @DELETE("api/rendiciones/{id}")
    suspend fun eliminarRendicion(@Path("id") id: Long): Response<Unit>
}
