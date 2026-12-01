package com.duoc.teqgastos.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Paleta Material 3 de TEQMED (azul clinico + verde de aprobacion)
val AzulTeqmed = Color(0xFF0B5C8C)
val AzulClaro = Color(0xFFD3E8F7)
val VerdeAprobado = Color(0xFF2E7D32)
val NaranjaPendiente = Color(0xFFE65100)
val RojoRechazado = Color(0xFFC62828)
val MoradoPagado = Color(0xFF6A1B9A)
val AmarilloObservado = Color(0xFFF9A825)

private val esquemaClaro = lightColorScheme(
    primary = AzulTeqmed,
    onPrimary = Color.White,
    primaryContainer = AzulClaro,
    onPrimaryContainer = Color(0xFF00324D),
    secondary = Color(0xFF00897B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCEDE8),
    error = RojoRechazado,
    background = Color(0xFFF7F9FB),
    surface = Color.White
)

@Composable
fun TeqGastosTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = esquemaClaro,
        content = content
    )
}
