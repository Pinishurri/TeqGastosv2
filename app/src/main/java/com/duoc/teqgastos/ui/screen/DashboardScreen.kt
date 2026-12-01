package com.duoc.teqgastos.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.duoc.teqgastos.data.remote.dto.GastoDto
import com.duoc.teqgastos.model.Estados
import com.duoc.teqgastos.model.Roles
import com.duoc.teqgastos.ui.components.BitacoraDialog
import com.duoc.teqgastos.ui.components.GastoCard
import com.duoc.teqgastos.ui.components.IndicadoresCard
import com.duoc.teqgastos.ui.theme.RojoRechazado
import com.duoc.teqgastos.ui.theme.VerdeAprobado
import com.duoc.teqgastos.ui.viewmodel.GastoViewModel
import com.duoc.teqgastos.util.Formato

@Composable
fun DashboardScreen(
    viewModel: GastoViewModel,
    rol: String,
    onNuevoGasto: () -> Unit,
    onImportarTeqRuta: () -> Unit,
    onEditarGasto: (GastoDto) -> Unit
) {
    val lista by viewModel.lista.collectAsStateWithLifecycle()
    val indicadores by viewModel.indicadores.collectAsStateWithLifecycle()
    val bitacora by viewModel.bitacora.collectAsStateWithLifecycle()
    val rendiciones by viewModel.rendiciones.collectAsStateWithLifecycle()
    var gastoAEliminar by remember { mutableStateOf<GastoDto?>(null) }

    val gastos = lista.gastos
    val totalRendido = gastos.filter { it.estado != Estados.RECHAZADO }.sumOf { it.monto }
    val totalAprobado = gastos.filter { it.estado == Estados.APROBADO || it.estado == Estados.PAGADO }.sumOf { it.monto }
    val esTecnico = rol == Roles.TECNICO

    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            if (lista.cargando) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            IndicadoresCard(indicadores, onReintentar = viewModel::cargarIndicadores)

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (esTecnico) "Mis gastos en terreno" else "Gastos de todo el equipo",
                            style = MaterialTheme.typography.titleMedium
                        )
                        IconButton(onClick = viewModel::cargarGastos) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Recargar")
                        }
                    }
                    Text("Total rendido: ${Formato.clp(totalRendido)}", style = MaterialTheme.typography.bodyLarge)
                    Text("Total aprobado: ${Formato.clp(totalAprobado)}", color = VerdeAprobado)
                    Text("${gastos.size} gasto(s) registrados", style = MaterialTheme.typography.bodySmall)
                }
            }

            // Aviso de gastos guardados sin conexion (RF1.4)
            if (lista.pendientesEnvio > 0) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${lista.pendientesEnvio} gasto(s) sin enviar")
                        Button(onClick = viewModel::sincronizar) { Text("Sincronizar") }
                    }
                }
            }

            if (esTecnico) {
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Button(onClick = onNuevoGasto, modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Text(" Nuevo gasto")
                    }
                    FilledTonalButton(onClick = onImportarTeqRuta, modifier = Modifier.weight(1f).padding(start = 4.dp)) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null)
                        Text(" TeqRuta")
                    }
                }
            }

            Text(
                "Toca un gasto para ver su bitácora",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            if (gastos.isEmpty() && !lista.cargando) {
                Text("No hay gastos registrados.")
            }
        }

        items(gastos, key = { it.id }) { gasto ->
            GastoCard(
                gasto = gasto,
                mostrarTecnico = !esTecnico,
                nombreRendicion = rendiciones.firstOrNull { it.id == gasto.rendicionId }?.nombre,
                mostrarBoleta = !esTecnico,
                onClick = { viewModel.verBitacora(gasto.id) }
            ) {
                // El tecnico solo puede editar/eliminar lo que aun no fue aprobado
                if (esTecnico && Estados.esEditable(gasto.estado)) {
                    IconButton(onClick = { onEditarGasto(gasto) }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Editar gasto ${gasto.id}")
                    }
                    IconButton(onClick = { gastoAEliminar = gasto }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Eliminar gasto ${gasto.id}", tint = RojoRechazado)
                    }
                }
            }
        }
    }

    gastoAEliminar?.let { gasto ->
        AlertDialog(
            onDismissRequest = { gastoAEliminar = null },
            title = { Text("Eliminar gasto #${gasto.id}") },
            text = { Text("¿Seguro que quieres eliminar el gasto de ${gasto.categoria} por ${Formato.clp(gasto.monto)}?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminarGasto(gasto.id)
                    gastoAEliminar = null
                }) { Text("Eliminar", color = RojoRechazado) }
            },
            dismissButton = { TextButton(onClick = { gastoAEliminar = null }) { Text("Cancelar") } }
        )
    }

    bitacora?.let { BitacoraDialog(it, onCerrar = viewModel::cerrarBitacora) }
}
