package com.duoc.teqgastos.data.repository

import com.duoc.teqgastos.DatosDePrueba
import com.duoc.teqgastos.data.remote.CatalogoApiService
import com.duoc.teqgastos.data.remote.MindicadorApiService
import com.duoc.teqgastos.data.remote.dto.IndicadorDto
import com.duoc.teqgastos.data.remote.dto.IndicadoresDto
import com.duoc.teqgastos.data.remote.dto.LoginRequest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class CatalogoEIndicadorRepositoryTest {

    private val catalogoApi: CatalogoApiService = mockk()
    private val mindicadorApi: MindicadorApiService = mockk()
    private val catalogoRepository = CatalogoRepositoryImpl(catalogoApi)
    private val indicadorRepository = IndicadorRepositoryImpl(mindicadorApi)

    // ---------- ms-catalogo ----------

    @Test
    fun `login normaliza el usuario a minusculas y sin espacios`() = runTest {
        coEvery { catalogoApi.login(any()) } returns Response.success(DatosDePrueba.jefatura)

        val resultado = catalogoRepository.login("  Jefatura ", "1234")

        assertEquals("JEFATURA", (resultado as Resultado.Exito).datos.rol)
        coVerify { catalogoApi.login(LoginRequest("jefatura", "1234")) }
    }

    @Test
    fun `login con clave mala devuelve error 401`() = runTest {
        coEvery { catalogoApi.login(any()) } returns
                Response.error(401, """{"mensaje":"Usuario o contrasena incorrectos"}""".toResponseBody("application/json".toMediaType()))

        val resultado = catalogoRepository.login("tecnico", "mala") as Resultado.Error

        assertEquals(401, resultado.codigo)
    }

    @Test
    fun `categorias y centros de costo vienen del microservicio`() = runTest {
        coEvery { catalogoApi.listarCategorias() } returns Response.success(DatosDePrueba.categorias)
        coEvery { catalogoApi.listarCentrosCosto() } returns Response.success(DatosDePrueba.centros)

        assertEquals(2, (catalogoRepository.obtenerCategorias() as Resultado.Exito).datos.size)
        assertEquals("CC-101", (catalogoRepository.obtenerCentrosCosto() as Resultado.Exito).datos.first().codigo)
    }

    @Test
    fun `equipo de una jefatura viene filtrado por el microservicio`() = runTest {
        coEvery { catalogoApi.listarEquipo("jefatura") } returns Response.success(listOf(DatosDePrueba.tecnico, DatosDePrueba.tecnico2))

        val equipo = catalogoRepository.obtenerEquipo("jefatura") as Resultado.Exito

        assertEquals(2, equipo.datos.size)
    }

    // ---------- API externa mindicador.cl ----------

    private fun indicador(codigo: String, valor: Double) =
        IndicadorDto(codigo, codigo, "Pesos", "2026-12-01T03:00:00.000Z", valor)

    @Test
    fun `indicadores toma UF y dolar y recorta la fecha`() = runTest {
        coEvery { mindicadorApi.obtenerIndicadores() } returns
                Response.success(IndicadoresDto(uf = indicador("uf", 38500.5), dolar = indicador("dolar", 945.3)))

        val datos = (indicadorRepository.obtenerIndicadores() as Resultado.Exito).datos

        assertEquals(38500.5, datos.valorUf, 0.0)
        assertEquals(945.3, datos.valorDolar, 0.0)
        assertEquals("2026-12-01", datos.fecha)
    }

    @Test
    fun `si la API no trae la UF es error`() = runTest {
        coEvery { mindicadorApi.obtenerIndicadores() } returns
                Response.success(IndicadoresDto(uf = null, dolar = indicador("dolar", 945.3)))

        assertTrue(indicadorRepository.obtenerIndicadores() is Resultado.Error)
    }

    @Test
    fun `sin internet la API externa devuelve SinConexion`() = runTest {
        coEvery { mindicadorApi.obtenerIndicadores() } throws IOException()

        val resultado = indicadorRepository.obtenerIndicadores() as Resultado.Error

        assertEquals(SIN_CONEXION, resultado.codigo)
    }
}
