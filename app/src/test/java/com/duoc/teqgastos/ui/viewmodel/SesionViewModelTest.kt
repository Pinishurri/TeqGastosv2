package com.duoc.teqgastos.ui.viewmodel

import com.duoc.teqgastos.DatosDePrueba
import com.duoc.teqgastos.MainDispatcherRule
import com.duoc.teqgastos.data.repository.CatalogoRepository
import com.duoc.teqgastos.data.repository.Resultado
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class SesionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository: CatalogoRepository = mockk()
    private val viewModel = SesionViewModel(repository)

    @Test
    fun `login correcto guarda el usuario con su rol y borra la clave`() = runTest {
        coEvery { repository.login("jefatura", "1234") } returns Resultado.Exito(DatosDePrueba.jefatura)
        viewModel.onUsernameChange("jefatura")
        viewModel.onPasswordChange("1234")

        viewModel.iniciarSesion()

        assertEquals("JEFATURA", viewModel.estado.value.usuario?.rol)
        assertEquals("", viewModel.estado.value.password)
        assertFalse(viewModel.estado.value.cargando)
    }

    @Test
    fun `campos vacios muestran error sin llamar al servidor`() = runTest {
        viewModel.iniciarSesion()

        assertEquals("Ingrese usuario y contraseña", viewModel.estado.value.error)
        coVerify(exactly = 0) { repository.login(any(), any()) }
    }

    @Test
    fun `clave incorrecta muestra mensaje amigable`() = runTest {
        coEvery { repository.login(any(), any()) } returns Resultado.Error("Unauthorized", 401)
        viewModel.onUsernameChange("tecnico")
        viewModel.onPasswordChange("mala")

        viewModel.iniciarSesion()

        assertEquals("Usuario o contraseña incorrectos", viewModel.estado.value.error)
        assertNull(viewModel.estado.value.usuario)
    }

    @Test
    fun `sin conexion indica que ms-catalogo no responde`() = runTest {
        coEvery { repository.login(any(), any()) } returns Resultado.Error("Sin conexión con el servidor", 0)
        viewModel.onUsernameChange("tecnico")
        viewModel.onPasswordChange("1234")

        viewModel.iniciarSesion()

        assertEquals("No hay conexión con ms-catalogo (puerto 8081)", viewModel.estado.value.error)
    }

    @Test
    fun `otro error muestra el mensaje del servidor`() = runTest {
        coEvery { repository.login(any(), any()) } returns Resultado.Error("Error 500 del servidor", 500)
        viewModel.onUsernameChange("tecnico")
        viewModel.onPasswordChange("1234")

        viewModel.iniciarSesion()

        assertEquals("Error 500 del servidor", viewModel.estado.value.error)
    }

    @Test
    fun `escribir borra el error anterior y cerrar sesion limpia todo`() = runTest {
        viewModel.iniciarSesion()
        viewModel.onUsernameChange("t")
        assertNull(viewModel.estado.value.error)

        viewModel.cerrarSesion()
        assertEquals("", viewModel.estado.value.username)
    }
}
