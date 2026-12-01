package com.duoc.teqgastos.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.rememberAsyncImagePainter
import com.duoc.teqgastos.model.Catalogos
import com.duoc.teqgastos.ui.components.Desplegable
import com.duoc.teqgastos.ui.components.EspacioV
import com.duoc.teqgastos.ui.theme.RojoRechazado
import com.duoc.teqgastos.ui.viewmodel.GastoViewModel
import com.duoc.teqgastos.util.Formato
import java.io.File

@Composable
fun RegistroGastoScreen(viewModel: GastoViewModel, onGuardado: () -> Unit) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val catalogo by viewModel.catalogo.collectAsStateWithLifecycle()
    val indicadores by viewModel.indicadores.collectAsStateWithLifecycle()
    val rendiciones by viewModel.rendiciones.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Cuando el ViewModel avisa que se guardo, volvemos atras (una sola vez)
    LaunchedEffect(form.guardadoOk) {
        if (form.guardadoOk) {
            viewModel.consumirGuardado()
            onGuardado()
        }
    }

    // ---------- Camara (RF1.3) ----------
    var uriTemporal by remember { mutableStateOf<Uri?>(null) }

    fun crearUriTemporal(): Uri {
        val archivo = File(context.cacheDir, "boleta_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.provider", archivo)
    }

    val camaraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        val uri = uriTemporal
        if (exito && uri != null) viewModel.onFotoTomada(uri.toString())
    }

    val permisoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) {
            val uri = crearUriTemporal()
            uriTemporal = uri
            camaraLauncher.launch(uri)
        }
    }

    fun tomarFoto() {
        val tienePermiso = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        if (tienePermiso) {
            val uri = crearUriTemporal()
            uriTemporal = uri
            camaraLauncher.launch(uri)
        } else {
            permisoLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // ---------- Calculos para mostrar en pantalla ----------
    val montoClp = viewModel.calcularMontoClp(form)
    val tope = viewModel.topeCategoria(form.categoria)
    val excedeTope = montoClp != null && tope != null && montoClp > tope

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            if (form.idEdicion == null) "Registrar gasto" else "Editar gasto #${form.idEdicion}",
            style = MaterialTheme.typography.headlineSmall
        )
        EspacioV(12)

        // RF1.1: cada gasto va dentro de una rendicion (carpeta)
        if (rendiciones.isEmpty()) {
            Text(
                "Primero crea una rendición en la pestaña Rendiciones",
                color = RojoRechazado,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Desplegable(
            etiqueta = "Rendición",
            opciones = rendiciones.map { it.nombre },
            seleccion = viewModel.nombreRendicion(form.rendicionId) ?: "",
            onSeleccion = { nombre ->
                val elegida = rendiciones.firstOrNull { it.nombre == nombre }
                if (elegida != null) viewModel.onRendicionChange(elegida)
            },
            error = form.errores["rendicion"],
            tag = "campo_rendicion"
        )

        OutlinedTextField(
            value = form.fecha,
            onValueChange = viewModel::onFechaChange,
            label = { Text("Fecha de la boleta (AAAA-MM-DD)") },
            isError = form.errores["fecha"] != null,
            supportingText = { form.errores["fecha"]?.let { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("campo_fecha")
        )

        // Moneda: CLP, UF o USD (conversion con mindicador.cl)
        Text("Moneda de la boleta", style = MaterialTheme.typography.labelLarge)
        Row {
            Catalogos.MONEDAS.forEach { moneda ->
                FilterChip(
                    selected = form.moneda == moneda,
                    onClick = { viewModel.onMonedaChange(moneda) },
                    label = { Text(moneda) },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }

        OutlinedTextField(
            value = form.monto,
            onValueChange = viewModel::onMontoChange,
            label = { Text("Monto en ${form.moneda}") },
            isError = form.errores["monto"] != null,
            supportingText = {
                val error = form.errores["monto"]
                when {
                    error != null -> Text(error)
                    form.moneda != "CLP" && montoClp != null -> Text("Equivale a ${Formato.clp(montoClp)} CLP")
                    form.moneda != "CLP" && indicadores.indicadores == null -> Text("Esperando valores de mindicador.cl…")
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("campo_monto")
        )

        Desplegable(
            etiqueta = "Categoría",
            opciones = catalogo.categorias.map { it.nombre },
            seleccion = form.categoria,
            onSeleccion = viewModel::onCategoriaChange,
            error = form.errores["categoria"],
            tag = "campo_categoria"
        )
        if (tope != null) {
            Text(
                "Tope de la categoría: ${Formato.clp(tope)}",
                style = MaterialTheme.typography.bodySmall,
                color = if (excedeTope) RojoRechazado else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (excedeTope) {
                Text(
                    "⚠ El monto supera el tope: debes justificarlo en la observación",
                    color = RojoRechazado,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        EspacioV()

        Desplegable(
            etiqueta = "Centro de costo",
            opciones = catalogo.centrosCosto.map { it.etiqueta() },
            seleccion = form.centroCosto,
            onSeleccion = viewModel::onCentroCostoChange,
            error = form.errores["centroCosto"],
            tag = "campo_cc"
        )

        OutlinedTextField(
            value = form.rutProveedor,
            onValueChange = viewModel::onRutChange,
            label = { Text("RUT del proveedor") },
            placeholder = { Text("76.123.456-0") },
            isError = form.errores["rut"] != null,
            supportingText = { form.errores["rut"]?.let { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("campo_rut")
        )

        OutlinedTextField(
            value = form.folio,
            onValueChange = viewModel::onFolioChange,
            label = { Text("N° de folio de la boleta") },
            isError = form.errores["folio"] != null,
            supportingText = { form.errores["folio"]?.let { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("campo_folio")
        )

        Text("Origen de fondos", style = MaterialTheme.typography.labelLarge)
        Catalogos.ORIGENES_FONDO.forEach { origen ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = form.origenFondo == origen, onClick = { viewModel.onOrigenChange(origen) })
                Text(origen)
            }
        }

        OutlinedTextField(
            value = form.observacion,
            onValueChange = viewModel::onObservacionChange,
            label = { Text("Observación / justificación") },
            isError = form.errores["observacion"] != null,
            supportingText = { form.errores["observacion"]?.let { Text(it) } },
            minLines = 2,
            modifier = Modifier.fillMaxWidth().testTag("campo_observacion")
        )

        OutlinedButton(onClick = { tomarFoto() }, modifier = Modifier.fillMaxWidth()) {
            Text(if (form.imagenBoletaUri == null) "📷 Fotografiar boleta (obligatorio)" else "📷 Cambiar foto")
        }
        form.errores["foto"]?.let { Text(it, color = RojoRechazado, style = MaterialTheme.typography.bodySmall) }

        form.imagenBoletaUri?.let { uri ->
            EspacioV()
            Card(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                Image(
                    painter = rememberAsyncImagePainter(uri),
                    contentDescription = "Foto de la boleta",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        EspacioV(16)
        Button(
            onClick = viewModel::guardarGasto,
            enabled = !form.guardando,
            modifier = Modifier.fillMaxWidth().testTag("boton_guardar")
        ) {
            if (form.guardando) CircularProgressIndicator(modifier = Modifier.size(20.dp))
            else Text(if (form.idEdicion == null) "Enviar a aprobación" else "Guardar cambios")
        }
        EspacioV(24)
    }
}
