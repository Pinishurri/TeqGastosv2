package com.duoc.teqgastos.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.duoc.teqgastos.BuildConfig
import com.duoc.teqgastos.data.remote.dto.GastoDto
import com.duoc.teqgastos.model.BitacoraState
import com.duoc.teqgastos.model.Estados
import com.duoc.teqgastos.model.IndicadoresState
import com.duoc.teqgastos.ui.theme.AmarilloObservado
import com.duoc.teqgastos.ui.theme.MoradoPagado
import com.duoc.teqgastos.ui.theme.NaranjaPendiente
import com.duoc.teqgastos.ui.theme.RojoRechazado
import com.duoc.teqgastos.ui.theme.VerdeAprobado
import com.duoc.teqgastos.util.Formato

fun colorEstado(estado: String): Color = when (estado) {
    Estados.APROBADO -> VerdeAprobado
    Estados.RECHAZADO -> RojoRechazado
    Estados.OBSERVADO -> AmarilloObservado
    Estados.PAGADO -> MoradoPagado
    else -> NaranjaPendiente
}

@Composable
fun EstadoChip(estado: String) {
    Surface(
        color = colorEstado(estado).copy(alpha = 0.15f),
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = estado,
            color = colorEstado(estado),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/** Tarjeta reutilizable para mostrar un gasto. "acciones" son los botones de cada pantalla. */
@Composable
fun GastoCard(
    gasto: GastoDto,
    mostrarTecnico: Boolean = false,
    nombreRendicion: String? = null,
    mostrarBoleta: Boolean = false,
    onClick: (() -> Unit)? = null,
    acciones: @Composable RowScope.() -> Unit = {}
) {
    Card(
        onClick = { onClick?.invoke() },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .testTag("gasto_${gasto.id}"),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "#${gasto.id} · ${gasto.categoria}",
                    style = MaterialTheme.typography.titleMedium
                )
                EstadoChip(gasto.estado)
            }
            Text(Formato.clp(gasto.monto), style = MaterialTheme.typography.headlineSmall)
            if (gasto.monedaOriginal != null && gasto.monedaOriginal != "CLP" && gasto.montoOriginal != null) {
                Text(
                    "Original: ${gasto.montoOriginal} ${gasto.monedaOriginal}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text("${gasto.fecha} · Folio ${gasto.folio} · RUT ${gasto.rutProveedor}", style = MaterialTheme.typography.bodySmall)
            Text(gasto.centroCosto, style = MaterialTheme.typography.bodySmall)
            Text("Fondo: ${gasto.origenFondo}", style = MaterialTheme.typography.bodySmall)
            if (mostrarTecnico) {
                Text("Técnico: ${gasto.tecnico}", style = MaterialTheme.typography.bodySmall)
            }
            if (nombreRendicion != null) {
                Text("Rendición: $nombreRendicion", style = MaterialTheme.typography.bodySmall)
            }
            // la foto se descarga desde ms-gastos (GET /api/gastos/{id}/boleta)
            if (mostrarBoleta && gasto.tieneBoleta) {
                Image(
                    painter = rememberAsyncImagePainter("${BuildConfig.GASTOS_URL}api/gastos/${gasto.id}/boleta"),
                    contentDescription = "Boleta del gasto ${gasto.id}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(140.dp).padding(vertical = 4.dp)
                )
            } else if (mostrarBoleta) {
                Text("Sin foto en el servidor", style = MaterialTheme.typography.labelSmall)
            }
            if (!gasto.observacion.isNullOrBlank()) {
                Text("Obs: ${gasto.observacion}", style = MaterialTheme.typography.bodySmall)
            }
            if (gasto.excedeTope) {
                Text("⚠ Excede el tope de la categoría", color = RojoRechazado, style = MaterialTheme.typography.labelMedium)
            }
            if (gasto.fueraDePlazo) {
                Text("⚠ Rendido fuera de plazo (más de 30 días)", color = NaranjaPendiente, style = MaterialTheme.typography.labelMedium)
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
                content = acciones
            )
        }
    }
}

/** Card con UF y dolar del dia desde la API externa mindicador.cl. */
@Composable
fun IndicadoresCard(estado: IndicadoresState, onReintentar: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val datos = estado.indicadores
            when {
                estado.cargando -> CircularProgressIndicator(modifier = Modifier.height(24.dp))
                datos != null -> Column {
                    Text("Indicadores (mindicador.cl) · ${datos.fecha}", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "UF ${Formato.decimal(datos.valorUf)}   ·   USD ${Formato.decimal(datos.valorDolar)}",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.testTag("indicadores")
                    )
                }
                else -> Text(estado.error ?: "Sin indicadores", style = MaterialTheme.typography.bodyMedium)
            }
            if (datos == null && !estado.cargando) {
                TextButton(onClick = onReintentar) { Text("Reintentar") }
            }
        }
    }
}

/** Dialogo con el historial de cambios de estado de un gasto. */
@Composable
fun BitacoraDialog(estado: BitacoraState, onCerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCerrar,
        confirmButton = { TextButton(onClick = onCerrar) { Text("Cerrar") } },
        title = { Text("Bitácora del gasto #${estado.gastoId}") },
        text = {
            if (estado.cargando) {
                CircularProgressIndicator()
            } else if (estado.registros.isEmpty()) {
                Text("Sin registros")
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(estado.registros) { r ->
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            Text(
                                "${r.estadoAnterior ?: "—"} → ${r.estadoNuevo}",
                                fontWeight = FontWeight.Bold,
                                color = colorEstado(r.estadoNuevo)
                            )
                            Text("${r.fechaHora.replace('T', ' ').take(16)} · ${r.revisor}", style = MaterialTheme.typography.bodySmall)
                            if (!r.comentario.isNullOrBlank()) {
                                Text("“${r.comentario}”", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    )
}

/** Pide un comentario obligatorio (para Observar o Rechazar). */
@Composable
fun ComentarioDialog(titulo: String, onConfirmar: (String) -> Unit, onCancelar: () -> Unit) {
    var comentario by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = {
            OutlinedTextField(
                value = comentario,
                onValueChange = { comentario = it },
                label = { Text("Comentario (obligatorio)") },
                modifier = Modifier.fillMaxWidth().testTag("campo_comentario")
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirmar(comentario) }, enabled = comentario.isNotBlank()) { Text("Confirmar") }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}

/** Lista desplegable de Material 3 (categoria, centro de costo). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Desplegable(
    etiqueta: String,
    opciones: List<String>,
    seleccion: String,
    onSeleccion: (String) -> Unit,
    error: String? = null,
    tag: String = ""
) {
    var expandido by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expandido, onExpandedChange = { expandido = !expandido }) {
        OutlinedTextField(
            value = seleccion,
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            isError = error != null,
            supportingText = { if (error != null) Text(error) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            modifier = Modifier.menuAnchor().fillMaxWidth().testTag(tag)
        )
        ExposedDropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            if (opciones.isEmpty()) {
                DropdownMenuItem(text = { Text("Sin datos: ¿está levantado ms-catalogo?") }, onClick = { expandido = false })
            }
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = {
                        onSeleccion(opcion)
                        expandido = false
                    }
                )
            }
        }
    }
}

@Composable
fun EspacioV(alto: Int = 8) = Spacer(modifier = Modifier.height(alto.dp))
