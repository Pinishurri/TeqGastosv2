package com.duoc.teqgastos.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.teqgastos.ui.components.EspacioV
import com.duoc.teqgastos.ui.viewmodel.GastoViewModel
import com.duoc.teqgastos.util.Formato

/** Un traslado calculado por el sistema TeqRuta (datos simulados de la integracion). */
private data class TrasladoTeqRuta(val ruta: String, val categoria: String, val monto: Long, val detalle: String)

private val trasladosSimulados = listOf(
    TrasladoTeqRuta("Concepción → Los Ángeles (125 km)", "Combustible", 18500, "TeqRuta: combustible gira Los Ángeles"),
    TrasladoTeqRuta("Peajes Autopista del Itata", "Peaje", 4800, "TeqRuta: peajes ruta Itata"),
    TrasladoTeqRuta("Concepción → Chillán (112 km)", "Combustible", 16900, "TeqRuta: combustible visita Hospital Herminda Martin")
)

/** RF1.5: importa traslados de TeqRuta como gastos de combustible y peaje. */
@Composable
fun ImportarTeqRutaScreen(viewModel: GastoViewModel, onImportado: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Importar traslados de TeqRuta", style = MaterialTheme.typography.titleLarge)
        Text(
            "Cada traslado se registra como gasto PENDIENTE en ms-gastos.",
            style = MaterialTheme.typography.bodySmall
        )
        EspacioV(12)
        trasladosSimulados.forEach { traslado ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(traslado.ruta, style = MaterialTheme.typography.titleSmall)
                    Text("${traslado.categoria}: ${Formato.clp(traslado.monto)}")
                    EspacioV()
                    Button(onClick = {
                        viewModel.importarTrasladoTeqRuta(traslado.categoria, traslado.monto, traslado.detalle)
                        onImportado()
                    }) {
                        Text("📥 Importar como gasto")
                    }
                }
            }
        }
    }
}
