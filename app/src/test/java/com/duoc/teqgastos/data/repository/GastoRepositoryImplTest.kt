package com.duoc.teqgastos.data.repository

import com.duoc.teqgastos.DatosDePrueba
import com.duoc.teqgastos.data.local.GastoPendiente
import com.duoc.teqgastos.data.local.GastoPendienteDao
import com.duoc.teqgastos.data.remote.GastoApiService
import com.duoc.teqgastos.data.remote.dto.BitacoraDto
import com.duoc.teqgastos.data.remote.dto.CambioEstadoRequest
import com.duoc.teqgastos.data.remote.dto.RendicionRequest
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

/**
 * Prueba del repositorio: se MOCKEAN la API (Retrofit) y el DAO (Room).
 * Asi probamos la logica del repositorio sin red y sin base de datos.
 */
class GastoRepositoryImplTest {

    private lateinit var api: GastoApiService
    private lateinit var dao: GastoPendienteDao
    private lateinit var repository: GastoRepositoryImpl

    @Before
    fun setUp() {
        api = mockk()
        dao = mockk()
        repository = GastoRepositoryImpl(api, dao)
    }

    /** Simula la respuesta de error que envia el microservicio: {"mensaje": "..."} */
    private fun <T> errorHttp(codigo: Int, mensaje: String): Response<T> =
        Response.error(codigo, """{"mensaje":"$mensaje"}""".toResponseBody("application/json".toMediaType()))

    @Test
    fun `listar gastos devuelve la lista del microservicio`() = runTest {
        coEvery { api.listarGastos("tecnico", null) } returns Response.success(listOf(DatosDePrueba.gasto(1), DatosDePrueba.gasto(2)))

        val resultado = repository.listarGastos(tecnico = "tecnico")

        assertTrue(resultado is Resultado.Exito)
        assertEquals(2, (resultado as Resultado.Exito).datos.size)
    }

    @Test
    fun `listar sin conexion devuelve error SinConexion`() = runTest {
        coEvery { api.listarGastos(any(), any()) } throws IOException("timeout")

        val resultado = repository.listarGastos()

        assertEquals(SIN_CONEXION, (resultado as Resultado.Error).codigo)
    }

    @Test
    fun `crear gasto con servidor arriba queda ENVIADO y no se guarda local`() = runTest {
        coEvery { api.crearGasto(any()) } returns Response.success(DatosDePrueba.gasto())

        val resultado = repository.crearGasto(DatosDePrueba.request())

        assertEquals(true, (resultado as Resultado.Exito).datos)
        coVerify(exactly = 0) { dao.insertar(any()) }
    }

    @Test
    fun `crear gasto sin conexion lo guarda en Room para no perderlo`() = runTest {
        coEvery { api.crearGasto(any()) } throws IOException()
        coEvery { dao.insertar(any()) } just Runs

        val resultado = repository.crearGasto(DatosDePrueba.request(monto = 7777))

        assertEquals(false, (resultado as Resultado.Exito).datos)
        coVerify { dao.insertar(match { it.monto == 7777L && it.tecnico == "tecnico" }) }
    }

    @Test
    fun `crear gasto duplicado devuelve el mensaje del servidor y no lo guarda local`() = runTest {
        coEvery { api.crearGasto(any()) } returns errorHttp(409, "Gasto duplicado")

        val resultado = repository.crearGasto(DatosDePrueba.request())

        val error = resultado as Resultado.Error
        assertEquals("Gasto duplicado", error.mensaje)
        assertEquals(409, error.codigo)
        coVerify(exactly = 0) { dao.insertar(any()) }
    }

    @Test
    fun `actualizar gasto llama PUT con el id`() = runTest {
        coEvery { api.actualizarGasto(5, any()) } returns Response.success(DatosDePrueba.gasto(5))

        val resultado = repository.actualizarGasto(5, DatosDePrueba.request())

        assertEquals(5L, (resultado as Resultado.Exito).datos.id)
    }

    @Test
    fun `eliminar gasto con 204 es exito`() = runTest {
        coEvery { api.eliminarGasto(3) } returns Response.success(204, Unit)

        assertTrue(repository.eliminarGasto(3) is Resultado.Exito)
    }

    @Test
    fun `eliminar gasto aprobado devuelve el error de negocio`() = runTest {
        coEvery { api.eliminarGasto(3) } returns errorHttp(400, "Solo se pueden eliminar gastos PENDIENTES u OBSERVADOS")

        val resultado = repository.eliminarGasto(3)

        assertTrue((resultado as Resultado.Error).mensaje.startsWith("Solo se pueden eliminar"))
    }

    @Test
    fun `eliminar sin conexion devuelve SinConexion`() = runTest {
        coEvery { api.eliminarGasto(3) } throws IOException()

        assertEquals(SIN_CONEXION, (repository.eliminarGasto(3) as Resultado.Error).codigo)
    }

    @Test
    fun `cambiar estado envia el request y devuelve el gasto actualizado`() = runTest {
        val cambio = CambioEstadoRequest("APROBADO", "jefatura")
        coEvery { api.cambiarEstado(1, cambio) } returns Response.success(DatosDePrueba.gasto(1, "APROBADO"))

        val resultado = repository.cambiarEstado(1, cambio)

        assertEquals("APROBADO", (resultado as Resultado.Exito).datos.estado)
    }

    @Test
    fun `obtener bitacora devuelve los registros`() = runTest {
        val registro = BitacoraDto(1, 1, null, "PENDIENTE", "tecnico", "Gasto registrado", "2026-11-30T10:00:00")
        coEvery { api.obtenerBitacora(1) } returns Response.success(listOf(registro))

        val resultado = repository.obtenerBitacora(1)

        assertEquals("PENDIENTE", (resultado as Resultado.Exito).datos.first().estadoNuevo)
    }

    @Test
    fun `respuesta exitosa sin body se trata como error`() = runTest {
        coEvery { api.listarGastos(any(), any()) } returns Response.success(null)

        assertTrue(repository.listarGastos() is Resultado.Error)
    }

    @Test
    fun `error sin json usa mensaje generico`() = runTest {
        coEvery { api.listarGastos(any(), any()) } returns
                Response.error(500, "Internal".toResponseBody("text/plain".toMediaType()))

        val resultado = repository.listarGastos() as Resultado.Error

        assertEquals("Error 500 del servidor", resultado.mensaje)
    }

    @Test
    fun `contar pendientes consulta Room`() = runTest {
        coEvery { dao.contar() } returns 3

        assertEquals(3, repository.contarPendientesDeEnvio())
    }

    @Test
    fun `sincronizar envia los pendientes y los borra de Room`() = runTest {
        val p1 = GastoPendiente.desde(DatosDePrueba.request(1000))
        val p2 = GastoPendiente.desde(DatosDePrueba.request(2000))
        coEvery { dao.obtenerTodos() } returns listOf(p1, p2)
        coEvery { dao.eliminar(any()) } just Runs
        coEvery { api.crearGasto(any()) } returns Response.success(DatosDePrueba.gasto())

        val resultado = repository.sincronizarPendientes()

        assertEquals(2, (resultado as Resultado.Exito).datos)
        coVerify(exactly = 2) { dao.eliminar(any()) }
    }

    @Test
    fun `sincronizar con duplicado lo saca de la cola sin contarlo como enviado`() = runTest {
        val p1 = GastoPendiente.desde(DatosDePrueba.request())
        coEvery { dao.obtenerTodos() } returns listOf(p1)
        coEvery { dao.eliminar(any()) } just Runs
        coEvery { api.crearGasto(any()) } returns errorHttp(409, "Gasto duplicado")

        val resultado = repository.sincronizarPendientes()

        assertEquals(0, (resultado as Resultado.Exito).datos)
        coVerify { dao.eliminar(p1) }
    }

    @Test
    fun `sincronizar sin conexion se detiene y no borra nada`() = runTest {
        coEvery { dao.obtenerTodos() } returns listOf(GastoPendiente.desde(DatosDePrueba.request()))
        coEvery { api.crearGasto(any()) } throws IOException()

        val resultado = repository.sincronizarPendientes()

        assertEquals(SIN_CONEXION, (resultado as Resultado.Error).codigo)
        coVerify(exactly = 0) { dao.eliminar(any()) }
    }

    @Test
    fun `gasto pendiente se convierte a request sin perder datos`() {
        val original = DatosDePrueba.request(4321)

        assertEquals(original, GastoPendiente.desde(original).aRequest())
    }

    // ---------- Foto de la boleta ----------

    @Test
    fun `al crear un gasto con foto se sube la boleta al servidor`() = runTest {
        val repoConFoto = GastoRepositoryImpl(api, dao, leerImagen = { byteArrayOf(1, 2, 3) })
        coEvery { api.crearGasto(any()) } returns Response.success(DatosDePrueba.gasto(id = 15))
        coEvery { api.subirBoleta(15, any()) } returns Response.success(DatosDePrueba.gasto(id = 15))

        repoConFoto.crearGasto(DatosDePrueba.request().copy(imagenBoletaUri = "content://foto.jpg"))

        coVerify { api.subirBoleta(15, any()) }
    }

    @Test
    fun `si no se puede leer la foto no se intenta subir`() = runTest {
        coEvery { api.crearGasto(any()) } returns Response.success(DatosDePrueba.gasto(id = 15))

        repository.crearGasto(DatosDePrueba.request().copy(imagenBoletaUri = "content://foto.jpg"))

        coVerify(exactly = 0) { api.subirBoleta(any(), any()) }
    }

    // ---------- Rendiciones ----------

    @Test
    fun `listar y crear rendiciones usan el microservicio`() = runTest {
        coEvery { api.listarRendiciones("tecnico") } returns Response.success(listOf(DatosDePrueba.rendicion))
        coEvery { api.crearRendicion(any()) } returns Response.success(DatosDePrueba.rendicion)

        val lista = repository.listarRendiciones("tecnico") as Resultado.Exito
        val creada = repository.crearRendicion(RendicionRequest("Gira", "CC-101", "Reembolso", "tecnico"))

        assertEquals(1, lista.datos.size)
        assertTrue(creada is Resultado.Exito)
    }

    @Test
    fun `eliminar rendicion con gastos devuelve el error`() = runTest {
        coEvery { api.eliminarRendicion(1) } returns errorHttp(400, "No se puede eliminar una rendición que tiene gastos")

        val resultado = repository.eliminarRendicion(1) as Resultado.Error

        assertEquals(400, resultado.codigo)
    }

    @Test
    fun `eliminar rendicion vacia es exito`() = runTest {
        coEvery { api.eliminarRendicion(2) } returns Response.success(204, Unit)

        assertTrue(repository.eliminarRendicion(2) is Resultado.Exito)
    }
}
