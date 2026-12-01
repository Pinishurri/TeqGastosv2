package com.duoc.teqgastos.ui.screen

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.duoc.teqgastos.model.Estados
import com.duoc.teqgastos.ui.components.BitacoraDialog
import com.duoc.teqgastos.ui.components.GastoCard
import com.duoc.teqgastos.ui.theme.MoradoPagado
import com.duoc.teqgastos.ui.viewmodel.GastoViewModel
import com.duoc.teqgastos.util.Formato

/** RF3.2 revision final y registro de pago + RF3.3 exportacion al ERP. */
@Composable
fun FinanzasScreen(viewModel: GastoViewModel) {
    val lista by viewModel.lista.collectAsStateWithLifecycle()
    val bitacora by viewModel.bitacora.collectAsStateWithLifecycle()
    val rendiciones by viewModel.rendiciones.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var verPagados by remember { mutableStateOf(false) }
    var exportacion by remember { mutableStateOf<Pair<String, String>?>(null) } // (formato, contenido)

    val aprobados = lista.gastos.filter { it.estado == Estados.APROBADO }
    val pagados = lista.gastos.filter { it.estado == Estados.PAGADO }
    val visibles = if (verPagados) pagados else aprobados

    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Text("Finanzas", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Por pagar: ${Formato.clp(aprobados.sumOf { it.monto })} (${aprobados.size})")
                    Text("Pagado: ${Formato.clp(pagados.sumOf { it.monto })} (${pagados.size})", color = MoradoPagado)
                }
            }
            Text("Exportar al ERP (aprobados + pagados)", style = MaterialTheme.typography.labelLarge)
            Row(modifier = Modifier.padding(vertical = 4.dp)) {
                OutlinedButton(
                    onClick = { exportacion = "CSV" to viewModel.exportar("CSV") },
                    modifier = Modifier.padding(end = 8.dp).testTag("exportar_csv")
                ) { Text("CSV") }
                OutlinedButton(onClick = { exportacion = "JSON" to viewModel.exportar("JSON") }) { Text("JSON") }
            }
            Row {
                FilterChip(
                    selected = !verPagados,
                    onClick = { verPagados = false },
                    label = { Text("Aprobados por pagar") },
                    modifier = Modifier.padding(end = 8.dp)
                )
                FilterChip(selected = verPagados, onClick = { verPagados = true }, label = { Text("Pagados") })
            }
            if (visibles.isEmpty()) {
                Text("Sin gastos en esta lista", modifier = Modifier.padding(vertical = 16.dp))
            }
        }
        items(visibles, key = { it.id }) { gasto ->
            GastoCard(gasto = gasto, mostrarTecnico = true, nombreRendicion = rendiciones.firstOrNull { it.id == gasto.rendicionId }?.nombre, mostrarBoleta = true, onClick = { viewModel.verBitacora(gasto.id) }) {
                if (gasto.estado == Estados.APROBADO) {
                    Button(onClick = { viewModel.registrarPago(gasto.id) }) { Text("Registrar pago") }
                }
            }
        }
    }

    exportacion?.let { (formato, contenido) ->
        AlertDialog(
            onDismissRequest = { exportacion = null },
            title = { Text("Exportación $formato") },
            text = {
                Column(modifier = Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState())) {
                    Text(contenido, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    // Comparte el archivo por correo, Drive, etc. (envio batch al ERP)
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = if (formato == "JSON") "application/json" else "text/csv"
                        putExtra(Intent.EXTRA_SUBJECT, "Exportación ERP TeqGastos ($formato)")
                        putExtra(Intent.EXTRA_TEXT, contenido)
                    }
                    context.startActivity(Intent.createChooser(intent, "Enviar exportación"))
                }) { Text("Compartir") }
            },
            dismissButton = { TextButton(onClick = { exportacion = null }) { Text("Cerrar") } }
        )
    }

    bitacora?.let { BitacoraDialog(it, onCerrar = viewModel::cerrarBitacora) }
}
