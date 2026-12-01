package com.duoc.teqgastos.ui.viewmodel

import com.duoc.teqgastos.DatosDePrueba
import com.duoc.teqgastos.MainDispatcherRule
import com.duoc.teqgastos.data.remote.dto.BitacoraDto
import com.duoc.teqgastos.data.remote.dto.CambioEstadoRequest
import com.duoc.teqgastos.data.remote.dto.GastoRequest
import com.duoc.teqgastos.data.repository.CatalogoRepository
import com.duoc.teqgastos.data.repository.GastoRepository
import com.duoc.teqgastos.data.repository.IndicadorRepository
import com.duoc.teqgastos.data.repository.Indicadores
import com.duoc.teqgastos.data.repository.Resultado
import com.duoc.teqgastos.util.Validaciones
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas del ViewModel principal.
 * QUE SE MOCKEA: los 3 repositorios (no queremos red ni BD real).
 * QUE SE PRUEBA: la logica del ViewModel (validar, convertir, decidir que mensaje mostrar, que llamar).
 * Estructura de cada test: Arrange (preparar) - Act (ejecutar) - Assert (verificar).
 */
class GastoViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val gastoRepository: GastoRepository = mockk()
    private val catalogoRepository: CatalogoRepository = mockk()
    private val indicadorRepository: IndicadorRepository = mockk()
    private lateinit var viewModel: GastoViewModel

    @Before
    fun setUp() {
        // Respuestas "por defecto" de los mocks
        coEvery { gastoRepository.listarGastos(any(), any()) } returns Resultado.Exito(emptyList())
        coEvery { gastoRepository.contarPendientesDeEnvio() } returns 0
        coEvery { gastoRepository.sincronizarPendientes() } returns Resultado.Exito(0)
        coEvery { gastoRepository.listarRendiciones(any()) } returns Resultado.Exito(listOf(DatosDePrueba.rendicion))
        coEvery { catalogoRepository.obtenerEquipo(any()) } returns
                Resultado.Exito(listOf(DatosDePrueba.tecnico, DatosDePrueba.tecnico2))
        coEvery { catalogoRepository.obtenerCategorias() } returns Resultado.Exito(DatosDePrueba.categorias)
        coEvery { catalogoRepository.obtenerCentrosCosto() } returns Resultado.Exito(DatosDePrueba.centros)
        coEvery { indicadorRepository.obtenerIndicadores() } returns
                Resultado.Exito(Indicadores(valorUf = 38000.0, valorDolar = 950.0, fecha = "2026-12-01"))

        viewModel = GastoViewModel(gastoRepository, catalogoRepository, indicadorRepository)
    }

    /** Llena el formulario con datos validos. */
    private fun llenarFormularioValido(monto: String = "5000", categoria: String = "Peaje") {
        viewModel.onRendicionChange(DatosDePrueba.rendicion)
        viewModel.onFechaChange(Validaciones.fechaHoy())
        viewModel.onMontoChange(monto)
        viewModel.onCategoriaChange(categoria)
        viewModel.onCentroCostoChange("CC-101 - Servicio Técnico Gran Concepción")
        viewModel.onRutChange("96.942.400-2")
        viewModel.onFolioChange("1234")
        viewModel.onFotoTomada("content://boleta.jpg")
    }

    // ---------- Sesion y carga ----------

    @Test
    fun `al iniciar sesion un tecnico solo carga sus propios gastos`() = runTest {
        coEvery { gastoRepository.listarGastos("tecnico", null) } returns
                Resultado.Exito(listOf(DatosDePrueba.gasto(1), DatosDePrueba.gasto(2)))

        viewModel.iniciarSesion(DatosDePrueba.tecnico)

        assertEquals(2, viewModel.lista.value.gastos.size)
        assertEquals(2, viewModel.catalogo.value.categorias.size)
        assertEquals(38000.0, viewModel.indicadores.value.indicadores!!.valorUf, 0.0)
        coVerify { gastoRepository.listarGastos(tecnico = "tecnico", estado = null) }
    }

    @Test
    fun `jefatura carga los gastos de todos los tecnicos`() = runTest {
        viewModel.iniciarSesion(DatosDePrueba.jefatura)

        coVerify { gastoRepository.listarGastos(tecnico = null, estado = null) }
    }

    @Test
    fun `si falla la carga se muestra el mensaje y se apaga el indicador de carga`() = runTest {
        coEvery { gastoRepository.listarGastos(any(), any()) } returns Resultado.Error("Sin conexión con el servidor")
        coEvery { gastoRepository.contarPendientesDeEnvio() } returns 2

        viewModel.iniciarSesion(DatosDePrueba.tecnico)

        assertEquals("Sin conexión con el servidor", viewModel.mensaje.value)
        assertFalse(viewModel.lista.value.cargando)
        assertEquals(2, viewModel.lista.value.pendientesEnvio)
    }

    @Test
    fun `si mindicador falla queda un mensaje de error en indicadores`() = runTest {
        coEvery { indicadorRepository.obtenerIndicadores() } returns Resultado.Error("timeout")

        viewModel.cargarIndicadores()

        assertNull(viewModel.indicadores.value.indicadores)
        assertNotNull(viewModel.indicadores.value.error)
    }

    @Test
    fun `cerrar sesion limpia la lista`() = runTest {
        coEvery { gastoRepository.listarGastos(any(), any()) } returns Resultado.Exito(listOf(DatosDePrueba.gasto()))
        viewModel.iniciarSesion(DatosDePrueba.tecnico)

        viewModel.cerrarSesion()

        assertTrue(viewModel.lista.value.gastos.isEmpty())
    }

    // ---------- Formulario y guardado ----------

    @Test
    fun `guardar con formulario vacio muestra errores y no llama al repositorio`() = runTest {
        viewModel.iniciarSesion(DatosDePrueba.tecnico)

        viewModel.guardarGasto()

        val errores = viewModel.form.value.errores
        assertTrue(errores.containsKey("monto"))
        assertTrue(errores.containsKey("rut"))
        assertTrue(errores.containsKey("foto"))
        coVerify(exactly = 0) { gastoRepository.crearGasto(any()) }
    }

    @Test
    fun `cambiar un campo borra solo el error de ese campo`() = runTest {
        viewModel.iniciarSesion(DatosDePrueba.tecnico)
        viewModel.guardarGasto()

        viewModel.onRutChange("96942400-2")

        assertFalse(viewModel.form.value.errores.containsKey("rut"))
        assertTrue(viewModel.form.value.errores.containsKey("monto"))
    }

    @Test
    fun `guardar un gasto valido lo envia con el RUT normalizado y limpia el formulario`() = runTest {
        val request = slot<GastoRequest>()
        coEvery { gastoRepository.crearGasto(capture(request)) } returns Resultado.Exito(true)
        viewModel.iniciarSesion(DatosDePrueba.tecnico)
        llenarFormularioValido()

        viewModel.guardarGasto()

        assertEquals(5000L, request.captured.monto)
        assertEquals("96942400-2", request.captured.rutProveedor)
        assertEquals("tecnico", request.captured.tecnico)
        assertTrue(viewModel.form.value.guardadoOk)
        assertEquals("", viewModel.form.value.monto)
        assertEquals("Gasto enviado a aprobación", viewModel.mensaje.value)
    }

    @Test
    fun `sin conexion el gasto queda guardado en el telefono`() = runTest {
        coEvery { gastoRepository.crearGasto(any()) } returns Resultado.Exito(false)
        viewModel.iniciarSesion(DatosDePrueba.tecnico)
        llenarFormularioValido()

        viewModel.guardarGasto()

        assertTrue(viewModel.mensaje.value!!.startsWith("Sin conexión"))
    }

    @Test
    fun `si el microservicio rechaza el gasto se muestra su mensaje y el formulario se mantiene`() = runTest {
        coEvery { gastoRepository.crearGasto(any()) } returns Resultado.Error("Gasto duplicado", 409)
        viewModel.iniciarSesion(DatosDePrueba.tecnico)
        llenarFormularioValido()

        viewModel.guardarGasto()

        assertEquals("Gasto duplicado", viewModel.mensaje.value)
        assertFalse(viewModel.form.value.guardando)
        assertEquals("5000", viewModel.form.value.monto)
    }

    @Test
    fun `gasto en UF se convierte a pesos con el valor de mindicador`() = runTest {
        val request = slot<GastoRequest>()
        coEvery { gastoRepository.crearGasto(capture(request)) } returns Resultado.Exito(true)
        viewModel.iniciarSesion(DatosDePrueba.tecnico)
        llenarFormularioValido(monto = "0,2", categoria = "Peaje")
        viewModel.onMonedaChange("UF")

        viewModel.guardarGasto()

        assertEquals(7600L, request.captured.monto)          // 0,2 UF x 38.000
        assertEquals("UF", request.captured.monedaOriginal)
        assertEquals(0.2, request.captured.montoOriginal!!, 0.0001)
    }

    @Test
    fun `gasto sobre el tope sin justificacion no se envia`() = runTest {
        viewModel.iniciarSesion(DatosDePrueba.tecnico)
        llenarFormularioValido(monto = "25000", categoria = "Alimentación")   // tope 20.000

        viewModel.guardarGasto()

        assertTrue(viewModel.form.value.errores.containsKey("observacion"))
        coVerify(exactly = 0) { gastoRepository.crearGasto(any()) }
    }

    @Test
    fun `tope de categoria se obtiene del catalogo`() = runTest {
        viewModel.iniciarSesion(DatosDePrueba.tecnico)

        assertEquals(20000L, viewModel.topeCategoria("Alimentación"))
        assertNull(viewModel.topeCategoria("No existe"))
    }

    @Test
    fun `editar un gasto llena el formulario y guardar llama a actualizar con su id`() = runTest {
        coEvery { gastoRepository.actualizarGasto(9, any()) } returns Resultado.Exito(DatosDePrueba.gasto(9))
        viewModel.iniciarSesion(DatosDePrueba.tecnico)

        viewModel.editarGasto(DatosDePrueba.gasto(9).copy(fecha = Validaciones.fechaHoy(), rendicionId = 1))
        assertEquals(9L, viewModel.form.value.idEdicion)
        viewModel.guardarGasto()

        coVerify { gastoRepository.actualizarGasto(9, any()) }
        coVerify(exactly = 0) { gastoRepository.crearGasto(any()) }
        assertEquals("Gasto actualizado", viewModel.mensaje.value)
    }

    @Test
    fun `nuevo gasto limpia un formulario que estaba en edicion`() = runTest {
        viewModel.editarGasto(DatosDePrueba.gasto(9))

        viewModel.nuevoGasto()

        assertNull(viewModel.form.value.idEdicion)
    }

    @Test
    fun `consumir guardado apaga la bandera de navegacion`() = runTest {
        coEvery { gastoRepository.crearGasto(any()) } returns Resultado.Exito(true)
        viewModel.iniciarSesion(DatosDePrueba.tecnico)
        llenarFormularioValido()
        viewModel.guardarGasto()

        viewModel.consumirGuardado()

        assertFalse(viewModel.form.value.guardadoOk)
    }

    @Test
    fun `eliminar gasto muestra mensaje y recarga la lista`() = runTest {
        coEvery { gastoRepository.eliminarGasto(4) } returns Resultado.Exito(true)
        viewModel.iniciarSesion(DatosDePrueba.tecnico)

        viewModel.eliminarGasto(4)

        assertEquals("Gasto eliminado", viewModel.mensaje.value)
        coVerify(exactly = 2) { gastoRepository.listarGastos(any(), any()) }  // al iniciar + al eliminar
    }

    // ---------- Flujo de aprobacion ----------

    @Test
    fun `jefatura aprueba y se envia su usuario como revisor`() = runTest {
        coEvery { gastoRepository.cambiarEstado(any(), any()) } returns Resultado.Exito(DatosDePrueba.gasto(1, "APROBADO"))
        viewModel.iniciarSesion(DatosDePrueba.jefatura)

        viewModel.aprobar(1)

        coVerify { gastoRepository.cambiarEstado(1, CambioEstadoRequest("APROBADO", "jefatura", null)) }
        assertEquals("Gasto #1: aprobado", viewModel.mensaje.value)
    }

    @Test
    fun `observar sin comentario no llama al microservicio`() = runTest {
        viewModel.iniciarSesion(DatosDePrueba.jefatura)

        viewModel.observar(1, "   ")

        assertEquals("Debe ingresar un comentario", viewModel.mensaje.value)
        coVerify(exactly = 0) { gastoRepository.cambiarEstado(any(), any()) }
    }

    @Test
    fun `rechazar con comentario envia el comentario`() = runTest {
        coEvery { gastoRepository.cambiarEstado(any(), any()) } returns Resultado.Exito(DatosDePrueba.gasto(2, "RECHAZADO"))
        viewModel.iniciarSesion(DatosDePrueba.jefatura)

        viewModel.rechazar(2, "Boleta ilegible")

        coVerify { gastoRepository.cambiarEstado(2, CambioEstadoRequest("RECHAZADO", "jefatura", "Boleta ilegible")) }
    }

    @Test
    fun `finanzas registra el pago con estado PAGADO`() = runTest {
        coEvery { gastoRepository.cambiarEstado(any(), any()) } returns Resultado.Exito(DatosDePrueba.gasto(3, "PAGADO"))
        viewModel.iniciarSesion(DatosDePrueba.finanzas)

        viewModel.registrarPago(3)

        coVerify { gastoRepository.cambiarEstado(3, match { it.estado == "PAGADO" && it.revisor == "finanzas" }) }
    }

    @Test
    fun `si la transicion no es valida se muestra el error del backend`() = runTest {
        coEvery { gastoRepository.cambiarEstado(any(), any()) } returns
                Resultado.Error("No se puede pasar de PENDIENTE a PAGADO", 400)
        viewModel.iniciarSesion(DatosDePrueba.finanzas)

        viewModel.registrarPago(3)

        assertEquals("No se puede pasar de PENDIENTE a PAGADO", viewModel.mensaje.value)
    }

    // ---------- Bitacora, sincronizacion, TeqRuta y exportacion ----------

    @Test
    fun `ver bitacora carga los registros y cerrarla la oculta`() = runTest {
        val registro = BitacoraDto(1, 5, "PENDIENTE", "APROBADO", "jefatura", null, "2026-12-01T10:00:00")
        coEvery { gastoRepository.obtenerBitacora(5) } returns Resultado.Exito(listOf(registro))

        viewModel.verBitacora(5)
        assertEquals(1, viewModel.bitacora.value!!.registros.size)
        assertFalse(viewModel.bitacora.value!!.cargando)

        viewModel.cerrarBitacora()
        assertNull(viewModel.bitacora.value)
    }

    @Test
    fun `sincronizar informa cuantos gastos se enviaron`() = runTest {
        coEvery { gastoRepository.sincronizarPendientes() } returns Resultado.Exito(2)
        viewModel.iniciarSesion(DatosDePrueba.tecnico)

        viewModel.sincronizar()

        assertEquals("2 gasto(s) sincronizado(s)", viewModel.mensaje.value)
    }

    @Test
    fun `importar traslado de TeqRuta crea un gasto del tecnico`() = runTest {
        val request = slot<GastoRequest>()
        coEvery { gastoRepository.crearGasto(capture(request)) } returns Resultado.Exito(true)
        viewModel.iniciarSesion(DatosDePrueba.tecnico)

        viewModel.importarTrasladoTeqRuta("Combustible", 18500, "TeqRuta: Los Ángeles")

        assertEquals("Combustible", request.captured.categoria)
        assertEquals(18500L, request.captured.monto)
        assertEquals("tecnico", request.captured.tecnico)
    }

    @Test
    fun `exportar incluye solo gastos aprobados y pagados`() = runTest {
        coEvery { gastoRepository.listarGastos(any(), any()) } returns Resultado.Exito(
            listOf(
                DatosDePrueba.gasto(1, "APROBADO"),
                DatosDePrueba.gasto(2, "PENDIENTE"),
                DatosDePrueba.gasto(3, "PAGADO")
            )
        )
        viewModel.iniciarSesion(DatosDePrueba.finanzas)

        val csv = viewModel.exportar("CSV")

        assertEquals(3, csv.lines().size)          // encabezado + 2 gastos
        assertFalse(csv.contains("PENDIENTE"))
        assertTrue(viewModel.exportar("JSON").startsWith("["))
    }

    @Test
    fun `sin sesion iniciada guardar no hace nada`() = runTest {
        llenarFormularioValido()

        viewModel.guardarGasto()

        coVerify(exactly = 0) { gastoRepository.crearGasto(any()) }
    }

    // ---------- Rendiciones, equipo y sincronizacion automatica ----------

    @Test
    fun `jefatura solo ve los gastos de los tecnicos de su equipo`() = runTest {
        coEvery { gastoRepository.listarGastos(any(), any()) } returns Resultado.Exito(
            listOf(
                DatosDePrueba.gasto(1).copy(tecnico = "tecnico"),
                DatosDePrueba.gasto(2).copy(tecnico = "tecnico3")   // es de otra jefatura
            )
        )

        viewModel.iniciarSesion(DatosDePrueba.jefatura)

        assertEquals(1, viewModel.lista.value.gastos.size)
        assertEquals("tecnico", viewModel.lista.value.gastos.first().tecnico)
        coVerify { catalogoRepository.obtenerEquipo("jefatura") }
    }

    @Test
    fun `al elegir una rendicion se copian su centro de costo y origen`() = runTest {
        viewModel.onRendicionChange(DatosDePrueba.rendicion)

        val form = viewModel.form.value
        assertEquals(1L, form.rendicionId)
        assertEquals("CC-102 - Comisiones de Servicio Macrozona Sur", form.centroCosto)
        assertEquals("Tarjeta corporativa", form.origenFondo)
    }

    @Test
    fun `guardar sin rendicion marca error`() = runTest {
        viewModel.iniciarSesion(DatosDePrueba.tecnico)
        llenarFormularioValido()
        viewModel.editarGasto(DatosDePrueba.gasto(1).copy(fecha = Validaciones.fechaHoy(), rendicionId = null))

        viewModel.guardarGasto()

        assertTrue(viewModel.form.value.errores.containsKey("rendicion"))
    }

    @Test
    fun `el gasto guardado lleva el id de la rendicion`() = runTest {
        val request = slot<GastoRequest>()
        coEvery { gastoRepository.crearGasto(capture(request)) } returns Resultado.Exito(true)
        viewModel.iniciarSesion(DatosDePrueba.tecnico)
        llenarFormularioValido()

        viewModel.guardarGasto()

        assertEquals(1L, request.captured.rendicionId)
    }

    @Test
    fun `al iniciar sesion se cargan las rendiciones del tecnico`() = runTest {
        viewModel.iniciarSesion(DatosDePrueba.tecnico)

        assertEquals("Gira Los Ángeles", viewModel.nombreRendicion(1))
        assertNull(viewModel.nombreRendicion(99))
        coVerify { gastoRepository.listarRendiciones("tecnico") }
    }

    @Test
    fun `crear rendicion sin nombre no llama al servidor`() = runTest {
        viewModel.iniciarSesion(DatosDePrueba.tecnico)

        viewModel.crearRendicion("  ", "CC-101", "Reembolso")

        assertEquals("Ingrese nombre y centro de costo de la rendición", viewModel.mensaje.value)
        coVerify(exactly = 0) { gastoRepository.crearRendicion(any()) }
    }

    @Test
    fun `crear rendicion la envia con el tecnico y recarga la lista`() = runTest {
        coEvery { gastoRepository.crearRendicion(any()) } returns Resultado.Exito(DatosDePrueba.rendicion)
        viewModel.iniciarSesion(DatosDePrueba.tecnico)

        viewModel.crearRendicion("Gira Chillán", "CC-101", "Reembolso")

        coVerify { gastoRepository.crearRendicion(match { it.nombre == "Gira Chillán" && it.tecnico == "tecnico" }) }
        assertEquals("Rendición creada", viewModel.mensaje.value)
    }

    @Test
    fun `eliminar rendicion con gastos muestra el error del backend`() = runTest {
        coEvery { gastoRepository.eliminarRendicion(1) } returns
                Resultado.Error("No se puede eliminar una rendición que tiene gastos", 400)
        viewModel.iniciarSesion(DatosDePrueba.tecnico)

        viewModel.eliminarRendicion(1)

        assertEquals("No se puede eliminar una rendición que tiene gastos", viewModel.mensaje.value)
    }

    @Test
    fun `sincronizacion automatica envia los pendientes cuando vuelve la red`() = runTest {
        coEvery { gastoRepository.contarPendientesDeEnvio() } returns 2
        coEvery { gastoRepository.sincronizarPendientes() } returns Resultado.Exito(2)

        viewModel.sincronizarAutomatico()

        assertEquals("Se enviaron 2 gasto(s) guardados sin conexión", viewModel.mensaje.value)
    }

    @Test
    fun `sincronizacion automatica sin pendientes no hace nada`() = runTest {
        viewModel.sincronizarAutomatico()

        coVerify(exactly = 0) { gastoRepository.sincronizarPendientes() }
        assertNull(viewModel.mensaje.value)
    }
}
