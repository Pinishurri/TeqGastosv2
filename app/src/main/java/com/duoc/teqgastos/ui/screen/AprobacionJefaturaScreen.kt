package com.duoc.teqgastos.ui.screen

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.duoc.teqgastos.model.Estados
import com.duoc.teqgastos.ui.components.BitacoraDialog
import com.duoc.teqgastos.ui.components.ComentarioDialog
import com.duoc.teqgastos.ui.components.GastoCard
import com.duoc.teqgastos.ui.theme.RojoRechazado
import com.duoc.teqgastos.ui.theme.VerdeAprobado
import com.duoc.teqgastos.ui.viewmodel.GastoViewModel

/** RF2.4: Jefatura aprueba, observa (con comentario) o rechaza desde el telefono. */
@Composable
fun AprobacionJefaturaScreen(viewModel: GastoViewModel) {
    val lista by viewModel.lista.collectAsStateWithLifecycle()
    val bitacora by viewModel.bitacora.collectAsStateWithLifecycle()
    val rendiciones by viewModel.rendiciones.collectAsStateWithLifecycle()
    var soloPendientes by remember { mutableStateOf(true) }
    // Par (idGasto, accion) cuando se abre el dialogo de comentario
    var dialogo by remember { mutableStateOf<Pair<Long, String>?>(null) }

    val gastos = if (soloPendientes) lista.gastos.filter { it.estado == Estados.PENDIENTE } else lista.gastos

    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Text("Aprobación de Jefatura", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
            Row {
                FilterChip(
                    selected = soloPendientes,
                    onClick = { soloPendientes = true },
                    label = { Text("Pendientes (${lista.gastos.count { it.estado == Estados.PENDIENTE }})") },
                    modifier = Modifier.padding(end = 8.dp)
                )
                FilterChip(selected = !soloPendientes, onClick = { soloPendientes = false }, label = { Text("Todos") })
            }
            if (gastos.isEmpty()) {
                Text("No hay gastos por revisar 🎉", modifier = Modifier.padding(vertical = 16.dp))
            }
        }
        items(gastos, key = { it.id }) { gasto ->
            GastoCard(gasto = gasto, mostrarTecnico = true, nombreRendicion = rendiciones.firstOrNull { it.id == gasto.rendicionId }?.nombre, mostrarBoleta = true, onClick = { viewModel.verBitacora(gasto.id) }) {
                if (gasto.estado == Estados.PENDIENTE) {
                    OutlinedButton(
                        onClick = { dialogo = gasto.id to Estados.RECHAZADO },
                        modifier = Modifier.padding(end = 4.dp)
                    ) { Text("Rechazar", color = RojoRechazado) }
                    OutlinedButton(
                        onClick = { dialogo = gasto.id to Estados.OBSERVADO },
                        modifier = Modifier.padding(end = 4.dp)
                    ) { Text("Observar") }
                    Button(
                        onClick = { viewModel.aprobar(gasto.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = VerdeAprobado),
                        modifier = Modifier.testTag("aprobar_${gasto.id}")
                    ) { Text("Aprobar") }
                }
            }
        }
    }

    dialogo?.let { (id, accion) ->
        ComentarioDialog(
            titulo = if (accion == Estados.RECHAZADO) "Rechazar gasto #$id" else "Observar gasto #$id",
            onConfirmar = { comentario ->
                if (accion == Estados.RECHAZADO) viewModel.rechazar(id, comentario) else viewModel.observar(id, comentario)
                dialogo = null
            },
            onCancelar = { dialogo = null }
        )
    }

    bitacora?.let { BitacoraDialog(it, onCerrar = viewModel::cerrarBitacora) }
}
