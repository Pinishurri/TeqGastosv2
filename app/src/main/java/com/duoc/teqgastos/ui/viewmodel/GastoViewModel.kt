package com.duoc.teqgastos.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.teqgastos.data.remote.dto.CambioEstadoRequest
import com.duoc.teqgastos.data.remote.dto.GastoDto
import com.duoc.teqgastos.data.remote.dto.GastoRequest
import com.duoc.teqgastos.data.remote.dto.RendicionDto
import com.duoc.teqgastos.data.remote.dto.RendicionRequest
import com.duoc.teqgastos.data.remote.dto.UsuarioDto
import com.duoc.teqgastos.data.repository.CatalogoRepository
import com.duoc.teqgastos.data.repository.GastoRepository
import com.duoc.teqgastos.data.repository.IndicadorRepository
import com.duoc.teqgastos.data.repository.Resultado
import com.duoc.teqgastos.model.BitacoraState
import com.duoc.teqgastos.model.CatalogoState
import com.duoc.teqgastos.model.Estados
import com.duoc.teqgastos.model.GastoFormState
import com.duoc.teqgastos.model.IndicadoresState
import com.duoc.teqgastos.model.ListaGastosState
import com.duoc.teqgastos.model.Roles
import com.duoc.teqgastos.util.ExportadorErp
import com.duoc.teqgastos.util.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// ViewModel principal: las pantallas leen estos StateFlow y llaman a estas funciones
class GastoViewModel(
    private val gastoRepository: GastoRepository,
    private val catalogoRepository: CatalogoRepository,
    private val indicadorRepository: IndicadorRepository
) : ViewModel() {

    private val _form = MutableStateFlow(GastoFormState())
    val form: StateFlow<GastoFormState> = _form

    private val _lista = MutableStateFlow(ListaGastosState())
    val lista: StateFlow<ListaGastosState> = _lista

    private val _catalogo = MutableStateFlow(CatalogoState())
    val catalogo: StateFlow<CatalogoState> = _catalogo

    private val _indicadores = MutableStateFlow(IndicadoresState())
    val indicadores: StateFlow<IndicadoresState> = _indicadores

    private val _bitacora = MutableStateFlow<BitacoraState?>(null)
    val bitacora: StateFlow<BitacoraState?> = _bitacora

    // mensaje para el Snackbar
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje

    // rendiciones (carpetas) del tecnico, o todas si es jefatura/finanzas
    private val _rendiciones = MutableStateFlow<List<RendicionDto>>(emptyList())
    val rendiciones: StateFlow<List<RendicionDto>> = _rendiciones

    private var usuario: UsuarioDto? = null

    // usernames de los tecnicos del equipo (solo para jefatura)
    private var equipo: List<String> = emptyList()

    // ---------- Sesion ----------

    fun iniciarSesion(usuarioLogueado: UsuarioDto) {
        usuario = usuarioLogueado
        _form.value = GastoFormState()
        cargarGastos()
        cargarRendiciones()
        cargarCatalogos()
        cargarIndicadores()
        sincronizarAutomatico()
    }

    fun cerrarSesion() {
        usuario = null
        equipo = emptyList()
        _rendiciones.value = emptyList()
        _lista.value = ListaGastosState()
        _form.value = GastoFormState()
        _bitacora.value = null
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    // ---------- Cargar datos ----------

    fun cargarGastos() {
        val u = usuario ?: return
        // el tecnico ve solo sus gastos, jefatura y finanzas ven todos
        var filtroTecnico: String? = null
        if (u.rol == Roles.TECNICO) {
            filtroTecnico = u.username
        }
        _lista.value = _lista.value.copy(cargando = true)

        viewModelScope.launch {
            // la jefatura solo ve a su equipo: primero pido sus tecnicos a ms-catalogo
            if (u.rol == Roles.JEFATURA && equipo.isEmpty()) {
                val resultadoEquipo = catalogoRepository.obtenerEquipo(u.username)
                if (resultadoEquipo is Resultado.Exito) {
                    equipo = resultadoEquipo.datos.map { it.username }
                }
            }
            val resultado = gastoRepository.listarGastos(tecnico = filtroTecnico)
            when (resultado) {
                is Resultado.Exito -> {
                    var gastos = resultado.datos
                    if (u.rol == Roles.JEFATURA && equipo.isNotEmpty()) {
                        gastos = gastos.filter { it.tecnico in equipo }
                    }
                    _lista.value = _lista.value.copy(gastos = gastos, cargando = false)
                }
                is Resultado.Error -> {
                    _lista.value = _lista.value.copy(cargando = false)
                    _mensaje.value = resultado.mensaje
                }
            }
            val pendientes = gastoRepository.contarPendientesDeEnvio()
            _lista.value = _lista.value.copy(pendientesEnvio = pendientes)
        }
    }

    fun cargarRendiciones() {
        val u = usuario ?: return
        var filtroTecnico: String? = null
        if (u.rol == Roles.TECNICO) {
            filtroTecnico = u.username
        }
        viewModelScope.launch {
            val resultado = gastoRepository.listarRendiciones(filtroTecnico)
            if (resultado is Resultado.Exito) {
                _rendiciones.value = resultado.datos
            }
        }
    }

    fun cargarCatalogos() {
        viewModelScope.launch {
            val categorias = catalogoRepository.obtenerCategorias()
            val centros = catalogoRepository.obtenerCentrosCosto()
            _catalogo.value = CatalogoState(
                categorias = if (categorias is Resultado.Exito) categorias.datos else emptyList(),
                centrosCosto = if (centros is Resultado.Exito) centros.datos else emptyList()
            )
        }
    }

    // API externa mindicador.cl (RF3.1)
    fun cargarIndicadores() {
        _indicadores.value = IndicadoresState(cargando = true)
        viewModelScope.launch {
            val resultado = indicadorRepository.obtenerIndicadores()
            if (resultado is Resultado.Exito) {
                _indicadores.value = IndicadoresState(indicadores = resultado.datos)
            } else {
                _indicadores.value = IndicadoresState(error = "No se pudo consultar mindicador.cl")
            }
        }
    }

    // ---------- Formulario ----------
    // cada vez que cambia un campo se borra el error de ese campo

    fun onFechaChange(valor: String) {
        _form.value = _form.value.copy(fecha = valor, errores = _form.value.errores - "fecha")
    }

    fun onMonedaChange(valor: String) {
        _form.value = _form.value.copy(moneda = valor, errores = _form.value.errores - "monto")
    }

    fun onMontoChange(valor: String) {
        _form.value = _form.value.copy(monto = valor, errores = _form.value.errores - "monto")
    }

    fun onCategoriaChange(valor: String) {
        _form.value = _form.value.copy(categoria = valor, errores = _form.value.errores - "categoria")
    }

    fun onCentroCostoChange(valor: String) {
        _form.value = _form.value.copy(centroCosto = valor, errores = _form.value.errores - "centroCosto")
    }

    fun onRutChange(valor: String) {
        _form.value = _form.value.copy(rutProveedor = valor, errores = _form.value.errores - "rut")
    }

    fun onFolioChange(valor: String) {
        _form.value = _form.value.copy(folio = valor, errores = _form.value.errores - "folio")
    }

    // al elegir la rendicion se copian su centro de costo y su origen de fondos
    fun onRendicionChange(rendicion: RendicionDto) {
        _form.value = _form.value.copy(
            rendicionId = rendicion.id,
            centroCosto = rendicion.centroCosto,
            origenFondo = rendicion.origenFondo,
            errores = _form.value.errores - "rendicion" - "centroCosto"
        )
    }

    fun nombreRendicion(id: Long?): String? {
        if (id == null) return null
        for (r in _rendiciones.value) {
            if (r.id == id) return r.nombre
        }
        return null
    }

    fun onOrigenChange(valor: String) {
        _form.value = _form.value.copy(origenFondo = valor)
    }

    fun onObservacionChange(valor: String) {
        _form.value = _form.value.copy(observacion = valor, errores = _form.value.errores - "observacion")
    }

    fun onFotoTomada(uri: String) {
        _form.value = _form.value.copy(imagenBoletaUri = uri, errores = _form.value.errores - "foto")
    }

    // Monto del formulario pasado a pesos (null si no se puede calcular)
    fun calcularMontoClp(form: GastoFormState = _form.value): Long? {
        val valor = Validaciones.parsearMonto(form.monto, form.moneda) ?: return null
        val datos = _indicadores.value.indicadores
        return Validaciones.convertirAClp(valor, form.moneda, datos?.valorUf, datos?.valorDolar)
    }

    fun topeCategoria(nombre: String): Long? {
        for (categoria in _catalogo.value.categorias) {
            if (categoria.nombre == nombre) return categoria.tope
        }
        return null
    }

    fun nuevoGasto() {
        _form.value = GastoFormState()
    }

    // Llena el formulario con un gasto que ya existe para editarlo
    fun editarGasto(gasto: GastoDto) {
        val moneda = gasto.monedaOriginal ?: "CLP"
        var montoTexto = gasto.monto.toString()
        if (moneda != "CLP" && gasto.montoOriginal != null) {
            montoTexto = gasto.montoOriginal.toString()
        }
        _form.value = GastoFormState(
            idEdicion = gasto.id,
            rendicionId = gasto.rendicionId,
            fecha = gasto.fecha,
            moneda = moneda,
            monto = montoTexto,
            categoria = gasto.categoria,
            centroCosto = gasto.centroCosto,
            rutProveedor = gasto.rutProveedor,
            folio = gasto.folio,
            origenFondo = gasto.origenFondo,
            imagenBoletaUri = gasto.imagenBoletaUri,
            observacion = gasto.observacion ?: ""
        )
    }

    // Valida y despues crea (POST) o actualiza (PUT) el gasto
    fun guardarGasto() {
        val u = usuario ?: return
        val form = _form.value
        val montoClp = calcularMontoClp(form)
        val errores = Validaciones.validarGasto(form, montoClp, topeCategoria(form.categoria))
        if (errores.isNotEmpty() || montoClp == null) {
            _form.value = form.copy(errores = errores)
            return
        }

        var montoOriginal: Double? = null
        if (form.moneda != "CLP") {
            montoOriginal = Validaciones.parsearMonto(form.monto, form.moneda)
        }
        val request = GastoRequest(
            fecha = form.fecha,
            categoria = form.categoria,
            centroCosto = form.centroCosto,
            rutProveedor = Validaciones.normalizarRut(form.rutProveedor),
            folio = form.folio.trim(),
            monto = montoClp,
            monedaOriginal = form.moneda,
            montoOriginal = montoOriginal,
            origenFondo = form.origenFondo,
            imagenBoletaUri = form.imagenBoletaUri,
            observacion = form.observacion.ifBlank { null },
            tecnico = u.username,
            rendicionId = form.rendicionId
        )

        _form.value = form.copy(errores = emptyMap(), guardando = true)
        viewModelScope.launch {
            if (form.idEdicion == null) {
                val resultado = gastoRepository.crearGasto(request)
                when (resultado) {
                    is Resultado.Exito -> {
                        if (resultado.datos) {
                            _mensaje.value = "Gasto enviado a aprobación"
                        } else {
                            _mensaje.value = "Sin conexión: gasto guardado en el teléfono, se enviará al sincronizar"
                        }
                        _form.value = GastoFormState(guardadoOk = true)
                        cargarGastos()
                    }
                    is Resultado.Error -> {
                        _form.value = _form.value.copy(guardando = false)
                        _mensaje.value = resultado.mensaje
                    }
                }
            } else {
                val resultado = gastoRepository.actualizarGasto(form.idEdicion, request)
                when (resultado) {
                    is Resultado.Exito -> {
                        _mensaje.value = "Gasto actualizado"
                        _form.value = GastoFormState(guardadoOk = true)
                        cargarGastos()
                    }
                    is Resultado.Error -> {
                        _form.value = _form.value.copy(guardando = false)
                        _mensaje.value = resultado.mensaje
                    }
                }
            }
        }
    }

    // la pantalla lo llama despues de navegar, para que no navegue dos veces
    fun consumirGuardado() {
        _form.value = _form.value.copy(guardadoOk = false)
    }

    fun eliminarGasto(id: Long) {
        viewModelScope.launch {
            val resultado = gastoRepository.eliminarGasto(id)
            when (resultado) {
                is Resultado.Exito -> {
                    _mensaje.value = "Gasto eliminado"
                    cargarGastos()
                }
                is Resultado.Error -> _mensaje.value = resultado.mensaje
            }
        }
    }

    // ---------- Aprobacion (RF2.4) y pago (RF3.2) ----------

    fun aprobar(id: Long) {
        cambiarEstado(id, Estados.APROBADO, null)
    }

    fun observar(id: Long, comentario: String) {
        cambiarEstado(id, Estados.OBSERVADO, comentario)
    }

    fun rechazar(id: Long, comentario: String) {
        cambiarEstado(id, Estados.RECHAZADO, comentario)
    }

    fun registrarPago(id: Long) {
        cambiarEstado(id, Estados.PAGADO, "Pago registrado por Finanzas")
    }

    private fun cambiarEstado(id: Long, nuevoEstado: String, comentario: String?) {
        val u = usuario ?: return
        // observar y rechazar necesitan comentario
        if ((nuevoEstado == Estados.OBSERVADO || nuevoEstado == Estados.RECHAZADO) && comentario.isNullOrBlank()) {
            _mensaje.value = "Debe ingresar un comentario"
            return
        }
        viewModelScope.launch {
            val resultado = gastoRepository.cambiarEstado(id, CambioEstadoRequest(nuevoEstado, u.username, comentario))
            when (resultado) {
                is Resultado.Exito -> {
                    _mensaje.value = "Gasto #$id: ${nuevoEstado.lowercase()}"
                    cargarGastos()
                }
                is Resultado.Error -> _mensaje.value = resultado.mensaje
            }
        }
    }

    // ---------- Bitacora (RF2.5) ----------

    fun verBitacora(id: Long) {
        _bitacora.value = BitacoraState(gastoId = id)
        viewModelScope.launch {
            val resultado = gastoRepository.obtenerBitacora(id)
            when (resultado) {
                is Resultado.Exito -> _bitacora.value = BitacoraState(id, resultado.datos, cargando = false)
                is Resultado.Error -> {
                    _bitacora.value = null
                    _mensaje.value = resultado.mensaje
                }
            }
        }
    }

    fun cerrarBitacora() {
        _bitacora.value = null
    }

    // ---------- Offline (RF1.4) ----------

    fun sincronizar() {
        viewModelScope.launch {
            val resultado = gastoRepository.sincronizarPendientes()
            when (resultado) {
                is Resultado.Exito -> {
                    _mensaje.value = "${resultado.datos} gasto(s) sincronizado(s)"
                    cargarGastos()
                }
                is Resultado.Error -> _mensaje.value = resultado.mensaje
            }
        }
    }

    // Se llama desde MainActivity cuando vuelve la conexion (y al iniciar sesion).
    // Si no hay nada pendiente no hace nada, y si falla no muestra error.
    fun sincronizarAutomatico() {
        viewModelScope.launch {
            if (gastoRepository.contarPendientesDeEnvio() == 0) return@launch
            val resultado = gastoRepository.sincronizarPendientes()
            if (resultado is Resultado.Exito && resultado.datos > 0) {
                _mensaje.value = "Se enviaron ${resultado.datos} gasto(s) guardados sin conexión"
                cargarGastos()
            }
        }
    }

    // ---------- Rendiciones (RF1.1) ----------

    fun crearRendicion(nombre: String, centroCosto: String, origenFondo: String) {
        val u = usuario ?: return
        if (nombre.isBlank() || centroCosto.isBlank()) {
            _mensaje.value = "Ingrese nombre y centro de costo de la rendición"
            return
        }
        viewModelScope.launch {
            val resultado = gastoRepository.crearRendicion(RendicionRequest(nombre.trim(), centroCosto, origenFondo, u.username))
            when (resultado) {
                is Resultado.Exito -> {
                    _mensaje.value = "Rendición creada"
                    cargarRendiciones()
                }
                is Resultado.Error -> _mensaje.value = resultado.mensaje
            }
        }
    }

    fun eliminarRendicion(id: Long) {
        viewModelScope.launch {
            val resultado = gastoRepository.eliminarRendicion(id)
            when (resultado) {
                is Resultado.Exito -> {
                    _mensaje.value = "Rendición eliminada"
                    cargarRendiciones()
                }
                is Resultado.Error -> _mensaje.value = resultado.mensaje
            }
        }
    }

    // ---------- TeqRuta (RF1.5) ----------

    fun importarTrasladoTeqRuta(categoria: String, monto: Long, detalle: String) {
        val u = usuario ?: return
        val request = GastoRequest(
            fecha = Validaciones.fechaHoy(),
            categoria = categoria,
            centroCosto = "CC-102 - Comisiones de Servicio Macrozona Sur",
            rutProveedor = "TEQRUTA",
            folio = "TR" + (System.currentTimeMillis() % 1000000),
            monto = monto,
            origenFondo = "Fondo por rendir",
            observacion = detalle,
            tecnico = u.username,
            rendicionId = _rendiciones.value.firstOrNull()?.id   // se agrega a la rendicion mas reciente
        )
        viewModelScope.launch {
            val resultado = gastoRepository.crearGasto(request)
            when (resultado) {
                is Resultado.Exito -> {
                    _mensaje.value = "Traslado importado como gasto de $categoria"
                    cargarGastos()
                }
                is Resultado.Error -> _mensaje.value = resultado.mensaje
            }
        }
    }

    // ---------- Exportar al ERP (RF3.3) ----------

    fun gastosParaExportar(): List<GastoDto> {
        return _lista.value.gastos.filter { it.estado == Estados.APROBADO || it.estado == Estados.PAGADO }
    }

    fun exportar(formato: String): String {
        if (formato == "JSON") {
            return ExportadorErp.aJson(gastosParaExportar())
        }
        return ExportadorErp.aCsv(gastosParaExportar())
    }
}
