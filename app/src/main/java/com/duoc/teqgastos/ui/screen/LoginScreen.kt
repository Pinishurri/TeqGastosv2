package com.duoc.teqgastos.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.duoc.teqgastos.model.LoginUiState
import com.duoc.teqgastos.ui.components.EspacioV

/**
 * Pantalla "sin estado" (stateless): recibe el estado y avisa los eventos hacia arriba.
 * Por eso se puede probar con Compose UI Test sin ViewModel.
 */
@Composable
fun LoginScreen(
    estado: LoginUiState,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onIngresar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("TeqGastos", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
        Text("TEQMED SPA · Rendición de gastos en terreno", style = MaterialTheme.typography.bodyMedium)
        EspacioV(24)

        OutlinedTextField(
            value = estado.username,
            onValueChange = onUsernameChange,
            label = { Text("Usuario") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("campo_usuario")
        )
        EspacioV()
        OutlinedTextField(
            value = estado.password,
            onValueChange = onPasswordChange,
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth().testTag("campo_password")
        )

        if (estado.error != null) {
            EspacioV()
            Text(
                estado.error,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("error_login")
            )
        }
        EspacioV(16)

        Button(
            onClick = onIngresar,
            enabled = !estado.cargando,
            modifier = Modifier.fillMaxWidth().testTag("boton_ingresar")
        ) {
            if (estado.cargando) CircularProgressIndicator(modifier = Modifier.size(20.dp))
            else Text("Ingresar")
        }

        EspacioV(24)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Usuarios de prueba (clave 1234)", style = MaterialTheme.typography.labelLarge)
                Text("tecnico · jefatura · finanzas", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
