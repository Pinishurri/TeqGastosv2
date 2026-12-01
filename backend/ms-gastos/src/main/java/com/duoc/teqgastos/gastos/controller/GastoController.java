package com.duoc.teqgastos.gastos.controller;

import com.duoc.teqgastos.gastos.dto.CambioEstadoRequest;
import com.duoc.teqgastos.gastos.dto.GastoRequest;
import com.duoc.teqgastos.gastos.model.Bitacora;
import com.duoc.teqgastos.gastos.model.Gasto;
import com.duoc.teqgastos.gastos.service.GastoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import java.util.List;

@RestController
@RequestMapping("/api/gastos")
public class GastoController {

    private final GastoService service;

    public GastoController(GastoService service) {
        this.service = service;
    }

    /** GET /api/gastos?estado=PENDIENTE&tecnico=tecnico (ambos filtros opcionales) */
    @GetMapping
    public List<Gasto> listar(@RequestParam(required = false) String estado,
                              @RequestParam(required = false) String tecnico) {
        return service.listar(estado, tecnico);
    }

    @GetMapping("/{id}")
    public Gasto buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<Gasto> crear(@Valid @RequestBody GastoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @PutMapping("/{id}")
    public Gasto actualizar(@PathVariable Long id, @Valid @RequestBody GastoRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /** Aprobar / Observar / Rechazar (Jefatura) o Pagar (Finanzas). */
    @PutMapping("/{id}/estado")
    public Gasto cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstadoRequest request) {
        return service.cambiarEstado(id, request);
    }

    @GetMapping("/{id}/bitacora")
    public List<Bitacora> bitacora(@PathVariable Long id) {
        return service.bitacora(id);
    }

    // Sube la foto de la boleta (multipart, campo "archivo")
    @PostMapping(value = "/{id}/boleta", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Gasto subirBoleta(@PathVariable Long id, @RequestParam("archivo") MultipartFile archivo) throws IOException {
        return service.guardarBoleta(id, archivo.getBytes());
    }

    // Devuelve la foto para verla en la app (jefatura y finanzas)
    @GetMapping(value = "/{id}/boleta", produces = MediaType.IMAGE_JPEG_VALUE)
    public byte[] verBoleta(@PathVariable Long id) {
        return service.leerBoleta(id);
    }

    /** Archivo CSV para el ERP con los gastos aprobados y pagados. */
    @GetMapping(value = "/exportar/csv", produces = "text/csv")
    public ResponseEntity<String> exportarCsv() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=gastos_erp.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(service.exportarCsv());
    }
}
