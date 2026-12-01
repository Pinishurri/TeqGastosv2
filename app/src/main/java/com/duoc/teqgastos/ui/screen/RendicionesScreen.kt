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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.duoc.teqgastos.model.Catalogos
import com.duoc.teqgastos.ui.components.Desplegable
import com.duoc.teqgastos.ui.components.EspacioV
import com.duoc.teqgastos.ui.theme.RojoRechazado
import com.duoc.teqgastos.ui.viewmodel.GastoViewModel
import com.duoc.teqgastos.util.Formato

// RF1.1: el tecnico crea rendiciones (carpetas) con centro de costo y origen de fondos
@Composable
fun RendicionesScreen(viewModel: GastoViewModel) {
    val rendiciones by viewModel.rendiciones.collectAsStateWithLifecycle()
    val catalogo by viewModel.catalogo.collectAsStateWithLifecycle()
    val lista by viewModel.lista.collectAsStateWithLifecycle()

    // campos del formulario de nueva rendicion (estado local de la pantalla)
    var nombre by remember { mutableStateOf("") }
    var centroCosto by remember { mutableStateOf("") }
    var origen by remember { mutableStateOf(Catalogos.ORIGENES_FONDO.first()) }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Text("Mis rendiciones", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Nueva rendición", style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre (ej: Gira Chillán diciembre)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("campo_nombre_rendicion")
                    )
                    EspacioV()
                    Desplegable(
                        etiqueta = "Centro de costo",
                        opciones = catalogo.centrosCosto.map { it.etiqueta() },
                        seleccion = centroCosto,
                        onSeleccion = { centroCosto = it }
                    )
                    Text("Origen de fondos", style = MaterialTheme.typography.labelLarge)
                    Catalogos.ORIGENES_FONDO.forEach { opcion ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = origen == opcion, onClick = { origen = opcion })
                            Text(opcion)
                        }
                    }
                    Button(
                        onClick = {
                            viewModel.crearRendicion(nombre, centroCosto, origen)
                            nombre = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Crear rendición") }
                }
            }
            if (rendiciones.isEmpty()) {
                Text("Todavía no tienes rendiciones", modifier = Modifier.padding(vertical = 8.dp))
            }
        }

        items(rendiciones, key = { it.id }) { rendicion ->
            // total y cantidad de gastos de esta rendicion
            val gastosRendicion = lista.gastos.filter { it.rendicionId == rendicion.id }
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(rendicion.nombre, style = MaterialTheme.typography.titleMedium)
                        Text(rendicion.centroCosto, style = MaterialTheme.typography.bodySmall)
                        Text("${rendicion.origenFondo} · creada ${rendicion.fechaCreacion}", style = MaterialTheme.typography.bodySmall)
                        Text("${gastosRendicion.size} gasto(s) · Total ${Formato.clp(gastosRendicion.sumOf { it.monto })}")
                    }
                    // solo se puede borrar si esta vacia (el backend tambien lo valida)
                    if (gastosRendicion.isEmpty()) {
                        IconButton(onClick = { viewModel.eliminarRendicion(rendicion.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Eliminar rendición", tint = RojoRechazado)
                        }
                    }
                }
            }
        }
    }
}
