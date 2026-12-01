package com.duoc.teqgastos.gastos.service;

import com.duoc.teqgastos.gastos.client.CatalogoClient;
import com.duoc.teqgastos.gastos.dto.CambioEstadoRequest;
import com.duoc.teqgastos.gastos.dto.GastoRequest;
import com.duoc.teqgastos.gastos.exception.GastoDuplicadoException;
import com.duoc.teqgastos.gastos.exception.RecursoNoEncontradoException;
import com.duoc.teqgastos.gastos.exception.ReglaNegocioException;
import com.duoc.teqgastos.gastos.model.Bitacora;
import com.duoc.teqgastos.gastos.model.EstadoGasto;
import com.duoc.teqgastos.gastos.model.Gasto;
import com.duoc.teqgastos.gastos.repository.BitacoraRepository;
import com.duoc.teqgastos.gastos.repository.GastoRepository;
import com.duoc.teqgastos.gastos.repository.RendicionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * Aqui viven las reglas del negocio de TEQMED:
 * RF2.1 topes por categoria, RF2.2 duplicados, RF2.3 plazos,
 * RF2.4 flujo de aprobacion y RF2.5 bitacora.
 */
@Service
public class GastoService {

    /** Dias maximos entre la fecha de la boleta y su rendicion. */
    public static final int PLAZO_DIAS = 30;

    private final GastoRepository gastoRepository;
    private final BitacoraRepository bitacoraRepository;
    private final CatalogoClient catalogoClient;
    private final RendicionRepository rendicionRepository;

    // carpeta donde se guardan las fotos de las boletas
    private static final Path CARPETA_BOLETAS = Path.of("data", "boletas");

    public GastoService(GastoRepository gastoRepository,
                        BitacoraRepository bitacoraRepository,
                        CatalogoClient catalogoClient,
                        RendicionRepository rendicionRepository) {
        this.gastoRepository = gastoRepository;
        this.bitacoraRepository = bitacoraRepository;
        this.catalogoClient = catalogoClient;
        this.rendicionRepository = rendicionRepository;
    }

    // ---------- Consultas ----------

    public List<Gasto> listar(String estado, String tecnico) {
        if (tecnico != null && !tecnico.isBlank()) {
            List<Gasto> delTecnico = gastoRepository.findByTecnicoOrderByFechaRegistroDesc(tecnico);
            if (estado == null || estado.isBlank()) {
                return delTecnico;
            }
            EstadoGasto filtro = convertirEstado(estado);
            return delTecnico.stream().filter(g -> g.getEstado() == filtro).toList();
        }
        if (estado != null && !estado.isBlank()) {
            return gastoRepository.findByEstadoOrderByFechaRegistroDesc(convertirEstado(estado));
        }
        return gastoRepository.findAllByOrderByFechaRegistroDesc();
    }

    public Gasto buscarPorId(Long id) {
        return gastoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Gasto " + id + " no existe"));
    }

    public List<Bitacora> bitacora(Long gastoId) {
        buscarPorId(gastoId);
        return bitacoraRepository.findByGastoIdOrderByFechaHoraAsc(gastoId);
    }

    // ---------- CRUD ----------

    @Transactional
    public Gasto crear(GastoRequest request) {
        validarFecha(request.fecha());
        String rut = normalizarRut(request.rutProveedor());
        String folio = request.folio().trim();

        if (gastoRepository.existsByFolioAndMontoAndFechaAndRutProveedor(folio, request.monto(), request.fecha(), rut)) {
            throw new GastoDuplicadoException("Gasto duplicado: ya existe una boleta con el folio " + folio
                    + ", mismo monto, fecha y proveedor");
        }

        Gasto gasto = new Gasto();
        copiarDatos(gasto, request);
        aplicarReglasDeNegocio(gasto);

        Gasto guardado = gastoRepository.save(gasto);
        bitacoraRepository.save(new Bitacora(guardado.getId(), null, EstadoGasto.PENDIENTE.name(),
                request.tecnico(), "Gasto registrado"));
        return guardado;
    }

    @Transactional
    public Gasto actualizar(Long id, GastoRequest request) {
        Gasto gasto = buscarPorId(id);
        if (!gasto.getEstado().esEditable()) {
            throw new ReglaNegocioException("No se puede editar un gasto en estado " + gasto.getEstado());
        }
        validarFecha(request.fecha());
        String rut = normalizarRut(request.rutProveedor());
        if (gastoRepository.existsByFolioAndMontoAndFechaAndRutProveedorAndIdNot(
                request.folio().trim(), request.monto(), request.fecha(), rut, id)) {
            throw new GastoDuplicadoException("Gasto duplicado: ya existe otra boleta con esos datos");
        }

        copiarDatos(gasto, request);
        aplicarReglasDeNegocio(gasto);

        // Si Jefatura lo habia observado, al corregirlo vuelve a quedar PENDIENTE de revision.
        if (gasto.getEstado() == EstadoGasto.OBSERVADO) {
            gasto.setEstado(EstadoGasto.PENDIENTE);
            bitacoraRepository.save(new Bitacora(id, EstadoGasto.OBSERVADO.name(), EstadoGasto.PENDIENTE.name(),
                    request.tecnico(), "Corregido por el técnico"));
        }
        return gastoRepository.save(gasto);
    }

    @Transactional
    public void eliminar(Long id) {
        Gasto gasto = buscarPorId(id);
        if (!gasto.getEstado().esEditable()) {
            throw new ReglaNegocioException("Solo se pueden eliminar gastos PENDIENTES u OBSERVADOS");
        }
        gastoRepository.delete(gasto);
    }

    // ---------- Flujo de aprobacion ----------

    @Transactional
    public Gasto cambiarEstado(Long id, CambioEstadoRequest request) {
        Gasto gasto = buscarPorId(id);
        EstadoGasto actual = gasto.getEstado();
        EstadoGasto nuevo = convertirEstado(request.estado());

        if (!actual.puedeCambiarA(nuevo)) {
            throw new ReglaNegocioException("No se puede pasar de " + actual + " a " + nuevo);
        }
        boolean exigeComentario = nuevo == EstadoGasto.OBSERVADO || nuevo == EstadoGasto.RECHAZADO;
        if (exigeComentario && (request.comentario() == null || request.comentario().isBlank())) {
            throw new ReglaNegocioException("Para " + nuevo + " debe ingresar un comentario");
        }

        gasto.setEstado(nuevo);
        Gasto guardado = gastoRepository.save(gasto);
        bitacoraRepository.save(new Bitacora(id, actual.name(), nuevo.name(), request.revisor(), request.comentario()));
        return guardado;
    }

    // ---------- Foto de la boleta (RF1.3) ----------

    public Gasto guardarBoleta(Long id, byte[] imagen) {
        Gasto gasto = buscarPorId(id);
        if (imagen == null || imagen.length == 0) {
            throw new ReglaNegocioException("La imagen viene vacía");
        }
        try {
            Files.createDirectories(CARPETA_BOLETAS);
            Files.write(CARPETA_BOLETAS.resolve("gasto_" + id + ".jpg"), imagen);
        } catch (IOException e) {
            throw new ReglaNegocioException("No se pudo guardar la imagen: " + e.getMessage());
        }
        gasto.setTieneBoleta(true);
        return gastoRepository.save(gasto);
    }

    public byte[] leerBoleta(Long id) {
        Path archivo = CARPETA_BOLETAS.resolve("gasto_" + id + ".jpg");
        if (!Files.exists(archivo)) {
            throw new RecursoNoEncontradoException("El gasto " + id + " no tiene boleta");
        }
        try {
            return Files.readAllBytes(archivo);
        } catch (IOException e) {
            throw new ReglaNegocioException("No se pudo leer la imagen");
        }
    }

    // ---------- Exportacion ERP (RF3.3) ----------

    public String exportarCsv() {
        List<Gasto> gastos = gastoRepository.findByEstadoIn(List.of(EstadoGasto.APROBADO, EstadoGasto.PAGADO));
        StringBuilder csv = new StringBuilder("id;fecha;tecnico;categoria;centroCosto;rutProveedor;folio;monto;origenFondo;estado\n");
        for (Gasto g : gastos) {
            csv.append(g.getId()).append(';')
                    .append(g.getFecha()).append(';')
                    .append(limpiar(g.getTecnico())).append(';')
                    .append(limpiar(g.getCategoria())).append(';')
                    .append(limpiar(g.getCentroCosto())).append(';')
                    .append(limpiar(g.getRutProveedor())).append(';')
                    .append(limpiar(g.getFolio())).append(';')
                    .append(g.getMonto()).append(';')
                    .append(limpiar(g.getOrigenFondo())).append(';')
                    .append(g.getEstado()).append('\n');
        }
        return csv.toString();
    }

    // ---------- Metodos de apoyo ----------

    private void copiarDatos(Gasto gasto, GastoRequest r) {
        gasto.setFecha(r.fecha());
        gasto.setCategoria(r.categoria().trim());
        gasto.setCentroCosto(r.centroCosto().trim());
        gasto.setRutProveedor(normalizarRut(r.rutProveedor()));
        gasto.setFolio(r.folio().trim());
        gasto.setMonto(r.monto());
        gasto.setMonedaOriginal(r.monedaOriginal() == null || r.monedaOriginal().isBlank() ? "CLP" : r.monedaOriginal());
        gasto.setMontoOriginal(r.montoOriginal());
        gasto.setOrigenFondo(r.origenFondo());
        gasto.setImagenBoletaUri(r.imagenBoletaUri());
        gasto.setObservacion(r.observacion());
        gasto.setTecnico(r.tecnico());
        if (r.rendicionId() != null && !rendicionRepository.existsById(r.rendicionId())) {
            throw new ReglaNegocioException("La rendición " + r.rendicionId() + " no existe");
        }
        gasto.setRendicionId(r.rendicionId());
    }

    /** RF2.1 (tope) y RF2.3 (plazo). */
    private void aplicarReglasDeNegocio(Gasto gasto) {
        gasto.setExcedeTope(false);
        catalogoClient.obtenerCategoria(gasto.getCategoria()).ifPresent(categoria -> {
            if (categoria.tope() != null && gasto.getMonto() > categoria.tope()) {
                if (gasto.getObservacion() == null || gasto.getObservacion().isBlank()) {
                    throw new ReglaNegocioException("El monto supera el tope de $" + categoria.tope()
                            + " para " + categoria.nombre() + ": debe justificarlo en la observación");
                }
                gasto.setExcedeTope(true);
            }
        });
        gasto.setFueraDePlazo(gasto.getFecha().isBefore(LocalDate.now().minusDays(PLAZO_DIAS)));
    }

    private void validarFecha(LocalDate fecha) {
        if (fecha.isAfter(LocalDate.now())) {
            throw new ReglaNegocioException("La fecha del gasto no puede ser futura");
        }
    }

    private EstadoGasto convertirEstado(String estado) {
        try {
            return EstadoGasto.valueOf(estado.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ReglaNegocioException("Estado invalido: " + estado);
        }
    }

    static String normalizarRut(String rut) {
        return rut.replace(".", "").replace(" ", "").toUpperCase();
    }

    private String limpiar(String texto) {
        return texto == null ? "" : texto.replace(";", ",").replace("\n", " ");
    }
}
