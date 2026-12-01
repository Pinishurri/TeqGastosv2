package com.duoc.teqgastos.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.duoc.teqgastos.model.LoginUiState
import com.duoc.teqgastos.ui.screen.LoginScreen
import com.duoc.teqgastos.ui.theme.TeqGastosTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Prueba de UI con Compose (se ejecuta en el emulador: carpeta androidTest). */
@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun escribirEnLosCamposYPresionarIngresarAvisaAlViewModel() {
        var usuarioEscrito = ""
        var ingreso = false
        composeRule.setContent {
            TeqGastosTheme {
                LoginScreen(
                    estado = LoginUiState(),
                    onUsernameChange = { usuarioEscrito = it },
                    onPasswordChange = {},
                    onIngresar = { ingreso = true }
                )
            }
        }

        composeRule.onNodeWithTag("campo_usuario").performTextInput("tecnico")
        composeRule.onNodeWithTag("boton_ingresar").performClick()

        assertEquals("tecnico", usuarioEscrito)
        assertTrue(ingreso)
    }

    @Test
    fun muestraElMensajeDeError() {
        composeRule.setContent {
            TeqGastosTheme {
                LoginScreen(
                    estado = LoginUiState(error = "Usuario o contraseña incorrectos"),
                    onUsernameChange = {}, onPasswordChange = {}, onIngresar = {}
                )
            }
        }

        composeRule.onNodeWithTag("error_login").assertIsDisplayed()
        composeRule.onNodeWithText("Usuario o contraseña incorrectos").assertIsDisplayed()
    }
}
